package com.beforeafterreport.app.ui.settings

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
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onBack = onBack,
        onOpenCompany = onOpenCompany,
        onRestore = viewModel::restorePurchases,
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
