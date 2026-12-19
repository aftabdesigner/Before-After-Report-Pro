package com.beforeafterreport.feature.capture.navigation

import kotlinx.serialization.Serializable

@Serializable
data class CaptureRoute(val reportId: Long, val pairId: Long, val side: String)
