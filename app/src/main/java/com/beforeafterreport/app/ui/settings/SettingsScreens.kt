package com.beforeafterreport.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.component.WorkPrimaryButton
import com.beforeafterreport.core.designsystem.component.WorkSecondaryButton
import com.beforeafterreport.core.designsystem.theme.KickerStyle
import com.beforeafterreport.core.designsystem.theme.workColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onOpenCompany: () -> Unit,
    onRestore: () -> Unit,
    onPaper: (String) -> Unit,
    onTheme: (String) -> Unit,
    onHideSamples: (Boolean) -> Unit,
    onReplay: () -> Unit,
    onLanguage: () -> Unit,
    onReview: () -> Unit,
    onBackup: () -> Unit,
    onRestoreBackup: () -> Unit = {},
    onPaywall: () -> Unit,
    onMotionPreview: () -> Unit = {},
) {
    val context = LocalContext.current
    val colors = workColors()
    Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.nav_settings), style = MaterialTheme.typography.headlineSmall, color = colors.ink)
            Text(stringResource(R.string.workspace), style = KickerStyle, color = colors.mut)
            Text(
                if (state.isPro) stringResource(R.string.paywall_title)
                else stringResource(R.string.free_plan_usage, state.reportsUsed),
                style = MaterialTheme.typography.titleLarge,
            )
            if (!state.isPro) WorkPrimaryButton(stringResource(R.string.upgrade_to_pro), onPaywall)
            WorkSecondaryButton(stringResource(R.string.business_profile), onOpenCompany, Modifier.fillMaxWidth())
            WorkSecondaryButton(stringResource(R.string.restore_purchases), onRestore, Modifier.fillMaxWidth())
            if (state.restoreMessage != null) Text(state.restoreMessage)
            Text(stringResource(R.string.paper_size), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.paperSize == "A4", onClick = { onPaper("A4") }, label = { Text(stringResource(R.string.a4)) })
                FilterChip(selected = state.paperSize == "US Letter", onClick = { onPaper("US Letter") }, label = { Text(stringResource(R.string.us_letter)) })
            }
            Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "light" to R.string.theme_light,
                    "dark" to R.string.theme_dark,
                    "system" to R.string.theme_system,
                ).forEach { mode ->
                    FilterChip(selected = state.themeMode.equals(mode.first, true), onClick = { onTheme(mode.first) }, label = { Text(stringResource(mode.second)) })
                }
            }
            WorkSecondaryButton(stringResource(R.string.language), onLanguage, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.hide_sample_reports), modifier = Modifier.weight(1f))
                Switch(checked = state.hideSamples, onCheckedChange = onHideSamples)
            }
            WorkSecondaryButton(stringResource(R.string.replay_first_launch), onReplay, Modifier.fillMaxWidth())
            WorkSecondaryButton(stringResource(R.string.review_activity), onReview, Modifier.fillMaxWidth())
            WorkSecondaryButton(stringResource(R.string.motion_preview), onMotionPreview, Modifier.fillMaxWidth())
            WorkSecondaryButton(stringResource(R.string.export_backup), onBackup, Modifier.fillMaxWidth())
            WorkSecondaryButton(stringResource(R.string.restore_backup), onRestoreBackup, Modifier.fillMaxWidth())
            if (state.backupMessage != null) Text(state.backupMessage)
            WorkSecondaryButton(stringResource(R.string.privacy_policy), {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beforeafterreport.app/privacy")))
            }, Modifier.fillMaxWidth())
            WorkSecondaryButton(stringResource(R.string.terms_of_use), {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beforeafterreport.app/terms")))
            }, Modifier.fillMaxWidth())
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyProfileScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onCompanyChange: ((CompanyProfileEntity) -> CompanyProfileEntity) -> Unit,
    onLogoPicked: (Uri) -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onLogoPicked(uri)
    }
    val company = state.company
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.business_profile)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(company.companyName, { value -> onCompanyChange { it.copy(companyName = value) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.company_name)) })
            OutlinedTextField(company.phone, { value -> onCompanyChange { it.copy(phone = value) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.phone)) })
            OutlinedTextField(company.email, { value -> onCompanyChange { it.copy(email = value) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.email)) })
            OutlinedTextField(company.address, { value -> onCompanyChange { it.copy(address = value) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.address)) })
            WorkSecondaryButton(if (company.logoPath.isNullOrBlank()) stringResource(R.string.upload_logo) else stringResource(R.string.replace_logo), {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.watermark_timestamp), modifier = Modifier.weight(1f))
                Switch(company.defaultTimestampWatermark, { checked -> onCompanyChange { it.copy(defaultTimestampWatermark = checked) } })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.watermark_gps), modifier = Modifier.weight(1f))
                Switch(company.defaultGpsWatermark, { checked -> onCompanyChange { it.copy(defaultGpsWatermark = checked) } })
            }
        }
    }
}
