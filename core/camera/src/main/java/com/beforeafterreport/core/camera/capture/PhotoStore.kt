package com.beforeafterreport.core.camera.capture

import android.content.Context
import android.net.Uri
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class PhotoStore @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    fun photosDir(): File = File(context.filesDir, "photos").apply { mkdirs() }

    fun newPhotoFile(prefix: String): File =
        File(photosDir(), "${prefix}_${UUID.randomUUID()}.jpg")

    suspend fun copyUriToStore(uri: Uri, prefix: String): String? = withContext(io) {
        try {
            val dest = newPhotoFile(prefix)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            dest.absolutePath
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }
}
