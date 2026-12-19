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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onOpenCompany: () -> Unit,
    onRestore: () -> Unit,
) {
    val context = LocalContext.current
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(if (state.isPro) "Pro plan active" else "Free plan", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onOpenCompany, modifier = Modifier.fillMaxWidth()) { Text("Company profile") }
            OutlinedButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) { Text("Restore purchases") }
            if (state.restoreMessage != null) {
                Text(state.restoreMessage)
            }
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beforeafterreport.app/privacy")))
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Privacy policy") }
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beforeafterreport.app/terms")))
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Terms of use") }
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
                title = { Text("Company profile") },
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
            OutlinedTextField(
                value = company.companyName,
                onValueChange = { value -> onCompanyChange { it.copy(companyName = value) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Company name") },
            )
            OutlinedTextField(
                value = company.phone,
                onValueChange = { value -> onCompanyChange { it.copy(phone = value) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Phone") },
            )
            OutlinedTextField(
                value = company.email,
                onValueChange = { value -> onCompanyChange { it.copy(email = value) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
            )
            OutlinedTextField(
                value = company.address,
                onValueChange = { value -> onCompanyChange { it.copy(address = value) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Address") },
            )
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (company.logoPath.isNullOrBlank()) "Upload company logo" else "Replace company logo")
            }
            if (!state.isPro) {
                Text("Custom logo on PDFs is a Pro feature.", style = MaterialTheme.typography.bodyMedium)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Default timestamp watermark", modifier = Modifier.weight(1f))
                Switch(
                    checked = company.defaultTimestampWatermark,
                    onCheckedChange = { checked -> onCompanyChange { it.copy(defaultTimestampWatermark = checked) } },
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Default GPS watermark", modifier = Modifier.weight(1f))
                Switch(
                    checked = company.defaultGpsWatermark,
                    onCheckedChange = { checked -> onCompanyChange { it.copy(defaultGpsWatermark = checked) } },
                )
            }
        }
    }
}
