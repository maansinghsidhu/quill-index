package com.northfield.quillindex.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import com.northfield.quillindex.domain.CensusGridSlicer
import com.northfield.quillindex.domain.CensusRowRecord
import com.northfield.quillindex.domain.DocumentRecordType
import com.northfield.quillindex.domain.IndexAndExportEngine
import com.northfield.quillindex.domain.IndexEntryType
import com.northfield.quillindex.domain.IndexedEntityHit
import com.northfield.quillindex.domain.InkFilterParams
import com.northfield.quillindex.domain.InkFilterPreset
import com.northfield.quillindex.domain.LineAnchor
import com.northfield.quillindex.domain.NormalizedRect
import com.northfield.quillindex.domain.SampleArchives
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "archival_documents")
data class ArchivalDocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val recordType: String,
    val eraLabel: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val presetName: String,
    val contrastBoost: Float,
    val stainRemoval: Float,
    val bleedSuppression: Float,
    val gamma: Float,
    val splitPosition: Float,
    val cropEnabled: Boolean,
    val cropLeft: Float,
    val cropTop: Float,
    val cropRight: Float,
    val cropBottom: Float,
    val columnStopsJson: String,
    val imagePath: String?,
    val isSample: Boolean,
)

@Entity(
    tableName = "transcript_lines",
    foreignKeys = [
        ForeignKey(
            entity = ArchivalDocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["documentId"])],
)
data class TranscriptLineEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val lineNumber: Int,
    val topFraction: Float,
    val bottomFraction: Float,
    val rawText: String,
    val editedText: String,
    val confidence: Int,
    val namesCsv: String,
    val datesCsv: String,
    val placesCsv: String,
)

@Entity(
    tableName = "census_rows",
    foreignKeys = [
        ForeignKey(
            entity = ArchivalDocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["documentId"])],
)
data class CensusRowEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val rowOrder: Int,
    val lineCode: String,
    val fullName: String,
    val age: String,
    val birthplace: String,
    val occupation: String,
    val notes: String,
)

@Entity(
    tableName = "surname_index",
    foreignKeys = [
        ForeignKey(
            entity = ArchivalDocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["documentId"]), Index(value = ["term"])],
)
data class SurnameIndexEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val documentTitle: String,
    val term: String,
    val entryType: String,
    val lineRef: String,
    val snippet: String,
)

@Dao
interface QuillIndexDao {
    @Query("SELECT * FROM archival_documents ORDER BY updatedAtEpochMs DESC")
    fun observeDocuments(): Flow<List<ArchivalDocumentEntity>>

    @Query("SELECT COUNT(*) FROM archival_documents")
    suspend fun documentCount(): Int

    @Query("SELECT * FROM transcript_lines WHERE documentId = :docId ORDER BY lineNumber ASC")
    fun observeLines(docId: String): Flow<List<TranscriptLineEntity>>

    @Query("SELECT * FROM census_rows WHERE documentId = :docId ORDER BY rowOrder ASC")
    fun observeCensusRows(docId: String): Flow<List<CensusRowEntity>>

    @Query("SELECT * FROM surname_index ORDER BY term COLLATE NOCASE ASC")
    fun observeAllIndexHits(): Flow<List<SurnameIndexEntity>>

    @Query("SELECT * FROM archival_documents ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllDocumentsOnce(): List<ArchivalDocumentEntity>

    @Query("SELECT * FROM census_rows ORDER BY documentId, rowOrder ASC")
    suspend fun getAllCensusRowsOnce(): List<CensusRowEntity>

    @Query("SELECT * FROM surname_index ORDER BY term COLLATE NOCASE ASC")
    suspend fun getAllIndexHitsOnce(): List<SurnameIndexEntity>

    @Upsert
    suspend fun upsertDocument(doc: ArchivalDocumentEntity)

    @Upsert
    suspend fun upsertLines(lines: List<TranscriptLineEntity>)

    @Upsert
    suspend fun upsertCensusRows(rows: List<CensusRowEntity>)

    @Upsert
    suspend fun upsertIndexHits(hits: List<SurnameIndexEntity>)

    @Query("DELETE FROM transcript_lines WHERE documentId = :docId")
    suspend fun deleteLinesForDocument(docId: String)

    @Query("DELETE FROM census_rows WHERE documentId = :docId")
    suspend fun deleteCensusRowsForDocument(docId: String)

    @Query("DELETE FROM surname_index WHERE documentId = :docId")
    suspend fun deleteIndexHitsForDocument(docId: String)

    @Query("DELETE FROM archival_documents WHERE id = :docId")
    suspend fun deleteDocument(docId: String)

    @Transaction
    suspend fun replaceDocumentContents(
        doc: ArchivalDocumentEntity,
        lines: List<TranscriptLineEntity>,
        rows: List<CensusRowEntity>,
        hits: List<SurnameIndexEntity>,
    ) {
        upsertDocument(doc)
        deleteLinesForDocument(doc.id)
        if (lines.isNotEmpty()) upsertLines(lines)
        deleteCensusRowsForDocument(doc.id)
        if (rows.isNotEmpty()) upsertCensusRows(rows)
        deleteIndexHitsForDocument(doc.id)
        if (hits.isNotEmpty()) upsertIndexHits(hits)
    }
}

@Database(
    entities = [
        ArchivalDocumentEntity::class,
        TranscriptLineEntity::class,
        CensusRowEntity::class,
        SurnameIndexEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class QuillIndexDatabase : RoomDatabase() {
    abstract fun quillIndexDao(): QuillIndexDao

    companion object {
        @Volatile
        private var instance: QuillIndexDatabase? = null

        fun getInstance(context: Context): QuillIndexDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuillIndexDatabase::class.java,
                    "quill_index.db",
                ).build().also { instance = it }
            }
    }
}

data class ManuscriptDocument(
    val id: String,
    val title: String,
    val recordType: DocumentRecordType,
    val eraLabel: String,
    val updatedAtEpochMs: Long,
    val filterParams: InkFilterParams,
    val columnStops: List<Float>,
    val imagePath: String?,
    val isSample: Boolean,
)

data class SyncArchiveSnapshot(
    val documents: List<ArchivalDocumentEntity>,
    val censusRows: List<CensusRowEntity>,
    val indexHits: List<SurnameIndexEntity>,
)

class ArchiveRepository(private val dao: QuillIndexDao) {
    private val json = Json { ignoreUnknownKeys = true }

    val documentsFlow: Flow<List<ManuscriptDocument>> = dao.observeDocuments().map { list ->
        list.map { it.toDomain() }
    }

    val indexHitsFlow: Flow<List<IndexedEntityHit>> = dao.observeAllIndexHits().map { list ->
        list.map { entity ->
            IndexedEntityHit(
                id = entity.id,
                documentId = entity.documentId,
                documentTitle = entity.documentTitle,
                term = entity.term,
                entryType = IndexEntryType.entries.firstOrNull { it.name == entity.entryType }
                    ?: IndexEntryType.SURNAME,
                lineRef = entity.lineRef,
                snippet = entity.snippet,
            )
        }
    }

    fun observeLines(documentId: String): Flow<List<LineAnchor>> =
        dao.observeLines(documentId).map { list ->
            list.map { entity ->
                LineAnchor(
                    id = entity.id,
                    lineNumber = entity.lineNumber,
                    topFraction = entity.topFraction,
                    bottomFraction = entity.bottomFraction,
                    text = entity.editedText,
                    confidence = entity.confidence,
                    extractedNames = splitCsv(entity.namesCsv),
                    extractedDates = splitCsv(entity.datesCsv),
                    extractedPlaces = splitCsv(entity.placesCsv),
                )
            }
        }

    fun observeCensusRows(documentId: String): Flow<List<CensusRowRecord>> =
        dao.observeCensusRows(documentId).map { list ->
            list.map { entity ->
                CensusRowRecord(
                    id = entity.id,
                    rowOrder = entity.rowOrder,
                    lineCode = entity.lineCode,
                    fullName = entity.fullName,
                    age = entity.age,
                    birthplace = entity.birthplace,
                    occupation = entity.occupation,
                    notes = entity.notes,
                )
            }
        }

    fun observeActiveBundle(
        documentId: String,
    ): Flow<Triple<List<LineAnchor>, List<CensusRowRecord>, List<IndexedEntityHit>>> =
        combine(
            observeLines(documentId),
            observeCensusRows(documentId),
            indexHitsFlow,
        ) { lines, rows, hits ->
            Triple(lines, rows, hits)
        }

    suspend fun ensureSeeded() {
        if (dao.documentCount() > 0) return
        seedSampleArchives()
    }

    suspend fun seedSampleArchives() {
        val now = System.currentTimeMillis()
        SampleArchives.defaultSeeds.forEachIndexed { idx, seed ->
            val params = InkFilterParams(preset = seed.preset)
            saveFullDocument(
                doc = ManuscriptDocument(
                    id = seed.id,
                    title = seed.title,
                    recordType = seed.recordType,
                    eraLabel = seed.eraLabel,
                    updatedAtEpochMs = now - (idx * 60_000L),
                    filterParams = params,
                    columnStops = CensusGridSlicer.defaultColumnStops,
                    imagePath = null,
                    isSample = true,
                ),
                lines = seed.lines,
                censusRows = seed.censusRows,
            )
        }
    }

    suspend fun saveFullDocument(
        doc: ManuscriptDocument,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ) {
        val hits = IndexAndExportEngine.extractIndexHits(doc.id, doc.title, lines, censusRows)
        dao.replaceDocumentContents(
            doc = doc.toEntity(),
            lines = lines.map { line ->
                TranscriptLineEntity(
                    id = line.id,
                    documentId = doc.id,
                    lineNumber = line.lineNumber,
                    topFraction = line.topFraction,
                    bottomFraction = line.bottomFraction,
                    rawText = line.text,
                    editedText = line.text,
                    confidence = line.confidence,
                    namesCsv = line.extractedNames.joinToString("|"),
                    datesCsv = line.extractedDates.joinToString("|"),
                    placesCsv = line.extractedPlaces.joinToString("|"),
                )
            },
            rows = censusRows.map { row ->
                CensusRowEntity(
                    id = row.id,
                    documentId = doc.id,
                    rowOrder = row.rowOrder,
                    lineCode = row.lineCode,
                    fullName = row.fullName,
                    age = row.age,
                    birthplace = row.birthplace,
                    occupation = row.occupation,
                    notes = row.notes,
                )
            },
            hits = hits.map { hit ->
                SurnameIndexEntity(
                    id = hit.id,
                    documentId = hit.documentId,
                    documentTitle = hit.documentTitle,
                    term = hit.term,
                    entryType = hit.entryType.name,
                    lineRef = hit.lineRef,
                    snippet = hit.snippet,
                )
            },
        )
    }

    suspend fun updateDocumentMetadata(doc: ManuscriptDocument) {
        dao.upsertDocument(doc.toEntity())
    }

    suspend fun saveLinesAndReindex(
        doc: ManuscriptDocument,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ) {
        saveFullDocument(doc.copy(updatedAtEpochMs = System.currentTimeMillis()), lines, censusRows)
    }

    suspend fun getSnapshotForSync(): SyncArchiveSnapshot = SyncArchiveSnapshot(
        documents = dao.getAllDocumentsOnce(),
        censusRows = dao.getAllCensusRowsOnce(),
        indexHits = dao.getAllIndexHitsOnce(),
    )

    private fun ArchivalDocumentEntity.toDomain(): ManuscriptDocument {
        val preset = InkFilterPreset.entries.firstOrNull { it.name == presetName }
            ?: InkFilterPreset.IRON_GALL
        val type = DocumentRecordType.entries.firstOrNull { it.name == recordType }
            ?: DocumentRecordType.CURSIVE_LETTER
        val stops = runCatching {
            json.decodeFromString<List<Float>>(columnStopsJson)
        }.getOrDefault(CensusGridSlicer.defaultColumnStops)
        return ManuscriptDocument(
            id = id,
            title = title,
            recordType = type,
            eraLabel = eraLabel,
            updatedAtEpochMs = updatedAtEpochMs,
            filterParams = InkFilterParams(
                preset = preset,
                contrastBoost = contrastBoost,
                stainRemoval = stainRemoval,
                bleedSuppression = bleedSuppression,
                gamma = gamma,
                splitPosition = splitPosition,
                cropEnabled = cropEnabled,
                cropBounds = NormalizedRect(cropLeft, cropTop, cropRight, cropBottom).clamped(),
            ),
            columnStops = CensusGridSlicer.normalizeStops(stops),
            imagePath = imagePath,
            isSample = isSample,
        )
    }

    private fun ManuscriptDocument.toEntity(): ArchivalDocumentEntity {
        val bounds = filterParams.cropBounds.clamped()
        return ArchivalDocumentEntity(
            id = id,
            title = title,
            recordType = recordType.name,
            eraLabel = eraLabel,
            createdAtEpochMs = updatedAtEpochMs,
            updatedAtEpochMs = updatedAtEpochMs,
            presetName = filterParams.preset.name,
            contrastBoost = filterParams.contrastBoost,
            stainRemoval = filterParams.stainRemoval,
            bleedSuppression = filterParams.bleedSuppression,
            gamma = filterParams.gamma,
            splitPosition = filterParams.splitPosition,
            cropEnabled = filterParams.cropEnabled,
            cropLeft = bounds.left,
            cropTop = bounds.top,
            cropRight = bounds.right,
            cropBottom = bounds.bottom,
            columnStopsJson = json.encodeToString(columnStops),
            imagePath = imagePath,
            isSample = isSample,
        )
    }

    private fun splitCsv(raw: String): List<String> =
        raw.split('|').map { it.trim() }.filter { it.isNotEmpty() }
}
