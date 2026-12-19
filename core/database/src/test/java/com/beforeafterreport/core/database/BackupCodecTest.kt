package com.beforeafterreport.core.database

import com.beforeafterreport.core.database.backup.BackupCodec
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BackupCodecTest {
    @Test
    fun roundTrip_preservesReportsPairsAndCompany() {
        val report = sampleReport()
        val pair = samplePair(report.id)
        val company = CompanyProfileEntity(
            companyName = "Northside Wash",
            logoPath = null,
            phone = "555-0100",
            email = "crew@example.com",
            address = "12 Oak",
            defaultTimestampWatermark = true,
            defaultGpsWatermark = false,
        )
        val json = BackupCodec.encode(listOf(report), mapOf(report.id to listOf(pair)), company)
        val decoded = BackupCodec.decode(json)
        val (reports, pairs, restoredCompany) = BackupCodec.toEntities(decoded)
        assertThat(decoded.app).isEqualTo("PDF Work Report")
        assertThat(reports).hasSize(1)
        assertThat(reports.first().title).isEqualTo("Driveway restoration")
        assertThat(pairs.first().afterPhotoPath).isEqualTo("/photos/after.webp")
        assertThat(restoredCompany?.companyName).isEqualTo("Northside Wash")
    }

    @Test
    fun decode_rejectsForeignOrCorruptPayloads() {
        val foreign = """{"app":"Other App","version":1,"reports":[]}"""
        val thrown = runCatching { BackupCodec.decode(foreign) }.exceptionOrNull()
        assertThat(thrown).isNotNull()
        val corrupt = runCatching { BackupCodec.decode("{not-json") }.exceptionOrNull()
        assertThat(corrupt).isNotNull()
    }

    private fun sampleReport() = ReportEntity(
        id = 7,
        title = "Driveway restoration",
        clientName = "Sample client",
        clientAddress = "Saved on this device",
        notes = "",
        tradeTemplateId = 1,
        tradeName = "Pressure washing",
        status = "DRAFT",
        createdAt = 1,
        updatedAt = 2,
        technicianName = "",
        clientSignaturePath = null,
        technicianSignaturePath = null,
        isSample = true,
        usesSamplePhotos = true,
    )

    private fun samplePair(reportId: Long) = PhotoPairEntity(
        reportId = reportId,
        sortOrder = 0,
        beforePhotoPath = "/photos/before.webp",
        afterPhotoPath = "/photos/after.webp",
        beforeCaption = "Before",
        afterCaption = "After",
        capturedAt = null,
        latitude = null,
        longitude = null,
        usesSamplePhotos = true,
    )
}
