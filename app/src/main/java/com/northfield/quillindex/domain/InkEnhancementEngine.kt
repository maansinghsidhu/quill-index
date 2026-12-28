package com.northfield.quillindex.domain

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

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
        val stainBias = FloatArray(count)

        val stainFactor = params.stainRemoval.coerceIn(0f, 1f)
        val bleedFactor = params.bleedSuppression.coerceIn(0f, 1f)
        val contrastFactor = params.contrastBoost.coerceIn(0f, 1f)
        val gammaVal = params.gamma.coerceIn(0.6f, 2.2f)

        for (i in 0 until count) {
            val px = sourcePixels[i]
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF

            // Foxing and sepia paper stains skew warm (R > B); iron-gall ink is neutral or cool-dark.
            val warmth = ((r - b).coerceAtLeast(0)) / 255f
            val baseLuma = (0.299f * r + 0.587f * g + 0.114f * b)
            val inkIsolationBoost = warmth * stainFactor * 52f
            val adjusted = (baseLuma + inkIsolationBoost).roundToInt().coerceIn(0, 255)
            luma[i] = adjusted
            stainBias[i] = warmth
        }

        val claheLuma = if (width >= MIN_DIM && height >= MIN_DIM) {
            applyClahe(luma, width, height, clipMultiplier = 1.4f + contrastFactor * 2.8f)
        } else {
            luma
        }

        val output = IntArray(count)
        val bleedThreshold = (192f - bleedFactor * 72f).roundToInt().coerceIn(95, 225)

        for (i in 0 until count) {
            val origLuma = luma[i]
            val eqLuma = claheLuma[i]
            val blended = (origLuma * (1f - contrastFactor * 0.72f) + eqLuma * (contrastFactor * 0.72f))
                .roundToInt()
                .coerceIn(0, 255)

            // Suppress faint reverse-side bleed-through strokes near paper highlight range.
            val bleedClean = if (blended > bleedThreshold) {
                val t = (blended - bleedThreshold).toFloat() / (255 - bleedThreshold).coerceAtLeast(1)
                (blended + (255 - blended) * (t * bleedFactor)).roundToInt().coerceIn(0, 255)
            } else {
                val norm = (blended / 255f).coerceIn(0f, 1f)
                val curved = norm.pow(gammaVal)
                (curved * 255f).roundToInt().coerceIn(0, 255)
            }

            // Crisp warm archival vellum tone on paper highlights, deep iron-gall charcoal on strokes.
            val vellumLift = 1f - stainFactor * 0.45f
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

    private fun applyClahe(
        luma: IntArray,
        width: Int,
        height: Int,
        clipMultiplier: Float,
    ): IntArray {
        val gridX = TILE_GRID_X.coerceAtMost(width / 2).coerceAtLeast(2)
        val gridY = TILE_GRID_Y.coerceAtMost(height / 2).coerceAtLeast(2)
        val tileW = (width + gridX - 1) / gridX
        val tileH = (height + gridY - 1) / gridY

        val luts = Array(gridY) { Array(gridX) { IntArray(HIST_BINS) } }

        for (ty in 0 until gridY) {
            val y0 = ty * tileH
            val y1 = ((ty + 1) * tileH).coerceAtMost(height)
            for (tx in 0 until gridX) {
                val x0 = tx * tileW
                val x1 = ((tx + 1) * tileW).coerceAtMost(width)
                val hist = IntArray(HIST_BINS)
                var tilePixels = 0
                for (y in y0 until y1) {
                    val rowOffset = y * width
                    for (x in x0 until x1) {
                        hist[luma[rowOffset + x]]++
                        tilePixels++
                    }
                }
                val clipLimit = ((tilePixels.toFloat() / HIST_BINS) * clipMultiplier)
                    .roundToInt()
                    .coerceAtLeast(1)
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
                val lut = luts[ty][tx]
                val denom = tilePixels.coerceAtLeast(1).toFloat()
                for (b in 0 until HIST_BINS) {
                    cdf += hist[b]
                    lut[b] = ((cdf / denom) * 255f).roundToInt().coerceIn(0, 255)
                }
            }
        }

        val out = IntArray(width * height)
        for (y in 0 until height) {
            val fy = ((y + 0.5f) / tileH) - 0.5f
            val ty0 = fy.toInt().coerceIn(0, gridY - 1)
            val ty1 = (ty0 + 1).coerceAtMost(gridY - 1)
            val wy = (fy - ty0).coerceIn(0f, 1f)

            val rowOffset = y * width
            for (x in 0 until width) {
                val fx = ((x + 0.5f) / tileW) - 0.5f
                val tx0 = fx.toInt().coerceIn(0, gridX - 1)
                val tx1 = (tx0 + 1).coerceAtMost(gridX - 1)
                val wx = (fx - tx0).coerceIn(0f, 1f)

                val v = luma[rowOffset + x]
                val c00 = luts[ty0][tx0][v]
                val c10 = luts[ty0][tx1][v]
                val c01 = luts[ty1][tx0][v]
                val c11 = luts[ty1][tx1][v]

                val top = c00 + (c10 - c00) * wx
                val bottom = c01 + (c11 - c01) * wx
                out[rowOffset + x] = (top + (bottom - top) * wy).roundToInt().coerceIn(0, 255)
            }
        }
        return out
    }

    /**
     * Generates a deterministic, realistic historical manuscript pixel buffer with
     * paper grain, foxing stains, reverse-side bleed-through, ruled ledger lines,
     * and faded iron-gall strokes so the live filter canvas demonstrates real enhancement.
     */
    fun generateProceduralPlate(
        width: Int,
        height: Int,
        recordType: DocumentRecordType,
        lineAnchors: List<LineAnchor>,
    ): IntArray {
        val pixels = IntArray(width * height)
        val stainCx = width * 0.74f
        val stainCy = height * 0.28f
        val stainRadius = width * 0.26f

        for (y in 0 until height) {
            val yf = y.toFloat() / height
            val rowOffset = y * width
            for (x in 0 until width) {
                val xf = x.toFloat() / width
                val grain = ((x * 37 + y * 91) and 0x0F) - 8
                var r = 228 + grain
                var g = 212 + grain
                var b = 178 + grain

                // Foxing stain patch (warm yellow-brown)
                val dx = x - stainCx
                val dy = y - stainCy
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                if (dist < stainRadius) {
                    val f = 1f - (dist / stainRadius)
                    r = (r - (12 * f).roundToInt()).coerceIn(140, 255)
                    g = (g - (34 * f).roundToInt()).coerceIn(120, 255)
                    b = (b - (68 * f).roundToInt()).coerceIn(80, 255)
                }

                // Faint reverse-side bleed-through
                val bleedWave = kotlin.math.sin(xf * 24f + yf * 9f) * kotlin.math.cos(yf * 31f)
                if (bleedWave > 0.78f && xf in 0.12f..0.88f) {
                    r -= 24
                    g -= 26
                    b -= 22
                }

                // Census vertical rulings when ledger
                if (recordType == DocumentRecordType.CENSUS_LEDGER) {
                    val isColRule = abs(xf - 0.15f) < 0.004f ||
                        abs(xf - 0.45f) < 0.004f ||
                        abs(xf - 0.58f) < 0.004f ||
                        abs(xf - 0.79f) < 0.004f
                    if (isColRule && yf in 0.08f..0.92f) {
                        r -= 46
                        g -= 48
                        b -= 40
                    }
                }

                // Simulated faded cursive ink strokes inside line anchor bands
                for (anchor in lineAnchors) {
                    val midY = (anchor.topFraction + anchor.bottomFraction) * 0.5f
                    val bandHalf = ((anchor.bottomFraction - anchor.topFraction) * 0.36f).coerceAtLeast(0.015f)
                    if (abs(yf - midY) < bandHalf && xf in 0.08f..0.90f) {
                        val strokeCarrier = kotlin.math.sin(xf * 92f + anchor.lineNumber * 2.1f) +
                            0.55f * kotlin.math.cos(xf * 165f - yf * 180f)
                        val wordGap = kotlin.math.sin(xf * 23f + anchor.lineNumber * 1.4f)
                        val baselineDist = abs(yf - midY) / bandHalf
                        if (wordGap > -0.35f && strokeCarrier > 0.35f && baselineDist < 0.72f) {
                            val inkStrength = (78 + (anchor.confidence % 25)).coerceIn(60, 115)
                            r -= inkStrength
                            g -= inkStrength + 8
                            b -= inkStrength - 4
                        }
                    }
                }

                pixels[rowOffset + x] = (0xFF shl 24) or
                    (r.coerceIn(20, 255) shl 16) or
                    (g.coerceIn(20, 255) shl 8) or
                    b.coerceIn(20, 255)
            }
        }
        return pixels
    }
}
