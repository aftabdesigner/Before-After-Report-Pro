package com.beforeafterreport.core.database

import com.beforeafterreport.core.database.seed.TradeTemplateSeeder
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TradeTemplateSeederTest {
    @Test
    fun starterTemplates_includeNineCoreTrades() {
        val names = TradeTemplateSeeder.STARTER_TEMPLATES.map { it.name }
        assertThat(names).containsExactly(
            "Pressure washing",
            "Auto detailing",
            "Landscaping",
            "Cleaning",
            "HVAC service",
            "Roofing",
            "Remodeling",
            "Pest control",
            "Handyman",
        ).inOrder()
    }

    @Test
    fun pressureWashing_hasFourZones() {
        val kit = TradeTemplateSeeder.STARTER_TEMPLATES.first { it.name == "Pressure washing" }
        assertThat(kit.zonesJson).contains("Driveway")
        assertThat(kit.zonesJson).contains("Patio")
    }
}
