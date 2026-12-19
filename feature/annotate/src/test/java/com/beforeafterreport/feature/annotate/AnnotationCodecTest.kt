package com.beforeafterreport.feature.annotate

import com.beforeafterreport.feature.annotate.model.AnnotationCodec
import com.beforeafterreport.feature.annotate.model.AnnotationShape
import com.beforeafterreport.feature.annotate.model.AnnotationType
import com.beforeafterreport.feature.annotate.model.NormPoint
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AnnotationCodecTest {
    @Test
    fun roundTrip_arrow() {
        val shape = AnnotationShape(
            type = AnnotationType.ARROW,
            points = listOf(NormPoint(0.1f, 0.2f), NormPoint(0.8f, 0.7f)),
            colorArgb = 0xFFE53935.toInt(),
            strokeWidth = 5f,
        )
        val decoded = AnnotationCodec.decode(AnnotationCodec.encode(shape))
        assertThat(decoded).isEqualTo(shape)
    }

    @Test
    fun roundTrip_textCallout() {
        val shape = AnnotationShape(
            type = AnnotationType.TEXT,
            points = listOf(NormPoint(0.4f, 0.5f)),
            text = "Crack at seam",
        )
        val decoded = AnnotationCodec.decode(AnnotationCodec.encode(shape))
        assertThat(decoded?.text).isEqualTo("Crack at seam")
        assertThat(decoded?.type).isEqualTo(AnnotationType.TEXT)
    }

    @Test
    fun decode_invalidJson_returnsNull() {
        assertThat(AnnotationCodec.decode("{not-json")).isNull()
    }

    @Test
    fun decodeAll_skipsCorruptEntries() {
        val good = AnnotationCodec.encode(
            AnnotationShape(AnnotationType.CIRCLE, listOf(NormPoint(0.2f, 0.2f), NormPoint(0.4f, 0.4f))),
        )
        val decoded = AnnotationCodec.decodeAll(listOf(good, "bad", good))
        assertThat(decoded).hasSize(2)
    }
}
