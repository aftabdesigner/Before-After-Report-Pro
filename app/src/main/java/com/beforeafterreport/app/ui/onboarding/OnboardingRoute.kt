package com.beforeafterreport.app.ui.onboarding

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun OnboardingRoute(
    onFinishedToReports: () -> Unit,
    onFinishedToEditor: (Long) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(state.selectedLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(state.selectedLanguage))
    }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    OnboardingEvent.FinishedToReports -> onFinishedToReports()
                    is OnboardingEvent.FinishedToEditor -> onFinishedToEditor(event.reportId)
                }
            }
        }
    }
    OnboardingScreen(
        state = state,
        onQuery = viewModel::onQuery,
        onLanguage = viewModel::onLanguage,
        onTrade = viewModel::onTrade,
        onCompanyName = viewModel::onCompanyName,
        onNext = viewModel::next,
        onPrevious = viewModel::previous,
        onSkip = viewModel::skipToReports,
        onStartFirst = viewModel::startFirstReport,
    )
}
