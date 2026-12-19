package com.beforeafterreport.feature.reports.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun ReportsDashboardRoute(
    onOpenReport: (Long) -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenPaywall: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ReportsDashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is ReportsDashboardEvent.OpenReport -> onOpenReport(event.reportId)
                    ReportsDashboardEvent.OpenTemplates -> onOpenTemplates()
                    is ReportsDashboardEvent.OpenPaywall -> onOpenPaywall(event.reason)
                    ReportsDashboardEvent.OpenSettings -> onOpenSettings()
                }
            }
        }
    }
    ReportsDashboardScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onTradeFilter = viewModel::onTradeFilter,
        onStatusFilter = viewModel::onStatusFilter,
        onReportClick = viewModel::onReportClick,
        onNewReport = viewModel::onNewReport,
        onDuplicate = viewModel::onDuplicate,
        onDelete = viewModel::onDelete,
        onSettings = viewModel::onSettings,
    )
}
