package com.beforeafterreport.feature.annotate.navigation

import kotlinx.serialization.Serializable

@Serializable
data class AnnotateRoute(val pairId: Long, val side: String)

@Serializable
data class SignatureRoute(val reportId: Long, val role: String)
