package com.beforeafterreport.feature.reports.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import com.beforeafterreport.core.designsystem.component.EmptyState
import com.beforeafterreport.core.designsystem.component.StatusChip
import com.beforeafterreport.core.designsystem.component.WorkPrimaryButton
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import com.beforeafterreport.core.designsystem.theme.workColors

@Composable
fun ReportsDashboardScreen(
    state: ReportsDashboardUiState,
    onQueryChange: (String) -> Unit,
    onTradeFilter: (String?) -> Unit,
    onStatusFilter: (String) -> Unit,
    onReportClick: (Long) -> Unit,
    onNewReport: () -> Unit,
    onDuplicate: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onSettings: () -> Unit,
) {
    val colors = workColors()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            if (state.businessName.isBlank()) "FIELD LOG" else state.businessName.uppercase(),
            style = KickerStyle,
            color = colors.mut,
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Reports",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = com.beforeafterreport.core.designsystem.theme.SpaceGrotesk,
                    fontSize = 34.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                ),
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        WorkPrimaryButton("+ New report", onNewReport)
        Spacer(Modifier.height(12.dp))
        val hero = state.hero
        if (hero != null) {
            val pair = state.heroPairs.firstOrNull()
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(21.dp))
                    .background(colors.paper)
                    .padding(12.dp),
            ) {
                if (hero.isSample || hero.usesSamplePhotos) {
                    Text("SAMPLE ·", style = KickerStyle, color = colors.mut)
                }
                BeforeAfterDivider(
                    beforeModel = pair?.beforePhotoPath,
                    afterModel = pair?.afterPhotoPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text("Saved on this device", color = colors.mut, style = MaterialTheme.typography.bodyMedium)
                Text(hero.title, style = MaterialTheme.typography.titleLarge, color = colors.ink)
                WorkPrimaryButton("Open report", { onReportClick(hero.id) })
            }
            Spacer(Modifier.height(12.dp))
        }
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search client, title, address, trade, ref, area") },
            singleLine = true,
            shape = RoundedCornerShape(WorkDimens.InputRadius),
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All", "Draft", "Signed", "Sent"), key = { it }, contentType = { "status" }) { status ->
                FilterChip(
                    selected = state.statusFilter.equals(status, true),
                    onClick = { onStatusFilter(status) },
                    label = { Text(status) },
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "all-trades", contentType = "filter") {
                FilterChip(selected = state.tradeFilter == null, onClick = { onTradeFilter(null) }, label = { Text("All trades") })
            }
            items(state.trades, key = { it }, contentType = { "filter" }) { trade ->
                FilterChip(selected = state.tradeFilter == trade, onClick = { onTradeFilter(trade) }, label = { Text(trade) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (!state.isLoading && state.reports.isEmpty()) {
            EmptyState(
                title = "No reports yet",
                message = "Start a report or try a sample pair from the editor.",
                actionLabel = "+ New report",
                onAction = onNewReport,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.reports, key = { it.id }, contentType = { "report" }) { report ->
                    ReportRow(report, onReportClick, onDuplicate, onDelete)
                }
            }
        }
    }
}

@Composable
private fun ReportRow(
    report: ReportEntity,
    onOpen: (Long) -> Unit,
    onDuplicate: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val colors = workColors()
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WorkDimens.CardRadius))
            .background(colors.paper)
            .safeClickable { onOpen(report.id) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = null,
            contentDescription = null,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.soft),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(report.title, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Text(report.clientName.ifBlank { report.tradeName }, color = colors.mut)
        }
        StatusChip(report.status)
        IconButton(onClick = { menu = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Options")
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text("Open") }, onClick = { menu = false; onOpen(report.id) })
            DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menu = false; onDuplicate(report.id) })
            DropdownMenuItem(text = { Text("Delete") }, onClick = { menu = false; onDelete(report.id) })
        }
    }
}
