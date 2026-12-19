package com.beforeafterreport.core.analytics

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AnalyticsEventsTest {
    @Test
    fun funnelEvents_matchProductSpec() {
        assertThat(
            listOf(
                AnalyticsEvents.SPLASH_VIEW,
                AnalyticsEvents.SPLASH_DONE,
                AnalyticsEvents.REPORT_START,
                AnalyticsEvents.BEFORE_PHOTO_CAPTURED,
                AnalyticsEvents.AFTER_PHOTO_CAPTURED,
                AnalyticsEvents.ANNOTATION_SAVED,
                AnalyticsEvents.SIGNATURE_SAVED,
                AnalyticsEvents.REPORT_PDF_EXPORT_CLICK,
                AnalyticsEvents.REPORT_PDF_EXPORT_SUCCESS,
                AnalyticsEvents.REPORT_PDF_EXPORT_FAIL,
                AnalyticsEvents.PRO_VIEW,
                AnalyticsEvents.PRO_PURCHASE_CLICK,
                AnalyticsEvents.PURCHASE,
            ),
        ).containsExactly(
            "splash_view",
            "splash_done",
            "report_start",
            "before_photo_captured",
            "after_photo_captured",
            "annotation_saved",
            "signature_saved",
            "report_pdf_export_click",
            "report_pdf_export_success",
            "report_pdf_export_fail",
            "pro_view",
            "pro_purchase_click",
            "purchase",
        ).inOrder()
    }
}
