package com.example.ika_biskuat.report

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private const val PAGE_WIDTH = 595   // Lebar standar A4 (pt)
    private const val PAGE_HEIGHT = 842  // Tinggi standar A4 (pt)
    private const val MARGIN_X = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f) // 515f
    private const val FOOTER_Y = PAGE_HEIGHT - 28f
    private const val MAX_BODY_Y = PAGE_HEIGHT - 72f

    fun exportToPdf(
        context: Context,
        fileName: String,
        title: String,
        headers: List<String>,
        dataRows: List<List<String>>
    ) {
        val pdfDocument = PdfDocument()

        // --- PALET WARNA KUD SEMAWIT ---
        val primaryGreen = Color.rgb(12, 98, 55)     // #0C6237
        val goldAccent = Color.rgb(184, 134, 11)     // #B8860B
        val darkText = Color.rgb(30, 30, 30)
        val grayText = Color.rgb(100, 100, 100)
        val tableHeaderBg = Color.rgb(233, 244, 238) // #E9F4EE
        val zebraBg = Color.rgb(247, 251, 248)       // #F7FBF8
        val borderColor = Color.rgb(218, 230, 222)   // #DAE6DE

        // --- OBJEK PAINT ---
        val logoBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryGreen }
        val logoBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val logoTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 13f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryGreen
            textSize = 13f
            isFakeBoldText = true
        }
        val subBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = grayText
            textSize = 8.5f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 14f
            isFakeBoldText = true
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = grayText
            textSize = 8.5f
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tableHeaderBg }
        val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = zebraBg }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryGreen
            textSize = 9.5f
            isFakeBoldText = true
        }
        val rowTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 9f
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 0.8f
        }
        val thickLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryGreen
            strokeWidth = 2.2f
        }
        val goldLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            strokeWidth = 1.2f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = grayText
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }

        // Lebar kolom otomatis mengikuti jumlah header (fallback proporsional)
        val colWidths = if (headers.size == 4) {
            floatArrayOf(88f, 112f, 205f, 110f) // Total 515f
        } else {
            val equal = CONTENT_WIDTH / headers.size.coerceAtLeast(1)
            FloatArray(headers.size) { equal }
        }

        val todayStr = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date())
        val timestampStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Date())

        var pageNumber = 1
        var page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = 38f

        fun drawFooter(c: Canvas, pageNum: Int) {
            c.drawLine(MARGIN_X, FOOTER_Y - 12f, MARGIN_X + CONTENT_WIDTH, FOOTER_Y - 12f, linePaint)
            c.drawText("Dicetak otomatis oleh SEMAWIT • $timestampStr WIB", MARGIN_X, FOOTER_Y, subBrandPaint)
            c.drawText("Halaman $pageNum", MARGIN_X + CONTENT_WIDTH, FOOTER_Y, footerPaint)
        }

        fun drawTableHeader(c: Canvas, startY: Float): Float {
            val rowHeight = 24f
            c.drawRect(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + rowHeight, headerBgPaint)
            var x = MARGIN_X + 8f
            for (i in headers.indices) {
                val maxTextW = colWidths[i] - 12f
                val text = TextUtils.ellipsize(headers[i], TextPaint(headerTextPaint), maxTextW, TextUtils.TruncateAt.END).toString()
                c.drawText(text, x, startY + 15.5f, headerTextPaint)
                x += colWidths[i]
            }
            c.drawLine(MARGIN_X, startY + rowHeight, MARGIN_X + CONTENT_WIDTH, startY + rowHeight, thickLinePaint)
            return startY + rowHeight
        }

        // --- 1. KOP SURAT (Halaman 1) ---
        val logoBoxSize = 42f
        val logoRect = RectF(MARGIN_X, y, MARGIN_X + logoBoxSize, y + logoBoxSize)
        canvas.drawRoundRect(logoRect, 6f, 6f, logoBoxPaint)
        canvas.drawRoundRect(logoRect, 6f, 6f, logoBorderPaint)
        canvas.drawText("KUD", MARGIN_X + (logoBoxSize / 2f), y + 25.5f, logoTextPaint)

        val textStartX = MARGIN_X + logoBoxSize + 12f
        canvas.drawText("KUD SAWIT MAKMUR SEJAHTERA (SEMAWIT)", textStartX, y + 13f, brandPaint)
        canvas.drawText("Pusat Pengelolaan Data & Keuangan Sawit Rakyat Berbasis Digital", textStartX, y + 26f, subBrandPaint)
        canvas.drawText("Kawasan Agribisnis Rumbai, Pekanbaru - Riau", textStartX, y + 38f, subBrandPaint)

        y += 52f
        canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, thickLinePaint)
        y += 3f
        canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, goldLinePaint)
        y += 22f

        // --- 2. JUDUL & RINGKASAN ---
        canvas.drawText(title, MARGIN_X, y, titlePaint)
        y += 14f
        canvas.drawText("Tanggal Cetak: $todayStr  •  Total Data: ${dataRows.size} baris", MARGIN_X, y, metaPaint)
        y += 16f

        // --- 3. TABEL DATA ---
        y = drawTableHeader(canvas, y)
        val rowHeight = 22f

        for ((index, row) in dataRows.withIndex()) {
            if (y + rowHeight > MAX_BODY_Y) {
                drawFooter(canvas, pageNumber)
                pdfDocument.finishPage(page)

                pageNumber++
                page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                canvas = page.canvas
                y = 40f
                y = drawTableHeader(canvas, y)
            }

            if (index % 2 == 1) {
                canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowHeight, zebraPaint)
            }

            var x = MARGIN_X + 8f
            for (i in row.indices) {
                val maxTextW = colWidths.getOrElse(i) { 80f } - 12f
                val safeText = TextUtils.ellipsize(row[i], rowTextPaint, maxTextW, TextUtils.TruncateAt.END).toString()
                canvas.drawText(safeText, x, y + 14.5f, rowTextPaint)
                x += colWidths.getOrElse(i) { 80f }
            }

            y += rowHeight
            canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, linePaint)
        }

        // --- 4. BLOK TANDA TANGAN ---
        if (y + 140f > MAX_BODY_Y) {
            drawFooter(canvas, pageNumber)
            pdfDocument.finishPage(page)

            pageNumber++
            page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = 50f
        } else {
            y += 42f
        }

        val sigX = 345f
        canvas.drawText("Pekanbaru, $todayStr", sigX, y, rowTextPaint)
        y += 14f
        canvas.drawText("Disahkan Oleh,", sigX, y, rowTextPaint)
        y += 14f
        canvas.drawText("Pengurus KUD SEMAWIT", sigX, y, headerTextPaint)

        y += 52f
        canvas.drawLine(sigX, y + 4f, sigX + 165f, y + 4f, linePaint)
        canvas.drawText("( Bpk. H. Ahmad Fauzi, S.E. )", sigX, y, rowTextPaint)
        y += 13f
        canvas.drawText("Manajer Operasional & Kemitraan", sigX, y, subBrandPaint)

        drawFooter(canvas, pageNumber)
        pdfDocument.finishPage(page)

        // --- 5. SIMPAN & BAGIKAN ---
        try {
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) exportDir.mkdirs()

            val file = File(exportDir, "$fileName.pdf")
            FileOutputStream(file).use { fos ->
                pdfDocument.writeTo(fos)
            }
            sharePdfFile(context, file)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            pdfDocument.close()
        }
    }

    private fun sharePdfFile(context: Context, file: File) {
        val contentUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, "Laporan Resmi KUD SEMAWIT")
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Bagikan Laporan PDF via"))
    }
}