package com.beforeafterreport.core.database.seed

import com.beforeafterreport.core.database.dao.CompanyProfileDao
import com.beforeafterreport.core.database.dao.TradeTemplateDao
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.TradeTemplateEntity
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TradeTemplateSeeder @Inject constructor(
    private val tradeTemplateDao: TradeTemplateDao,
    private val companyProfileDao: CompanyProfileDao,
    private val preferences: AppPreferences,
) {
    suspend fun seedIfNeeded() {
        if (tradeTemplateDao.count() == 0) {
            tradeTemplateDao.insertAll(STARTER_TEMPLATES)
        }
        if (companyProfileDao.get() == null) {
            companyProfileDao.upsert(
                CompanyProfileEntity(
                    companyName = "",
                    logoPath = null,
                    phone = "",
                    email = "",
                    address = "",
                    defaultTimestampWatermark = true,
                    defaultGpsWatermark = false,
                ),
            )
        }
        if (!preferences.templatesSeeded.first()) {
            preferences.setTemplatesSeeded(true)
        }
    }

    companion object {
        val STARTER_TEMPLATES: List<TradeTemplateEntity> = listOf(
            TradeTemplateEntity(
                name = "Pressure Washing",
                description = "Driveways, siding, decks, and concrete before/after pairs.",
                isStarter = true,
                isCustom = false,
                isFree = true,
                sortOrder = 0,
            ),
            TradeTemplateEntity(
                name = "Auto Detailing",
                description = "Interior and exterior vehicle detailing photo pairs.",
                isStarter = true,
                isCustom = false,
                isFree = true,
                sortOrder = 1,
            ),
            TradeTemplateEntity(
                name = "Cleaning Service",
                description = "Residential and commercial cleaning walkthroughs.",
                isStarter = true,
                isCustom = false,
                isFree = false,
                sortOrder = 2,
            ),
            TradeTemplateEntity(
                name = "Roofing & Gutter",
                description = "Roof, flashing, and gutter clean-out documentation.",
                isStarter = true,
                isCustom = false,
                isFree = false,
                sortOrder = 3,
            ),
            TradeTemplateEntity(
                name = "Landscaping",
                description = "Yard, bed, and hardscape transformation pairs.",
                isStarter = true,
                isCustom = false,
                isFree = false,
                sortOrder = 4,
            ),
            TradeTemplateEntity(
                name = "General / Handyman",
                description = "Catch-all template for mixed repair and install jobs.",
                isStarter = true,
                isCustom = false,
                isFree = true,
                sortOrder = 5,
            ),
        )
    }
}
