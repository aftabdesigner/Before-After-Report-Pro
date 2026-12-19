package com.beforeafterreport.feature.annotate.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.AnalyticsEvents
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.common.bitmap.BitmapDecodeHelper
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.PhotoSide
import com.beforeafterreport.core.database.ReportRepository
import com.beforeafterreport.feature.annotate.model.AnnotationCodec
import com.beforeafterreport.feature.annotate.model.AnnotationHistory
import com.beforeafterreport.feature.annotate.model.AnnotationShape
import com.beforeafterreport.feature.annotate.model.AnnotationType
import com.beforeafterreport.feature.annotate.model.NormPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@Immutable
data class AnnotateUiState(
    val photoPath: String? = null,
    val beforePath: String? = null,
    val afterPath: String? = null,
    val side: String = PhotoSide.BEFORE,
    val tool: AnnotationType = AnnotationType.ARROW,
    val shapes: List<AnnotationShape> = emptyList(),
    val comparison: Float = 0.5f,
    val pendingText: String = "",
    val missingPhoto: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val originalPhotoPath: String? = null,
)

sealed interface AnnotateEvent {
    data object Saved : AnnotateEvent
}

@HiltViewModel
class AnnotateViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val pairId: Long = savedStateHandle.get<Long>("pairId")
        ?: savedStateHandle.get<String>("pairId")?.toLongOrNull() ?: 0L
    private val side: String = savedStateHandle.get<String>("side") ?: PhotoSide.BEFORE

    private var history = AnnotationHistory()
    private val _uiState = MutableStateFlow(AnnotateUiState(side = side))
    val uiState: StateFlow<AnnotateUiState> = _uiState.asStateFlow()
    private val eventsChannel = Channel<AnnotateEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    init {
        viewModelScope.launch(io) {
            val pair = repository.getPair(pairId)
            val original = if (side == PhotoSide.AFTER) {
                pair?.afterOriginalPath ?: pair?.afterPhotoPath
            } else {
                pair?.beforeOriginalPath ?: pair?.beforePhotoPath
            }
            val existing = repository.annotationsForPairSide(pairId, side)
            val decoded = AnnotationCodec.decodeAll(existing.map { entity -> entity.payloadJson })
            history = AnnotationHistory(decoded)
            _uiState.update {
                it.copy(
                    photoPath = original,
                    originalPhotoPath = original,
                    beforePath = pair?.beforePhotoPath,
                    afterPath = pair?.afterPhotoPath,
                    shapes = decoded,
                    missingPhoto = original.isNullOrBlank(),
                    canUndo = history.canUndo(),
                    canRedo = history.canRedo(),
                )
            }
        }
    }

    fun onTool(tool: AnnotationType) = _uiState.update { it.copy(tool = tool) }
    fun onComparison(value: Float) = _uiState.update { it.copy(comparison = value.coerceIn(0f, 1f)) }
    fun onPendingText(value: String) = _uiState.update { it.copy(pendingText = value) }

    fun addShape(shape: AnnotationShape) {
        history.push(_uiState.value.shapes + shape)
        syncHistory()
    }

    fun undo() {
        history.undo()
        syncHistory()
    }

    fun redo() {
        history.redo()
        syncHistory()
    }

    fun clear() {
        history.push(emptyList())
        syncHistory()
    }

    fun discard() {
        _uiState.update { it.copy(shapes = emptyList()) }
    }

    private fun syncHistory() {
        _uiState.update {
            it.copy(
                shapes = history.current,
                canUndo = history.canUndo(),
                canRedo = history.canRedo(),
            )
        }
    }

    fun save() {
        viewModelScope.launch(io) {
            try {
                repository.replaceAnnotations(pairId, side, AnnotationCodec.encodeAll(_uiState.value.shapes))
                analytics.logEvent(AnalyticsEvents.ANNOTATION_SAVED)
                eventsChannel.send(AnnotateEvent.Saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                analytics.recordException(e, screen = "annotate", feature = "annotation")
            }
        }
    }
}

@Immutable
data class SignatureUiState(
    val role: String = "CLIENT",
    val strokes: List<List<NormPoint>> = emptyList(),
)

sealed interface SignatureEvent {
    data object Saved : SignatureEvent
}

@HiltViewModel
class SignatureViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    private val analytics: FirebaseLogUtils,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    private val reportId: Long = savedStateHandle.get<Long>("reportId")
        ?: savedStateHandle.get<String>("reportId")?.toLongOrNull() ?: 0L
    private val role: String = savedStateHandle.get<String>("role") ?: "CLIENT"

    private val _uiState = MutableStateFlow(SignatureUiState(role = role))
    val uiState: StateFlow<SignatureUiState> = _uiState.asStateFlow()
    private val eventsChannel = Channel<SignatureEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    fun startStroke(point: NormPoint) {
        _uiState.update { it.copy(strokes = it.strokes + listOf(listOf(point))) }
    }

    fun appendPoint(point: NormPoint) {
        _uiState.update { state ->
            if (state.strokes.isEmpty()) return@update state
            val last = state.strokes.last() + point
            state.copy(strokes = state.strokes.dropLast(1) + listOf(last))
        }
    }

    fun clear() = _uiState.update { it.copy(strokes = emptyList()) }

    fun save(cacheDir: File) {
        viewModelScope.launch(io) {
            try {
                val bitmap = Bitmap.createBitmap(800, 240, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(android.graphics.Color.WHITE)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.BLACK
                    strokeWidth = 6f
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                }
                _uiState.value.strokes.forEach { stroke ->
                    for (i in 1 until stroke.size) {
                        val a = stroke[i - 1]
                        val b = stroke[i]
                        canvas.drawLine(a.x * 800f, a.y * 240f, b.x * 800f, b.y * 240f, paint)
                    }
                }
                val file = File(cacheDir, "sig_${reportId}_${role}_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                BitmapDecodeHelper.recycleQuietly(bitmap)
                val report = repository.getReport(reportId) ?: return@launch
                val updated = if (role == "TECH") {
                    report.copy(technicianSignaturePath = file.absolutePath)
                } else {
                    report.copy(clientSignaturePath = file.absolutePath)
                }
                repository.updateReport(updated)
                analytics.logEvent(AnalyticsEvents.SIGNATURE_SAVED)
                eventsChannel.send(SignatureEvent.Saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                analytics.recordException(e, screen = "signature", feature = "signature")
            }
        }
    }
}
