package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.bitmap.SampleSizeCalculator
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SampleSizeCalculatorTest {
    @Test
    fun smallImage_usesSampleSizeOne() {
        assertThat(SampleSizeCalculator.calculateInSampleSize(800, 600, 1080)).isEqualTo(1)
    }

    @Test
    fun largeImage_downsamplesTowardMaxEdge() {
        val sample = SampleSizeCalculator.calculateInSampleSize(4000, 3000, 1080)
        assertThat(sample).isAtLeast(2)
        assertThat(4000 / sample).isAtMost(2160)
    }

    @Test
    fun pdfMaxEdge_isLargerThanPreview() {
        val preview = SampleSizeCalculator.calculateInSampleSize(4032, 3024, SampleSizeCalculator.PREVIEW_MAX_EDGE_PX)
        val pdf = SampleSizeCalculator.calculateInSampleSize(4032, 3024, SampleSizeCalculator.PDF_MAX_EDGE_PX)
        assertThat(pdf).isAtMost(preview)
    }

    @Test
    fun invalidDimensions_returnOne() {
        assertThat(SampleSizeCalculator.calculateInSampleSize(0, 100, 1080)).isEqualTo(1)
        assertThat(SampleSizeCalculator.calculateInSampleSize(100, -1, 1080)).isEqualTo(1)
    }

    @Test
    fun scaledSize_preservesAspectAndCapsLongestEdge() {
        val (w, h) = SampleSizeCalculator.scaledSize(4000, 2000, 1000)
        assertThat(w).isEqualTo(1000)
        assertThat(h).isEqualTo(500)
    }
}
