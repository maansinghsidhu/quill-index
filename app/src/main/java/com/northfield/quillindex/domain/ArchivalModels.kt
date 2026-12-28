package com.northfield.quillindex.domain

import kotlinx.serialization.Serializable

@Serializable
enum class InkFilterPreset(
    val contrastBoost: Float,
    val stainRemoval: Float,
    val bleedSuppression: Float,
    val gamma: Float,
) {
    IRON_GALL(
        contrastBoost = 0.68f,
        stainRemoval = 0.55f,
        bleedSuppression = 0.35f,
        gamma = 1.15f,
    ),
    FADED_PENCIL(
        contrastBoost = 0.85f,
        stainRemoval = 0.40f,
        bleedSuppression = 0.25f,
        gamma = 1.32f,
    ),
    BLEED_THROUGH(
        contrastBoost = 0.60f,
        stainRemoval = 0.72f,
        bleedSuppression = 0.78f,
        gamma = 1.10f,
    ),
    CENSUS_LEDGER(
        contrastBoost = 0.74f,
        stainRemoval = 0.64f,
        bleedSuppression = 0.48f,
        gamma = 1.18f,
    ),
}

@Serializable
data class NormalizedRect(
    val left: Float = 0.04f,
    val top: Float = 0.04f,
    val right: Float = 0.96f,
    val bottom: Float = 0.96f,
) {
    fun clamped(): NormalizedRect {
        val l = left.coerceIn(0f, 0.85f)
        val t = top.coerceIn(0f, 0.85f)
        val r = right.coerceIn((l + 0.1f).coerceAtMost(1f), 1f)
        val b = bottom.coerceIn((t + 0.1f).coerceAtMost(1f), 1f)
        return NormalizedRect(l, t, r, b)
    }
}

@Serializable
data class InkFilterParams(
    val preset: InkFilterPreset = InkFilterPreset.IRON_GALL,
    val contrastBoost: Float = preset.contrastBoost,
    val stainRemoval: Float = preset.stainRemoval,
    val bleedSuppression: Float = preset.bleedSuppression,
    val gamma: Float = preset.gamma,
    val splitPosition: Float = 0.58f,
    val cropEnabled: Boolean = false,
    val cropBounds: NormalizedRect = NormalizedRect(),
)

@Serializable
enum class DocumentRecordType {
    CURSIVE_LETTER,
    CENSUS_LEDGER,
    ARCHIVAL_POSTCARD,
}

@Serializable
data class LineAnchor(
    val id: String,
    val lineNumber: Int,
    val topFraction: Float,
    val bottomFraction: Float,
    val text: String,
    val confidence: Int,
    val extractedNames: List<String> = emptyList(),
    val extractedDates: List<String> = emptyList(),
    val extractedPlaces: List<String> = emptyList(),
)

@Serializable
data class CensusRowRecord(
    val id: String,
    val rowOrder: Int,
    val lineCode: String,
    val fullName: String,
    val age: String,
    val birthplace: String,
    val occupation: String,
    val notes: String = "",
)

@Serializable
enum class IndexEntryType {
    SURNAME,
    DATE,
    PLACE,
    ABBREVIATION,
}

@Serializable
data class IndexedEntityHit(
    val id: String,
    val documentId: String,
    val documentTitle: String,
    val term: String,
    val entryType: IndexEntryType,
    val lineRef: String,
    val snippet: String,
)

@Serializable
data class HistoricalAbbreviation(
    val token: String,
    val expansion: String,
    val eraNote: String,
)

@Serializable
data class PaleographyResult(
    val lines: List<LineAnchor>,
    val censusRows: List<CensusRowRecord> = emptyList(),
    val summary: String,
    val usedCloudAi: Boolean,
)
