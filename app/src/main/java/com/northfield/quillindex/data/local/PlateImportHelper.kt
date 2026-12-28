package com.northfield.quillindex.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.northfield.quillindex.domain.ImportBoundsValidator
import com.northfield.quillindex.domain.InkEnhancementEngine
import com.northfield.quillindex.domain.LineAnchor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object PlateImportHelper {
    suspend fun saveBitmapScan(
        context: Context,
        docId: String,
        bitmap: Bitmap,
    ): String = withContext(Dispatchers.IO) {
        val scansDir = File(context.filesDir, "scans").apply { mkdirs() }
        val file = File(scansDir, "$docId.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        file.absolutePath
    }

    suspend fun importImageFromUri(
        context: Context,
        uri: Uri,
    ): Pair<String, String>? = withContext(Dispatchers.IO) {
        runCatching {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            val sizeBytes = pfd?.statSize ?: 1_024L
            pfd?.close()
            if (sizeBytes > ImportBoundsValidator.MAX_IMPORT_BYTES) {
                return@runCatching null
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use {
                readStreamBounded(it, ImportBoundsValidator.MAX_IMPORT_BYTES)
            } ?: return@runCatching null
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
            val path = saveBitmapScan(context, docId, decoded)
            docId to path
        }.getOrNull()
    }

    fun loadBaseBitmap(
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

    private fun readStreamBounded(input: InputStream, maxBytes: Long): ByteArray? {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0L
        while (true) {
            val n = input.read(buf)
            if (n <= 0) break
            total += n
            if (total > maxBytes) return null
            out.write(buf, 0, n)
        }
        return out.toByteArray()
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
