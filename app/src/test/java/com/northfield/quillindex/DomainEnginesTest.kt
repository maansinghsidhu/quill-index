package com.northfield.quillindex

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.quillindex.data.remote.PaleographyAiRepository
import com.northfield.quillindex.domain.CensusGridSlicer
import com.northfield.quillindex.domain.CensusRowRecord
import com.northfield.quillindex.domain.CsvSanitizer
import com.northfield.quillindex.domain.DocumentRecordType
import com.northfield.quillindex.domain.ImportBoundsValidator
import com.northfield.quillindex.domain.IndexAndExportEngine
import com.northfield.quillindex.domain.IndexEntryType
import com.northfield.quillindex.domain.InkEnhancementEngine
import com.northfield.quillindex.domain.InkFilterParams
import com.northfield.quillindex.domain.InkFilterPreset
import com.northfield.quillindex.domain.LineAnchor
import com.northfield.quillindex.domain.SampleArchives
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DomainEnginesTest {

    @Test
    fun inkEnhancementEngine_processesProceduralPlateAndPreservesAlpha() {
        val sample = SampleArchives.defaultSeeds.first()
        val width = 64
        val height = 80
        val plate = InkEnhancementEngine.generateProceduralPlate(
            width = width,
            height = height,
            recordType = sample.recordType,
            lineAnchors = sample.lines,
        )
        val params = InkFilterParams(
            preset = InkFilterPreset.IRON_GALL,
            contrastBoost = 0.85f,
            stainRemoval = 0.70f,
            bleedSuppression = 0.50f,
        )
        val enhanced = InkEnhancementEngine.processPixels(plate, width, height, params)

        assertEquals(width * height, enhanced.size)
        assertTrue(enhanced.all { (it ushr 24) == 0xFF })
        assertFalse(plate.contentEquals(enhanced))
    }

    @Test(expected = IllegalArgumentException::class)
    fun inkEnhancementEngine_rejectsInvalidDimensions() {
        InkEnhancementEngine.processPixels(IntArray(4), 0, 2, InkFilterParams())
    }

    @Test
    fun censusGridSlicer_normalizesAndSlicesPipeDelimitedLines() {
        val normalized = CensusGridSlicer.normalizeStops(listOf(0.95f, 0.10f, 0.11f, 0.50f))
        assertTrue(normalized.size >= 3)
        assertTrue(normalized.zipWithNext().all { (a, b) -> b - a >= 0.06f })

        val moved = CensusGridSlicer.moveColumnDivider(
            CensusGridSlicer.defaultColumnStops,
            dividerIndex = 1,
            targetFraction = 0.25f,
        )
        assertEquals(0.25f, moved[1], 0.001f)

        val widths = CensusGridSlicer.columnWidthPercentages(CensusGridSlicer.defaultColumnStops)
        assertEquals(5, widths.size)
        assertTrue(widths.sum() in 98..102)

        val line = LineAnchor(
            id = "l-test",
            lineNumber = 2,
            topFraction = 0.2f,
            bottomFraction = 0.3f,
            text = "02 | Whitaker, Clara | 35 | Suffolk | Dressmaker",
            confidence = 94,
        )
        val row = CensusGridSlicer.sliceLineIntoCensusRow(line, rowOrder = 2)
        assertEquals("02", row.lineCode)
        assertEquals("Whitaker, Clara", row.fullName)
        assertEquals("35", row.age)
        assertEquals("Suffolk", row.birthplace)
        assertEquals("Dressmaker", row.occupation)
    }

    @Test
    fun csvSanitizer_escapesFormulaPrefixesAndQuotesCommas() {
        assertEquals("'=SUM(A1:A2)", CsvSanitizer.sanitizeCell("=SUM(A1:A2)"))
        assertEquals("'+cmd", CsvSanitizer.sanitizeCell("+cmd"))
        assertEquals("'-100", CsvSanitizer.sanitizeCell("-100"))
        assertEquals("'@evil", CsvSanitizer.sanitizeCell("@evil"))
        assertEquals("\"Whitaker, Clara\"", CsvSanitizer.sanitizeCell("Whitaker, Clara"))

        val csv = IndexAndExportEngine.toCensusCsv(
            listOf(
                CensusRowRecord(
                    id = "1",
                    rowOrder = 1,
                    lineCode = "L01",
                    fullName = "=IMPORTXML(\"x\")",
                    age = "29",
                    birthplace = "Suffolk, UK",
                    occupation = "Clerk",
                ),
            ),
        )
        assertTrue(csv.contains("'=IMPORTXML"))
        assertTrue(csv.contains("\"Suffolk, UK\""))
    }

    @Test
    fun importBoundsAndIndexFilter_validateBoundsAndExtractHits() {
        assertFalse(ImportBoundsValidator.isFileSizeAllowed(0L))
        assertTrue(ImportBoundsValidator.isFileSizeAllowed(1024L))
        assertFalse(ImportBoundsValidator.isFileSizeAllowed(ImportBoundsValidator.MAX_IMPORT_BYTES + 1L))

        val seed = SampleArchives.defaultSeeds.first()
        val hits = IndexAndExportEngine.extractIndexHits(
            documentId = seed.id,
            documentTitle = seed.title,
            lines = seed.lines,
            censusRows = seed.censusRows,
        )
        val whitakerHits = IndexAndExportEngine.filterHits(hits, "Whitaker", IndexEntryType.SURNAME)
        assertTrue(whitakerHits.isNotEmpty())
        assertTrue(IndexAndExportEngine.historicalAbbreviations.any { it.token == "Xber" })
    }

    @Test
    fun paleographyJsonParser_parsesFencedJsonAndClampsBounds() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = PaleographyAiRepository(context)
        val payload = """
            ```json
            {
              "summary": "Decoded 1884 cursive folio.",
              "lines": [
                {
                  "lineNumber": 1,
                  "topFraction": 0.12,
                  "bottomFraction": 0.22,
                  "text": "Boston, 14 Oct 1884 — Dear Clara Whitaker",
                  "confidence": 110,
                  "names": ["Clara Whitaker"],
                  "dates": ["14 Oct 1884"],
                  "places": ["Boston"]
                }
              ],
              "censusRows": []
            }
            ```
        """.trimIndent()

        val result = repo.parsePaleographyJson("doc-1", payload)
        assertTrue(result.usedCloudAi)
        assertEquals(1, result.lines.size)
        assertEquals(100, result.lines.first().confidence)
        assertEquals("Clara Whitaker", result.lines.first().extractedNames.first())

        val offline = SampleArchives.offlinePaleographyPreview("custom-1", DocumentRecordType.CENSUS_LEDGER)
        assertFalse(offline.usedCloudAi)
        assertTrue(offline.lines.isNotEmpty())
        assertTrue(offline.censusRows.isNotEmpty())
    }
}
