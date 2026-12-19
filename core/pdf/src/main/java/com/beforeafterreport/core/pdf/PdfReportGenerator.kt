package com.beforeafterreport.core.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import com.beforeafterreport.core.common.bitmap.BitmapDecodeHelper
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.common.format.DateCoordinateFormatter
import com.beforeafterreport.core.database.PhotoSide
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.entity.AnnotationEntity
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.pdf.layout.PdfLayoutMath
import com.beforeafterreport.core.pdf.layout.PdfRect
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

data class PdfExportRequest(
    val reportId: Long,
    val isPro: Boolean,
    val sideBySide: Boolean = true,
)

@Singleton
class PdfReportGenerator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ReportRepository,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    suspend fun generate(request: PdfExportRequest): File? = withContext(io) {
        val report = repository.getReport(request.reportId) ?: return@withContext null
        val pairs = repository.getPairs(request.reportId)
        val annotations = repository.annotationsForReport(request.reportId)
        val company = repository.getCompany()
        try {
            val document = PdfDocument()
            var pageNumber = 1
            var page = startPage(document, pageNumber)
            var canvas = page.canvas
            var y = drawHeader(canvas, report, company, request.isPro)
            val showFooter = !request.isPro
            val bottomLimit = PdfLayoutMath.signatureBlockTop(showFooter) - 12f

            pairs.forEach { pair ->
                val blockHeight = PdfLayoutMath.pairBlockHeight(request.sideBySide, photoHeight(request.sideBySide))
                if (y + blockHeight > bottomLimit) {
                    drawFooter(canvas, request.isPro, pageNumber)
                    document.finishPage(page)
                    pageNumber += 1
                    page = startPage(document, pageNumber)
                    canvas = page.canvas
                    y = drawHeader(canvas, report, company, request.isPro)
                }
                y = drawPair(canvas, pair, annotations, request.sideBySide, y)
            }

            drawSignatures(canvas, report, showFooter)
            drawFooter(canvas, request.isPro, pageNumber)
            document.finishPage(page)

            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val outFile = File(dir, "report_${report.id}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { document.writeTo(it) }
            document.close()
            outFile
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun startPage(document: PdfDocument, pageNumber: Int): PdfDocument.Page {
        val info = PdfDocument.PageInfo.Builder(
            PdfLayoutMath.PAGE_WIDTH.toInt(),
            PdfLayoutMath.PAGE_HEIGHT.toInt(),
            pageNumber,
        ).create()
        return document.startPage(info)
    }

    private fun photoHeight(sideBySide: Boolean): Float = if (sideBySide) 168f else 150f

    private fun drawHeader(
        canvas: Canvas,
        report: ReportEntity,
        company: CompanyProfileEntity?,
        isPro: Boolean,
    ): Float {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 31, 58)
            textSize = 16f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 10f
        }
        var textLeft = PdfLayoutMath.MARGIN
        if (isPro && !company?.logoPath.isNullOrBlank()) {
            val logo = BitmapDecodeHelper.decodePreview(company?.logoPath.orEmpty())
            if (logo != null) {
                val fitted = PdfLayoutMath.fitInside(logo.width.toFloat(), logo.height.toFloat(), 48f, 48f)
                canvas.drawBitmap(
                    logo,
                    null,
                    RectF(
                        PdfLayoutMath.MARGIN,
                        PdfLayoutMath.MARGIN,
                        PdfLayoutMath.MARGIN + fitted.width,
                        PdfLayoutMath.MARGIN + fitted.height,
                    ),
                    null,
                )
                BitmapDecodeHelper.recycleQuietly(logo)
                textLeft += 56f
            }
        }
        val companyName = company?.companyName?.ifBlank { "Before & After Report Pro" }
            ?: "Before & After Report Pro"
        canvas.drawText(companyName, textLeft, PdfLayoutMath.MARGIN + 16f, titlePaint)
        val contact = listOfNotNull(
            company?.phone?.takeIf { it.isNotBlank() },
            company?.email?.takeIf { it.isNotBlank() },
            company?.address?.takeIf { it.isNotBlank() },
        ).joinToString("  ·  ")
        if (contact.isNotBlank()) {
            canvas.drawText(contact, textLeft, PdfLayoutMath.MARGIN + 32f, bodyPaint)
        }
        canvas.drawText(report.title, PdfLayoutMath.MARGIN, PdfLayoutMath.MARGIN + 54f, titlePaint)
        val meta = listOf(
            report.clientName.ifBlank { "Client" },
            report.clientAddress,
            DateCoordinateFormatter.formatReportDate(report.createdAt),
            report.tradeName,
        ).filter { it.isNotBlank() }.joinToString("  ·  ")
        canvas.drawText(meta, PdfLayoutMath.MARGIN, PdfLayoutMath.MARGIN + 70f, bodyPaint)
        canvas.drawLine(
            PdfLayoutMath.MARGIN,
            PdfLayoutMath.MARGIN + 80f,
            PdfLayoutMath.PAGE_WIDTH - PdfLayoutMath.MARGIN,
            PdfLayoutMath.MARGIN + 80f,
            Paint().apply { color = Color.LTGRAY },
        )
        return PdfLayoutMath.contentTop()
    }

    private fun drawPair(
        canvas: Canvas,
        pair: PhotoPairEntity,
        annotations: List<AnnotationEntity>,
        sideBySide: Boolean,
        top: Float,
    ): Float {
        val height = photoHeight(sideBySide)
        val (beforeRect, afterRect) = if (sideBySide) {
            PdfLayoutMath.sideBySidePhotoRects(top, height)
        } else {
            PdfLayoutMath.stackedPhotoRects(top, height)
        }
        drawPhoto(canvas, pair.beforePhotoPath, beforeRect, pair.beforeCaption.ifBlank { "Before" })
        drawPhoto(canvas, pair.afterPhotoPath, afterRect, pair.afterCaption.ifBlank { "After" })
        drawAnnotations(canvas, annotations.filter { it.photoPairId == pair.id && it.photoSide == PhotoSide.BEFORE }, beforeRect)
        drawAnnotations(canvas, annotations.filter { it.photoPairId == pair.id && it.photoSide == PhotoSide.AFTER }, afterRect)
        return if (sideBySide) {
            afterRect.bottom + PdfLayoutMath.CAPTION_HEIGHT + PdfLayoutMath.PAIR_GAP
        } else {
            afterRect.bottom + PdfLayoutMath.CAPTION_HEIGHT + PdfLayoutMath.PAIR_GAP
        }
    }

    private fun drawPhoto(canvas: Canvas, path: String?, rect: PdfRect, caption: String) {
        val frame = RectF(rect.left, rect.top, rect.right, rect.bottom)
        val border = Paint().apply {
            color = Color.LTGRAY
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRect(frame, border)
        if (!path.isNullOrBlank()) {
            val bitmap = BitmapDecodeHelper.decodeForPdf(path)
            if (bitmap != null) {
                val fitted = PdfLayoutMath.fitInside(
                    bitmap.width.toFloat(),
                    bitmap.height.toFloat(),
                    rect.width,
                    rect.height,
                )
                val left = rect.left + (rect.width - fitted.width) / 2f
                val top = rect.top + (rect.height - fitted.height) / 2f
                canvas.drawBitmap(
                    bitmap,
                    null,
                    RectF(left, top, left + fitted.width, top + fitted.height),
                    null,
                )
                BitmapDecodeHelper.recycleQuietly(bitmap)
            }
        } else {
            val missing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.GRAY
                textSize = 11f
            }
            canvas.drawText("Photo not captured", rect.left + 8f, rect.top + 20f, missing)
        }
        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 10f
        }
        canvas.drawText(caption, rect.left, rect.bottom + 14f, captionPaint)
    }

    private fun drawAnnotations(canvas: Canvas, annotations: List<AnnotationEntity>, rect: PdfRect) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.RED
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.RED
            textSize = 10f
        }
        annotations.forEach { entity ->
            try {
                val obj = JSONObject(entity.payloadJson)
                val type = obj.optString("type")
                val color = obj.optInt("colorArgb", Color.RED)
                paint.color = color
                textPaint.color = color
                val points = obj.optJSONArray("points") ?: JSONArray()
                fun px(index: Int): Pair<Float, Float>? {
                    if (index >= points.length()) return null
                    val p = points.optJSONObject(index) ?: return null
                    val x = rect.left + p.optDouble("x").toFloat() * rect.width
                    val y = rect.top + p.optDouble("y").toFloat() * rect.height
                    return x to y
                }
                when (type) {
                    "ARROW" -> {
                        val start = px(0) ?: return@forEach
                        val end = px(1) ?: return@forEach
                        canvas.drawLine(start.first, start.second, end.first, end.second, paint)
                    }
                    "CIRCLE" -> {
                        val start = px(0) ?: return@forEach
                        val end = px(1) ?: start
                        val cx = (start.first + end.first) / 2f
                        val cy = (start.second + end.second) / 2f
                        val rx = kotlin.math.abs(end.first - start.first) / 2f
                        val ry = kotlin.math.abs(end.second - start.second) / 2f
                        canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), paint)
                    }
                    "HIGHLIGHT" -> {
                        paint.strokeWidth = 6f
                        paint.alpha = 140
                        for (i in 1 until points.length()) {
                            val a = px(i - 1) ?: continue
                            val b = px(i) ?: continue
                            canvas.drawLine(a.first, a.second, b.first, b.second, paint)
                        }
                        paint.strokeWidth = 2.5f
                        paint.alpha = 255
                    }
                    "TEXT" -> {
                        val start = px(0) ?: return@forEach
                        canvas.drawText(obj.optString("text"), start.first, start.second, textPaint)
                    }
                }
            } catch (_: Exception) {
                // Skip a corrupt annotation rather than failing the whole PDF.
            }
        }
    }

    private fun drawSignatures(canvas: Canvas, report: ReportEntity, showFooter: Boolean) {
        val top = PdfLayoutMath.signatureBlockTop(showFooter)
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 10f
        }
        canvas.drawText("Client signature", PdfLayoutMath.MARGIN, top, label)
        canvas.drawText("Technician signature", PdfLayoutMath.PAGE_WIDTH / 2f + 8f, top, label)
        drawSignatureImage(canvas, report.clientSignaturePath, PdfLayoutMath.MARGIN, top + 8f)
        drawSignatureImage(canvas, report.technicianSignaturePath, PdfLayoutMath.PAGE_WIDTH / 2f + 8f, top + 8f)
        if (report.technicianName.isNotBlank()) {
            canvas.drawText(report.technicianName, PdfLayoutMath.PAGE_WIDTH / 2f + 8f, top + 78f, label)
        }
    }

    private fun drawSignatureImage(canvas: Canvas, path: String?, left: Float, top: Float) {
        val rect = RectF(left, top, left + 200f, top + 60f)
        canvas.drawRect(rect, Paint().apply {
            color = Color.LTGRAY
            style = Paint.Style.STROKE
        })
        if (path.isNullOrBlank()) return
        val bitmap: Bitmap = BitmapDecodeHelper.decodePreview(path) ?: return
        canvas.drawBitmap(bitmap, null, rect, null)
        BitmapDecodeHelper.recycleQuietly(bitmap)
    }

    private fun drawFooter(canvas: Canvas, isPro: Boolean, pageNumber: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 9f
        }
        val y = PdfLayoutMath.PAGE_HEIGHT - 18f
        canvas.drawText("Page $pageNumber", PdfLayoutMath.MARGIN, y, paint)
        if (!isPro) {
            canvas.drawText(
                "Created with Before & After Report Pro",
                PdfLayoutMath.PAGE_WIDTH / 2f - 70f,
                y,
                paint,
            )
        }
    }
}
