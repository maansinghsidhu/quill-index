package com.northfield.quillindex.data.remote

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.quillindex.domain.CensusRowRecord
import com.northfield.quillindex.domain.DocumentRecordType
import com.northfield.quillindex.domain.ImportBoundsValidator
import com.northfield.quillindex.domain.LineAnchor
import com.northfield.quillindex.domain.PaleographyResult
import com.northfield.quillindex.domain.SampleArchives
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class GeminiPaleographyPayload(
    val summary: String = "",
    val lines: List<GeminiLineDto> = emptyList(),
    val censusRows: List<GeminiCensusRowDto> = emptyList(),
)

@Serializable
private data class GeminiLineDto(
    val lineNumber: Int,
    val topFraction: Float = 0.1f,
    val bottomFraction: Float = 0.2f,
    val text: String,
    val confidence: Int = 85,
    val names: List<String> = emptyList(),
    val dates: List<String> = emptyList(),
    val places: List<String> = emptyList(),
)

@Serializable
private data class GeminiCensusRowDto(
    val lineCode: String = "",
    val fullName: String = "",
    val age: String = "",
    val birthplace: String = "",
    val occupation: String = "",
)

/**
 * Multimodal paleography transcription service backed by Firebase AI Logic (`gemini-2.5-flash`)
 * with deterministic offline / unprovisioned-CI fallback.
 */
class PaleographyAiRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun transcribePlate(
        documentId: String,
        recordType: DocumentRecordType,
        enhancedBitmap: Bitmap?,
        useCloudAi: Boolean,
    ): PaleographyResult = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!useCloudAi || !firebaseReady || enhancedBitmap == null) {
            return@withContext SampleArchives.offlinePaleographyPreview(documentId, recordType)
        }

        val prompt = buildPaleographyPrompt(recordType)
        runCatching {
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val response = model.generateContent(
                content {
                    image(enhancedBitmap)
                    text(prompt)
                },
            )
            val rawText = response.text.orEmpty()
            parsePaleographyJson(documentId, rawText)
        }.getOrElse {
            SampleArchives.offlinePaleographyPreview(documentId, recordType)
        }
    }

    internal fun parsePaleographyJson(
        documentId: String,
        rawText: String,
    ): PaleographyResult {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val parsed = json.decodeFromString<GeminiPaleographyPayload>(cleaned)
        val lines = parsed.lines.take(ImportBoundsValidator.MAX_IMPORT_LINES).mapIndexed { idx, dto ->
            val top = dto.topFraction.coerceIn(0.02f, 0.92f)
            val bottom = dto.bottomFraction.coerceIn((top + 0.04f).coerceAtMost(0.98f), 0.98f)
            LineAnchor(
                id = "$documentId-ai-${idx + 1}",
                lineNumber = dto.lineNumber.coerceAtLeast(1),
                topFraction = top,
                bottomFraction = bottom,
                text = dto.text.trim().take(1_000),
                confidence = dto.confidence.coerceIn(1, 100),
                extractedNames = dto.names.take(16),
                extractedDates = dto.dates.take(16),
                extractedPlaces = dto.places.take(16),
            )
        }
        val rows = parsed.censusRows.take(ImportBoundsValidator.MAX_IMPORT_LINES).mapIndexed { idx, row ->
            CensusRowRecord(
                id = "$documentId-ai-row-${idx + 1}",
                rowOrder = idx + 1,
                lineCode = row.lineCode.ifBlank { "L%02d".format(idx + 1) },
                fullName = row.fullName,
                age = row.age,
                birthplace = row.birthplace,
                occupation = row.occupation,
            )
        }
        return PaleographyResult(
            lines = lines,
            censusRows = rows,
            summary = parsed.summary.ifBlank { "Decoded ${lines.size} lines with Gemini 2.5 Flash." },
            usedCloudAi = true,
        )
    }

    private fun buildPaleographyPrompt(recordType: DocumentRecordType): String = """
        You are an expert archival paleographer transcribing a ${recordType.name} image.
        Return ONLY valid JSON matching this schema:
        {
          "summary": "short archival summary",
          "lines": [
            {
              "lineNumber": 1,
              "topFraction": 0.14,
              "bottomFraction": 0.24,
              "text": "exact line transcription",
              "confidence": 92,
              "names": ["Full Name"],
              "dates": ["14 Oct 1884"],
              "places": ["Boston"]
            }
          ],
          "censusRows": [
            {
              "lineCode": "L01",
              "fullName": "Surname, Given",
              "age": "29",
              "birthplace": "Suffolk",
              "occupation": "Clerk"
            }
          ]
        }
        Preserve archaic spelling and abbreviations verbatim; fill censusRows when tabular columns exist.
    """.trimIndent()
}
