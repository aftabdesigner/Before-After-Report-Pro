package com.beforeafterreport.feature.capture.ui

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.R
import androidx.camera.core.ImageCapture
import coil3.compose.AsyncImage
import com.beforeafterreport.core.camera.capture.CameraPreview
import com.beforeafterreport.core.camera.permission.CameraPermissions
import com.beforeafterreport.core.database.PhotoSide
import com.beforeafterreport.core.designsystem.component.ErrorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(
    state: CaptureUiState,
    imageCapture: ImageCapture,
    onBack: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onCameraUnavailable: () -> Unit,
    onSideChange: (String) -> Unit,
    onGhostOpacity: (Float) -> Unit,
    onFlashToggle: () -> Unit,
    onTimestampToggle: (Boolean) -> Unit,
    onGpsToggle: (Boolean) -> Unit,
    onCapture: () -> Unit,
    onImport: (Uri) -> Unit,
    onGridToggle: () -> Unit = {},
    onRotate: () -> Unit = {},
    onRetake: () -> Unit = {},
    onConfirmReview: () -> Unit = {},
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> onPermissionResult(granted) }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onImport(uri) }

    LaunchedEffect(Unit) {
        val granted = CameraPermissions.hasCamera(context)
        onPermissionResult(granted)
        if (!granted) permissionLauncher.launch(Manifest.permission.CAMERA)
        if (!CameraPermissions.hasCameraHardware(context)) onCameraUnavailable()
    }

    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(if (state.side == PhotoSide.AFTER) "After photo" else "Before photo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onFlashToggle) {
                        Icon(
                            if (state.flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            contentDescription = "Flash",
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !state.cameraPermissionGranted || !state.cameraAvailable -> {
                        ErrorState(
                            title = if (!state.cameraPermissionGranted) "Camera permission needed" else "Camera unavailable",
                            message = "You can still import a Before or After photo from the gallery.",
                            actionLabel = "Import from gallery",
                            onAction = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                        )
                    }
                    else -> {
                        CameraPreview(
                            flashEnabled = state.flashEnabled,
                            imageCapture = imageCapture,
                            modifier = Modifier.fillMaxSize(),
                            onCameraUnavailable = onCameraUnavailable,
                        )
                        if (state.side == PhotoSide.AFTER && !state.beforePhotoPath.isNullOrBlank()) {
                            AsyncImage(
                                model = state.beforePhotoPath,
                                contentDescription = "Before ghost overlay",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(0.4f),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        if (state.gridEnabled) {
                            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                val stepX = size.width / 3f
                                val stepY = size.height / 3f
                                for (i in 1..2) {
                                    drawLine(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f), androidx.compose.ui.geometry.Offset(stepX * i, 0f), androidx.compose.ui.geometry.Offset(stepX * i, size.height), 2f)
                                    drawLine(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f), androidx.compose.ui.geometry.Offset(0f, stepY * i), androidx.compose.ui.geometry.Offset(size.width, stepY * i), 2f)
                                }
                            }
                        }
                        if (state.reviewPath != null) {
                            AsyncImage(
                                model = state.reviewPath,
                                contentDescription = "Captured photo review",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.side == PhotoSide.BEFORE,
                        onClick = { onSideChange(PhotoSide.BEFORE) },
                        label = { Text(stringResource(R.string.before)) },
                    )
                    FilterChip(
                        selected = state.side == PhotoSide.AFTER,
                        onClick = { onSideChange(PhotoSide.AFTER) },
                        label = { Text(stringResource(R.string.after)) },
                    )
                    FilterChip(selected = state.gridEnabled, onClick = onGridToggle, label = { Text(stringResource(R.string.grid)) })
                    FilterChip(selected = state.rotationDegrees != 0f, onClick = onRotate, label = { Text(stringResource(R.string.rotate)) })
                }
                if (state.locationDeniedHint) {
                    Text(stringResource(R.string.location_denied))
                }
                if (state.reviewPath != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.retake)) }
                        Button(onClick = onConfirmReview, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.use_photo)) }
                    }
                }
                if (state.side == PhotoSide.AFTER) {
                    Text(stringResource(R.string.ghost_overlay, (state.ghostOpacity * 100).toInt()))
                    Slider(
                        value = state.ghostOpacity,
                        onValueChange = onGhostOpacity,
                        valueRange = 0f..0.8f,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Timestamp", modifier = Modifier.weight(1f))
                    Switch(checked = state.timestampEnabled, onCheckedChange = onTimestampToggle)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("GPS stamp", modifier = Modifier.weight(1f))
                    Switch(checked = state.gpsEnabled, onCheckedChange = onGpsToggle)
                }
                if (state.errorMessage != null) {
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = onCapture,
                    enabled = state.cameraPermissionGranted && state.cameraAvailable && !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (state.isSaving) "Saving…" else "Capture") }
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.import_gallery)) }
            }
        }
    }
}
