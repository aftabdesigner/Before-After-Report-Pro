package com.beforeafterreport.feature.reports.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ReportsDashboardRoute

@Serializable
data class ReportDetailRoute(val reportId: Long)
