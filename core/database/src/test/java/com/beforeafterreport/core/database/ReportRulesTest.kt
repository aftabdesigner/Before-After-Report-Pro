package com.beforeafterreport.core.database

import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReportRulesTest {
    private fun report(
        title: String = "Untitled report",
        client: String = "",
        signed: String? = null,
        status: String = "DRAFT",
        sample: Boolean = false,
    ) = ReportEntity(
        id = 1,
        title = title,
        clientName = client,
        clientAddress = "",
        notes = "",
        tradeTemplateId = null,
        tradeName = "Handyman",
        status = status,
        createdAt = 0,
        updatedAt = 0,
        technicianName = "",
        clientSignaturePath = signed,
        technicianSignaturePath = null,
        isSample = sample,
    )

    private fun pair(before: String? = null, after: String? = null, area: String = "Driveway") = PhotoPairEntity(
        id = 1,
        reportId = 1,
        sortOrder = 0,
        beforePhotoPath = before,
        afterPhotoPath = after,
        beforeCaption = "Before",
        afterCaption = "After",
        capturedAt = null,
        latitude = null,
        longitude = null,
        areaLabel = area,
    )

    @Test
    fun blankDraft_isDetectedForCleanup() {
        assertThat(ReportRules.isBlankDraft(report(), listOf(pair()))).isTrue()
        assertThat(ReportRules.isBlankDraft(report(client = "Ada"), listOf(pair()))).isFalse()
        assertThat(ReportRules.isBlankDraft(report(), listOf(pair(before = "/tmp/a.jpg")))).isFalse()
    }

    @Test
    fun editingSignedJob_clearsSignature() {
        val signed = report(title = "Driveway", client = "Ada", signed = "/sig.png")
        val edited = signed.copy(notes = "Updated notes")
        assertThat(ReportRules.shouldClearSignature(signed, edited)).isTrue()
        assertThat(ReportRules.shouldClearSignature(signed, signed)).isFalse()
    }

    @Test
    fun search_matchesAreaAndReference() {
        val item = report(title = "Job", client = "Ada").copy(referenceNumber = "REF-19")
        assertThat(ReportRules.matchesSearch(item, listOf(pair(area = "Patio")), "patio")).isTrue()
        assertThat(ReportRules.matchesSearch(item, listOf(pair()), "REF-19")).isTrue()
        assertThat(ReportRules.matchesSearch(item, listOf(pair()), "roof")).isFalse()
    }

    @Test
    fun statusFilter_matchesSigned() {
        assertThat(ReportRules.matchesStatus(report(status = "SIGNED"), "Signed")).isTrue()
        assertThat(ReportRules.matchesStatus(report(status = "DRAFT"), "Sent")).isFalse()
    }
}
