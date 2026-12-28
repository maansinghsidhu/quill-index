package com.northfield.quillindex.domain

data class SampleManuscriptSeed(
    val id: String,
    val title: String,
    val recordType: DocumentRecordType,
    val eraLabel: String,
    val preset: InkFilterPreset,
    val lines: List<LineAnchor>,
    val censusRows: List<CensusRowRecord>,
)

object SampleArchives {
    val defaultSeeds: List<SampleManuscriptSeed> = listOf(
        SampleManuscriptSeed(
            id = "doc-letter-1884",
            title = "Alden-Whitaker Letter (1884)",
            recordType = DocumentRecordType.CURSIVE_LETTER,
            eraLabel = "14 Oct 1884 · Iron-Gall Cursive",
            preset = InkFilterPreset.IRON_GALL,
            lines = listOf(
                LineAnchor(
                    id = "l84-1",
                    lineNumber = 1,
                    topFraction = 0.14f,
                    bottomFraction = 0.24f,
                    text = "Boston Harbour, 14 Oct 1884 — My dear Cousin Clara Whitaker,",
                    confidence = 94,
                    extractedNames = listOf("Clara Whitaker"),
                    extractedDates = listOf("14 Oct 1884"),
                    extractedPlaces = listOf("Boston"),
                ),
                LineAnchor(
                    id = "l84-2",
                    lineNumber = 2,
                    topFraction = 0.26f,
                    bottomFraction = 0.36f,
                    text = "The brigantine moored safely after crossing from Suffolk.",
                    confidence = 91,
                    extractedPlaces = listOf("Suffolk"),
                ),
                LineAnchor(
                    id = "l84-3",
                    lineNumber = 3,
                    topFraction = 0.38f,
                    bottomFraction = 0.48f,
                    text = "Uncle Thomas Alden delivered the parish deed on the 9th inst.",
                    confidence = 89,
                    extractedNames = listOf("Thomas Alden"),
                    extractedDates = listOf("9th inst."),
                ),
                LineAnchor(
                    id = "l84-4",
                    lineNumber = 4,
                    topFraction = 0.50f,
                    bottomFraction = 0.60f,
                    text = "Arthur Whitaker remains clerk at the Concord Mill ledger desk.",
                    confidence = 92,
                    extractedNames = listOf("Arthur Whitaker"),
                    extractedPlaces = listOf("Concord"),
                ),
                LineAnchor(
                    id = "l84-5",
                    lineNumber = 5,
                    topFraction = 0.62f,
                    bottomFraction = 0.72f,
                    text = "Forward the baptismal extract before Xber next by packet post.",
                    confidence = 86,
                    extractedDates = listOf("Xber 1884"),
                ),
                LineAnchor(
                    id = "l84-6",
                    lineNumber = 6,
                    topFraction = 0.74f,
                    bottomFraction = 0.84f,
                    text = "Your affectionate brother, Samuel Thorne, Ward 4 Clerk.",
                    confidence = 95,
                    extractedNames = listOf("Samuel Thorne"),
                ),
            ),
            censusRows = listOf(
                CensusRowRecord(
                    id = "r84-1",
                    rowOrder = 1,
                    lineCode = "L01",
                    fullName = "Whitaker, Clara",
                    age = "29",
                    birthplace = "Suffolk, England",
                    occupation = "Schoolmistress",
                    notes = "Recipient in Boston",
                ),
                CensusRowRecord(
                    id = "r84-2",
                    rowOrder = 2,
                    lineCode = "L03",
                    fullName = "Alden, Thomas",
                    age = "54",
                    birthplace = "Boston, Mass.",
                    occupation = "Shipwright",
                    notes = "Parish deed holder",
                ),
                CensusRowRecord(
                    id = "r84-3",
                    rowOrder = 3,
                    lineCode = "L04",
                    fullName = "Whitaker, Arthur",
                    age = "31",
                    birthplace = "Suffolk, England",
                    occupation = "Mill Clerk",
                    notes = "Concord Mill",
                ),
            ),
        ),
        SampleManuscriptSeed(
            id = "doc-census-1890",
            title = "Ward 4 Census Folio (1890)",
            recordType = DocumentRecordType.CENSUS_LEDGER,
            eraLabel = "June 1890 · Tabular Ledger",
            preset = InkFilterPreset.CENSUS_LEDGER,
            lines = listOf(
                LineAnchor(
                    id = "l90-1",
                    lineNumber = 1,
                    topFraction = 0.16f,
                    bottomFraction = 0.27f,
                    text = "01 | Whitaker, Arthur | 37 | Suffolk | Mill Clerk",
                    confidence = 96,
                    extractedNames = listOf("Arthur Whitaker"),
                    extractedDates = listOf("1890"),
                    extractedPlaces = listOf("Suffolk"),
                ),
                LineAnchor(
                    id = "l90-2",
                    lineNumber = 2,
                    topFraction = 0.29f,
                    bottomFraction = 0.40f,
                    text = "02 | Whitaker, Clara | 35 | do. | Dressmaker",
                    confidence = 93,
                    extractedNames = listOf("Clara Whitaker"),
                    extractedPlaces = listOf("Suffolk"),
                ),
                LineAnchor(
                    id = "l90-3",
                    lineNumber = 3,
                    topFraction = 0.42f,
                    bottomFraction = 0.53f,
                    text = "03 | Bramwell, Edith | 61 | Yorkshire | Midwife",
                    confidence = 90,
                    extractedNames = listOf("Edith Bramwell"),
                    extractedPlaces = listOf("Yorkshire"),
                ),
                LineAnchor(
                    id = "l90-4",
                    lineNumber = 4,
                    topFraction = 0.55f,
                    bottomFraction = 0.66f,
                    text = "04 | Thorne, Samuel | 44 | Boston | Harbor Clerk",
                    confidence = 95,
                    extractedNames = listOf("Samuel Thorne"),
                    extractedPlaces = listOf("Boston"),
                ),
            ),
            censusRows = listOf(
                CensusRowRecord("r90-1", 1, "L01", "Whitaker, Arthur", "37", "Suffolk", "Mill Clerk"),
                CensusRowRecord("r90-2", 2, "L02", "Whitaker, Clara", "35", "Suffolk (do.)", "Dressmaker"),
                CensusRowRecord("r90-3", 3, "L03", "Bramwell, Edith", "61", "Yorkshire", "Midwife"),
                CensusRowRecord("r90-4", 4, "L04", "Thorne, Samuel", "44", "Boston", "Harbor Clerk"),
            ),
        ),
        SampleManuscriptSeed(
            id = "doc-postcard-1912",
            title = "Halifax Pier Postcard (1912)",
            recordType = DocumentRecordType.ARCHIVAL_POSTCARD,
            eraLabel = "19 Apr 1912 · Bleed-Through Ink",
            preset = InkFilterPreset.BLEED_THROUGH,
            lines = listOf(
                LineAnchor(
                    id = "l12-1",
                    lineNumber = 1,
                    topFraction = 0.18f,
                    bottomFraction = 0.30f,
                    text = "Halifax Pier 2 — 19 Apr 1912 — Arrived safe at dawn.",
                    confidence = 91,
                    extractedDates = listOf("19 Apr 1912"),
                    extractedPlaces = listOf("Halifax"),
                ),
                LineAnchor(
                    id = "l12-2",
                    lineNumber = 2,
                    topFraction = 0.34f,
                    bottomFraction = 0.46f,
                    text = "Met Cousin Edith Bramwell beside the customs telegraph shed.",
                    confidence = 88,
                    extractedNames = listOf("Edith Bramwell"),
                    extractedPlaces = listOf("Halifax"),
                ),
                LineAnchor(
                    id = "l12-3",
                    lineNumber = 3,
                    topFraction = 0.50f,
                    bottomFraction = 0.62f,
                    text = "Will post the Liverpool trunk manifest by Tuesday.",
                    confidence = 87,
                    extractedPlaces = listOf("Liverpool"),
                ),
            ),
            censusRows = emptyList(),
        ),
    )

    fun offlinePaleographyPreview(
        documentId: String,
        recordType: DocumentRecordType,
    ): PaleographyResult {
        val seed = defaultSeeds.firstOrNull { it.id == documentId }
        if (seed != null) {
            return PaleographyResult(
                lines = seed.lines,
                censusRows = seed.censusRows,
                summary = "On-device offline paleography preview decoded ${seed.lines.size} lines.",
                usedCloudAi = false,
            )
        }
        val lines = when (recordType) {
            DocumentRecordType.CENSUS_LEDGER -> listOf(
                LineAnchor(
                    id = "$documentId-l1",
                    lineNumber = 1,
                    topFraction = 0.18f,
                    bottomFraction = 0.30f,
                    text = "01 | Alden, Thomas | 54 | Boston | Shipwright",
                    confidence = 92,
                    extractedNames = listOf("Thomas Alden"),
                    extractedDates = listOf("1890"),
                    extractedPlaces = listOf("Boston"),
                ),
                LineAnchor(
                    id = "$documentId-l2",
                    lineNumber = 2,
                    topFraction = 0.34f,
                    bottomFraction = 0.46f,
                    text = "02 | Whitaker, Clara | 29 | Suffolk | Schoolmistress",
                    confidence = 90,
                    extractedNames = listOf("Clara Whitaker"),
                    extractedPlaces = listOf("Suffolk"),
                ),
            )
            DocumentRecordType.ARCHIVAL_POSTCARD -> listOf(
                LineAnchor(
                    id = "$documentId-l1",
                    lineNumber = 1,
                    topFraction = 0.22f,
                    bottomFraction = 0.36f,
                    text = "19 Apr 1912 — Greetings from Halifax Harbor Post Office.",
                    confidence = 89,
                    extractedDates = listOf("19 Apr 1912"),
                    extractedPlaces = listOf("Halifax"),
                ),
                LineAnchor(
                    id = "$documentId-l2",
                    lineNumber = 2,
                    topFraction = 0.42f,
                    bottomFraction = 0.56f,
                    text = "Kindly keep the family register for Thomas Alden.",
                    confidence = 86,
                    extractedNames = listOf("Thomas Alden"),
                ),
            )
            DocumentRecordType.CURSIVE_LETTER -> listOf(
                LineAnchor(
                    id = "$documentId-l1",
                    lineNumber = 1,
                    topFraction = 0.18f,
                    bottomFraction = 0.30f,
                    text = "14 Oct 1884 — Esteemed Archive Reader, plate contrast verified.",
                    confidence = 91,
                    extractedDates = listOf("14 Oct 1884"),
                ),
                LineAnchor(
                    id = "$documentId-l2",
                    lineNumber = 2,
                    topFraction = 0.34f,
                    bottomFraction = 0.46f,
                    text = "Record attributed to Clara Whitaker of Suffolk.",
                    confidence = 88,
                    extractedNames = listOf("Clara Whitaker"),
                    extractedPlaces = listOf("Suffolk"),
                ),
            )
        }
        val rows = if (recordType == DocumentRecordType.CENSUS_LEDGER) {
            lines.mapIndexed { idx, line -> CensusGridSlicer.sliceLineIntoCensusRow(line, idx + 1) }
        } else {
            emptyList()
        }
        return PaleographyResult(
            lines = lines,
            censusRows = rows,
            summary = "Offline preview decoded ${lines.size} anchored lines.",
            usedCloudAi = false,
        )
    }
}
