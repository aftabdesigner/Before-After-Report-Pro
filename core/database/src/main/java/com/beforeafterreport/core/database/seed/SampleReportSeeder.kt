package com.beforeafterreport.core.database.seed

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.ReportStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleReportSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ReportRepository,
) {
    suspend fun seedIfNeeded() {
        val existing = repository.getAllReports().any { it.isSample }
        if (existing) return
        seedOne("Driveway restoration", "Sample client", "Pressure washing", "Driveway", 0xFF6E7F78.toInt(), 0xFF1F6B4A.toInt())
        seedOne("Exterior detailing", "Sample client", "Auto detailing", "Exterior", 0xFF5C6B73.toInt(), 0xFF0B3431.toInt())
        seedOne("Garden maintenance", "Sample client", "Landscaping", "Front yard", 0xFF7A8450.toInt(), 0xFF2F6B3A.toInt())
    }

    private suspend fun seedOne(
        title: String,
        client: String,
        trade: String,
        area: String,
        beforeColor: Int,
        afterColor: Int,
    ) {
        val id = repository.createReport(title, null, trade, listOf(area), isSample = true)
        val report = repository.getReport(id) ?: return
        repository.updateReport(
            report.copy(
                clientName = client,
                clientAddress = "Saved on this device",
                status = ReportStatus.DRAFT,
                usesSamplePhotos = true,
                isSample = true,
            ),
        )
        val pair = repository.getPairs(id).firstOrNull() ?: return
        val before = writeSample("sample_${id}_before.jpg", beforeColor, "BEFORE")
        val after = writeSample("sample_${id}_after.jpg", afterColor, "AFTER")
        repository.updatePair(
            pair.copy(
                beforePhotoPath = before,
                afterPhotoPath = after,
                beforeOriginalPath = before,
                afterOriginalPath = after,
                usesSamplePhotos = true,
                areaLabel = area,
            ),
        )
    }

    private fun writeSample(name: String, color: Int, label: String): String {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, name)
        val bitmap = Bitmap.createBitmap(960, 720, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(color)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            textSize = 64f
        }
        canvas.drawText(label, 48f, 120f, paint)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        bitmap.recycle()
        return file.absolutePath
    }
}
