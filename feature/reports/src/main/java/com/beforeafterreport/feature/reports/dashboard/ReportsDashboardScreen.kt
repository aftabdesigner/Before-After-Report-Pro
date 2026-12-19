package com.beforeafterreport.feature.reports.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.component.EmptyState
import com.beforeafterreport.core.designsystem.component.ReportCard
import com.beforeafterreport.core.designsystem.component.StatusChip
import com.beforeafterreport.core.designsystem.theme.BeforeAfterTheme
import com.beforeafterreport.core.database.entity.ReportEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsDashboardScreen(
    state: ReportsDashboardUiState,
    onQueryChange: (String) -> Unit,
    onTradeFilter: (String?) -> Unit,
    onReportClick: (Long) -> Unit,
    onNewReport: () -> Unit,
    onSettings: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports") },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewReport) {
                Icon(Icons.Filled.Add, contentDescription = "New Report")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            val counter = if (state.isPro) {
                "Pro · unlimited reports"
            } else {
                "${state.remainingFreeReports} of 5 free reports left"
            }
            Text(counter, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search reports") },
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "all", contentType = "filter") {
                    FilterChip(
                        selected = state.tradeFilter == null,
                        onClick = { onTradeFilter(null) },
                        label = { Text("All trades") },
                    )
                }
                items(state.trades, key = { it }, contentType = { "filter" }) { trade ->
                    FilterChip(
                        selected = state.tradeFilter == trade,
                        onClick = { onTradeFilter(trade) },
                        label = { Text(trade) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (!state.isLoading && state.reports.isEmpty()) {
                EmptyState(
                    title = "No reports yet",
                    message = "Tap New Report to capture a before photo on the job site.",
                    actionLabel = "New Report",
                    onAction = onNewReport,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.reports, key = { it.id }, contentType = { "report" }) { report ->
                        ReportCard(onClick = { onReportClick(report.id) }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(report.title, style = MaterialTheme.typography.titleMedium)
                                StatusChip(report.status)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(report.tradeName, style = MaterialTheme.typography.bodyMedium)
                            if (report.clientName.isNotBlank()) {
                                Text(report.clientName, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportsDashboardPreview() {
    BeforeAfterTheme {
        ReportsDashboardScreen(
            state = ReportsDashboardUiState(
                reports = listOf(
                    ReportEntity(
                        id = 1,
                        title = "Driveway wash",
                        clientName = "Ada",
                        clientAddress = "12 Oak St",
                        notes = "",
                        tradeTemplateId = 1,
                        tradeName = "Pressure Washing",
                        status = "DRAFT",
                        createdAt = 0,
                        updatedAt = 0,
                        technicianName = "",
                        clientSignaturePath = null,
                        technicianSignaturePath = null,
                    ),
                ),
                trades = listOf("Pressure Washing"),
                isLoading = false,
                remainingFreeReports = 4,
            ),
            onQueryChange = {},
            onTradeFilter = {},
            onReportClick = {},
            onNewReport = {},
            onSettings = {},
        )
    }
}
