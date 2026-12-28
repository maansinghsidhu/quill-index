package com.northfield.quillindex.domain

/**
 * Pure-Kotlin searchable index builder, historical abbreviation glossary,
 * CSV formula-injection sanitizer, and export formatter.
 */
object CsvSanitizer {
    private val formulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val first = trimmedStart.firstOrNull()
        val escaped = if (first != null && first in formulaPrefixes) {
            "'$raw"
        } else {
            raw
        }
        val needsQuotes = escaped.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${escaped.replace("\"", "\"\"")}\""
        } else {
            escaped
        }
    }

    fun formatCsv(headers: List<String>, rows: List<List<String>>): String {
        val sb = StringBuilder()
        sb.appendLine(headers.joinToString(",") { sanitizeCell(it) })
        for (row in rows) {
            sb.appendLine(row.joinToString(",") { sanitizeCell(it) })
        }
        return sb.toString().trimEnd()
    }
}

object ImportBoundsValidator {
    const val MAX_IMPORT_BYTES = 10L * 1024L * 1024L
    const val MAX_IMPORT_LINES = 2000
    const val MAX_TEXT_CHARS = 250_000

    fun isFileSizeAllowed(byteCount: Long): Boolean = byteCount in 1L..MAX_IMPORT_BYTES

    fun clampTranscriptLines(lines: List<String>): List<String> =
        lines.take(MAX_IMPORT_LINES).map { it.take(1_000) }
}

object IndexAndExportEngine {
    val historicalAbbreviations: List<HistoricalAbbreviation> = listOf(
        HistoricalAbbreviation("do.", "Ditto (same as entry above)", "18th-20th c. census"),
        HistoricalAbbreviation("Xber", "December", "Julian/early Gregorian letters"),
        HistoricalAbbreviation("9ber / Novr.", "November", "Early clerk shorthand"),
        HistoricalAbbreviation("inst.", "Instant (of the current month)", "19th c. correspondence"),
        HistoricalAbbreviation("ult.", "Ultimo (of the previous month)", "19th c. correspondence"),
        HistoricalAbbreviation("prox.", "Proximo (of the next month)", "19th c. correspondence"),
        HistoricalAbbreviation("ae. / aet.", "Aetatis (aged / at age of)", "Parish & census registers"),
        HistoricalAbbreviation("viz.", "Videlicet (namely / that is)", "Legal & probate deeds"),
        HistoricalAbbreviation("ux.", "Uxor (wife of)", "Land & probate indices"),
        HistoricalAbbreviation("ye", "The (archaic thorn 'þ' ligature)", "Pre-1830 manuscripts"),
    )

    fun extractIndexHits(
        documentId: String,
        documentTitle: String,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ): List<IndexedEntityHit> {
        val hits = mutableListOf<IndexedEntityHit>()
        for (line in lines) {
            val ref = "L%02d".format(line.lineNumber)
            line.extractedNames.forEach { name ->
                if (name.isNotBlank()) {
                    hits += IndexedEntityHit(
                        id = "$documentId-$ref-name-${name.lowercase()}",
                        documentId = documentId,
                        documentTitle = documentTitle,
                        term = name.trim(),
                        entryType = IndexEntryType.SURNAME,
                        lineRef = ref,
                        snippet = line.text,
                    )
                }
            }
            line.extractedDates.forEach { date ->
                if (date.isNotBlank()) {
                    hits += IndexedEntityHit(
                        id = "$documentId-$ref-date-${date.lowercase()}",
                        documentId = documentId,
                        documentTitle = documentTitle,
                        term = date.trim(),
                        entryType = IndexEntryType.DATE,
                        lineRef = ref,
                        snippet = line.text,
                    )
                }
            }
            line.extractedPlaces.forEach { place ->
                if (place.isNotBlank()) {
                    hits += IndexedEntityHit(
                        id = "$documentId-$ref-place-${place.lowercase()}",
                        documentId = documentId,
                        documentTitle = documentTitle,
                        term = place.trim(),
                        entryType = IndexEntryType.PLACE,
                        lineRef = ref,
                        snippet = line.text,
                    )
                }
            }
        }
        for (row in censusRows) {
            if (row.fullName.isNotBlank()) {
                hits += IndexedEntityHit(
                    id = "$documentId-${row.id}-surname",
                    documentId = documentId,
                    documentTitle = documentTitle,
                    term = row.fullName.trim(),
                    entryType = IndexEntryType.SURNAME,
                    lineRef = row.lineCode,
                    snippet = "${row.fullName} (${row.age}) - ${row.birthplace} - ${row.occupation}",
                )
            }
            if (row.birthplace.isNotBlank()) {
                hits += IndexedEntityHit(
                    id = "$documentId-${row.id}-place",
                    documentId = documentId,
                    documentTitle = documentTitle,
                    term = row.birthplace.trim(),
                    entryType = IndexEntryType.PLACE,
                    lineRef = row.lineCode,
                    snippet = "${row.fullName} (${row.birthplace})",
                )
            }
        }
        return hits.distinctBy { it.id }
    }

    fun filterHits(
        hits: List<IndexedEntityHit>,
        query: String,
        filterType: IndexEntryType?,
    ): List<IndexedEntityHit> {
        val normalized = query.trim().lowercase()
        return hits.filter { hit ->
            val typeMatches = filterType == null || hit.entryType == filterType
            val queryMatches = normalized.isEmpty() ||
                hit.term.lowercase().contains(normalized) ||
                hit.snippet.lowercase().contains(normalized) ||
                hit.documentTitle.lowercase().contains(normalized)
            typeMatches && queryMatches
        }
    }

    fun toMarkdown(
        title: String,
        eraLabel: String,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ): String = buildString {
        appendLine("# $title")
        appendLine("_Era: ${eraLabel}_")
        appendLine()
        appendLine("## Line-Anchored Transcript")
        for (line in lines) {
            appendLine("- **L%02d** (%d%%): %s".format(line.lineNumber, line.confidence, line.text))
        }
        if (censusRows.isNotEmpty()) {
            appendLine()
            appendLine("## Census Ledger Columns")
            appendLine("| Line | Name | Age | Birthplace | Occupation |")
            appendLine("| --- | --- | --- | --- | --- |")
            for (row in censusRows) {
                appendLine(
                    "| ${row.lineCode} | ${row.fullName} | ${row.age} | ${row.birthplace} | ${row.occupation} |",
                )
            }
        }
    }.trimEnd()

    fun toPlainText(
        title: String,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ): String = buildString {
        appendLine(title)
        appendLine("=".repeat(title.length.coerceAtMost(48)))
        for (line in lines) {
            appendLine("[L%02d] %s".format(line.lineNumber, line.text))
        }
        if (censusRows.isNotEmpty()) {
            appendLine()
            appendLine("CENSUS ROWS:")
            for (row in censusRows) {
                appendLine("${row.lineCode}: ${row.fullName}, age ${row.age}, ${row.birthplace}, ${row.occupation}")
            }
        }
    }.trimEnd()

    fun toCensusCsv(censusRows: List<CensusRowRecord>): String {
        val headers = listOf("Line", "Name", "Age", "Birthplace", "Occupation", "Notes")
        val rows = censusRows.map { row ->
            listOf(row.lineCode, row.fullName, row.age, row.birthplace, row.occupation, row.notes)
        }
        return CsvSanitizer.formatCsv(headers, rows)
    }
}
