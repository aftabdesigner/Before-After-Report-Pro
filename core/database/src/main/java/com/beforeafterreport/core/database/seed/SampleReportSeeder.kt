package com.beforeafterreport.core.database.seed

import android.content.Context
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.ReportStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleReportSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ReportRepository,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    suspend fun seedIfNeeded() = withContext(io) {
        val existing = repository.getAllReports().filter { it.isSample }
        if (existing.isEmpty()) {
            seedOne("Driveway restoration", "Sample client", "Pressure washing", "Driveway", "photo_driveway_before.webp", "photo_driveway_after.webp")
            seedOne("Exterior detailing", "Sample client", "Auto detailing", "Exterior", "photo_detailing_before.webp", "photo_detailing_after.webp")
            seedOne("Garden maintenance", "Sample client", "Landscaping", "Front yard", "photo_garden_before.webp", "photo_garden_after.webp")
        } else {
            existing.forEach { report ->
                val pair = repository.getPairs(report.id).firstOrNull() ?: return@forEach
                val assets = assetsFor(report.title)
                val before = copyAsset(assets.first, "sample_${report.id}_before.webp")
                val after = copyAsset(assets.second, "sample_${report.id}_after.webp")
                repository.updatePair(
                    pair.copy(
                        beforePhotoPath = before,
                        afterPhotoPath = after,
                        beforeOriginalPath = before,
                        afterOriginalPath = after,
                        usesSamplePhotos = true,
                    ),
                )
            }
        }
    }

    private suspend fun seedOne(
        title: String,
        client: String,
        trade: String,
        area: String,
        beforeAsset: String,
        afterAsset: String,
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
        val before = copyAsset(beforeAsset, "sample_${id}_before.webp")
        val after = copyAsset(afterAsset, "sample_${id}_after.webp")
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

    private fun copyAsset(assetName: String, destName: String): String {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, destName)
        context.assets.open("v3_photos/$assetName").use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        return file.absolutePath
    }

    companion object {
        fun assetsFor(title: String): Pair<String, String> = when {
            title.contains("detail", ignoreCase = true) ->
                "photo_detailing_before.webp" to "photo_detailing_after.webp"
            title.contains("garden", ignoreCase = true) ->
                "photo_garden_before.webp" to "photo_garden_after.webp"
            else -> "photo_driveway_before.webp" to "photo_driveway_after.webp"
        }
    }
}
