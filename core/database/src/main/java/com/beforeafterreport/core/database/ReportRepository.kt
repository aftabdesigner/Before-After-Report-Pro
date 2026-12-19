package com.beforeafterreport.core.database

import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.dao.AnnotationDao
import com.beforeafterreport.core.database.dao.CompanyProfileDao
import com.beforeafterreport.core.database.dao.PhotoPairDao
import com.beforeafterreport.core.database.dao.ReportDao
import com.beforeafterreport.core.database.dao.TradeTemplateDao
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.database.entity.AnnotationEntity
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.database.entity.TradeTemplateEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val reportDao: ReportDao,
    private val photoPairDao: PhotoPairDao,
    private val annotationDao: AnnotationDao,
    private val tradeTemplateDao: TradeTemplateDao,
    private val companyProfileDao: CompanyProfileDao,
    private val preferences: AppPreferences,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    fun observeReports(): Flow<List<ReportEntity>> = reportDao.observeAll()
    fun searchReports(query: String): Flow<List<ReportEntity>> =
        if (query.isBlank()) reportDao.observeAll() else reportDao.search(query.trim())

    fun observeReport(id: Long): Flow<ReportEntity?> = reportDao.observeById(id)
    fun observePairs(reportId: Long): Flow<List<PhotoPairEntity>> = photoPairDao.observeForReport(reportId)
    fun observeTemplates(): Flow<List<TradeTemplateEntity>> = tradeTemplateDao.observeAll()
    fun observeCompany(): Flow<CompanyProfileEntity?> = companyProfileDao.observe()
    fun observeFreeReportsUsed(): Flow<Int> = preferences.freeReportsUsed
    fun observeAnnotations(pairId: Long): Flow<List<AnnotationEntity>> = annotationDao.observeForPair(pairId)

    suspend fun getReport(id: Long): ReportEntity? = withContext(io) { reportDao.getById(id) }
    suspend fun getPairs(reportId: Long): List<PhotoPairEntity> = withContext(io) { photoPairDao.getForReport(reportId) }
    suspend fun getPair(id: Long): PhotoPairEntity? = withContext(io) { photoPairDao.getById(id) }
    suspend fun getCompany(): CompanyProfileEntity? = withContext(io) { companyProfileDao.get() }
    suspend fun getTemplates(): List<TradeTemplateEntity> = withContext(io) { tradeTemplateDao.getAll() }
    suspend fun reportCount(): Int = withContext(io) { reportDao.count() }
    suspend fun pairCount(reportId: Long): Int = withContext(io) { photoPairDao.countForReport(reportId) }
    suspend fun annotationsForReport(reportId: Long): List<AnnotationEntity> =
        withContext(io) { annotationDao.getForReport(reportId) }

    suspend fun annotationsForPairSide(pairId: Long, side: String): List<AnnotationEntity> =
        withContext(io) { annotationDao.getForPairSide(pairId, side) }

    suspend fun createReport(
        title: String,
        tradeTemplateId: Long?,
        tradeName: String,
    ): Long = withContext(io) {
        val now = System.currentTimeMillis()
        val id = reportDao.insert(
            ReportEntity(
                title = title.ifBlank { "Untitled report" },
                clientName = "",
                clientAddress = "",
                notes = "",
                tradeTemplateId = tradeTemplateId,
                tradeName = tradeName,
                status = ReportStatus.DRAFT,
                createdAt = now,
                updatedAt = now,
                technicianName = "",
                clientSignaturePath = null,
                technicianSignaturePath = null,
            ),
        )
        photoPairDao.insert(
            PhotoPairEntity(
                reportId = id,
                sortOrder = 0,
                beforePhotoPath = null,
                afterPhotoPath = null,
                beforeCaption = "Before",
                afterCaption = "After",
                capturedAt = null,
                latitude = null,
                longitude = null,
            ),
        )
        preferences.incrementFreeReportsUsed()
        id
    }

    suspend fun updateReport(entity: ReportEntity) = withContext(io) {
        reportDao.update(entity.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteReport(id: Long) = withContext(io) { reportDao.delete(id) }

    suspend fun addPair(reportId: Long): Long = withContext(io) {
        val next = photoPairDao.countForReport(reportId)
        photoPairDao.insert(
            PhotoPairEntity(
                reportId = reportId,
                sortOrder = next,
                beforePhotoPath = null,
                afterPhotoPath = null,
                beforeCaption = "Before",
                afterCaption = "After",
                capturedAt = null,
                latitude = null,
                longitude = null,
            ),
        )
    }

    suspend fun updatePair(entity: PhotoPairEntity) = withContext(io) { photoPairDao.update(entity) }

    suspend fun deletePair(id: Long) = withContext(io) { photoPairDao.delete(id) }

    suspend fun reorderPairs(reportId: Long, orderedIds: List<Long>) = withContext(io) {
        val pairs = photoPairDao.getForReport(reportId).associateBy { it.id }
        orderedIds.forEachIndexed { index, id ->
            val pair = pairs[id] ?: return@forEachIndexed
            photoPairDao.update(pair.copy(sortOrder = index))
        }
    }

    suspend fun replaceAnnotations(pairId: Long, side: String, payloads: List<String>) = withContext(io) {
        annotationDao.deleteForPairSide(pairId, side)
        val now = System.currentTimeMillis()
        payloads.forEach { json ->
            annotationDao.insert(
                AnnotationEntity(
                    photoPairId = pairId,
                    photoSide = side,
                    payloadJson = json,
                    createdAt = now,
                ),
            )
        }
    }

    suspend fun saveCompany(entity: CompanyProfileEntity) = withContext(io) {
        companyProfileDao.upsert(entity)
        preferences.setTimestampWatermarkDefault(entity.defaultTimestampWatermark)
        preferences.setGpsWatermarkDefault(entity.defaultGpsWatermark)
    }

    suspend fun addCustomTemplate(name: String, description: String): Long = withContext(io) {
        val order = tradeTemplateDao.count()
        tradeTemplateDao.insert(
            TradeTemplateEntity(
                name = name,
                description = description,
                isStarter = false,
                isCustom = true,
                isFree = false,
                sortOrder = order,
            ),
        )
    }

    suspend fun deleteCustomTemplate(id: Long) = withContext(io) { tradeTemplateDao.deleteCustom(id) }
}

object ReportStatus {
    const val DRAFT = "DRAFT"
    const val COMPLETE = "COMPLETE"
}

object PhotoSide {
    const val BEFORE = "BEFORE"
    const val AFTER = "AFTER"
}
