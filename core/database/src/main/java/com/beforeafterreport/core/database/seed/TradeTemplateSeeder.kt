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
            kit(0, "Pressure washing", "Driveway, Walkway, Siding, Patio", listOf("Driveway", "Walkway", "Siding", "Patio"), listOf("Pre-treatment applied", "Surface rinsed", "Zero damage verified"), "wash"),
            kit(1, "Auto detailing", "Exterior, Paint, Seats, Carpets", listOf("Exterior", "Paint", "Seats", "Carpets"), listOf("Pre-existing damage logged", "Paint inspected", "Interior extracted"), "car"),
            kit(2, "Landscaping", "Front yard, Backyard, Beds & edging, Haul-away", listOf("Front yard", "Backyard", "Beds & edging", "Haul-away"), listOf("Beds edged", "Debris hauled", "Final walkthrough"), "yard"),
            kit(3, "Cleaning", "Kitchen, Bathrooms, Living area, Bedrooms", listOf("Kitchen", "Bathrooms", "Living area", "Bedrooms"), listOf("Surfaces sanitized", "Floors finished", "Trash removed"), "clean"),
            kit(4, "HVAC service", "Coils, Air handler, Thermostat, Ductwork", listOf("Coils", "Air handler", "Thermostat", "Ductwork"), listOf("Coils cleaned", "Filter checked", "Airflow verified"), "hvac"),
            kit(5, "Roofing", "Damage, Flashing, Repair, Cleanup", listOf("Damage", "Flashing", "Repair", "Cleanup"), listOf("Damage documented", "Repair completed", "Magnet sweep done"), "roof"),
            kit(6, "Remodeling", "Walls, Cabinetry, Trim", listOf("Walls", "Cabinetry", "Trim"), listOf("Punch list reviewed", "Surfaces finished", "Site cleaned"), "remodel"),
            kit(7, "Pest control", "Entry points, Traps, Sealed areas", listOf("Entry points", "Traps", "Sealed areas"), listOf("Entry points sealed", "Stations placed", "Follow-up noted"), "pest"),
            kit(8, "Handyman", "Task 1, Task 2, Task 3", listOf("Task 1", "Task 2", "Task 3"), listOf("Materials confirmed", "Work completed", "Cleanup done"), "handyman"),
        )

        private fun kit(
            order: Int,
            name: String,
            description: String,
            zones: List<String>,
            checklist: List<String>,
            icon: String,
        ) = TradeTemplateEntity(
            name = name,
            description = description,
            isStarter = true,
            isCustom = false,
            isFree = true,
            sortOrder = order,
            zonesJson = zones.joinToString(prefix = "[", postfix = "]") { "\"$it\"" },
            checklistJson = checklist.joinToString(prefix = "[", postfix = "]") { "\"$it\"" },
            iconKey = icon,
        )
    }
}
