package com.beforeafterreport.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beforeafterreport.app.R
import com.beforeafterreport.app.ui.settings.SettingsRoute
import com.beforeafterreport.core.common.motion.HeaderLayout
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import com.beforeafterreport.core.designsystem.theme.workColors
import com.beforeafterreport.feature.reports.dashboard.ReportsDashboardRoute
import com.beforeafterreport.feature.templates.ui.TemplatesRoute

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
    onMotionPreview: () -> Unit,
) {
    val colors = workColors()
    val widthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val wrapTitle = HeaderLayout.wrapTitle(widthDp)
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(colors.bg)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_brand_mark),
                    contentDescription = "PDF Work Report",
                    modifier = Modifier
                        .size(33.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
                Text(
                    "PDF Work Report",
                    color = colors.ink,
                    fontSize = if (wrapTitle) 16.sp else 18.sp,
                    lineHeight = if (wrapTitle) 16.64.sp else 22.sp,
                    maxLines = if (wrapTitle) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .then(if (wrapTitle) Modifier.widthIn(max = 86.dp) else Modifier)
                        .semantics { contentDescription = "PDF Work Report" },
                )
                Text(
                    "Language",
                    color = colors.ink,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .safeClickable { onLanguage() }
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                )
                Text(
                    "Pro",
                    color = DeepBrand,
                    style = KickerStyle,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ElectricLime)
                        .safeClickable { onOpenPaywall("PLAN") }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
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
                    onMotionPreview = onMotionPreview,
                )
            }
        }
    }
}
