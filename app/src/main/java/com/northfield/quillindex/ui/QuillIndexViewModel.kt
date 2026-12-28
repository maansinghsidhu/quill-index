package com.northfield.quillindex.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.quillindex.data.billing.BillingEntitlementState
import com.northfield.quillindex.data.billing.PlayBillingRepository
import com.northfield.quillindex.data.billing.ProPlan
import com.northfield.quillindex.data.export.DossierExportManager
import com.northfield.quillindex.data.export.ExportedDossierArtifact
import com.northfield.quillindex.data.local.ArchiveRepository
import com.northfield.quillindex.data.local.ManuscriptDocument
import com.northfield.quillindex.data.local.QuillIndexDatabase
import com.northfield.quillindex.data.local.QuillIndexPreferences
import com.northfield.quillindex.data.local.ThemeMode
import com.northfield.quillindex.data.local.UserPreferencesSnapshot
import com.northfield.quillindex.data.remote.CloudSyncRepository
import com.northfield.quillindex.data.remote.CloudSyncState
import com.northfield.quillindex.data.remote.PaleographyAiRepository
import com.northfield.quillindex.domain.CensusGridSlicer
import com.northfield.quillindex.domain.CensusRowRecord
import com.northfield.quillindex.domain.DocumentRecordType
import com.northfield.quillindex.domain.ImportBoundsValidator
import com.northfield.quillindex.domain.IndexAndExportEngine
import com.northfield.quillindex.domain.IndexEntryType
import com.northfield.quillindex.domain.IndexedEntityHit
import com.northfield.quillindex.domain.InkEnhancementEngine
import com.northfield.quillindex.domain.InkFilterParams
import com.northfield.quillindex.domain.InkFilterPreset
import com.northfield.quillindex.domain.LineAnchor
import com.northfield.quillindex.domain.SampleArchives
import com.northfield.quillindex.widget.QuillIndexWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class WorkbenchDestination {
    WORKBENCH,
    INDEX,
    SETTINGS,
}

enum class EditorPaneMode {
    CURSIVE_LINES,
    CENSUS_GRID,
}

data class QuillUiState(
    val destination: WorkbenchDestination = WorkbenchDestination.WORKBENCH,
    val editorMode: EditorPaneMode = EditorPaneMode.CURSIVE_LINES,
    val documents: List<ManuscriptDocument> = emptyList(),
    val activeDocument: ManuscriptDocument? = null,
    val lines: List<LineAnchor> = emptyList(),
    val censusRows: List<CensusRowRecord> = emptyList(),
    val allIndexHits: List<IndexedEntityHit> = emptyList(),
    val activeLineIndex: Int = 0,
    val showCensusGridOverlay: Boolean = false,
    val indexSearchQuery: String = "",
    val indexFilterType: IndexEntryType? = null,
    val originalPlate: Bitmap? = null,
    val enhancedPlate: Bitmap? = null,
    val isProcessingPlate: Boolean = false,
    val isTranscribingAi: Boolean = false,
    val aiStatusSummary: String? = null,
    val showExportSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showGlossarySheet: Boolean = false,
    val lastExportArtifact: ExportedDossierArtifact? = null,
    val snackbarMessage: String? = null,
    val preferences: UserPreferencesSnapshot = UserPreferencesSnapshot(),
    val billing: BillingEntitlementState = BillingEntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class QuillIndexViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ArchiveRepository = ArchiveRepository(
        QuillIndexDatabase.getInstance(application).quillIndexDao(),
    ),
    private val preferences: QuillIndexPreferences = QuillIndexPreferences(application),
    private val billingRepository: PlayBillingRepository = PlayBillingRepository(application),
    private val aiRepository: PaleographyAiRepository = PaleographyAiRepository(application),
    private val cloudSyncRepository: CloudSyncRepository = CloudSyncRepository(application),
    private val exportManager: DossierExportManager = DossierExportManager(application),
) : AndroidViewModel(application) {

    private val selectedDocId = MutableStateFlow<String?>(null)
    private val transientState = MutableStateFlow(TransientUiModel())

    private data class TransientUiModel(
        val destination: WorkbenchDestination = WorkbenchDestination.WORKBENCH,
        val editorMode: EditorPaneMode = EditorPaneMode.CURSIVE_LINES,
        val activeLineIndex: Int = 0,
        val showCensusGridOverlay: Boolean = false,
        val indexSearchQuery: String = "",
        val indexFilterType: IndexEntryType? = null,
        val originalPlate: Bitmap? = null,
        val enhancedPlate: Bitmap? = null,
        val isProcessingPlate: Boolean = false,
        val isTranscribingAi: Boolean = false,
        val aiStatusSummary: String? = null,
        val showExportSheet: Boolean = false,
        val showPaywallSheet: Boolean = false,
        val showGlossarySheet: Boolean = false,
        val lastExportArtifact: ExportedDossierArtifact? = null,
        val snackbarMessage: String? = null,
    )

    private val activeContentFlow = combine(
        repository.documentsFlow,
        selectedDocId,
    ) { docs, chosenId ->
        val active = docs.firstOrNull { it.id == chosenId } ?: docs.firstOrNull()
        docs to active
    }.let { docsPairFlow ->
        val activeIdFlow = docsPairFlow.map { it.second?.id }.distinctUntilChanged()
        val bundleFlow = activeIdFlow.flatMapLatest { docId ->
            if (docId == null) {
                flowOf(Triple(emptyList(), emptyList(), emptyList()))
            } else {
                repository.observeActiveBundle(docId)
            }
        }
        combine(docsPairFlow, bundleFlow) { (docs, active), bundle ->
            ActiveDocumentBundle(docs, active, bundle.first, bundle.second, bundle.third)
        }
    }.shareIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        replay = 1,
    )

    private data class ActiveDocumentBundle(
        val docs: List<ManuscriptDocument>,
        val activeDoc: ManuscriptDocument?,
        val lines: List<LineAnchor>,
        val rows: List<CensusRowRecord>,
        val indexHits: List<IndexedEntityHit>,
    )

    val uiState: StateFlow<QuillUiState> = combine(
        activeContentFlow,
        transientState,
        preferences.snapshotFlow,
        billingRepository.state,
        cloudSyncRepository.state,
    ) { bundle, ui, prefs, billing, sync ->
        QuillUiState(
            destination = ui.destination,
            editorMode = ui.editorMode,
            documents = bundle.docs,
            activeDocument = bundle.activeDoc,
            lines = bundle.lines,
            censusRows = bundle.rows,
            allIndexHits = bundle.indexHits,
            activeLineIndex = ui.activeLineIndex.coerceIn(0, (bundle.lines.size - 1).coerceAtLeast(0)),
            showCensusGridOverlay = ui.showCensusGridOverlay,
            indexSearchQuery = ui.indexSearchQuery,
            indexFilterType = ui.indexFilterType,
            originalPlate = ui.originalPlate,
            enhancedPlate = ui.enhancedPlate,
            isProcessingPlate = ui.isProcessingPlate,
            isTranscribingAi = ui.isTranscribingAi,
            aiStatusSummary = ui.aiStatusSummary,
            showExportSheet = ui.showExportSheet,
            showPaywallSheet = ui.showPaywallSheet,
            showGlossarySheet = ui.showGlossarySheet,
            lastExportArtifact = ui.lastExportArtifact,
            snackbarMessage = ui.snackbarMessage,
            preferences = prefs,
            billing = billing,
            cloudSync = sync,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = QuillUiState(),
    )

    private var lastRenderedKey: String? = null

    init {
        billingRepository.startConnection()
        cloudSyncRepository.refreshAuthState()

        viewModelScope.launch {
            repository.ensureSeeded()
            val prefs = preferences.readOnce()
            billingRepository.setDebugProPreview(prefs.debugProPreview)
            selectedDocId.value = prefs.lastDocumentId
        }

        viewModelScope.launch {
            activeContentFlow.collect { bundle ->
                val doc = bundle.activeDoc ?: return@collect
                val renderKey = buildString {
                    append(doc.id).append(':')
                    append(doc.imagePath.orEmpty()).append(':')
                    append(doc.filterParams.contrastBoost).append(':')
                    append(doc.filterParams.stainRemoval).append(':')
                    append(doc.filterParams.bleedSuppression).append(':')
                    append(doc.filterParams.gamma).append(':')
                    append(bundle.lines.size)
                }
                if (renderKey != lastRenderedKey) {
                    lastRenderedKey = renderKey
                    renderPlateBitmaps(doc, bundle.lines)
                }
                updateWidgetSnapshot(doc, bundle.lines, bundle.indexHits)
            }
        }
    }

    fun onResume() {
        billingRepository.refreshOnResume()
        cloudSyncRepository.refreshAuthState()
    }

    fun navigateTo(dest: WorkbenchDestination) {
        transientState.update { it.copy(destination = dest) }
    }

    fun setEditorMode(mode: EditorPaneMode) {
        transientState.update {
            it.copy(
                editorMode = mode,
                showCensusGridOverlay = mode == EditorPaneMode.CENSUS_GRID || it.showCensusGridOverlay,
            )
        }
    }

    fun selectDocument(documentId: String) {
        selectedDocId.value = documentId
        transientState.update {
            it.copy(
                destination = WorkbenchDestination.WORKBENCH,
                activeLineIndex = 0,
                aiStatusSummary = null,
            )
        }
    }

    fun selectLine(index: Int) {
        transientState.update { it.copy(activeLineIndex = index.coerceAtLeast(0)) }
    }

    fun toggleCensusGridOverlay() {
        transientState.update { it.copy(showCensusGridOverlay = !it.showCensusGridOverlay) }
    }

    fun applyPreset(preset: InkFilterPreset) {
        val doc = uiState.value.activeDocument ?: return
        val updated = doc.copy(
            filterParams = doc.filterParams.copy(
                preset = preset,
                contrastBoost = preset.contrastBoost,
                stainRemoval = preset.stainRemoval,
                bleedSuppression = preset.bleedSuppression,
                gamma = preset.gamma,
            ),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        persistDocumentMetadata(updated)
    }

    fun updateFilterSliders(
        contrastBoost: Float = uiState.value.activeDocument?.filterParams?.contrastBoost ?: 0.68f,
        stainRemoval: Float = uiState.value.activeDocument?.filterParams?.stainRemoval ?: 0.55f,
        bleedSuppression: Float = uiState.value.activeDocument?.filterParams?.bleedSuppression ?: 0.35f,
    ) {
        val doc = uiState.value.activeDocument ?: return
        val updated = doc.copy(
            filterParams = doc.filterParams.copy(
                contrastBoost = contrastBoost.coerceIn(0f, 1f),
                stainRemoval = stainRemoval.coerceIn(0f, 1f),
                bleedSuppression = bleedSuppression.coerceIn(0f, 1f),
            ),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        persistDocumentMetadata(updated)
    }

    fun updateSplitPosition(split: Float) {
        val doc = uiState.value.activeDocument ?: return
        val updated = doc.copy(
            filterParams = doc.filterParams.copy(splitPosition = split.coerceIn(0.08f, 0.92f)),
        )
        persistDocumentMetadata(updated)
    }

    fun toggleCropMode() {
        val doc = uiState.value.activeDocument ?: return
        val nextCrop = !doc.filterParams.cropEnabled
        val updated = doc.copy(
            filterParams = doc.filterParams.copy(cropEnabled = nextCrop),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        persistDocumentMetadata(updated)
        showMessage(
            if (nextCrop) {
                "Glare-free archival crop frame enabled."
            } else {
                "Crop frame hidden."
            },
        )
    }

    fun nudgeColumnDivider(dividerIndex: Int, delta: Float) {
        val doc = uiState.value.activeDocument ?: return
        val nextStops = CensusGridSlicer.moveColumnDivider(
            doc.columnStops,
            dividerIndex,
            doc.columnStops.getOrElse(dividerIndex) { 0.5f } + delta,
        )
        persistDocumentMetadata(doc.copy(columnStops = nextStops))
    }

    fun updateLineText(lineId: String, newText: String) {
        val doc = uiState.value.activeDocument ?: return
        val updatedLines = uiState.value.lines.map { line ->
            if (line.id == lineId) line.copy(text = newText.take(500)) else line
        }
        viewModelScope.launch {
            repository.saveLinesAndReindex(doc, updatedLines, uiState.value.censusRows)
        }
    }

    fun sliceCurrentLinesIntoCensus() {
        val doc = uiState.value.activeDocument ?: return
        val sliced = uiState.value.lines.mapIndexed { idx, line ->
            CensusGridSlicer.sliceLineIntoCensusRow(line, idx + 1)
        }
        viewModelScope.launch {
            repository.saveLinesAndReindex(doc, uiState.value.lines, sliced)
            transientState.update {
                it.copy(
                    editorMode = EditorPaneMode.CENSUS_GRID,
                    showCensusGridOverlay = true,
                    snackbarMessage = "Sliced ${sliced.size} lines into census columns.",
                )
            }
        }
    }

    fun addBlankCensusRow() {
        val doc = uiState.value.activeDocument ?: return
        val current = uiState.value.censusRows
        if (current.size >= ImportBoundsValidator.MAX_IMPORT_LINES) return
        val nextNum = current.size + 1
        val newRow = CensusRowRecord(
            id = "${doc.id}-row-${System.currentTimeMillis()}",
            rowOrder = nextNum,
            lineCode = "L%02d".format(nextNum),
            fullName = "Alden, Clara",
            age = "32",
            birthplace = "Suffolk",
            occupation = "Clerk",
        )
        viewModelScope.launch {
            repository.saveLinesAndReindex(doc, uiState.value.lines, current + newRow)
            transientState.update {
                it.copy(
                    editorMode = EditorPaneMode.CENSUS_GRID,
                    snackbarMessage = "Added census row L%02d.".format(nextNum),
                )
            }
        }
    }

    fun updateCensusRow(updatedRow: CensusRowRecord) {
        val doc = uiState.value.activeDocument ?: return
        val updatedRows = uiState.value.censusRows.map {
            if (it.id == updatedRow.id) updatedRow else it
        }
        viewModelScope.launch {
            repository.saveLinesAndReindex(doc, uiState.value.lines, updatedRows)
        }
    }

    fun runAiPaleographyTranscribe() {
        val state = uiState.value
        val doc = state.activeDocument ?: return
        if (state.isTranscribingAi) return

        transientState.update { it.copy(isTranscribingAi = true, aiStatusSummary = null) }
        viewModelScope.launch {
            val result = aiRepository.transcribePlate(
                documentId = doc.id,
                recordType = doc.recordType,
                enhancedBitmap = state.enhancedPlate,
                useCloudAi = state.billing.isPro,
            )
            val updatedRows = if (result.censusRows.isNotEmpty()) {
                result.censusRows
            } else {
                state.censusRows
            }
            repository.saveLinesAndReindex(doc, result.lines, updatedRows)
            transientState.update {
                it.copy(
                    isTranscribingAi = false,
                    aiStatusSummary = result.summary,
                    snackbarMessage = result.summary,
                )
            }
        }
    }

    fun importBitmapFromCamera(bitmap: Bitmap) {
        viewModelScope.launch {
            val docId = "scan-${System.currentTimeMillis()}"
            val savedPath = withContext(Dispatchers.IO) {
                val scansDir = File(getApplication<Application>().filesDir, "scans").apply { mkdirs() }
                val file = File(scansDir, "$docId.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
                }
                file.absolutePath
            }
            createDocumentForScan(docId, "Camera Scan Folio", savedPath)
        }
    }

    fun importImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val resultPath = withContext(Dispatchers.IO) {
                runCatching {
                    val pfd = app.contentResolver.openFileDescriptor(uri, "r")
                    val sizeBytes = pfd?.statSize ?: 1_024L
                    pfd?.close()
                    if (sizeBytes > ImportBoundsValidator.MAX_IMPORT_BYTES) {
                        return@runCatching null
                    }
                    val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@runCatching null
                    if (!ImportBoundsValidator.isFileSizeAllowed(bytes.size.toLong())) {
                        return@runCatching null
                    }
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
                    val sample = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, 720, 960)
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                        ?: return@runCatching null

                    val docId = "pick-${System.currentTimeMillis()}"
                    val scansDir = File(app.filesDir, "scans").apply { mkdirs() }
                    val file = File(scansDir, "$docId.png")
                    FileOutputStream(file).use { out ->
                        decoded.compress(Bitmap.CompressFormat.PNG, 92, out)
                    }
                    docId to file.absolutePath
                }.getOrNull()
            }
            if (resultPath == null) {
                showMessage("Scan exceeds 10 MB limit or could not be decoded.")
                return@launch
            }
            createDocumentForScan(resultPath.first, "Imported Archival Scan", resultPath.second)
        }
    }

    fun setIndexSearchQuery(query: String) {
        transientState.update { it.copy(indexSearchQuery = query) }
    }

    fun setIndexFilterType(type: IndexEntryType?) {
        transientState.update {
            it.copy(indexFilterType = if (it.indexFilterType == type) null else type)
        }
    }

    fun jumpToHit(hit: IndexedEntityHit) {
        val lineNum = hit.lineRef.removePrefix("L").toIntOrNull()?.minus(1)?.coerceAtLeast(0) ?: 0
        selectedDocId.value = hit.documentId
        transientState.update {
            it.copy(
                destination = WorkbenchDestination.WORKBENCH,
                activeLineIndex = lineNum,
            )
        }
    }

    fun setExportSheetVisible(visible: Boolean) {
        transientState.update { it.copy(showExportSheet = visible) }
    }

    fun setPaywallSheetVisible(visible: Boolean) {
        transientState.update { it.copy(showPaywallSheet = visible) }
    }

    fun setGlossarySheetVisible(visible: Boolean) {
        transientState.update { it.copy(showGlossarySheet = visible) }
    }

    fun exportMarkdown(onShareReady: (ExportedDossierArtifact) -> Unit = {}) {
        val state = uiState.value
        val doc = state.activeDocument ?: return
        viewModelScope.launch {
            val md = IndexAndExportEngine.toMarkdown(doc.title, doc.eraLabel, state.lines, state.censusRows)
            val artifact = exportManager.exportTextFile("${doc.id}.md", "text/markdown", md)
            transientState.update {
                it.copy(
                    lastExportArtifact = artifact,
                    snackbarMessage = "Prepared Markdown export (${artifact.fileName}).",
                )
            }
            onShareReady(artifact)
        }
    }

    fun exportCsv(onShareReady: (ExportedDossierArtifact) -> Unit = {}) {
        val state = uiState.value
        val doc = state.activeDocument ?: return
        viewModelScope.launch {
            val csv = IndexAndExportEngine.toCensusCsv(state.censusRows)
            val artifact = exportManager.exportTextFile("${doc.id}_census.csv", "text/csv", csv)
            transientState.update {
                it.copy(
                    lastExportArtifact = artifact,
                    snackbarMessage = "Prepared sanitized CSV (${artifact.fileName}).",
                )
            }
            onShareReady(artifact)
        }
    }

    fun exportProPdfDossier(onShareReady: (ExportedDossierArtifact) -> Unit = {}) {
        val state = uiState.value
        val doc = state.activeDocument
        val plate = state.enhancedPlate ?: state.originalPlate
        if (doc != null && !state.billing.isPro) {
            transientState.update { it.copy(showPaywallSheet = true, showExportSheet = false) }
        } else if (doc != null && plate != null) {
            viewModelScope.launch {
                val artifact = exportManager.exportSideBySidePdfDossier(doc, plate, state.lines, state.censusRows)
                transientState.update {
                    it.copy(
                        lastExportArtifact = artifact,
                        snackbarMessage = "Generated Pro PDF Dossier (${artifact.fileName}).",
                    )
                }
                onShareReady(artifact)
            }
        }
    }

    fun exportProZipBundle(onShareReady: (ExportedDossierArtifact) -> Unit = {}) {
        val state = uiState.value
        val doc = state.activeDocument
        val plate = state.enhancedPlate ?: state.originalPlate
        if (doc != null && !state.billing.isPro) {
            transientState.update { it.copy(showPaywallSheet = true, showExportSheet = false) }
        } else if (doc != null && plate != null) {
            viewModelScope.launch {
                val artifact = exportManager.exportResearchZipBundle(doc, plate, state.lines, state.censusRows)
                transientState.update {
                    it.copy(
                        lastExportArtifact = artifact,
                        snackbarMessage = "Generated Pro ZIP Research Bundle (${artifact.fileName}).",
                    )
                }
                onShareReady(artifact)
            }
        }
    }

    fun buildShareIntent(artifact: ExportedDossierArtifact) =
        exportManager.buildShareIntent(artifact, uiState.value.activeDocument?.title ?: "QuillIndex Export")

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferences.setDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingRepository.setDebugProPreview(enabled)
        viewModelScope.launch {
            preferences.setDebugProPreview(enabled)
            showMessage(if (enabled) "Debug Pro Preview enabled." else "Switched back to Free tier.")
        }
    }

    fun launchPlanPurchase(activity: Activity, plan: ProPlan) {
        billingRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun signInGoogle(activity: Activity) {
        viewModelScope.launch { cloudSyncRepository.signInWithGoogle(activity) }
    }

    fun signOutGoogle() {
        cloudSyncRepository.signOut()
    }

    fun syncToCloudArchive() {
        if (!uiState.value.billing.isPro) {
            transientState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            val snapshot = repository.getSnapshotForSync()
            val result = cloudSyncRepository.syncArchiveToFirestore(
                snapshot.documents,
                snapshot.censusRows,
                snapshot.indexHits,
            )
            result.onSuccess { count ->
                preferences.setCloudSyncEnabled(true)
                preferences.setLastSyncEpochMs(System.currentTimeMillis())
                showMessage("Synced $count records to cloud archive.")
            }.onFailure { err ->
                showMessage(err.localizedMessage ?: "Cloud sync unavailable offline.")
            }
        }
    }

    fun resetSampleManuscripts() {
        viewModelScope.launch {
            repository.seedSampleArchives()
            selectedDocId.value = SampleArchives.defaultSeeds.first().id
            showMessage("Restored sample archival manuscripts.")
        }
    }

    fun clearSnackbar() {
        transientState.update { it.copy(snackbarMessage = null) }
        billingRepository.clearStatusNote()
    }

    private fun showMessage(message: String) {
        transientState.update { it.copy(snackbarMessage = message) }
    }

    private fun persistDocumentMetadata(doc: ManuscriptDocument) {
        viewModelScope.launch {
            repository.updateDocumentMetadata(doc)
        }
    }

    private suspend fun createDocumentForScan(
        docId: String,
        title: String,
        imagePath: String,
    ) {
        val preview = SampleArchives.offlinePaleographyPreview(docId, DocumentRecordType.CURSIVE_LETTER)
        val doc = ManuscriptDocument(
            id = docId,
            title = title,
            recordType = DocumentRecordType.CURSIVE_LETTER,
            eraLabel = "Imported Scan · Ready for Ink Filtering",
            updatedAtEpochMs = System.currentTimeMillis(),
            filterParams = InkFilterParams(preset = InkFilterPreset.IRON_GALL),
            columnStops = CensusGridSlicer.defaultColumnStops,
            imagePath = imagePath,
            isSample = false,
        )
        repository.saveFullDocument(doc, preview.lines, preview.censusRows)
        selectedDocId.value = docId
        transientState.update {
            it.copy(
                destination = WorkbenchDestination.WORKBENCH,
                activeLineIndex = 0,
                snackbarMessage = "Imported archival scan into Workbench.",
            )
        }
    }

    private fun renderPlateBitmaps(
        doc: ManuscriptDocument,
        lines: List<LineAnchor>,
    ) {
        transientState.update { it.copy(isProcessingPlate = true) }
        viewModelScope.launch {
            val (orig, enhanced) = withContext(Dispatchers.Default) {
                val base = loadBaseBitmap(doc, lines)
                val out = InkEnhancementEngine.enhanceBitmap(base, doc.filterParams)
                base to out
            }
            transientState.update {
                it.copy(
                    originalPlate = orig,
                    enhancedPlate = enhanced,
                    isProcessingPlate = false,
                )
            }
        }
    }

    private fun loadBaseBitmap(
        doc: ManuscriptDocument,
        lines: List<LineAnchor>,
    ): Bitmap {
        val path = doc.imagePath
        if (!path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists()) {
                val decoded = BitmapFactory.decodeFile(file.absolutePath)
                if (decoded != null) {
                    val targetW = 360
                    val targetH = ((decoded.height.toFloat() / decoded.width.coerceAtLeast(1)) * targetW)
                        .toInt()
                        .coerceIn(240, 520)
                    return Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                }
            }
        }
        val w = 360
        val h = 440
        val pixels = InkEnhancementEngine.generateProceduralPlate(w, h, doc.recordType, lines)
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private suspend fun updateWidgetSnapshot(
        doc: ManuscriptDocument,
        lines: List<LineAnchor>,
        hits: List<IndexedEntityHit>,
    ) {
        val surnameCount = hits.count { it.entryType == IndexEntryType.SURNAME }
        val snippet = lines.firstOrNull()?.text ?: doc.eraLabel
        preferences.setWidgetSnapshot(doc.id, doc.title, surnameCount, snippet)
        runCatching { QuillIndexWidget().updateAll(getApplication()) }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfH = height / 2
            val halfW = width / 2
            while ((halfH / inSampleSize) >= reqHeight && (halfW / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
