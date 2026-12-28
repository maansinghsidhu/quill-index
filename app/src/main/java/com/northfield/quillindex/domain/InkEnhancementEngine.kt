package com.northfield.quillindex.domain

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure-Kotlin archival ink enhancement pipeline:
 * 1. Iron-gall / graphite luminance isolation that suppresses yellowed paper foxing.
 * 2. Local tile-based CLAHE (Contrast Limited Adaptive Histogram Equalization) with bilinear interpolation.
 * 3. Bleed-through ink suppression and gamma-tuned crisp foreground ink recovery.
 */
object InkEnhancementEngine {
    private const val TILE_GRID_X = 6
    private const val TILE_GRID_Y = 8
    private const val HIST_BINS = 256
    private const val MIN_DIM = 8

    fun processPixels(
        sourcePixels: IntArray,
        width: Int,
        height: Int,
        params: InkFilterParams,
    ): IntArray {
        require(width > 0 && height > 0) { "Image dimensions must be positive." }
        require(sourcePixels.size >= width * height) { "Pixel buffer smaller than width * height." }

        val count = width * height
        val luma = IntArray(count)
        val stainFactor = params.stainRemoval.coerceIn(0f, 1f)
        val bleedFactor = params.bleedSuppression.coerceIn(0f, 1f)
        val contrastFactor = params.contrastBoost.coerceIn(0f, 1f)
        val gammaVal = params.gamma.coerceIn(0.6f, 2.2f)

        for (i in 0 until count) {
            val px = sourcePixels[i]
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF

            val warmth = ((r - b).coerceAtLeast(0)) / 255f
            val baseLuma = 0.299f * r + 0.587f * g + 0.114f * b
            val inkIsolationBoost = warmth * stainFactor * 52f
            luma[i] = (baseLuma + inkIsolationBoost).roundToInt().coerceIn(0, 255)
        }

        val claheLuma = if (width >= MIN_DIM && height >= MIN_DIM) {
            applyClahe(luma, width, height, clipMultiplier = 1.4f + contrastFactor * 2.8f)
        } else {
            luma
        }

        val output = IntArray(count)
        val bleedThreshold = (192f - bleedFactor * 72f).roundToInt().coerceIn(95, 225)
        val vellumLift = 1f - stainFactor * 0.45f

        for (i in 0 until count) {
            val blended = (luma[i] * (1f - contrastFactor * 0.72f) + claheLuma[i] * (contrastFactor * 0.72f))
                .roundToInt()
                .coerceIn(0, 255)
            val bleedClean = applyBleedAndGamma(blended, bleedThreshold, bleedFactor, gammaVal)
            val outR = bleedClean.coerceIn(0, 255)
            val outG = (bleedClean - (3 * vellumLift).roundToInt()).coerceIn(0, 255)
            val outB = (bleedClean - (10 * vellumLift).roundToInt()).coerceIn(0, 255)
            output[i] = (0xFF shl 24) or (outR shl 16) or (outG shl 8) or outB
        }

        return output
    }

    fun enhanceBitmap(source: Bitmap, params: InkFilterParams): Bitmap {
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        val processed = processPixels(pixels, width, height, params)
        return Bitmap.createBitmap(processed, width, height, Bitmap.Config.ARGB_8888)
    }

    private fun applyBleedAndGamma(
        blended: Int,
        bleedThreshold: Int,
        bleedFactor: Float,
        gammaVal: Float,
    ): Int = if (blended > bleedThreshold) {
        val t = (blended - bleedThreshold).toFloat() / (255 - bleedThreshold).coerceAtLeast(1)
        (blended + (255 - blended) * (t * bleedFactor)).roundToInt().coerceIn(0, 255)
    } else {
        val norm = (blended / 255f).coerceIn(0f, 1f)
        (norm.pow(gammaVal) * 255f).roundToInt().coerceIn(0, 255)
    }

    private data class ClaheGridConfig(
        val width: Int,
        val height: Int,
        val gridX: Int,
        val gridY: Int,
        val tileW: Int,
        val tileH: Int,
    )

    private data class PlateShadingContext(
        val stainCx: Float,
        val stainCy: Float,
        val stainRadius: Float,
        val recordType: DocumentRecordType,
        val lineAnchors: List<LineAnchor>,
    )

    private fun applyClahe(
        luma: IntArray,
        width: Int,
        height: Int,
        clipMultiplier: Float,
    ): IntArray {
        val gridX = TILE_GRID_X.coerceAtMost(width / 2).coerceAtLeast(2)
        val gridY = TILE_GRID_Y.coerceAtMost(height / 2).coerceAtLeast(2)
        val cfg = ClaheGridConfig(
            width = width,
            height = height,
            gridX = gridX,
            gridY = gridY,
            tileW = (width + gridX - 1) / gridX,
            tileH = (height + gridY - 1) / gridY,
        )
        val luts = Array(gridY) { ty ->
            Array(gridX) { tx ->
                buildTileLut(luma, cfg, tx, ty, clipMultiplier)
            }
        }
        return interpolateTiles(luma, cfg, luts)
    }

    private fun buildTileLut(
        luma: IntArray,
        cfg: ClaheGridConfig,
        tx: Int,
        ty: Int,
        clipMultiplier: Float,
    ): IntArray {
        val x0 = tx * cfg.tileW
        val x1 = ((tx + 1) * cfg.tileW).coerceAtMost(cfg.width)
        val y0 = ty * cfg.tileH
        val y1 = ((ty + 1) * cfg.tileH).coerceAtMost(cfg.height)
        val hist = IntArray(HIST_BINS)
        var tilePixels = 0
        for (y in y0 until y1) {
            val rowOffset = y * cfg.width
            for (x in x0 until x1) {
                hist[luma[rowOffset + x]]++
                tilePixels++
            }
        }
        val clipLimit = ((tilePixels.toFloat() / HIST_BINS) * clipMultiplier).roundToInt().coerceAtLeast(1)
        var excess = 0
        for (b in 0 until HIST_BINS) {
            if (hist[b] > clipLimit) {
                excess += hist[b] - clipLimit
                hist[b] = clipLimit
            }
        }
        val redist = excess / HIST_BINS
        val rem = excess % HIST_BINS
        for (b in 0 until HIST_BINS) {
            hist[b] += redist + if (b < rem) 1 else 0
        }
        var cdf = 0
        val lut = IntArray(HIST_BINS)
        val denom = tilePixels.coerceAtLeast(1).toFloat()
        for (b in 0 until HIST_BINS) {
            cdf += hist[b]
            lut[b] = ((cdf / denom) * 255f).roundToInt().coerceIn(0, 255)
        }
        return lut
    }

    private fun interpolateTiles(
        luma: IntArray,
        cfg: ClaheGridConfig,
        luts: Array<Array<IntArray>>,
    ): IntArray {
        val out = IntArray(cfg.width * cfg.height)
        for (y in 0 until cfg.height) {
            val fy = ((y + 0.5f) / cfg.tileH) - 0.5f
            val ty0 = fy.toInt().coerceIn(0, cfg.gridY - 1)
            val ty1 = (ty0 + 1).coerceAtMost(cfg.gridY - 1)
            val wy = (fy - ty0).coerceIn(0f, 1f)
            val rowOffset = y * cfg.width
            for (x in 0 until cfg.width) {
                val fx = ((x + 0.5f) / cfg.tileW) - 0.5f
                val tx0 = fx.toInt().coerceIn(0, cfg.gridX - 1)
                val tx1 = (tx0 + 1).coerceAtMost(cfg.gridX - 1)
                val wx = (fx - tx0).coerceIn(0f, 1f)
                val v = luma[rowOffset + x]
                val top = luts[ty0][tx0][v] + (luts[ty0][tx1][v] - luts[ty0][tx0][v]) * wx
                val bottom = luts[ty1][tx0][v] + (luts[ty1][tx1][v] - luts[ty1][tx0][v]) * wx
                out[rowOffset + x] = (top + (bottom - top) * wy).roundToInt().coerceIn(0, 255)
            }
        }
        return out
    }

    fun generateProceduralPlate(
        width: Int,
        height: Int,
        recordType: DocumentRecordType,
        lineAnchors: List<LineAnchor>,
    ): IntArray {
        val pixels = IntArray(width * height)
        val ctx = PlateShadingContext(
            stainCx = width * 0.74f,
            stainCy = height * 0.28f,
            stainRadius = width * 0.26f,
            recordType = recordType,
            lineAnchors = lineAnchors,
        )

        for (y in 0 until height) {
            val yf = y.toFloat() / height
            val rowOffset = y * width
            for (x in 0 until width) {
                pixels[rowOffset + x] = shadePlatePixel(
                    x = x,
                    y = y,
                    xf = x.toFloat() / width,
                    yf = yf,
                    ctx = ctx,
                )
            }
        }
        return pixels
    }

    private fun shadePlatePixel(
        x: Int,
        y: Int,
        xf: Float,
        yf: Float,
        ctx: PlateShadingContext,
    ): Int {
        val grain = ((x * 37 + y * 91) and 0x0F) - 8
        var r = 228 + grain
        var g = 212 + grain
        var b = 178 + grain

        val dx = x - ctx.stainCx
        val dy = y - ctx.stainCy
        val dist = sqrt(dx * dx + dy * dy)
        if (dist < ctx.stainRadius) {
            val f = 1f - (dist / ctx.stainRadius)
            r = (r - (12 * f).roundToInt()).coerceIn(140, 255)
            g = (g - (34 * f).roundToInt()).coerceIn(120, 255)
            b = (b - (68 * f).roundToInt()).coerceIn(80, 255)
        }

        val bleedWave = kotlin.math.sin(xf * 24f + yf * 9f) * kotlin.math.cos(yf * 31f)
        if (bleedWave > 0.78f && xf in 0.12f..0.88f) {
            r -= 24
            g -= 26
            b -= 22
        }

        if (ctx.recordType == DocumentRecordType.CENSUS_LEDGER && isCensusColumnRule(xf, yf)) {
            r -= 46
            g -= 48
            b -= 40
        }

        val inkDrop = computeCursiveStrokeDrop(xf, yf, ctx.lineAnchors)
        if (inkDrop > 0) {
            r -= inkDrop
            g -= inkDrop + 8
            b -= inkDrop - 4
        }

        return (0xFF shl 24) or
            (r.coerceIn(20, 255) shl 16) or
            (g.coerceIn(20, 255) shl 8) or
            b.coerceIn(20, 255)
    }

    private fun isCensusColumnRule(xf: Float, yf: Float): Boolean {
        val nearRule = abs(xf - 0.15f) < 0.004f ||
            abs(xf - 0.45f) < 0.004f ||
            abs(xf - 0.58f) < 0.004f ||
            abs(xf - 0.79f) < 0.004f
        return nearRule && yf in 0.08f..0.92f
    }

    private fun computeCursiveStrokeDrop(
        xf: Float,
        yf: Float,
        lineAnchors: List<LineAnchor>,
    ): Int {
        if (xf !in 0.08f..0.90f) return 0
        for (anchor in lineAnchors) {
            val midY = (anchor.topFraction + anchor.bottomFraction) * 0.5f
            val bandHalf = ((anchor.bottomFraction - anchor.topFraction) * 0.36f).coerceAtLeast(0.015f)
            if (abs(yf - midY) < bandHalf) {
                val strokeCarrier = kotlin.math.sin(xf * 92f + anchor.lineNumber * 2.1f) +
                    0.55f * kotlin.math.cos(xf * 165f - yf * 180f)
                val wordGap = kotlin.math.sin(xf * 23f + anchor.lineNumber * 1.4f)
                val baselineDist = abs(yf - midY) / bandHalf
                if (wordGap > -0.35f && strokeCarrier > 0.35f && baselineDist < 0.72f) {
                    return (78 + (anchor.confidence % 25)).coerceIn(60, 115)
                }
            }
        }
        return 0
    }
}
