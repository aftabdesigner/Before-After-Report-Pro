package com.beforeafterreport.core.common.media

object ReportThumbnail {
    fun resolve(beforePhotoPath: String?, afterPhotoPath: String?): String? {
        val after = afterPhotoPath?.takeIf { it.isNotBlank() }
        val before = beforePhotoPath?.takeIf { it.isNotBlank() }
        return after ?: before
    }
}
