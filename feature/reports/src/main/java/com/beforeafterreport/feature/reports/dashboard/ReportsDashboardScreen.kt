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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.component.BeforeAfterDivider
import com.beforeafterreport.core.designsystem.component.EmptyState
import com.beforeafterreport.core.designsystem.component.StatusChip
import com.beforeafterreport.core.designsystem.component.WorkPrimaryButton
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.SpaceGrotesk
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
            if (state.businessName.isBlank()) stringResource(R.string.field_log) else state.businessName.uppercase(),
            style = KickerStyle,
            color = colors.mut,
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.nav_reports),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SpaceGrotesk,
                    fontSize = 34.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                ),
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        WorkPrimaryButton("+ ${stringResource(R.string.new_report)}", onNewReport)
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
                    Text(stringResource(R.string.sample_job), style = KickerStyle, color = colors.mut)
                }
                BeforeAfterDivider(
                    beforeModel = pair?.beforePhotoPath,
                    afterModel = pair?.afterPhotoPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(273.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.saved_on_device), color = colors.mut, style = MaterialTheme.typography.bodyMedium)
                Text(hero.title, style = MaterialTheme.typography.titleLarge, color = colors.ink)
                WorkPrimaryButton(stringResource(R.string.open_report), { onReportClick(hero.id) })
            }
            Spacer(Modifier.height(12.dp))
        }
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_reports_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(WorkDimens.InputRadius),
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                listOf(
                    "All" to R.string.filter_all,
                    "Draft" to R.string.status_draft,
                    "Signed" to R.string.status_signed,
                    "Sent" to R.string.status_sent,
                ),
                key = { it.first },
                contentType = { "status" },
            ) { status ->
                FilterChip(
                    selected = state.statusFilter.equals(status.first, true),
                    onClick = { onStatusFilter(status.first) },
                    label = { Text(stringResource(status.second)) },
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "all-trades", contentType = "filter") {
                FilterChip(selected = state.tradeFilter == null, onClick = { onTradeFilter(null) }, label = { Text(stringResource(R.string.all_trades)) })
            }
            items(state.trades, key = { it }, contentType = { "filter" }) { trade ->
                FilterChip(selected = state.tradeFilter == trade, onClick = { onTradeFilter(trade) }, label = { Text(trade) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (!state.isLoading && state.reports.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.no_reports_yet),
                message = stringResource(R.string.no_reports_message),
                actionLabel = "+ ${stringResource(R.string.new_report)}",
                onAction = onNewReport,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.reports, key = { it.id }, contentType = { "report" }) { report ->
                    ReportRow(report, state.thumbnails[report.id], onReportClick, onDuplicate, onDelete)
                }
            }
        }
    }
}

@Composable
private fun ReportRow(
    report: ReportEntity,
    thumbnailPath: String?,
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
            model = thumbnailPath,
            contentDescription = report.title,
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
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.options))
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.open)) }, onClick = { menu = false; onOpen(report.id) })
            DropdownMenuItem(text = { Text(stringResource(R.string.duplicate)) }, onClick = { menu = false; onDuplicate(report.id) })
            DropdownMenuItem(text = { Text(stringResource(R.string.delete)) }, onClick = { menu = false; onDelete(report.id) })
        }
    }
}
