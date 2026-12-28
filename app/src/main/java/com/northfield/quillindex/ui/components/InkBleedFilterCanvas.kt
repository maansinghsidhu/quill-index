package com.northfield.quillindex.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.quillindex.R
import com.northfield.quillindex.domain.InkFilterParams
import com.northfield.quillindex.domain.LineAnchor
import kotlin.math.roundToInt

@Composable
fun InkBleedFilterCanvas(
    originalPlate: Bitmap?,
    enhancedPlate: Bitmap?,
    filterParams: InkFilterParams,
    lines: List<LineAnchor>,
    activeLineIndex: Int,
    columnStops: List<Float>,
    showCensusGrid: Boolean,
    onSplitPositionChange: (Float) -> Unit,
    onSelectLine: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val canvasCd = stringResource(R.string.cd_plate_canvas)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    val origImage = remember(originalPlate) { originalPlate?.asImageBitmap() }
    val enhImage = remember(enhancedPlate) { enhancedPlate?.asImageBitmap() }
    val latestLines by rememberUpdatedState(lines)
    val latestOnSelectLine by rememberUpdatedState(onSelectLine)
    val latestOnSplitChange by rememberUpdatedState(onSplitPositionChange)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(248.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .testTag("canvas_ink_workbench")
            .semantics { contentDescription = canvasCd },
    ) {
        val palette = PlateLayerPalette(primaryColor, secondaryColor, tertiaryColor)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val yf = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val tappedIndex = latestLines.indexOfFirst { yf in it.topFraction..it.bottomFraction }
                        if (tappedIndex >= 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnSelectLine(tappedIndex)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val nextSplit = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                        latestOnSplitChange(nextSplit)
                    }
                },
        ) {
            drawArchivalPlateLayers(
                state = PlateRenderState(
                    origImage = origImage,
                    enhImage = enhImage,
                    filterParams = filterParams,
                    lines = lines,
                    activeLineIndex = activeLineIndex,
                    columnStops = columnStops,
                    showCensusGrid = showCensusGrid,
                ),
                palette = palette,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PlateTagChip(text = stringResource(R.string.label_split_original))
            PlateTagChip(text = stringResource(R.string.label_split_enhanced))
        }

        if (lines.isNotEmpty()) {
            val activeLine = lines.getOrElse(activeLineIndex) { lines.first() }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
            ) {
                Text(
                    text = stringResource(R.string.label_line_badge, activeLine.lineNumber) +
                        " · " +
                        stringResource(R.string.label_confidence_tag, activeLine.confidence),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

private data class PlateLayerPalette(
    val primaryColor: Color,
    val secondaryColor: Color,
    val tertiaryColor: Color,
)

private data class PlateRenderState(
    val origImage: ImageBitmap?,
    val enhImage: ImageBitmap?,
    val filterParams: InkFilterParams,
    val lines: List<LineAnchor>,
    val activeLineIndex: Int,
    val columnStops: List<Float>,
    val showCensusGrid: Boolean,
)

private fun DrawScope.drawArchivalPlateLayers(
    state: PlateRenderState,
    palette: PlateLayerPalette,
) {
    val w = size.width
    val h = size.height
    val splitX = w * state.filterParams.splitPosition.coerceIn(0.08f, 0.92f)

    if (state.origImage != null) {
        clipRect(left = 0f, top = 0f, right = splitX, bottom = h) {
            drawImage(state.origImage, IntOffset.Zero, IntSize(w.roundToInt(), h.roundToInt()))
        }
    }
    if (state.enhImage != null) {
        clipRect(left = splitX, top = 0f, right = w, bottom = h) {
            drawImage(state.enhImage, IntOffset.Zero, IntSize(w.roundToInt(), h.roundToInt()))
        }
    }

    state.lines.forEachIndexed { idx, line ->
        val topY = line.topFraction * h
        val bottomY = line.bottomFraction * h
        val isSelected = idx == state.activeLineIndex
        val fill = if (isSelected) {
            palette.primaryColor.copy(alpha = 0.18f)
        } else {
            palette.secondaryColor.copy(alpha = 0.06f)
        }
        drawRect(
            color = fill,
            topLeft = Offset(w * 0.05f, topY),
            size = Size(w * 0.90f, (bottomY - topY).coerceAtLeast(6f)),
        )
        drawRect(
            color = if (isSelected) palette.primaryColor else palette.secondaryColor.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.05f, topY),
            size = Size(w * 0.90f, (bottomY - topY).coerceAtLeast(6f)),
            style = Stroke(width = if (isSelected) 3f else 1.2f),
        )
    }

    if (state.showCensusGrid && state.columnStops.size >= 2) {
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        state.columnStops.forEach { stop ->
            drawLine(
                color = palette.secondaryColor.copy(alpha = 0.85f),
                start = Offset(stop * w, h * 0.05f),
                end = Offset(stop * w, h * 0.95f),
                strokeWidth = 2.4f,
                pathEffect = dashEffect,
            )
        }
    }

    if (state.filterParams.cropEnabled) {
        val bounds = state.filterParams.cropBounds.clamped()
        val top = bounds.top * h
        val bottom = bounds.bottom * h
        drawRect(Color.Black.copy(alpha = 0.28f), Offset.Zero, Size(w, top))
        drawRect(Color.Black.copy(alpha = 0.28f), Offset(0f, bottom), Size(w, (h - bottom).coerceAtLeast(0f)))
        drawRect(
            color = palette.tertiaryColor,
            topLeft = Offset(bounds.left * w, top),
            size = Size(((bounds.right - bounds.left) * w).coerceAtLeast(10f), (bottom - top).coerceAtLeast(10f)),
            style = Stroke(width = 3.5f),
        )
    }

    drawLine(palette.primaryColor, Offset(splitX, 0f), Offset(splitX, h), strokeWidth = 4f)
    drawCircle(palette.primaryColor, radius = 15f, center = Offset(splitX, h * 0.5f))
    drawCircle(Color.White, radius = 6f, center = Offset(splitX, h * 0.5f))
}

@Composable
private fun PlateTagChip(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.90f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}
