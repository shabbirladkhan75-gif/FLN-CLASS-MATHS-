package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.domain.model.NumeralMode
import com.example.domain.model.WeeklyWorksheet
import com.example.domain.model.withNumeralMode
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PdfWorksheetExporter {

    private const val PAGE_WIDTH = 595 // A4 width in pt
    private const val PAGE_HEIGHT = 842 // A4 height in pt
    private const val MARGIN = 36f

    fun generateWorksheetPdf(
        context: Context,
        worksheet: WeeklyWorksheet,
        numeralMode: NumeralMode,
        includeAnswerKey: Boolean
    ): File {
        val dir = File(context.cacheDir, "worksheets").apply { mkdirs() }
        val fileName = "FLN_Maths_Grade${worksheet.grade.number}_Week${worksheet.weekNumber}.pdf"
        val outFile = File(dir, fileName)

        val document = PdfDocument()
        val urduTypeface: Typeface = ResourcesCompat.getFont(context, R.font.noto_naskh_arabic)
            ?: Typeface.DEFAULT

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(urduTypeface, Typeface.BOLD)
            color = Color.WHITE
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = urduTypeface
            color = Color.rgb(220, 248, 240)
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(urduTypeface, Typeface.BOLD)
            color = Color.rgb(14, 107, 88)
            textSize = 12f
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = urduTypeface
            color = Color.rgb(24, 42, 38)
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
        }
        val exprPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(urduTypeface, Typeface.BOLD)
            color = Color.rgb(180, 83, 9)
            textSize = 9.5f
            textAlign = Paint.Align.LEFT
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = urduTypeface
            color = Color.rgb(55, 75, 70)
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = urduTypeface
            color = Color.rgb(115, 134, 129)
            textSize = 8f
            textAlign = Paint.Align.CENTER
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(215, 224, 220)
            strokeWidth = 0.8f
        }

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        fun drawFooter(c: Canvas, pNum: Int) {
            c.drawLine(MARGIN, PAGE_HEIGHT - 32f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 32f, linePaint)
            c.drawText(
                "SHABBIR KHAN – FLN MATHS LEARNING CENTRE  |  صفحہ ${pNum.toString().withNumeralMode(numeralMode)}",
                PAGE_WIDTH / 2f,
                PAGE_HEIGHT - 17f,
                footerPaint
            )
        }

        fun startNewPage() {
            drawFooter(canvas, pageNum)
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            y = MARGIN + 10f
        }

        // Header banner on page 1
        fillPaint.color = Color.rgb(14, 107, 88)
        canvas.drawRoundRect(
            RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 66f),
            12f,
            12f,
            fillPaint
        )
        canvas.drawText(
            "SHABBIR KHAN – FLN MATHS LEARNING CENTRE",
            PAGE_WIDTH / 2f,
            y + 27f,
            titlePaint
        )
        canvas.drawText(
            worksheet.titleUrdu.withNumeralMode(numeralMode) + "  •  کل سوالات: ${worksheet.totalQuestions.toString().withNumeralMode(numeralMode)}",
            PAGE_WIDTH / 2f,
            y + 49f,
            subtitlePaint
        )
        y += 80f

        // Student info line
        fillPaint.color = Color.rgb(245, 241, 233)
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f), 6f, 6f, fillPaint)
        canvas.drawText(
            "نام طالب علم: ________________    رول نمبر: ________    تاریخ: ____________    نمبر: ____",
            PAGE_WIDTH - MARGIN - 12f,
            y + 18f,
            metaPaint
        )
        y += 42f

        worksheet.sections.forEach { section ->
            if (y > PAGE_HEIGHT - 110f) {
                startNewPage()
            }
            fillPaint.color = Color.rgb(225, 245, 238)
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 22f), 5f, 5f, fillPaint)
            canvas.drawText(
                section.titleUrdu.withNumeralMode(numeralMode),
                PAGE_WIDTH - MARGIN - 8f,
                y + 15f,
                sectionPaint
            )
            y += 30f

            section.questions.forEachIndexed { idx, q ->
                if (y > PAGE_HEIGHT - 60f) {
                    startNewPage()
                }
                val numLabel = "${(idx + 1).toString().withNumeralMode(numeralMode)}) "
                val prompt = (numLabel + q.promptUrdu).withNumeralMode(numeralMode)
                val trimmedPrompt = if (prompt.length > 68) prompt.take(66) + "…" else prompt
                canvas.drawText(trimmedPrompt, PAGE_WIDTH - MARGIN - 4f, y + 10f, bodyPaint)
                q.expression?.let { expr ->
                    canvas.drawText(expr.withNumeralMode(numeralMode), MARGIN + 6f, y + 10f, exprPaint)
                }
                y += 16f
                if (includeAnswerKey) {
                    val ansLine = "جواب: ___________________"
                    canvas.drawText(ansLine, PAGE_WIDTH - MARGIN - 18f, y + 6f, metaPaint)
                    y += 12f
                }
                canvas.drawLine(MARGIN, y + 1f, PAGE_WIDTH - MARGIN, y + 1f, linePaint)
                y += 6f
            }
            y += 6f
        }

        if (includeAnswerKey) {
            startNewPage()
            fillPaint.color = Color.rgb(217, 138, 28)
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f), 8f, 8f, fillPaint)
            canvas.drawText(
                "جوابی کلید (Answer Key) — ${worksheet.titleUrdu.withNumeralMode(numeralMode)}",
                PAGE_WIDTH / 2f,
                y + 19f,
                titlePaint.apply { textSize = 12f }
            )
            y += 40f

            worksheet.sections.forEach { section ->
                if (y > PAGE_HEIGHT - 80f) startNewPage()
                canvas.drawText(
                    section.titleUrdu.withNumeralMode(numeralMode),
                    PAGE_WIDTH - MARGIN - 4f,
                    y + 10f,
                    sectionPaint
                )
                y += 18f
                val summary = section.questions.mapIndexed { idx, q ->
                    "${idx + 1}) ${q.correctAnswer}"
                }.joinToString("   |   ").withNumeralMode(numeralMode)

                val chunkSize = 70
                var start = 0
                while (start < summary.length) {
                    if (y > PAGE_HEIGHT - 50f) startNewPage()
                    val end = (start + chunkSize).coerceAtMost(summary.length)
                    canvas.drawText(summary.substring(start, end), PAGE_WIDTH - MARGIN - 6f, y + 9f, bodyPaint)
                    y += 15f
                    start = end
                }
                y += 6f
            }
        }

        drawFooter(canvas, pageNum)
        document.finishPage(page)

        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        return outFile
    }

    fun sharePdf(context: Context, pdfFile: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "ورک شیٹ PDF شیئر کریں"))
    }

    fun printPdf(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }
}
