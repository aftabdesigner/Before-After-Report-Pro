package com.beforeafterreport.core.database.backup

import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val app: String,
    val version: Int = 1,
    val company: BackupCompany? = null,
    val reports: List<BackupReport> = emptyList(),
)

@Serializable
data class BackupCompany(
    val companyName: String = "",
    val logoPath: String? = null,
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val defaultTimestampWatermark: Boolean = true,
    val defaultGpsWatermark: Boolean = false,
)

@Serializable
data class BackupReport(
    val id: Long,
    val title: String,
    val clientName: String = "",
    val clientAddress: String = "",
    val notes: String = "",
    val tradeTemplateId: Long? = null,
    val tradeName: String = "",
    val status: String = "DRAFT",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val technicianName: String = "",
    val clientSignaturePath: String? = null,
    val technicianSignaturePath: String? = null,
    val referenceNumber: String = "",
    val jobDate: Long = 0L,
    val isSample: Boolean = false,
    val usesSamplePhotos: Boolean = false,
    val checklistJson: String = "[]",
    val signedAt: Long? = null,
    val signedName: String = "",
    val pairs: List<BackupPair> = emptyList(),
)

@Serializable
data class BackupPair(
    val sortOrder: Int = 0,
    val beforePhotoPath: String? = null,
    val afterPhotoPath: String? = null,
    val beforeCaption: String = "Before",
    val afterCaption: String = "After",
    val capturedAt: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val areaLabel: String = "",
    val caption: String = "",
    val beforeOriginalPath: String? = null,
    val afterOriginalPath: String? = null,
    val usesSamplePhotos: Boolean = false,
)

object BackupCodec {
    const val APP_NAME = "PDF Work Report"
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encode(
        reports: List<ReportEntity>,
        pairsByReport: Map<Long, List<PhotoPairEntity>>,
        company: CompanyProfileEntity?,
    ): String {
        val payload = BackupPayload(
            app = APP_NAME,
            version = 1,
            company = company?.let {
                BackupCompany(
                    companyName = it.companyName,
                    logoPath = it.logoPath,
                    phone = it.phone,
                    email = it.email,
                    address = it.address,
                    defaultTimestampWatermark = it.defaultTimestampWatermark,
                    defaultGpsWatermark = it.defaultGpsWatermark,
                )
            },
            reports = reports.map { report ->
                BackupReport(
                    id = report.id,
                    title = report.title,
                    clientName = report.clientName,
                    clientAddress = report.clientAddress,
                    notes = report.notes,
                    tradeTemplateId = report.tradeTemplateId,
                    tradeName = report.tradeName,
                    status = report.status,
                    createdAt = report.createdAt,
                    updatedAt = report.updatedAt,
                    technicianName = report.technicianName,
                    clientSignaturePath = report.clientSignaturePath,
                    technicianSignaturePath = report.technicianSignaturePath,
                    referenceNumber = report.referenceNumber,
                    jobDate = report.jobDate,
                    isSample = report.isSample,
                    usesSamplePhotos = report.usesSamplePhotos,
                    checklistJson = report.checklistJson,
                    signedAt = report.signedAt,
                    signedName = report.signedName,
                    pairs = pairsByReport[report.id].orEmpty().map { pair ->
                        BackupPair(
                            sortOrder = pair.sortOrder,
                            beforePhotoPath = pair.beforePhotoPath,
                            afterPhotoPath = pair.afterPhotoPath,
                            beforeCaption = pair.beforeCaption,
                            afterCaption = pair.afterCaption,
                            capturedAt = pair.capturedAt,
                            latitude = pair.latitude,
                            longitude = pair.longitude,
                            areaLabel = pair.areaLabel,
                            caption = pair.caption,
                            beforeOriginalPath = pair.beforeOriginalPath,
                            afterOriginalPath = pair.afterOriginalPath,
                            usesSamplePhotos = pair.usesSamplePhotos,
                        )
                    },
                )
            },
        )
        return json.encodeToString(payload)
    }

    fun decode(raw: String): BackupPayload {
        val payload = json.decodeFromString(BackupPayload.serializer(), raw)
        require(payload.app == APP_NAME) { "Unexpected backup app ${payload.app}" }
        require(payload.version in 1..1) { "Unsupported backup version ${payload.version}" }
        require(payload.reports.size <= 500) { "Backup contains too many reports" }
        payload.reports.forEach { report ->
            require(report.title.length <= 200) { "Report title is too long" }
            require(report.pairs.size <= 12) { "A report cannot contain more than 12 pairs" }
        }
        return payload
    }

    fun toEntities(payload: BackupPayload): Triple<List<ReportEntity>, List<PhotoPairEntity>, CompanyProfileEntity?> {
        val reports = payload.reports.map { report ->
            ReportEntity(
                id = report.id,
                title = report.title.ifBlank { "Untitled report" },
                clientName = report.clientName,
                clientAddress = report.clientAddress,
                notes = report.notes,
                tradeTemplateId = report.tradeTemplateId,
                tradeName = report.tradeName,
                status = report.status,
                createdAt = report.createdAt,
                updatedAt = report.updatedAt,
                technicianName = report.technicianName,
                clientSignaturePath = report.clientSignaturePath,
                technicianSignaturePath = report.technicianSignaturePath,
                referenceNumber = report.referenceNumber,
                jobDate = report.jobDate,
                isSample = report.isSample,
                usesSamplePhotos = report.usesSamplePhotos,
                checklistJson = report.checklistJson,
                signedAt = report.signedAt,
                signedName = report.signedName,
            )
        }
        val pairs = payload.reports.flatMap { report ->
            report.pairs.map { pair ->
                PhotoPairEntity(
                    reportId = report.id,
                    sortOrder = pair.sortOrder,
                    beforePhotoPath = pair.beforePhotoPath,
                    afterPhotoPath = pair.afterPhotoPath,
                    beforeCaption = pair.beforeCaption,
                    afterCaption = pair.afterCaption,
                    capturedAt = pair.capturedAt,
                    latitude = pair.latitude,
                    longitude = pair.longitude,
                    areaLabel = pair.areaLabel,
                    caption = pair.caption,
                    beforeOriginalPath = pair.beforeOriginalPath,
                    afterOriginalPath = pair.afterOriginalPath,
                    usesSamplePhotos = pair.usesSamplePhotos,
                )
            }
        }
        val company = payload.company?.let {
            CompanyProfileEntity(
                companyName = it.companyName,
                logoPath = it.logoPath,
                phone = it.phone,
                email = it.email,
                address = it.address,
                defaultTimestampWatermark = it.defaultTimestampWatermark,
                defaultGpsWatermark = it.defaultGpsWatermark,
            )
        }
        return Triple(reports, pairs, company)
    }
}
