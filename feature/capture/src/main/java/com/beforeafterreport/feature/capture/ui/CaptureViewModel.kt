package com.beforeafterreport.feature.capture.ui

import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beforeafterreport.core.analytics.AnalyticsEvents
import com.beforeafterreport.core.analytics.FirebaseLogUtils
import com.beforeafterreport.core.camera.capture.PhotoStore
import com.beforeafterreport.core.camera.capture.buildImageCapture
import com.beforeafterreport.core.camera.location.LocationHelper
import com.beforeafterreport.core.camera.watermark.WatermarkBurner
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.PhotoSide
import com.beforeafterreport.core.database.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume

@Immutable
data class CaptureUiState(
    val side: String = PhotoSide.BEFORE,
    val ghostOpacity: Float = 0.4f,
    val flashEnabled: Boolean = false,
    val timestampEnabled: Boolean = true,
    val gpsEnabled: Boolean = false,
    val beforePhotoPath: String? = null,
    val cameraAvailable: Boolean = true,
    val cameraPermissionGranted: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val gridEnabled: Boolean = false,
    val rotationDegrees: Float = 0f,
    val reviewPath: String? = null,
    val locationDeniedHint: Boolean = false,
)

sealed interface CaptureEvent {
    data object Saved : CaptureEvent
}

@HiltViewModel
class CaptureViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ReportRepository,
    private val photoStore: PhotoStore,
    private val watermarkBurner: WatermarkBurner,
    private val locationHelper: LocationHelper,
    private val analytics: FirebaseLogUtils,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {

    private val reportId: Long = savedStateHandle.get<Long>("reportId")
        ?: savedStateHandle.get<String>("reportId")?.toLongOrNull() ?: 0L
    private val pairId: Long = savedStateHandle.get<Long>("pairId")
        ?: savedStateHandle.get<String>("pairId")?.toLongOrNull() ?: 0L
    private val initialSide: String = savedStateHandle.get<String>("side") ?: PhotoSide.BEFORE

    private val _uiState = MutableStateFlow(CaptureUiState(side = initialSide))
    val uiState: StateFlow<CaptureUiState> = _uiState.asStateFlow()

    private val eventsChannel = Channel<CaptureEvent>(Channel.BUFFERED)
    val events = eventsChannel.receiveAsFlow()

    var imageCapture: ImageCapture = buildImageCapture(false)
        private set

    init {
        viewModelScope.launch(io) {
            val pair = repository.getPair(pairId)
            val company = repository.getCompany()
            _uiState.update {
                it.copy(
                    beforePhotoPath = pair?.beforePhotoPath,
                    timestampEnabled = company?.defaultTimestampWatermark ?: true,
                    gpsEnabled = company?.defaultGpsWatermark ?: false,
                )
            }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(cameraPermissionGranted = granted) }
    }

    fun onCameraUnavailable() {
        _uiState.update {
            it.copy(
                cameraAvailable = false,
                errorMessage = "Camera is unavailable. Import a photo from the gallery instead.",
            )
        }
    }

    fun onSideChange(side: String) {
        _uiState.update { it.copy(side = side) }
    }

    fun onGhostOpacity(value: Float) {
        _uiState.update { it.copy(ghostOpacity = value.coerceIn(0f, 0.8f)) }
    }

    fun onFlashToggle() {
        val enabled = !_uiState.value.flashEnabled
        imageCapture = buildImageCapture(enabled)
        _uiState.update { it.copy(flashEnabled = enabled) }
    }

    fun onTimestampToggle(enabled: Boolean) {
        _uiState.update { it.copy(timestampEnabled = enabled) }
    }

    fun onGpsToggle(enabled: Boolean) {
        val denied = enabled && locationHelper.lastKnown() == null
        _uiState.update {
            it.copy(
                gpsEnabled = enabled && !denied,
                locationDeniedHint = denied,
                errorMessage = if (denied) "Location unavailable. Enter the job address manually in the report." else it.errorMessage,
            )
        }
    }

    fun onGridToggle() {
        _uiState.update { it.copy(gridEnabled = !it.gridEnabled) }
    }

    fun onRotate() {
        _uiState.update { it.copy(rotationDegrees = (it.rotationDegrees + 90f) % 360f) }
    }

    fun retake() {
        _uiState.update { it.copy(reviewPath = null) }
    }

    fun confirmReview() {
        viewModelScope.launch { eventsChannel.send(CaptureEvent.Saved) }
    }

    fun capture() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch(io) {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val raw = photoStore.newPhotoFile("raw")
                val output = ImageCapture.OutputFileOptions.Builder(raw).build()
                val saved = takePicture(output)
                if (!saved) {
                    _uiState.update { it.copy(isSaving = false, errorMessage = "Capture failed. Try again or import from gallery.") }
                    return@launch
                }
                persistPhoto(raw.absolutePath)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                analytics.recordException(e, screen = "capture", feature = "camera")
                _uiState.update { it.copy(isSaving = false, errorMessage = "Capture failed.") }
            }
        }
    }

    fun importFromGallery(uri: Uri) {
        viewModelScope.launch(io) {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val copied = photoStore.copyUriToStore(uri, "import")
            if (copied == null) {
                _uiState.update { it.copy(isSaving = false, errorMessage = "Could not import that photo.") }
            } else {
                persistPhoto(copied)
            }
        }
    }

    private suspend fun persistPhoto(sourcePath: String) {
        val state = _uiState.value
        val location = if (state.gpsEnabled) locationHelper.lastKnown() else null
        val dest = photoStore.newPhotoFile(state.side.lowercase())
        val stamped = watermarkBurner.burnAndSave(
            sourcePath = sourcePath,
            destFile = dest,
            epochMillis = System.currentTimeMillis(),
            latitude = location?.first,
            longitude = location?.second,
            includeTimestamp = state.timestampEnabled,
            includeGps = state.gpsEnabled,
        ) ?: sourcePath
        val pair = repository.getPair(pairId) ?: run {
            _uiState.update { it.copy(isSaving = false, errorMessage = "Photo pair is missing.") }
            return
        }
        val updated = if (state.side == PhotoSide.AFTER) {
            pair.copy(
                afterPhotoPath = stamped,
                afterOriginalPath = pair.afterOriginalPath ?: stamped,
                capturedAt = System.currentTimeMillis(),
                latitude = location?.first,
                longitude = location?.second,
            )
        } else {
            pair.copy(
                beforePhotoPath = stamped,
                beforeOriginalPath = pair.beforeOriginalPath ?: stamped,
                capturedAt = System.currentTimeMillis(),
                latitude = location?.first,
                longitude = location?.second,
            )
        }
        repository.updatePair(updated)
        analytics.logEvent(
            if (state.side == PhotoSide.AFTER) AnalyticsEvents.AFTER_PHOTO_CAPTURED
            else AnalyticsEvents.BEFORE_PHOTO_CAPTURED,
        )
        _uiState.update {
            it.copy(
                isSaving = false,
                beforePhotoPath = updated.beforePhotoPath,
                reviewPath = stamped,
            )
        }
    }

    private suspend fun takePicture(output: ImageCapture.OutputFileOptions): Boolean =
        suspendCancellableCoroutine { cont ->
            imageCapture.takePicture(
                output,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        if (cont.isActive) cont.resume(true)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        if (cont.isActive) cont.resume(false)
                    }
                },
            )
        }
}
