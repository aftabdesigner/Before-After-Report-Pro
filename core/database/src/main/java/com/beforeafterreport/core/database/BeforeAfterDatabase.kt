package com.beforeafterreport.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.beforeafterreport.core.database.dao.AnnotationDao
import com.beforeafterreport.core.database.dao.CompanyProfileDao
import com.beforeafterreport.core.database.dao.PhotoPairDao
import com.beforeafterreport.core.database.dao.ReportDao
import com.beforeafterreport.core.database.dao.TradeTemplateDao
import com.beforeafterreport.core.database.entity.AnnotationEntity
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.database.entity.TradeTemplateEntity

@Database(
    entities = [
        ReportEntity::class,
        PhotoPairEntity::class,
        AnnotationEntity::class,
        TradeTemplateEntity::class,
        CompanyProfileEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class BeforeAfterDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
    abstract fun photoPairDao(): PhotoPairDao
    abstract fun annotationDao(): AnnotationDao
    abstract fun tradeTemplateDao(): TradeTemplateDao
    abstract fun companyProfileDao(): CompanyProfileDao

    companion object {
        const val NAME = "before_after_report.db"
    }
}
