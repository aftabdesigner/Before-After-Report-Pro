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

enum class PaperSize(val width: Float, val height: Float) {
    A4(595f, 842f),
    US_LETTER(612f, 792f),
}

object PdfLayoutMath {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f
    const val MARGIN = 36f
    const val HEADER_HEIGHT = 92f
    const val FOOTER_HEIGHT = 28f
    const val PAIR_GAP = 12f
    const val CAPTION_HEIGHT = 18f
    const val MAX_PAIRS = 12

    fun pageSize(paper: PaperSize): Pair<Float, Float> = paper.width to paper.height

    fun contentWidth(pageWidth: Float = PAGE_WIDTH): Float = pageWidth - (MARGIN * 2)

    fun contentTop(): Float = MARGIN + HEADER_HEIGHT

    fun contentBottom(showFooter: Boolean, pageHeight: Float = PAGE_HEIGHT): Float =
        pageHeight - MARGIN - if (showFooter) FOOTER_HEIGHT else 0f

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
        pageWidth: Float = PAGE_WIDTH,
    ): Pair<PdfRect, PdfRect> {
        val gap = PAIR_GAP
        val width = (contentWidth(pageWidth) - gap) / 2f
        val left = PdfRect(MARGIN, top, MARGIN + width, top + photoHeight)
        val right = PdfRect(MARGIN + width + gap, top, MARGIN + width + gap + width, top + photoHeight)
        return left to right
    }

    fun stackedPhotoRects(
        top: Float,
        photoHeight: Float,
        pageWidth: Float = PAGE_WIDTH,
    ): Pair<PdfRect, PdfRect> {
        val width = contentWidth(pageWidth)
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

    fun signatureBlockTop(showFooter: Boolean, pageHeight: Float = PAGE_HEIGHT): Float =
        contentBottom(showFooter, pageHeight) - 88f

    /**
     * Cover page + one page per pair, plus a signature page when needed.
     * 12 pairs produce 13 pages.
     */
    fun pageCountForPairs(pairCount: Int, includeCover: Boolean = true): Int {
        val pairs = pairCount.coerceIn(0, MAX_PAIRS)
        val cover = if (includeCover) 1 else 0
        return (cover + pairs).coerceAtLeast(1)
    }
}
