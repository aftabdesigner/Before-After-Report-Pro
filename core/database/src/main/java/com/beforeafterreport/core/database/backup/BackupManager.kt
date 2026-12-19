package com.beforeafterreport.core.database.backup

import android.content.Context
import android.net.Uri
import com.beforeafterreport.core.common.dispatchers.IoDispatcher
import com.beforeafterreport.core.database.ReportRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ReportRepository,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    suspend fun exportJson(): String = withContext(io) {
        val reports = repository.getAllReports()
        val pairs = reports.associate { it.id to repository.getPairs(it.id) }
        BackupCodec.encode(reports, pairs, repository.getCompany())
    }

    suspend fun exportTo(uri: Uri): Result<Unit> = withContext(io) {
        runCatching {
            val json = exportJson()
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open backup destination")
        }
    }

    suspend fun restoreFrom(uri: Uri): Result<Int> = withContext(io) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes().toString(Charsets.UTF_8)
            } ?: error("Unable to open backup file")
            restoreJson(raw)
        }
    }

    suspend fun restoreJson(raw: String): Int = withContext(io) {
        val payload = BackupCodec.decode(raw)
        val (reports, pairs, company) = BackupCodec.toEntities(payload)
        repository.replaceAllReports(reports, pairs, company)
        reports.size
    }
}
