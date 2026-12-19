package com.beforeafterreport.app.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object SettingsRoute

@Serializable
data object CompanyProfileRoute

@Serializable
data object OnboardingRoute

@Serializable
data class CompareRoute(val pairId: Long)

@Serializable
data class PdfPreviewRoute(val reportId: Long)

@Serializable
data object ReviewActivityRoute

@Serializable
data object LanguagePickerRoute

@Serializable
data object MotionPreviewRoute
