package com.beforeafterreport.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.app.R
import com.beforeafterreport.app.ui.settings.SettingsRoute
import com.beforeafterreport.core.billing.entitlement.EntitlementRepository
import com.beforeafterreport.core.common.locale.LanguageFlags
import com.beforeafterreport.core.common.motion.HeaderLayout
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.designsystem.R as DsR
import com.beforeafterreport.core.designsystem.component.safeClickable
import com.beforeafterreport.core.designsystem.theme.DeepBrand
import com.beforeafterreport.core.designsystem.theme.ElectricLime
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.WordmarkStyle
import com.beforeafterreport.core.designsystem.theme.WorkDimens
import com.beforeafterreport.core.designsystem.theme.workColors
import com.beforeafterreport.feature.reports.dashboard.ReportsDashboardRoute
import com.beforeafterreport.feature.templates.ui.TemplatesRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class HomeTab { Reports, Templates, Settings }

data class HomeHeaderState(
    val languageTag: String = "en",
    val isPro: Boolean = false,
    val reportsUsed: Int = 0,
)

@HiltViewModel
class HomeHeaderViewModel @Inject constructor(
    preferences: AppPreferences,
    entitlementRepository: EntitlementRepository,
) : ViewModel() {
    val state = combine(preferences.languageTag, entitlementRepository.snapshot) { tag, entitlement ->
        HomeHeaderState(tag, entitlement.isPro, entitlement.reportsUsed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeHeaderState())
}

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
    headerViewModel: HomeHeaderViewModel = hiltViewModel(),
) {
    val colors = workColors()
    val widthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val wrapTitle = HeaderLayout.wrapTitle(widthDp)
    val header by headerViewModel.state.collectAsStateWithLifecycle()
    val wordmark = stringResource(DsR.string.app_name)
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
                    contentDescription = wordmark,
                    modifier = Modifier
                        .size(33.dp)
                        .clip(RoundedCornerShape(percent = 23)),
                )
                Text(
                    wordmark,
                    color = colors.ink,
                    style = WordmarkStyle.copy(
                        fontSize = if (wrapTitle) 16.sp else 18.sp,
                        lineHeight = if (wrapTitle) 16.64.sp else 22.sp,
                    ),
                    maxLines = if (wrapTitle) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .then(if (wrapTitle) Modifier.widthIn(max = 86.dp) else Modifier)
                        .semantics { contentDescription = wordmark },
                )
                Image(
                    painter = painterResource(LanguageFlags.drawableRes(header.languageTag)),
                    contentDescription = stringResource(DsR.string.language),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .safeClickable { onLanguage() },
                    contentScale = ContentScale.Crop,
                )
                Text(
                    if (header.isPro) stringResource(DsR.string.pro_label)
                    else stringResource(DsR.string.free_quota, header.reportsUsed),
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
                    icon = { Icon(Icons.Outlined.Description, contentDescription = stringResource(DsR.string.nav_reports)) },
                    label = { Text(stringResource(DsR.string.nav_reports)) },
                )
                NavigationBarItem(
                    selected = tab == HomeTab.Templates,
                    onClick = { onTab(HomeTab.Templates) },
                    icon = { Icon(Icons.Outlined.DashboardCustomize, contentDescription = stringResource(DsR.string.nav_templates)) },
                    label = { Text(stringResource(DsR.string.nav_templates)) },
                )
                NavigationBarItem(
                    selected = tab == HomeTab.Settings,
                    onClick = { onTab(HomeTab.Settings) },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = stringResource(DsR.string.nav_settings)) },
                    label = { Text(stringResource(DsR.string.nav_settings)) },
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
