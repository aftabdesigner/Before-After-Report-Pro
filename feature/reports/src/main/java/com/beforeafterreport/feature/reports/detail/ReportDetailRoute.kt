package com.beforeafterreport.feature.reports.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun ReportDetailRoute(
    onBack: () -> Unit,
    onCapture: (pairId: Long, side: String) -> Unit,
    onAnnotate: (pairId: Long, side: String) -> Unit,
    onSignature: (role: String) -> Unit,
    onPaywall: (String) -> Unit,
    onCompare: (Long) -> Unit,
    onPreviewPdf: (Long) -> Unit,
    viewModel: ReportDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is ReportDetailEvent.Capture -> onCapture(event.pairId, event.side)
                    is ReportDetailEvent.Annotate -> onAnnotate(event.pairId, event.side)
                    is ReportDetailEvent.Signature -> onSignature(event.role)
                    is ReportDetailEvent.Paywall -> onPaywall(event.reason)
                    is ReportDetailEvent.Message -> Unit
                    is ReportDetailEvent.Compare -> onCompare(event.pairId)
                    is ReportDetailEvent.PreviewPdf -> onPreviewPdf(event.reportId)
                }
            }
        }
    }
    ReportDetailScreen(
        state = state,
        onBack = {
            viewModel.onLeave()
            onBack()
        },
        onTitleChange = viewModel::onTitleChange,
        onClientNameChange = viewModel::onClientNameChange,
        onClientAddressChange = viewModel::onClientAddressChange,
        onNotesChange = viewModel::onNotesChange,
        onTechnicianChange = viewModel::onTechnicianChange,
        onCaptionChange = viewModel::onCaptionChange,
        onAddPair = viewModel::onAddPair,
        onDeletePair = viewModel::onDeletePair,
        onMovePair = viewModel::onMovePair,
        onCapture = viewModel::onCapture,
        onAnnotate = viewModel::onAnnotate,
        onSignature = viewModel::onSignature,
        onExport = viewModel::onExport,
        onTrySample = viewModel::onTrySamplePair,
        onCompare = viewModel::onCompare,
        onPreviewPdf = viewModel::onPreviewPdf,
    )
}
