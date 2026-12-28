package com.northfield.quillindex.domain

import kotlin.math.roundToInt

/**
 * Pure-Kotlin census-column grid slicer and tabular row helper.
 * Divides a manuscript page into clean normalized column bands and maps
 * line-anchored text into structured census ledger cells.
 */
object CensusGridSlicer {
    val defaultColumnStops: List<Float> = listOf(0.04f, 0.15f, 0.45f, 0.58f, 0.79f, 0.96f)

    val columnHeaders: List<String> = listOf(
        "Line",
        "Surname & Given",
        "Age",
        "Birthplace",
        "Occupation",
    )

    fun normalizeStops(stops: List<Float>): List<Float> {
        if (stops.size < 3) return defaultColumnStops
        val sorted = stops.map { it.coerceIn(0.02f, 0.98f) }.sorted()
        val deduped = mutableListOf(sorted.first())
        for (value in sorted.drop(1)) {
            if (value - deduped.last() >= 0.06f) {
                deduped.add(value)
            }
        }
        return if (deduped.size >= 3) deduped else defaultColumnStops
    }

    fun moveColumnDivider(
        stops: List<Float>,
        dividerIndex: Int,
        targetFraction: Float,
    ): List<Float> {
        val validIndex = dividerIndex in 1 until stops.lastIndex
        return if (!validIndex) {
            stops
        } else {
            val minAllowed = stops[dividerIndex - 1] + 0.06f
            val maxAllowed = stops[dividerIndex + 1] - 0.06f
            if (minAllowed >= maxAllowed) {
                stops
            } else {
                stops.toMutableList().apply {
                    this[dividerIndex] = targetFraction.coerceIn(minAllowed, maxAllowed)
                }
            }
        }
    }

    fun columnWidthPercentages(stops: List<Float>): List<Int> {
        val clean = normalizeStops(stops)
        val totalSpan = (clean.last() - clean.first()).coerceAtLeast(0.1f)
        return clean.zipWithNext { left, right ->
            (((right - left) / totalSpan) * 100f).roundToInt().coerceAtLeast(1)
        }
    }

    fun sliceLineIntoCensusRow(
        anchor: LineAnchor,
        rowOrder: Int,
    ): CensusRowRecord {
        val rawTokens = anchor.text
            .split('|', ';', '\t')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val lineCode = "L%02d".format(anchor.lineNumber)
        if (rawTokens.size >= 4) {
            return CensusRowRecord(
                id = "row-${anchor.id}",
                rowOrder = rowOrder,
                lineCode = rawTokens.getOrNull(0)?.take(8) ?: lineCode,
                fullName = rawTokens.getOrNull(1).orEmpty(),
                age = rawTokens.getOrNull(2).orEmpty(),
                birthplace = rawTokens.getOrNull(3).orEmpty(),
                occupation = rawTokens.getOrNull(4).orEmpty(),
            )
        }

        val inferredName = anchor.extractedNames.firstOrNull().orEmpty().ifBlank { anchor.text.take(40) }
        val inferredPlace = anchor.extractedPlaces.firstOrNull().orEmpty()
        val inferredDate = anchor.extractedDates.firstOrNull().orEmpty()
        return CensusRowRecord(
            id = "row-${anchor.id}",
            rowOrder = rowOrder,
            lineCode = lineCode,
            fullName = inferredName,
            age = "",
            birthplace = inferredPlace,
            occupation = "",
            notes = inferredDate,
        )
    }
}
