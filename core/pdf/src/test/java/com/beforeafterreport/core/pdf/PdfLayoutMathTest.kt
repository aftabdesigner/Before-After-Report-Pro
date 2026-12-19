package com.beforeafterreport.core.pdf

import com.beforeafterreport.core.pdf.layout.PdfLayoutMath
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PdfLayoutMathTest {
    @Test
    fun fitInside_preservesAspectAndFitsBounds() {
        val fitted = PdfLayoutMath.fitInside(4000f, 2000f, 200f, 200f)
        assertThat(fitted.width).isEqualTo(200f)
        assertThat(fitted.height).isEqualTo(100f)
    }

    @Test
    fun sideBySide_splitsContentWidthEvenly() {
        val (left, right) = PdfLayoutMath.sideBySidePhotoRects(top = 140f, photoHeight = 180f)
        assertThat(left.width).isEqualTo(right.width)
        assertThat(left.left).isEqualTo(PdfLayoutMath.MARGIN)
        assertThat(right.right).isEqualTo(PdfLayoutMath.PAGE_WIDTH - PdfLayoutMath.MARGIN)
        assertThat(right.left).isGreaterThan(left.right)
    }

    @Test
    fun stacked_placesAfterBelowBefore() {
        val (before, after) = PdfLayoutMath.stackedPhotoRects(top = 140f, photoHeight = 160f)
        assertThat(after.top).isGreaterThan(before.bottom)
        assertThat(before.width).isEqualTo(PdfLayoutMath.contentWidth())
    }

    @Test
    fun footer_reducesContentBottom() {
        val withFooter = PdfLayoutMath.contentBottom(showFooter = true)
        val withoutFooter = PdfLayoutMath.contentBottom(showFooter = false)
        assertThat(withoutFooter).isGreaterThan(withFooter)
    }

    @Test
    fun pairBlockHeight_stackedIsTaller() {
        val side = PdfLayoutMath.pairBlockHeight(sideBySide = true, photoHeight = 150f)
        val stacked = PdfLayoutMath.pairBlockHeight(sideBySide = false, photoHeight = 150f)
        assertThat(stacked).isGreaterThan(side)
    }

    @Test
    fun twelvePairs_paginateToThirteenPages() {
        assertThat(PdfLayoutMath.pageCountForPairs(12)).isEqualTo(13)
        assertThat(PdfLayoutMath.pageCountForPairs(1)).isEqualTo(2)
        assertThat(PdfLayoutMath.pageCountForPairs(20)).isEqualTo(13)
    }
}
