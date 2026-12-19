package com.beforeafterreport.core.pdf.layout

data class PdfRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

data class FittedSize(val width: Float, val height: Float)

object PdfLayoutMath {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f
    const val MARGIN = 36f
    const val HEADER_HEIGHT = 92f
    const val FOOTER_HEIGHT = 28f
    const val PAIR_GAP = 12f
    const val CAPTION_HEIGHT = 18f

    fun contentWidth(): Float = PAGE_WIDTH - (MARGIN * 2)

    fun contentTop(): Float = MARGIN + HEADER_HEIGHT

    fun contentBottom(showFooter: Boolean): Float =
        PAGE_HEIGHT - MARGIN - if (showFooter) FOOTER_HEIGHT else 0f

    fun fitInside(srcWidth: Float, srcHeight: Float, maxWidth: Float, maxHeight: Float): FittedSize {
        if (srcWidth <= 0f || srcHeight <= 0f || maxWidth <= 0f || maxHeight <= 0f) {
            return FittedSize(0f, 0f)
        }
        val scale = minOf(maxWidth / srcWidth, maxHeight / srcHeight)
        return FittedSize(srcWidth * scale, srcHeight * scale)
    }

    fun sideBySidePhotoRects(
        top: Float,
        photoHeight: Float,
    ): Pair<PdfRect, PdfRect> {
        val gap = PAIR_GAP
        val width = (contentWidth() - gap) / 2f
        val left = PdfRect(MARGIN, top, MARGIN + width, top + photoHeight)
        val right = PdfRect(MARGIN + width + gap, top, MARGIN + width + gap + width, top + photoHeight)
        return left to right
    }

    fun stackedPhotoRects(
        top: Float,
        photoHeight: Float,
    ): Pair<PdfRect, PdfRect> {
        val width = contentWidth()
        val first = PdfRect(MARGIN, top, MARGIN + width, top + photoHeight)
        val secondTop = top + photoHeight + CAPTION_HEIGHT + PAIR_GAP
        val second = PdfRect(MARGIN, secondTop, MARGIN + width, secondTop + photoHeight)
        return first to second
    }

    fun pairBlockHeight(sideBySide: Boolean, photoHeight: Float): Float {
        return if (sideBySide) {
            photoHeight + CAPTION_HEIGHT + PAIR_GAP
        } else {
            (photoHeight * 2) + (CAPTION_HEIGHT * 2) + (PAIR_GAP * 2)
        }
    }

    fun signatureBlockTop(showFooter: Boolean): Float = contentBottom(showFooter) - 88f
}
