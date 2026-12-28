package com.northfield.quillindex.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.quillindex.R
import com.northfield.quillindex.domain.CensusRowRecord
import com.northfield.quillindex.domain.InkFilterPreset
import com.northfield.quillindex.domain.LineAnchor
import com.northfield.quillindex.ui.EditorPaneMode
import com.northfield.quillindex.ui.QuillUiState
import com.northfield.quillindex.ui.components.InkBleedFilterCanvas
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkbenchScreen(
    state: QuillUiState,
    onSplitChange: (Float) -> Unit,
    onSelectLine: (Int) -> Unit,
    onApplyPreset: (InkFilterPreset) -> Unit,
    onSliderChange: (contrast: Float, stain: Float, bleed: Float) -> Unit,
    onToggleCrop: () -> Unit,
    onToggleGridOverlay: () -> Unit,
    onNudgeColumnDivider: (Int, Float) -> Unit,
    onImportPhotoPicker: () -> Unit,
    onCaptureCamera: () -> Unit,
    onTranscribeAi: () -> Unit,
    onOpenExport: () -> Unit,
    onEditorModeChange: (EditorPaneMode) -> Unit,
    onUpdateLineText: (String, String) -> Unit,
    onSliceLinesToCensus: () -> Unit,
    onAddCensusRow: () -> Unit,
    onUpdateCensusRow: (CensusRowRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val doc = state.activeDocument
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (doc != null) {
            InkBleedFilterCanvas(
                originalPlate = state.originalPlate,
                enhancedPlate = state.enhancedPlate,
                filterParams = doc.filterParams,
                lines = state.lines,
                activeLineIndex = state.activeLineIndex,
                columnStops = doc.columnStops,
                showCensusGrid = state.showCensusGridOverlay,
                onSplitPositionChange = onSplitChange,
                onSelectLine = onSelectLine,
            )

            // Primary Plate Action Strip
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onTranscribeAi,
                    enabled = !state.isTranscribingAi,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_ai_transcribe"),
                ) {
                    if (state.isTranscribingAi) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    }
                    Text(
                        text = stringResource(
                            if (state.isTranscribingAi) {
                                R.string.action_ai_transcribing
                            } else {
                                R.string.action_ai_transcribe
                            },
                        ),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }

                OutlinedButton(
                    onClick = onImportPhotoPicker,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_import_scan"),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_import_scan),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }

                OutlinedButton(
                    onClick = onCaptureCamera,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_capture_scan"),
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_capture_scan),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }

                OutlinedButton(
                    onClick = onToggleCrop,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_crop"),
                ) {
                    Icon(Icons.Rounded.Crop, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_toggle_crop),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }

                OutlinedButton(
                    onClick = onToggleGridOverlay,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_grid"),
                ) {
                    Icon(Icons.Rounded.GridOn, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_toggle_grid),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }

                OutlinedButton(
                    onClick = onOpenExport,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_sheet"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_export_dossier),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }

            // Ink Filter Presets & Sliders
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        InkFilterPreset.entries.forEach { preset ->
                            val (labelRes, tag) = when (preset) {
                                InkFilterPreset.IRON_GALL ->
                                    R.string.preset_iron_gall to "chip_preset_iron_gall"
                                InkFilterPreset.FADED_PENCIL ->
                                    R.string.preset_faded_pencil to "chip_preset_faded_pencil"
                                InkFilterPreset.BLEED_THROUGH ->
                                    R.string.preset_bleed_through to "chip_preset_bleed_through"
                                InkFilterPreset.CENSUS_LEDGER ->
                                    R.string.preset_census_ledger to "chip_preset_census_ledger"
                            }
                            FilterChip(
                                selected = doc.filterParams.preset == preset,
                                onClick = { onApplyPreset(preset) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag(tag),
                            )
                        }
                    }

                    FilterSliderRow(
                        label = stringResource(R.string.label_contrast_slider),
                        value = doc.filterParams.contrastBoost,
                        sliderTag = "slider_ink_contrast",
                        onValueChange = { next ->
                            onSliderChange(
                                next,
                                doc.filterParams.stainRemoval,
                                doc.filterParams.bleedSuppression,
                            )
                        },
                    )
                    FilterSliderRow(
                        label = stringResource(R.string.label_stain_slider),
                        value = doc.filterParams.stainRemoval,
                        sliderTag = "slider_stain_removal",
                        onValueChange = { next ->
                            onSliderChange(
                                doc.filterParams.contrastBoost,
                                next,
                                doc.filterParams.bleedSuppression,
                            )
                        },
                    )
                    FilterSliderRow(
                        label = stringResource(R.string.label_bleed_slider),
                        value = doc.filterParams.bleedSuppression,
                        sliderTag = "slider_bleed_suppression",
                        onValueChange = { next ->
                            onSliderChange(
                                doc.filterParams.contrastBoost,
                                doc.filterParams.stainRemoval,
                                next,
                            )
                        },
                    )
                }
            }

            if (!state.aiStatusSummary.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = state.aiStatusSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Synchronized Lower Editor Mode Switcher
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.editorMode == EditorPaneMode.CURSIVE_LINES,
                    onClick = { onEditorModeChange(EditorPaneMode.CURSIVE_LINES) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tab_cursive_lines"),
                ) {
                    Text(stringResource(R.string.tab_cursive_lines))
                }
                SegmentedButton(
                    selected = state.editorMode == EditorPaneMode.CENSUS_GRID,
                    onClick = { onEditorModeChange(EditorPaneMode.CENSUS_GRID) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tab_census_grid"),
                ) {
                    Text(stringResource(R.string.tab_census_grid))
                }
            }

            when (state.editorMode) {
                EditorPaneMode.CURSIVE_LINES -> {
                    CursiveLinesPane(
                        lines = state.lines,
                        activeLineIndex = state.activeLineIndex,
                        onSelectLine = onSelectLine,
                        onUpdateLineText = onUpdateLineText,
                    )
                }
                EditorPaneMode.CENSUS_GRID -> {
                    CensusGridPane(
                        rows = state.censusRows,
                        onSliceLines = onSliceLinesToCensus,
                        onAddRow = onAddCensusRow,
                        onNudgeLeft = { onNudgeColumnDivider(1, -0.02f) },
                        onNudgeRight = { onNudgeColumnDivider(1, 0.02f) },
                        onUpdateRow = onUpdateCensusRow,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FilterSliderRow(
    label: String,
    value: Float,
    sliderTag: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.label_percent_value, (value * 100f).roundToInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTag),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CursiveLinesPane(
    lines: List<LineAnchor>,
    activeLineIndex: Int,
    onSelectLine: (Int) -> Unit,
    onUpdateLineText: (String, String) -> Unit,
) {
    if (lines.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.empty_lines_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.empty_lines_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        lines.forEachIndexed { idx, line ->
            val isActive = idx == activeLineIndex
            Card(
                onClick = { onSelectLine(idx) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("line_card_${line.lineNumber}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                ),
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_line_badge, line.lineNumber),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.label_confidence_tag, line.confidence),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = line.text,
                        onValueChange = { onUpdateLineText(line.id, it) },
                        placeholder = { Text(stringResource(R.string.hint_edit_line)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_line_${line.lineNumber}"),
                    )
                    val tags = line.extractedNames + line.extractedDates + line.extractedPlaces
                    if (tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CensusGridPane(
    rows: List<CensusRowRecord>,
    onSliceLines: () -> Unit,
    onAddRow: () -> Unit,
    onNudgeLeft: () -> Unit,
    onNudgeRight: () -> Unit,
    onUpdateRow: (CensusRowRecord) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onSliceLines,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_slice_columns"),
            ) {
                Icon(Icons.Rounded.ViewColumn, contentDescription = null)
                Text(
                    text = stringResource(R.string.action_slice_columns),
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
            OutlinedButton(
                onClick = onAddRow,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_add_census_row"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Text(
                    text = stringResource(R.string.action_add_census_row),
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
            OutlinedButton(
                onClick = onNudgeLeft,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_nudge_col_left"),
            ) {
                Text(stringResource(R.string.census_divider_nudge_left))
            }
            OutlinedButton(
                onClick = onNudgeRight,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_nudge_col_right"),
            ) {
                Text(stringResource(R.string.census_divider_nudge_right))
            }
        }

        if (rows.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.empty_census_title), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.empty_census_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return
        }

        rows.forEach { row ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("census_row_${row.rowOrder}"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.census_col_line)} ${row.lineCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedTextField(
                        value = row.fullName,
                        onValueChange = { onUpdateRow(row.copy(fullName = it)) },
                        label = { Text(stringResource(R.string.census_col_name)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_census_name_${row.rowOrder}"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = row.age,
                            onValueChange = { onUpdateRow(row.copy(age = it)) },
                            label = { Text(stringResource(R.string.census_col_age)) },
                            modifier = Modifier.weight(0.35f),
                        )
                        OutlinedTextField(
                            value = row.birthplace,
                            onValueChange = { onUpdateRow(row.copy(birthplace = it)) },
                            label = { Text(stringResource(R.string.census_col_birthplace)) },
                            modifier = Modifier.weight(0.65f),
                        )
                    }
                    OutlinedTextField(
                        value = row.occupation,
                        onValueChange = { onUpdateRow(row.copy(occupation = it)) },
                        label = { Text(stringResource(R.string.census_col_occupation)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
