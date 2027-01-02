package com.digitalschool.app.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.digitalschool.app.engine.ReportBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Native (no WebView) PDF writers for the parent report and milestone certificates. Writing
 * happens off the main thread through the SAF uri the parent chose. The pages show exactly
 * what the report builder computed — nothing is embellished or invented here.
 */
object PdfWriters {

    private const val PAGE_W = 595 // A4 points
    private const val PAGE_H = 842
    private const val CERT_MARGIN = 40f
    private const val MARGIN = 48f
    private val BRAND = Color.rgb(31, 74, 111)

    suspend fun writeReport(context: Context, uri: Uri, content: ReportBuilder.Content, dateText: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val doc = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
                val page = doc.startPage(pageInfo)
                drawReport(page.canvas, content, dateText)
                doc.finishPage(page)
                val ok = persist(doc, context, uri)
                doc.close()
                ok
            } catch (e: Exception) {
                false
            }
        }

    suspend fun writeCertificate(
        context: Context,
        uri: Uri,
        childName: String,
        certificateTitle: String,
        certificateSubtitle: String,
        earnedOn: LocalDate,
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_H, PAGE_W, 1).create() // A4 landscape
            val page = doc.startPage(pageInfo)
            drawCertificate(page.canvas, childName, certificateTitle, certificateSubtitle, earnedOn)
            doc.finishPage(page)
            val ok = persist(doc, context, uri)
            doc.close()
            ok
        } catch (e: Exception) {
            false
        }
    }

    private fun persist(doc: PdfDocument, context: Context, uri: Uri): Boolean =
        try {
            val stream = context.contentResolver.openOutputStream(uri, "wt")
            if (stream == null) {
                false
            } else {
                stream.use { out -> doc.writeTo(out) }
                true
            }
        } catch (e: Exception) {
            false
        }

    private fun drawReport(canvas: Canvas, content: ReportBuilder.Content, dateText: String) {
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BRAND; textSize = 26f; isFakeBoldText = true }
        val heading = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BRAND; textSize = 15f; isFakeBoldText = true }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 12f }
        val muted = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.GRAY; textSize = 11f }
        val accent = Paint().apply { color = BRAND; strokeWidth = 3f }

        var y = MARGIN + 18f
        canvas.drawText("Digital School", MARGIN, y, title)
        y += 8f
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, accent)
        y += 26f

        val generatedLine = if (content.childName.isNotBlank()) "${content.generatedLabel} · ${content.childName} · $dateText" else "${content.generatedLabel} · $dateText"
        canvas.drawText(generatedLine, MARGIN, y, body)
        y += 26f

        if (content.isEmpty) {
            canvas.drawText(content.emptyNote, MARGIN, y, muted)
            y += 30f
            canvas.drawText("Digital School · offline learning", MARGIN, y, muted)
            return
        }

        content.statLines.forEach { line ->
            canvas.drawText(line.label, MARGIN, y, body)
            canvas.drawText(line.value, PAGE_W - MARGIN - 30f, y, body)
            y += 20f
        }

        fun section(labelText: String, items: List<String>) {
            if (items.isEmpty()) return
            y += 16f
            canvas.drawText(labelText, MARGIN, y, heading)
            y += 20f
            items.take(8).forEach { item ->
                canvas.drawText("•  $item", MARGIN + 10f, y, body)
                y += 18f
            }
        }

        section(content.goingStrongLabel, content.goingStrongTitles)
        section(content.needsPracticeLabel, content.needsPracticeTitles)

        y += 18f
        canvas.drawText("Digital School · offline learning", MARGIN, y, muted)
    }

    private fun drawCertificate(canvas: Canvas, childName: String, certificateTitle: String, certificateSubtitle: String, earnedOn: LocalDate) {
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BRAND; textSize = 30f; isFakeBoldText = true }
        val name = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 24f; isFakeBoldText = true }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 13f }
        val muted = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.GRAY; textSize = 11f }
        val border = Paint().apply { color = BRAND; style = Paint.Style.STROKE; strokeWidth = 4f }

        canvas.drawRect(CERT_MARGIN, CERT_MARGIN, PAGE_H - CERT_MARGIN, PAGE_W - CERT_MARGIN, border)
        val cx = PAGE_H / 2f
        val dateText = earnedOn.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        val footerText = "Digital School · offline learning"

        var y = 170f
        canvas.drawText("Digital School", centered(cx, "Digital School", title), y, title)
        y += 60f
        canvas.drawText(certificateTitle, centered(cx, certificateTitle, name), y, name)
        y += 40f
        canvas.drawText(certificateSubtitle, centered(cx, certificateSubtitle, body), y, body)
        y += 50f
        if (childName.isNotBlank()) canvas.drawText(childName, centered(cx, childName, name), y, name)
        y += 46f
        canvas.drawText(dateText, centered(cx, dateText, body), y, body)
        y += 60f
        canvas.drawText(footerText, centered(cx, footerText, muted), y, muted)
    }

    /** Approximate centering; PDF text metrics are good enough at these sizes. */
    private fun centered(pageWidthCenter: Float, text: String, paint: Paint): Float =
        pageWidthCenter - paint.measureText(text) / 2f
}
