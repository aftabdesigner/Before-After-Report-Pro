package com.beforeafterreport.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import com.beforeafterreport.core.designsystem.theme.workColors
import com.beforeafterreport.feature.reports.dashboard.ReportsDashboardRoute
import com.beforeafterreport.feature.templates.ui.TemplatesRoute
import com.beforeafterreport.app.ui.settings.SettingsRoute

enum class HomeTab { Reports, Templates, Settings }

@Composable
fun HomeShell(
    tab: HomeTab,
    onTab: (HomeTab) -> Unit,
    onOpenReport: (Long) -> Unit,
    onOpenPaywall: (String) -> Unit,
    onOpenCompany: () -> Unit,
    onReplay: () -> Unit,
    onLanguage: () -> Unit,
    onReview: () -> Unit,
) {
    val colors = workColors()
    Scaffold(
        topBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(colors.bg)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("▣", color = colors.ink, modifier = Modifier.padding(end = 8.dp))
                Text("PDF Work Report", color = colors.ink, modifier = Modifier.weight(1f))
                Text(
                    "Pro",
                    color = DeepBrand,
                    style = KickerStyle,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ElectricLime)
                        .safeClickable { onOpenPaywall("PLAN") }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .padding(12.dp)
                    .clip(RoundedCornerShape(WorkDimens.DockRadius)),
                containerColor = colors.paper,
            ) {
                NavigationBarItem(
                    selected = tab == HomeTab.Reports,
                    onClick = { onTab(HomeTab.Reports) },
                    icon = { Icon(Icons.Outlined.Description, contentDescription = "Reports") },
                    label = { Text("Reports") },
                )
                NavigationBarItem(
                    selected = tab == HomeTab.Templates,
                    onClick = { onTab(HomeTab.Templates) },
                    icon = { Icon(Icons.Outlined.DashboardCustomize, contentDescription = "Templates") },
                    label = { Text("Templates") },
                )
                NavigationBarItem(
                    selected = tab == HomeTab.Settings,
                    onClick = { onTab(HomeTab.Settings) },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                )
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                HomeTab.Reports -> ReportsDashboardRoute(
                    onOpenReport = onOpenReport,
                    onOpenTemplates = { onTab(HomeTab.Templates) },
                    onOpenPaywall = onOpenPaywall,
                    onOpenSettings = { onTab(HomeTab.Settings) },
                )
                HomeTab.Templates -> TemplatesRoute(
                    onBack = { onTab(HomeTab.Reports) },
                    onReportCreated = onOpenReport,
                    onPaywall = onOpenPaywall,
                )
                HomeTab.Settings -> SettingsRoute(
                    onBack = { onTab(HomeTab.Reports) },
                    onOpenCompany = onOpenCompany,
                    onReplay = onReplay,
                    onLanguage = onLanguage,
                    onReview = onReview,
                    onPaywall = onOpenPaywall,
                )
            }
        }
    }
}
