package com.northfield.quillindex.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.quillindex.data.local.ManuscriptDocument
import com.northfield.quillindex.domain.CensusRowRecord
import com.northfield.quillindex.domain.IndexAndExportEngine
import com.northfield.quillindex.domain.LineAnchor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExportedDossierArtifact(
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val byteSize: Long,
)

class DossierExportManager(private val context: Context) {
    private val exportDir: File
        get() = File(context.cacheDir, "exports").apply { mkdirs() }

    suspend fun exportTextFile(
        fileName: String,
        mimeType: String,
        content: String,
    ): ExportedDossierArtifact = withContext(Dispatchers.IO) {
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val file = File(exportDir, safeName)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        ExportedDossierArtifact(uri, safeName, mimeType, file.length())
    }

    suspend fun exportSideBySidePdfDossier(
        doc: ManuscriptDocument,
        plateBitmap: Bitmap,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ): ExportedDossierArtifact = withContext(Dispatchers.IO) {
        val safeBase = doc.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val fileName = "${safeBase}_dossier.pdf"
        val outFile = File(exportDir, fileName)

        val pdf = PdfDocument()
        val renderedWithAndroidPdf = runCatching {
            val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
            val page = pdf.startPage(pageInfo)
            drawDossierPage(page.canvas, doc, plateBitmap, lines, censusRows)
            pdf.finishPage(page)
            FileOutputStream(outFile).use { stream ->
                pdf.writeTo(stream)
            }
            true
        }.getOrElse { false }

        runCatching { pdf.close() }

        if (!renderedWithAndroidPdf || !outFile.exists() || outFile.length() == 0L) {
            outFile.writeBytes(buildFallbackPdfBytes(doc, lines, censusRows))
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        ExportedDossierArtifact(uri, fileName, "application/pdf", outFile.length())
    }

    private fun buildFallbackPdfBytes(
        doc: ManuscriptDocument,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ): ByteArray {
        val summary = IndexAndExportEngine.toPlainText(doc.title, lines, censusRows)
            .replace("(", "\\(")
            .replace(")", "\\)")
            .lines()
            .take(12)
            .joinToString(" ")
            .take(240)
        val content = "BT /F1 11 Tf 40 540 Td ($summary) Tj ET"
        val pdfText = buildString {
            appendLine("%PDF-1.4")
            appendLine("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj")
            appendLine("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj")
            appendLine(
                "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] " +
                    "/Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj",
            )
            appendLine("4 0 obj << /Length ${content.length} >> stream")
            appendLine(content)
            appendLine("endstream endobj")
            appendLine("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj")
            appendLine("trailer << /Root 1 0 R >>")
            appendLine("%%EOF")
        }
        return pdfText.toByteArray(Charsets.US_ASCII)
    }

    private data class DossierPaints(
        val title: Paint,
        val meta: Paint,
        val body: Paint,
        val rule: Paint,
    )

    private fun drawDossierPage(
        canvas: Canvas,
        doc: ManuscriptDocument,
        plateBitmap: Bitmap,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ) {
        val bgPaint = Paint().apply { color = Color.rgb(247, 243, 233) }
        canvas.drawRect(0f, 0f, 842f, 595f, bgPaint)

        val paints = DossierPaints(
            title = Paint().apply {
                color = Color.rgb(136, 19, 55)
                textSize = 18f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            },
            meta = Paint().apply {
                color = Color.rgb(83, 74, 66)
                textSize = 10f
                typeface = Typeface.SANS_SERIF
            },
            body = Paint().apply {
                color = Color.rgb(30, 25, 22)
                textSize = 10.5f
                typeface = Typeface.SERIF
            },
            rule = Paint().apply {
                color = Color.rgb(210, 200, 182)
                strokeWidth = 1f
            },
        )

        canvas.drawText(doc.title, 28f, 34f, paints.title)
        canvas.drawText("${doc.eraLabel} · QuillIndex Archival Dossier", 28f, 50f, paints.meta)
        canvas.drawLine(28f, 60f, 814f, 60f, paints.rule)
        canvas.drawBitmap(plateBitmap, null, Rect(28, 76, 392, 560), null)
        canvas.drawLine(412f, 70f, 412f, 565f, paints.rule)

        paints.title.textSize = 13f
        val endY = drawPdfLines(canvas, lines, paints)
        drawPdfCensusRows(canvas, censusRows, endY, paints)
    }

    private fun drawPdfLines(
        canvas: Canvas,
        lines: List<LineAnchor>,
        paints: DossierPaints,
    ): Float {
        var y = 88f
        canvas.drawText("Line-Anchored Transcript", 428f, y, paints.title)
        y += 18f
        for (line in lines.take(16)) {
            if (y > 410f) break
            val label = "L%02d (%d%%): %s".format(line.lineNumber, line.confidence, line.text)
            val clipped = if (label.length > 68) "${label.take(65)}..." else label
            canvas.drawText(clipped, 428f, y, paints.body)
            y += 16f
        }
        return y
    }

    private fun drawPdfCensusRows(
        canvas: Canvas,
        censusRows: List<CensusRowRecord>,
        startY: Float,
        paints: DossierPaints,
    ) {
        if (censusRows.isEmpty() || startY >= 520f) return
        var y = startY + 10f
        canvas.drawLine(428f, y, 814f, y, paints.rule)
        y += 16f
        canvas.drawText("Census Ledger Rows", 428f, y, paints.title)
        y += 16f
        for (row in censusRows.take(6)) {
            val summary = "${row.lineCode} | ${row.fullName} | ${row.age} | ${row.birthplace}"
            canvas.drawText(summary.take(68), 428f, y, paints.meta)
            y += 14f
        }
    }

    suspend fun exportResearchZipBundle(
        doc: ManuscriptDocument,
        plateBitmap: Bitmap,
        lines: List<LineAnchor>,
        censusRows: List<CensusRowRecord>,
    ): ExportedDossierArtifact = withContext(Dispatchers.IO) {
        val pdfArtifact = exportSideBySidePdfDossier(doc, plateBitmap, lines, censusRows)
        val safeBase = doc.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val zipName = "${safeBase}_research_bundle.zip"
        val zipFile = File(exportDir, zipName)
        val pdfFile = File(exportDir, pdfArtifact.fileName)

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            zos.putNextEntry(ZipEntry("transcript.md"))
            zos.write(
                IndexAndExportEngine.toMarkdown(doc.title, doc.eraLabel, lines, censusRows)
                    .toByteArray(Charsets.UTF_8),
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("census.csv"))
            zos.write(IndexAndExportEngine.toCensusCsv(censusRows).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            val pngBytes = ByteArrayOutputStream().use { bos ->
                plateBitmap.compress(Bitmap.CompressFormat.PNG, 100, bos)
                bos.toByteArray()
            }
            zos.putNextEntry(ZipEntry("enhanced_plate.png"))
            zos.write(pngBytes)
            zos.closeEntry()

            if (pdfFile.exists()) {
                zos.putNextEntry(ZipEntry(pdfArtifact.fileName))
                zos.write(pdfFile.readBytes())
                zos.closeEntry()
            }
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", zipFile)
        ExportedDossierArtifact(uri, zipName, "application/zip", zipFile.length())
    }

    fun buildShareIntent(artifact: ExportedDossierArtifact, subject: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = artifact.mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, artifact.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
