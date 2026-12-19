package com.beforeafterreport.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val clientName: String,
    val clientAddress: String,
    val notes: String,
    val tradeTemplateId: Long?,
    val tradeName: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val technicianName: String,
    val clientSignaturePath: String?,
    val technicianSignaturePath: String?,
)

@Entity(
    tableName = "photo_pairs",
    foreignKeys = [
        ForeignKey(
            entity = ReportEntity::class,
            parentColumns = ["id"],
            childColumns = ["reportId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("reportId")],
)
data class PhotoPairEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    val sortOrder: Int,
    val beforePhotoPath: String?,
    val afterPhotoPath: String?,
    val beforeCaption: String,
    val afterCaption: String,
    val capturedAt: Long?,
    val latitude: Double?,
    val longitude: Double?,
)

@Entity(
    tableName = "annotations",
    foreignKeys = [
        ForeignKey(
            entity = PhotoPairEntity::class,
            parentColumns = ["id"],
            childColumns = ["photoPairId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("photoPairId")],
)
data class AnnotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoPairId: Long,
    val photoSide: String,
    val payloadJson: String,
    val createdAt: Long,
)

@Entity(tableName = "trade_templates")
data class TradeTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val isStarter: Boolean,
    val isCustom: Boolean,
    val isFree: Boolean,
    val sortOrder: Int,
)

@Entity(tableName = "company_profile")
data class CompanyProfileEntity(
    @PrimaryKey val id: Int = 1,
    val companyName: String,
    val logoPath: String?,
    val phone: String,
    val email: String,
    val address: String,
    val defaultTimestampWatermark: Boolean,
    val defaultGpsWatermark: Boolean,
)
