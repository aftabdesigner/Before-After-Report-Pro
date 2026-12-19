package com.beforeafterreport.feature.reports.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.beforeafterreport.core.database.PhotoSide
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.designsystem.R
import com.beforeafterreport.core.designsystem.component.EmptyState
import com.beforeafterreport.core.designsystem.component.ErrorState
import com.beforeafterreport.core.designsystem.component.ReportCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    state: ReportDetailUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onClientNameChange: (String) -> Unit,
    onClientAddressChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onTechnicianChange: (String) -> Unit,
    onCaptionChange: (PhotoPairEntity, Boolean, String) -> Unit,
    onAddPair: () -> Unit,
    onDeletePair: (Long) -> Unit,
    onMovePair: (Long, Int) -> Unit,
    onCapture: (Long, String) -> Unit,
    onAnnotate: (Long, String) -> Unit,
    onSignature: (String) -> Unit,
    onExport: (Boolean) -> Unit,
    onTrySample: () -> Unit = {},
    onCompare: (Long) -> Unit = {},
    onPreviewPdf: () -> Unit = {},
) {
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(state.report?.title ?: stringResource(R.string.job_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.missing && state.report == null -> {
                ErrorState(
                    title = "Report not found",
                    message = "This report may have been deleted.",
                    modifier = Modifier.padding(padding),
                    actionLabel = "Back",
                    onAction = onBack,
                )
            }
            state.report == null -> {
                EmptyState(
                    title = "Loading report",
                    message = "Opening job details…",
                    modifier = Modifier.padding(padding),
                )
            }
            else -> {
                val report = state.report
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "progress", contentType = "progress") {
                        val signed = !report.clientSignaturePath.isNullOrBlank()
                        val complete = state.pairs.count { !it.beforePhotoPath.isNullOrBlank() && !it.afterPhotoPath.isNullOrBlank() }
                        val label = when {
                            signed -> "SIGNED"
                            complete > 0 && complete == state.pairs.size -> "READY FOR REVIEW"
                            state.pairs.any { !it.beforePhotoPath.isNullOrBlank() } -> "MATCH THE PAIR"
                            else -> "START WITH PHOTOS"
                        }
                        val progress = when (label) {
                            "SIGNED" -> 1f
                            "READY FOR REVIEW" -> 0.8f
                            "MATCH THE PAIR" -> 0.5f
                            else -> 0.2f
                        }
                        com.beforeafterreport.core.designsystem.component.FlowProgressBanner(
                            stateLabel = label,
                            progress = progress,
                            samplePrefix = report.isSample || report.usesSamplePhotos,
                        )
                    }
                    item(key = "fields", contentType = "fields") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(report.title, onTitleChange, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.job_title)) })
                            OutlinedTextField(report.clientName, onClientNameChange, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.client)) })
                            OutlinedTextField(report.clientAddress, onClientAddressChange, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.address)) })
                            OutlinedTextField(report.referenceNumber, { }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.reference)) }, enabled = false)
                            OutlinedTextField(report.technicianName, onTechnicianChange, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.technician)) })
                            OutlinedTextField(report.notes, onNotesChange, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.notes)) }, minLines = 3)
                            OutlinedButton(onClick = onTrySample, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.try_sample_pair)) }
                        }
                    }
                    items(state.pairs, key = { it.id }, contentType = { "pair" }) { pair ->
                        ReportCard {
                            Text(pair.areaLabel.ifBlank { "Photo pair ${pair.sortOrder + 1}" }, style = MaterialTheme.typography.titleMedium)
                            if (!pair.beforePhotoPath.isNullOrBlank() && !pair.afterPhotoPath.isNullOrBlank()) {
                                OutlinedButton(onClick = { onCompare(pair.id) }) { Text(stringResource(R.string.compare)) }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                PairPhotoSlot(
                                    label = stringResource(R.string.before),
                                    path = pair.beforePhotoPath,
                                    caption = pair.beforeCaption,
                                    onCaption = { onCaptionChange(pair, true, it) },
                                    onCapture = { onCapture(pair.id, PhotoSide.BEFORE) },
                                    onAnnotate = { onAnnotate(pair.id, PhotoSide.BEFORE) },
                                    modifier = Modifier.weight(1f),
                                )
                                PairPhotoSlot(
                                    label = stringResource(R.string.after),
                                    path = pair.afterPhotoPath,
                                    caption = pair.afterCaption,
                                    onCaption = { onCaptionChange(pair, false, it) },
                                    onCapture = { onCapture(pair.id, PhotoSide.AFTER) },
                                    onAnnotate = { onAnnotate(pair.id, PhotoSide.AFTER) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onMovePair(pair.id, -1) }) { Text(stringResource(R.string.up)) }
                                OutlinedButton(onClick = { onMovePair(pair.id, 1) }) { Text(stringResource(R.string.down)) }
                                OutlinedButton(onClick = { onDeletePair(pair.id) }) { Text(stringResource(R.string.delete)) }
                            }
                        }
                    }
                    item(key = "actions", contentType = "actions") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onAddPair, modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.add_photo_pair))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onSignature("CLIENT") }, modifier = Modifier.weight(1f)) {
                                    Text(if (report.clientSignaturePath == null) "Client sign" else "Client signed")
                                }
                                OutlinedButton(onClick = { onSignature("TECH") }, modifier = Modifier.weight(1f)) {
                                    Text(if (report.technicianSignaturePath == null) "Tech sign" else "Tech signed")
                                }
                            }
                            if (state.errorMessage != null) {
                                Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                            }
                            Button(
                                onClick = onPreviewPdf,
                                enabled = !state.isExporting,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(stringResource(R.string.preview_pdf)) }
                            Button(
                                onClick = { onExport(false) },
                                enabled = !state.isExporting,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(if (state.isExporting) "Exporting…" else "Share PDF") }
                            if (!state.isPro) {
                                OutlinedButton(
                                    onClick = { onExport(true) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text(stringResource(R.string.export_clean_pdf)) }
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PairPhotoSlot(
    label: String,
    path: String?,
    caption: String,
    onCaption: (String) -> Unit,
    onCapture: () -> Unit,
    onAnnotate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        if (path.isNullOrBlank()) {
            OutlinedButton(onClick = onCapture, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.capture)) }
        } else {
            AsyncImage(
                model = path,
                contentDescription = label,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentScale = ContentScale.Crop,
            )
            Row {
                OutlinedButton(onClick = onCapture) { Text(stringResource(R.string.retake)) }
                Spacer(Modifier.size(4.dp))
                OutlinedButton(onClick = onAnnotate) { Text(stringResource(R.string.annotate)) }
            }
        }
        OutlinedTextField(caption, onCaption, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.caption)) }, singleLine = true)
    }
}
