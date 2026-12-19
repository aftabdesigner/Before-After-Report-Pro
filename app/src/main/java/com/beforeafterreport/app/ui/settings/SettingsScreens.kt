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
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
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
    onPaywall: () -> Unit,
    onMotionPreview: () -> Unit = {},
) {
    val context = LocalContext.current
    val colors = workColors()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("WORKSPACE", style = KickerStyle, color = colors.mut)
            Text(if (state.isPro) "PDF Work Report Pro" else "Free plan · ${state.reportsUsed} / 5 reports", style = MaterialTheme.typography.titleLarge)
            if (!state.isPro) WorkPrimaryButton("Upgrade to Pro", onPaywall)
            WorkSecondaryButton("Business profile", onOpenCompany, Modifier.fillMaxWidth())
            WorkSecondaryButton("Restore purchases", onRestore, Modifier.fillMaxWidth())
            if (state.restoreMessage != null) Text(state.restoreMessage)
            Text("Paper size", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.paperSize == "A4", onClick = { onPaper("A4") }, label = { Text("A4") })
                FilterChip(selected = state.paperSize == "US Letter", onClick = { onPaper("US Letter") }, label = { Text("US Letter") })
            }
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Light", "Dark", "System").forEach { mode ->
                    FilterChip(selected = state.themeMode.equals(mode, true), onClick = { onTheme(mode.lowercase()) }, label = { Text(mode) })
                }
            }
            WorkSecondaryButton("Language", onLanguage, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Hide sample reports", modifier = Modifier.weight(1f))
                Switch(checked = state.hideSamples, onCheckedChange = onHideSamples)
            }
            WorkSecondaryButton("Replay first launch", onReplay, Modifier.fillMaxWidth())
            WorkSecondaryButton("Review activity", onReview, Modifier.fillMaxWidth())
            WorkSecondaryButton("Motion preview", onMotionPreview, Modifier.fillMaxWidth())
            WorkSecondaryButton("Export local JSON backup", onBackup, Modifier.fillMaxWidth())
            WorkSecondaryButton("Privacy policy", {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beforeafterreport.app/privacy")))
            }, Modifier.fillMaxWidth())
            WorkSecondaryButton("Terms of use", {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beforeafterreport.app/terms")))
            }, Modifier.fillMaxWidth())
        }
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
        topBar = {
            TopAppBar(
                title = { Text("Business profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            OutlinedTextField(company.companyName, { value -> onCompanyChange { it.copy(companyName = value) } }, Modifier.fillMaxWidth(), label = { Text("Company name") })
            OutlinedTextField(company.phone, { value -> onCompanyChange { it.copy(phone = value) } }, Modifier.fillMaxWidth(), label = { Text("Phone") })
            OutlinedTextField(company.email, { value -> onCompanyChange { it.copy(email = value) } }, Modifier.fillMaxWidth(), label = { Text("Email") })
            OutlinedTextField(company.address, { value -> onCompanyChange { it.copy(address = value) } }, Modifier.fillMaxWidth(), label = { Text("Address") })
            WorkSecondaryButton(if (company.logoPath.isNullOrBlank()) "Upload company logo" else "Replace company logo", {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Default timestamp watermark", modifier = Modifier.weight(1f))
                Switch(company.defaultTimestampWatermark, { checked -> onCompanyChange { it.copy(defaultTimestampWatermark = checked) } })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Default GPS watermark", modifier = Modifier.weight(1f))
                Switch(company.defaultGpsWatermark, { checked -> onCompanyChange { it.copy(defaultGpsWatermark = checked) } })
            }
        }
    }
}
