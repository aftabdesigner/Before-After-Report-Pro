package com.beforeafterreport.feature.reports.detail

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.AnalyticsEvents
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.billing.entitlement.EntitlementRepository
import com.beforeafterreport.core.billing.entitlement.EntitlementRules
import com.beforeafterreport.core.billing.entitlement.PaywallReason
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.ReportStatus
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.pdf.PdfExportRequest
import com.beforeafterreport.core.pdf.PdfReportGenerator
import com.beforeafterreport.core.pdf.share.PdfShareHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@Immutable
data class ReportDetailUiState(
    val report: ReportEntity? = null,
    val pairs: List<PhotoPairEntity> = emptyList(),
    val isPro: Boolean = false,
    val isExporting: Boolean = false,
    val errorMessage: String? = null,
    val missing: Boolean = false,
)

sealed interface ReportDetailEvent {
    data class Capture(val pairId: Long, val side: String) : ReportDetailEvent
    data class Annotate(val pairId: Long, val side: String) : ReportDetailEvent
    data class Signature(val role: String) : ReportDetailEvent
    data class Paywall(val reason: String) : ReportDetailEvent
    data class Message(val text: String) : ReportDetailEvent
    data class Compare(val pairId: Long) : ReportDetailEvent
    data class PreviewPdf(val reportId: Long) : ReportDetailEvent
}

@HiltViewModel
class ReportDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    entitlementRepository: EntitlementRepository,
    private val pdfReportGenerator: PdfReportGenerator,
    private val analytics: FirebaseLogUtils,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {

    private val reportId: Long = savedStateHandle.get<Long>("reportId")
        ?: savedStateHandle.get<String>("reportId")?.toLongOrNull()
        ?: 0L

    private val exporting = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val eventsChannel = Channel<ReportDetailEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    val uiState: StateFlow<ReportDetailUiState> = combine(
        repository.observeReport(reportId),
        repository.observePairs(reportId),
        entitlementRepository.isPro,
        exporting,
        error,
    ) { report, pairs, isPro, isExporting, errorMessage ->
        ReportDetailUiState(
            report = report,
            pairs = pairs,
            isPro = isPro,
            isExporting = isExporting,
            errorMessage = errorMessage,
            missing = report == null,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportDetailUiState())

    fun onTitleChange(value: String) = updateReport { it.copy(title = value) }
    fun onClientNameChange(value: String) = updateReport { it.copy(clientName = value) }
    fun onClientAddressChange(value: String) = updateReport { it.copy(clientAddress = value) }
    fun onNotesChange(value: String) = updateReport { it.copy(notes = value) }
    fun onTechnicianChange(value: String) = updateReport { it.copy(technicianName = value) }

    fun onCaptionChange(pair: PhotoPairEntity, before: Boolean, value: String) {
        viewModelScope.launch(io) {
            repository.updatePair(
                if (before) pair.copy(beforeCaption = value) else pair.copy(afterCaption = value),
            )
        }
    }

    fun onAddPair() {
        val state = uiState.value
        viewModelScope.launch(io) {
            if (!EntitlementRules.canAddPair(state.isPro, state.pairs.size)) {
                eventsChannel.send(ReportDetailEvent.Message("This report already has 12 photo pairs."))
            } else {
                repository.addPair(reportId)
                clearSignatureIfNeeded()
            }
        }
    }

    fun onTrySamplePair() {
        viewModelScope.launch(io) {
            val pair = uiState.value.pairs.firstOrNull() ?: return@launch
            val samples = repository.getAllReports().firstOrNull { it.isSample }
            val samplePair = samples?.let { repository.getPairs(it.id).firstOrNull() }
            repository.updatePair(
                pair.copy(
                    beforePhotoPath = samplePair?.beforePhotoPath ?: pair.beforePhotoPath,
                    afterPhotoPath = samplePair?.afterPhotoPath ?: pair.afterPhotoPath,
                    usesSamplePhotos = true,
                    areaLabel = pair.areaLabel.ifBlank { "Sample area" },
                ),
            )
            val report = repository.getReport(reportId) ?: return@launch
            repository.updateReport(report.copy(usesSamplePhotos = true))
        }
    }

    fun onCompare(pairId: Long) {
        viewModelScope.launch { eventsChannel.send(ReportDetailEvent.Compare(pairId)) }
    }

    fun onPreviewPdf() {
        viewModelScope.launch { eventsChannel.send(ReportDetailEvent.PreviewPdf(reportId)) }
    }

    fun onLeave() {
        viewModelScope.launch(io) { repository.cleanupBlankReport(reportId) }
    }

    private suspend fun clearSignatureIfNeeded() {
        val report = repository.getReport(reportId) ?: return
        if (!report.clientSignaturePath.isNullOrBlank()) {
            repository.updateReport(report.copy(notes = report.notes + ""))
            eventsChannel.send(ReportDetailEvent.Message("Signature cleared because job details changed."))
        }
    }

    fun onDeletePair(pairId: Long) {
        viewModelScope.launch(io) { repository.deletePair(pairId) }
    }

    fun onMovePair(pairId: Long, direction: Int) {
        viewModelScope.launch(io) {
            val ids = uiState.value.pairs.map { it.id }.toMutableList()
            val index = ids.indexOf(pairId)
            val target = index + direction
            if (index < 0 || target !in ids.indices) return@launch
            val tmp = ids[index]
            ids[index] = ids[target]
            ids[target] = tmp
            repository.reorderPairs(reportId, ids)
        }
    }

    fun onCapture(pairId: Long, side: String) {
        viewModelScope.launch { eventsChannel.send(ReportDetailEvent.Capture(pairId, side)) }
    }

    fun onAnnotate(pairId: Long, side: String) {
        viewModelScope.launch { eventsChannel.send(ReportDetailEvent.Annotate(pairId, side)) }
    }

    fun onSignature(role: String) {
        viewModelScope.launch { eventsChannel.send(ReportDetailEvent.Signature(role)) }
    }

    fun onExport(wantsCleanBranding: Boolean) {
        val state = uiState.value
        viewModelScope.launch(io) {
            analytics.logEvent(AnalyticsEvents.REPORT_PDF_EXPORT_CLICK)
            if (EntitlementRules.requiresPaywallForExport(state.isPro, state.pairs.size, wantsCleanBranding)) {
                val reason = if (wantsCleanBranding) PaywallReason.REMOVE_FOOTER else PaywallReason.MULTI_PAIR
                eventsChannel.send(ReportDetailEvent.Paywall(reason.name))
                return@launch
            }
            exporting.value = true
            error.value = null
            try {
                val file = pdfReportGenerator.generate(
                    PdfExportRequest(reportId = reportId, isPro = state.isPro, sideBySide = true),
                )
                if (file == null) {
                    analytics.logEvent(AnalyticsEvents.REPORT_PDF_EXPORT_FAIL)
                    error.value = "Could not create the PDF. Check that photos are still on this device."
                    eventsChannel.send(ReportDetailEvent.Message("PDF export failed"))
                } else {
                    analytics.logEvent(AnalyticsEvents.REPORT_PDF_EXPORT_SUCCESS)
                    PdfShareHelper.share(context, file, "${context.packageName}.fileprovider")
                    updateReport { it.copy(status = ReportStatus.COMPLETE) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                analytics.recordException(e, screen = "report_detail", feature = "pdf_export")
                analytics.logEvent(AnalyticsEvents.REPORT_PDF_EXPORT_FAIL)
                error.value = "PDF export failed. Try again."
            } finally {
                exporting.value = false
            }
        }
    }

    private fun updateReport(transform: (ReportEntity) -> ReportEntity) {
        val current = uiState.value.report ?: return
        viewModelScope.launch(io) {
            val cleared = repository.updateReport(transform(current))
            if (cleared) {
                eventsChannel.send(ReportDetailEvent.Message("Signature cleared because job details changed."))
            }
        }
    }
}
