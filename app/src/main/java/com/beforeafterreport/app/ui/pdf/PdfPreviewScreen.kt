package com.beforeafterreport.app.ui.pdf

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beforeafterreport.core.designsystem.R as DsR
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.billing.BillingService
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.core.database.ReportStatus
import com.beforeafterreport.core.database.datastore.AppPreferences
import com.beforeafterreport.core.designsystem.component.WorkPrimaryButton
import com.beforeafterreport.core.designsystem.component.WorkSecondaryButton
import com.beforeafterreport.core.pdf.PdfExportRequest
import com.beforeafterreport.core.pdf.PdfReportGenerator
import com.beforeafterreport.core.pdf.layout.PdfLayoutMath
import com.beforeafterreport.core.pdf.share.PdfShareHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PdfPreviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    private val generator: PdfReportGenerator,
    private val billingService: BillingService,
    private val preferences: AppPreferences,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    val reportId: Long = savedStateHandle.get<Long>("reportId")
        ?: savedStateHandle.get<String>("reportId")?.toLongOrNull() ?: 0L

    fun export(share: Boolean, onDone: (File?) -> Unit) {
        viewModelScope.launch(io) {
            val isPro = billingService.isPro.value
            val file = generator.generate(PdfExportRequest(reportId, isPro, sideBySide = true))
            if (file != null && share) {
                PdfShareHelper.share(context, file, "${context.packageName}.fileprovider")
            }
            onDone(file)
        }
    }

    fun pageCount(onCount: (Int) -> Unit) {
        viewModelScope.launch(io) {
            onCount(PdfLayoutMath.pageCountForPairs(repository.pairCount(reportId)))
        }
    }

    fun paper(onPaper: (String) -> Unit) {
        viewModelScope.launch(io) { onPaper(preferences.paperSize.first()) }
    }

    fun markSent() {
        viewModelScope.launch(io) {
            val report = repository.getReport(reportId) ?: return@launch
            repository.updateReport(report.copy(status = ReportStatus.SENT))
        }
    }

    fun logFeedback(sample: Boolean, ready: Boolean, reason: String?) {
        viewModelScope.launch(io) {
            val bucket = if (sample) "sample" else "job"
            val key = if (ready) "${bucket}_ready" else "${bucket}_needs_work"
            val current = preferences.activityJson.first()
            val next = current.removeSuffix("}").let { body ->
                val prefix = if (body.endsWith("{") || body == "{") body else "$body,"
                "$prefix\"$key\":1,\"reason\":\"${reason.orEmpty()}\"}"
            }
            preferences.setActivityJson(if (current == "{}") "{\"$key\":1}" else next)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPreviewRoute(
    onBack: () -> Unit,
    viewModel: PdfPreviewViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    var pages by remember { mutableStateOf(1) }
    var paper by remember { mutableStateOf("A4") }
    var feedback by remember { mutableStateOf(false) }
    var needsWork by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.pageCount { pages = it }
        viewModel.paper { paper = it }
    }
    Scaffold(
        contentWindowInsets = com.beforeafterreport.core.designsystem.component.standaloneContentInsets(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(DsR.string.pdf_preview_pages, pages)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = paper == "A4", onClick = { paper = "A4" }, label = { Text(stringResource(DsR.string.a4)) })
                FilterChip(selected = paper == "US Letter", onClick = { paper = "US Letter" }, label = { Text(stringResource(DsR.string.us_letter)) })
            }
            Text(stringResource(DsR.string.paper_size_value, paper))
            WorkSecondaryButton(stringResource(DsR.string.save_pdf), {
                viewModel.export(share = false) { feedback = it != null }
            }, Modifier.fillMaxWidth())
            WorkPrimaryButton(stringResource(DsR.string.share), {
                viewModel.export(share = true) { feedback = it != null }
            })
            WorkSecondaryButton("Mark as sent", {
                viewModel.markSent()
            }, Modifier.fillMaxWidth())
            if (feedback) {
                Text(stringResource(DsR.string.pdf_ready_question))
                WorkPrimaryButton("Yes, client-ready", {
                    viewModel.logFeedback(sample = false, ready = true, reason = null)
                    feedback = false
                })
                WorkSecondaryButton("Needs work", { needsWork = true }, Modifier.fillMaxWidth())
            }
            if (needsWork) {
                listOf("Photo alignment", "Report layout", "Missing information", "Hard to use").forEach { reason ->
                    WorkSecondaryButton(reason, {
                        viewModel.logFeedback(sample = false, ready = false, reason = reason)
                        needsWork = false
                        feedback = false
                    }, Modifier.fillMaxWidth())
                }
            }
        }
    }
}
