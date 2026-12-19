package com.beforeafterreport.feature.annotate.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
enum class AnnotationType { ARROW, CIRCLE, HIGHLIGHT, TEXT }

@Serializable
data class NormPoint(val x: Float, val y: Float)

@Serializable
data class AnnotationShape(
    val type: AnnotationType,
    val points: List<NormPoint>,
    val colorArgb: Int = 0xFFE53935.toInt(),
    val strokeWidth: Float = 6f,
    val text: String = "",
)

object AnnotationCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(shape: AnnotationShape): String = json.encodeToString(shape)

    fun decode(payload: String): AnnotationShape? = try {
        json.decodeFromString(AnnotationShape.serializer(), payload)
    } catch (_: Exception) {
        null
    }

    fun encodeAll(shapes: List<AnnotationShape>): List<String> = shapes.map(::encode)

    fun decodeAll(payloads: List<String>): List<AnnotationShape> = payloads.mapNotNull(::decode)
}
