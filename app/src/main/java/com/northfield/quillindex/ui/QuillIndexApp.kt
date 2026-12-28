package com.northfield.quillindex.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.quillindex.R
import com.northfield.quillindex.ui.components.ExportBottomSheet
import com.northfield.quillindex.ui.components.GlossaryBottomSheet
import com.northfield.quillindex.ui.components.PaywallBottomSheet
import com.northfield.quillindex.ui.screens.IndexScreen
import com.northfield.quillindex.ui.screens.SettingsPaywallScreen
import com.northfield.quillindex.ui.screens.WorkbenchScreen
import com.northfield.quillindex.ui.theme.QuillIndexTheme

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun QuillIndexApp(
    viewModel: QuillIndexViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.importImageFromUri(uri)
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.importBitmapFromCamera(bitmap)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            cameraPreviewLauncher.launch(null)
        } else {
            viewModel.notifyCameraPermissionNeeded()
        }
    }

    val launchCameraScan: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            cameraPreviewLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(state.pendingPickerLaunch) {
        if (state.pendingPickerLaunch) {
            viewModel.consumePendingPickerLaunch()
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        }
    }

    val activeSnackbar = state.snackbarMessage ?: state.billing.statusNote
    LaunchedEffect(activeSnackbar) {
        if (!activeSnackbar.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeSnackbar)
            viewModel.clearSnackbar()
        }
    }

    QuillIndexTheme(
        themeMode = state.preferences.themeMode,
        dynamicColorEnabled = state.preferences.dynamicColorEnabled,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                ArchivalHeaderBar(
                    state = state,
                    onSelectDestination = viewModel::navigateTo,
                    onSelectDocument = viewModel::selectDocument,
                    onOpenPaywall = { viewModel.setPaywallSheetVisible(true) },
                )
            },
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

            when (state.destination) {
                WorkbenchDestination.WORKBENCH -> WorkbenchScreen(
                    state = state,
                    onSplitChange = viewModel::updateSplitPosition,
                    onSelectLine = viewModel::selectLine,
                    onApplyPreset = viewModel::applyPreset,
                    onSliderChange = viewModel::updateFilterSliders,
                    onToggleCrop = viewModel::toggleCropMode,
                    onToggleGridOverlay = viewModel::toggleCensusGridOverlay,
                    onNudgeColumnDivider = viewModel::nudgeColumnDivider,
                    onImportPhotoPicker = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onCaptureCamera = launchCameraScan,
                    onTranscribeAi = viewModel::runAiPaleographyTranscribe,
                    onOpenExport = { viewModel.setExportSheetVisible(true) },
                    onEditorModeChange = viewModel::setEditorMode,
                    onUpdateLineText = viewModel::updateLineText,
                    onSliceLinesToCensus = viewModel::sliceCurrentLinesIntoCensus,
                    onAddCensusRow = viewModel::addBlankCensusRow,
                    onUpdateCensusRow = viewModel::updateCensusRow,
                    modifier = contentModifier,
                )
                WorkbenchDestination.INDEX -> IndexScreen(
                    state = state,
                    onSearchQueryChange = viewModel::setIndexSearchQuery,
                    onFilterTypeToggle = viewModel::setIndexFilterType,
                    onJumpToHit = viewModel::jumpToHit,
                    onOpenGlossary = { viewModel.setGlossarySheetVisible(true) },
                    modifier = contentModifier,
                )
                WorkbenchDestination.SETTINGS -> SettingsPaywallScreen(
                    state = state,
                    onOpenPaywall = { viewModel.setPaywallSheetVisible(true) },
                    onRestorePurchases = viewModel::restorePurchases,
                    onToggleDebugPro = viewModel::setDebugProPreview,
                    onGoogleSignIn = viewModel::signInGoogle,
                    onGoogleSignOut = viewModel::signOutGoogle,
                    onSyncCloud = viewModel::syncToCloudArchive,
                    onThemeModeChange = viewModel::setThemeMode,
                    onDynamicColorToggle = viewModel::setDynamicColor,
                    onResetSamples = viewModel::resetSampleManuscripts,
                    modifier = contentModifier,
                )
            }
        }

        if (state.showExportSheet) {
            ExportBottomSheet(
                isPro = state.billing.isPro,
                lastArtifact = state.lastExportArtifact,
                onExportMarkdown = { viewModel.exportMarkdown() },
                onExportCsv = { viewModel.exportCsv() },
                onExportPdf = { viewModel.exportProPdfDossier() },
                onExportZip = { viewModel.exportProZipBundle() },
                onShareArtifact = { artifact ->
                    val intent = viewModel.buildShareIntent(artifact)
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, artifact.fileName))
                    }
                },
                onDismiss = { viewModel.setExportSheetVisible(false) },
            )
        }

        if (state.showPaywallSheet) {
            PaywallBottomSheet(
                billingState = state.billing,
                onSelectPlan = viewModel::launchPlanPurchase,
                onRestore = viewModel::restorePurchases,
                onDismiss = { viewModel.setPaywallSheetVisible(false) },
            )
        }

        if (state.showGlossarySheet) {
            GlossaryBottomSheet(
                onDismiss = { viewModel.setGlossarySheetVisible(false) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArchivalHeaderBar(
    state: QuillUiState,
    onSelectDestination: (WorkbenchDestination) -> Unit,
    onSelectDocument: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val era = state.activeDocument?.eraLabel
                    if (!era.isNullOrBlank()) {
                        Text(
                            text = era,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    onClick = onOpenPaywall,
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.billing.isPro) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_pro_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = if (state.billing.isPro) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                        )
                        Text(
                            text = stringResource(
                                if (state.billing.isPro) R.string.badge_pro_active else R.string.badge_upgrade_pro,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.billing.isPro) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                        )
                    }
                }
            }

            // Workbench / Index / Settings Pill Strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = state.destination == WorkbenchDestination.WORKBENCH,
                    onClick = { onSelectDestination(WorkbenchDestination.WORKBENCH) },
                    label = { Text(stringResource(R.string.nav_workbench)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nav_workbench"),
                )
                FilterChip(
                    selected = state.destination == WorkbenchDestination.INDEX,
                    onClick = { onSelectDestination(WorkbenchDestination.INDEX) },
                    label = { Text(stringResource(R.string.nav_index)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nav_index"),
                )
                FilterChip(
                    selected = state.destination == WorkbenchDestination.SETTINGS,
                    onClick = { onSelectDestination(WorkbenchDestination.SETTINGS) },
                    label = { Text(stringResource(R.string.nav_settings)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nav_settings"),
                )
            }

            // Document Folio Switcher Strip (in Workbench mode)
            if (state.destination == WorkbenchDestination.WORKBENCH && state.documents.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.documents.forEach { doc ->
                        FilterChip(
                            selected = doc.id == state.activeDocument?.id,
                            onClick = { onSelectDocument(doc.id) },
                            label = { Text(doc.title) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("doc_chip_${doc.id}"),
                        )
                    }
                }
            }
        }
    }
}
