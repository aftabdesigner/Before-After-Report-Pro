package com.beforeafterreport.core.common.media

import com.beforeafterreport.core.common.R

object BundledPhotos {
    const val DRIVEWAY_BEFORE = "photo_driveway_before"
    const val DRIVEWAY_AFTER = "photo_driveway_after"
    const val DETAILING_BEFORE = "photo_detailing_before"
    const val DETAILING_AFTER = "photo_detailing_after"
    const val GARDEN_BEFORE = "photo_garden_before"
    const val GARDEN_AFTER = "photo_garden_after"
    const val CLEANING = "photo_cleaning"
    const val HVAC = "photo_hvac"
    const val HANDYMAN = "photo_handyman"
    const val PEST_CONTROL = "photo_pest_control"
    const val REMODELING = "photo_remodeling"
    const val ROOFING = "photo_roofing"

    val drivewayBefore: Int = R.drawable.photo_driveway_before
    val drivewayAfter: Int = R.drawable.photo_driveway_after
    val detailingBefore: Int = R.drawable.photo_detailing_before
    val detailingAfter: Int = R.drawable.photo_detailing_after
    val gardenBefore: Int = R.drawable.photo_garden_before
    val gardenAfter: Int = R.drawable.photo_garden_after
    val cleaning: Int = R.drawable.photo_cleaning
    val hvac: Int = R.drawable.photo_hvac
    val handyman: Int = R.drawable.photo_handyman
    val pestControl: Int = R.drawable.photo_pest_control
    val remodeling: Int = R.drawable.photo_remodeling
    val roofing: Int = R.drawable.photo_roofing

    fun coverForTrade(tradeName: String): Int = when (tradeName.lowercase()) {
        "pressure washing" -> drivewayAfter
        "auto detailing" -> detailingAfter
        "landscaping" -> gardenAfter
        "cleaning" -> cleaning
        "hvac service", "hvac" -> hvac
        "roofing" -> roofing
        "remodeling" -> remodeling
        "pest control" -> pestControl
        else -> handyman
    }

    fun assetFileName(drawableName: String): String = "$drawableName.webp"
}
