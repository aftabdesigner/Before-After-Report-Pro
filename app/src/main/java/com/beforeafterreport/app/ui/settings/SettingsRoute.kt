package com.beforeafterreport.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenCompany: () -> Unit,
    onReplay: () -> Unit = {},
    onLanguage: () -> Unit = {},
    onReview: () -> Unit = {},
    onPaywall: (String) -> Unit = {},
    onMotionPreview: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.restoreBackup(uri)
    }
    SettingsScreen(
        state = state,
        onBack = onBack,
        onOpenCompany = onOpenCompany,
        onRestore = viewModel::restorePurchases,
        onPaper = viewModel::setPaper,
        onTheme = viewModel::setTheme,
        onHideSamples = viewModel::setHideSamples,
        onReplay = {
            viewModel.replayFirstLaunch()
            onReplay()
        },
        onLanguage = onLanguage,
        onReview = onReview,
        onBackup = { exportLauncher.launch("pdf-work-report-backup.json") },
        onRestoreBackup = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
        onPaywall = { onPaywall("PLAN") },
        onMotionPreview = onMotionPreview,
    )
}

@Composable
fun CompanyProfileRoute(
    onBack: () -> Unit,
    onPaywall: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is SettingsEvent.Paywall -> onPaywall(event.reason)
                }
            }
        }
    }
    CompanyProfileScreen(
        state = state,
        onBack = onBack,
        onCompanyChange = viewModel::updateCompany,
        onLogoPicked = viewModel::onLogoPicked,
    )
}
