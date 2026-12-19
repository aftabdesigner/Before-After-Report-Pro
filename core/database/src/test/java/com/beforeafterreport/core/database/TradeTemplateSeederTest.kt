package com.beforeafterreport.core.database

import com.beforeafterreport.core.database.seed.TradeTemplateSeeder
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TradeTemplateSeederTest {
    @Test
    fun starterTemplates_includeSixNamedTrades() {
        val names = TradeTemplateSeeder.STARTER_TEMPLATES.map { it.name }
        assertThat(names).containsExactly(
            "Pressure Washing",
            "Auto Detailing",
            "Cleaning Service",
            "Roofing & Gutter",
            "Landscaping",
            "General / Handyman",
        ).inOrder()
    }

    @Test
    fun freeTier_includesGeneralPlusTwoStarters() {
        val free = TradeTemplateSeeder.STARTER_TEMPLATES.filter { it.isFree }.map { it.name }
        assertThat(free).containsExactly(
            "Pressure Washing",
            "Auto Detailing",
            "General / Handyman",
        )
    }
}
