package com.beforeafterreport.feature.capture.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun CaptureRoute(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CaptureViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    CaptureEvent.Saved -> onSaved()
                }
            }
        }
    }
    CaptureScreen(
        state = state,
        imageCapture = viewModel.imageCapture,
        onBack = onBack,
        onPermissionResult = viewModel::onPermissionResult,
        onCameraUnavailable = viewModel::onCameraUnavailable,
        onSideChange = viewModel::onSideChange,
        onGhostOpacity = viewModel::onGhostOpacity,
        onFlashToggle = viewModel::onFlashToggle,
        onTimestampToggle = viewModel::onTimestampToggle,
        onGpsToggle = viewModel::onGpsToggle,
        onCapture = viewModel::capture,
        onImport = viewModel::importFromGallery,
        onGridToggle = viewModel::onGridToggle,
        onRotate = viewModel::onRotate,
        onRetake = viewModel::retake,
        onConfirmReview = viewModel::confirmReview,
    )
}
