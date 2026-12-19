package com.beforeafterreport.core.database

import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity

object ReportRules {
    fun isBlankDraft(report: ReportEntity, pairs: List<PhotoPairEntity>): Boolean {
        if (report.isSample) return false
        val noDetails = report.clientName.isBlank() &&
            report.clientAddress.isBlank() &&
            report.notes.isBlank() &&
            report.referenceNumber.isBlank() &&
            (report.title.isBlank() || report.title == "Untitled report" || report.title.endsWith(" report"))
        val noPhotos = pairs.all { it.beforePhotoPath.isNullOrBlank() && it.afterPhotoPath.isNullOrBlank() }
        val unsigned = report.clientSignaturePath.isNullOrBlank()
        return noDetails && noPhotos && unsigned
    }

    fun shouldClearSignature(previous: ReportEntity, next: ReportEntity): Boolean {
        if (previous.clientSignaturePath.isNullOrBlank() && previous.signedAt == null) return false
        return previous.clientName != next.clientName ||
            previous.clientAddress != next.clientAddress ||
            previous.title != next.title ||
            previous.notes != next.notes ||
            previous.referenceNumber != next.referenceNumber ||
            previous.tradeName != next.tradeName ||
            previous.checklistJson != next.checklistJson ||
            previous.jobDate != next.jobDate
    }

    fun matchesSearch(
        report: ReportEntity,
        pairs: List<PhotoPairEntity>,
        query: String,
    ): Boolean {
        if (query.isBlank()) return true
        val q = query.trim()
        val haystack = buildString {
            append(report.title).append(' ')
            append(report.clientName).append(' ')
            append(report.clientAddress).append(' ')
            append(report.tradeName).append(' ')
            append(report.referenceNumber).append(' ')
            append(report.notes).append(' ')
            pairs.forEach { pair ->
                append(pair.areaLabel).append(' ')
                append(pair.caption).append(' ')
            }
        }
        return haystack.contains(q, ignoreCase = true)
    }

    fun matchesStatus(report: ReportEntity, statusFilter: String?): Boolean {
        if (statusFilter.isNullOrBlank() || statusFilter == "All") return true
        return report.status.equals(statusFilter, ignoreCase = true)
    }

    fun flowState(pairs: List<PhotoPairEntity>, signed: Boolean): Pair<String, Float> {
        if (signed) return "SIGNED" to 1f
        val completePairs = pairs.count { !it.beforePhotoPath.isNullOrBlank() && !it.afterPhotoPath.isNullOrBlank() }
        val anyBefore = pairs.any { !it.beforePhotoPath.isNullOrBlank() }
        return when {
            completePairs > 0 && completePairs == pairs.size && pairs.isNotEmpty() -> "READY FOR REVIEW" to 0.8f
            anyBefore -> "MATCH THE PAIR" to 0.5f
            else -> "START WITH PHOTOS" to 0.2f
        }
    }
}
