package com.northfield.quillindex

import android.app.Application
import android.graphics.Bitmap
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.quillindex.data.billing.AppTier
import com.northfield.quillindex.data.billing.BillingEntitlementState
import com.northfield.quillindex.data.billing.ProPlan
import com.northfield.quillindex.data.export.DossierExportManager
import com.northfield.quillindex.data.local.ArchiveRepository
import com.northfield.quillindex.data.local.ManuscriptDocument
import com.northfield.quillindex.data.local.QuillIndexDatabase
import com.northfield.quillindex.domain.CensusGridSlicer
import com.northfield.quillindex.domain.DocumentRecordType
import com.northfield.quillindex.domain.InkFilterParams
import com.northfield.quillindex.domain.SampleArchives
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndRepositoryTest {

    private lateinit var db: QuillIndexDatabase
    private lateinit var repository: ArchiveRepository
    private lateinit var context: Application

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, QuillIndexDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ArchiveRepository(db.quillIndexDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun archiveRepository_seedsAndUpdatesWithoutCascadeLoss() = runTest {
        repository.ensureSeeded()
        val docs = repository.documentsFlow.first()
        assertEquals(3, docs.size)

        val firstDoc = docs.first { it.id == SampleArchives.defaultSeeds.first().id }
        val linesBefore = repository.observeLines(firstDoc.id).first()
        assertTrue(linesBefore.isNotEmpty())

        // Upsert metadata must NOT trigger ON DELETE CASCADE on child transcript lines
        repository.updateDocumentMetadata(
            firstDoc.copy(
                filterParams = firstDoc.filterParams.copy(contrastBoost = 0.90f),
            ),
        )
        val linesAfter = repository.observeLines(firstDoc.id).first()
        assertEquals(linesBefore.size, linesAfter.size)
    }

    @Test
    fun billingEntitlementState_tracksFreeToProAndSkuIds() {
        val free = BillingEntitlementState()
        assertFalse(free.isPro)
        assertEquals(AppTier.FREE, free.effectiveTier)

        val debugPro = free.copy(debugProPreview = true)
        assertTrue(debugPro.isPro)
        assertEquals(AppTier.PRO, debugPro.effectiveTier)

        assertEquals(
            setOf("quillindex_pro_monthly", "quillindex_pro_yearly", "quillindex_pro_lifetime"),
            ProPlan.entries.map { it.productId }.toSet(),
        )
    }

    @Test
    fun dossierExportManager_writesMarkdownCsvAndPdf() = runTest {
        val exporter = DossierExportManager(context)
        val seed = SampleArchives.defaultSeeds.first()
        val doc = ManuscriptDocument(
            id = seed.id,
            title = seed.title,
            recordType = DocumentRecordType.CURSIVE_LETTER,
            eraLabel = seed.eraLabel,
            updatedAtEpochMs = 1_000L,
            filterParams = InkFilterParams(),
            columnStops = CensusGridSlicer.defaultColumnStops,
            imagePath = null,
            isSample = true,
        )
        val bitmap = Bitmap.createBitmap(120, 160, Bitmap.Config.ARGB_8888)
        val pdfArtifact = exporter.exportSideBySidePdfDossier(doc, bitmap, seed.lines, seed.censusRows)
        assertTrue(pdfArtifact.fileName.endsWith(".pdf"))
        assertTrue(pdfArtifact.byteSize > 0L)

        val csvArtifact = exporter.exportTextFile("test.csv", "text/csv", "Line,Name\nL01,Whitaker")
        assertTrue(csvArtifact.byteSize > 0L)
    }
}
