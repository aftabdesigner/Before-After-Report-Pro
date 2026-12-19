package com.beforeafterreport.core.database.di

import android.content.Context
import androidx.room.Room
import com.beforeafterreport.core.database.BeforeAfterDatabase
import com.beforeafterreport.core.database.dao.AnnotationDao
import com.beforeafterreport.core.database.dao.CompanyProfileDao
import com.beforeafterreport.core.database.dao.PhotoPairDao
import com.beforeafterreport.core.database.dao.ReportDao
import com.beforeafterreport.core.database.dao.TradeTemplateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BeforeAfterDatabase {
        return Room.databaseBuilder(context, BeforeAfterDatabase::class.java, BeforeAfterDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideReportDao(db: BeforeAfterDatabase): ReportDao = db.reportDao()
    @Provides fun providePhotoPairDao(db: BeforeAfterDatabase): PhotoPairDao = db.photoPairDao()
    @Provides fun provideAnnotationDao(db: BeforeAfterDatabase): AnnotationDao = db.annotationDao()
    @Provides fun provideTradeTemplateDao(db: BeforeAfterDatabase): TradeTemplateDao = db.tradeTemplateDao()
    @Provides fun provideCompanyProfileDao(db: BeforeAfterDatabase): CompanyProfileDao = db.companyProfileDao()
}
