package com.beforeafterreport.feature.templates.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun TemplatesRoute(
    onBack: () -> Unit,
    onReportCreated: (Long) -> Unit,
    onPaywall: (String) -> Unit,
    viewModel: TemplatesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is TemplatesEvent.ReportCreated -> onReportCreated(event.reportId)
                    is TemplatesEvent.Paywall -> onPaywall(event.reason)
                }
            }
        }
    }
    TemplatesScreen(
        state = state,
        onBack = onBack,
        onSelect = viewModel::onSelect,
        onCustomName = viewModel::onCustomName,
        onCustomDescription = viewModel::onCustomDescription,
        onCreateCustom = viewModel::onCreateCustom,
        onDeleteCustom = viewModel::onDeleteCustom,
    )
}
