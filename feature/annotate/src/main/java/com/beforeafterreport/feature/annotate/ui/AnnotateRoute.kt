package com.beforeafterreport.feature.annotate.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun AnnotateRoute(
    onBack: () -> Unit,
    viewModel: AnnotateViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    AnnotateEvent.Saved -> onBack()
                }
            }
        }
    }
    AnnotateScreen(
        state = state,
        onBack = onBack,
        onTool = viewModel::onTool,
        onComparison = viewModel::onComparison,
        onPendingText = viewModel::onPendingText,
        onAddShape = viewModel::addShape,
        onUndo = viewModel::undo,
        onClear = viewModel::clear,
        onSave = viewModel::save,
        onRedo = viewModel::redo,
        onDiscard = {
            viewModel.discard()
            onBack()
        },
    )
}

@Composable
fun SignatureRoute(
    onBack: () -> Unit,
    viewModel: SignatureViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    SignatureEvent.Saved -> onBack()
                }
            }
        }
    }
    SignatureScreen(
        state = state,
        onBack = onBack,
        onStart = viewModel::startStroke,
        onMove = viewModel::appendPoint,
        onClear = viewModel::clear,
        onSave = { viewModel.save(context.cacheDir) },
    )
}
