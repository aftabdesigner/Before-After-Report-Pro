package com.beforeafterreport.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.beforeafterreport.core.database.entity.AnnotationEntity
import com.beforeafterreport.core.database.entity.CompanyProfileEntity
import com.beforeafterreport.core.database.entity.PhotoPairEntity
import com.beforeafterreport.core.database.entity.ReportEntity
import com.beforeafterreport.core.database.entity.TradeTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE id = :id")
    fun observeById(id: Long): Flow<ReportEntity?>

    @Query("SELECT * FROM reports WHERE id = :id")
    suspend fun getById(id: Long): ReportEntity?

    @Query("SELECT COUNT(*) FROM reports")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM reports WHERE isSample = 0")
    suspend fun countActiveNonSample(): Int

    @Query("SELECT * FROM reports ORDER BY updatedAt DESC")
    suspend fun getAll(): List<ReportEntity>

    @Query(
        """
        SELECT * FROM reports
        WHERE title LIKE '%' || :query || '%'
           OR clientName LIKE '%' || :query || '%'
           OR clientAddress LIKE '%' || :query || '%'
           OR tradeName LIKE '%' || :query || '%'
           OR referenceNumber LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """,
    )
    fun search(query: String): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ReportEntity): Long

    @Update
    suspend fun update(entity: ReportEntity)

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM reports")
    suspend fun deleteAll()
}

@Dao
interface PhotoPairDao {
    @Query("SELECT * FROM photo_pairs WHERE reportId = :reportId ORDER BY sortOrder ASC")
    fun observeForReport(reportId: Long): Flow<List<PhotoPairEntity>>

    @Query("SELECT * FROM photo_pairs WHERE reportId = :reportId ORDER BY sortOrder ASC")
    suspend fun getForReport(reportId: Long): List<PhotoPairEntity>

    @Query("SELECT * FROM photo_pairs WHERE id = :id")
    suspend fun getById(id: Long): PhotoPairEntity?

    @Query("SELECT COUNT(*) FROM photo_pairs WHERE reportId = :reportId")
    suspend fun countForReport(reportId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PhotoPairEntity): Long

    @Update
    suspend fun update(entity: PhotoPairEntity)

    @Query("DELETE FROM photo_pairs WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface AnnotationDao {
    @Query("SELECT * FROM annotations WHERE photoPairId = :photoPairId ORDER BY createdAt ASC")
    fun observeForPair(photoPairId: Long): Flow<List<AnnotationEntity>>

    @Query("SELECT * FROM annotations WHERE photoPairId = :photoPairId AND photoSide = :side ORDER BY createdAt ASC")
    suspend fun getForPairSide(photoPairId: Long, side: String): List<AnnotationEntity>

    @Query("SELECT * FROM annotations WHERE photoPairId IN (SELECT id FROM photo_pairs WHERE reportId = :reportId)")
    suspend fun getForReport(reportId: Long): List<AnnotationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AnnotationEntity): Long

    @Query("DELETE FROM annotations WHERE photoPairId = :photoPairId AND photoSide = :side")
    suspend fun deleteForPairSide(photoPairId: Long, side: String)

    @Query("DELETE FROM annotations WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface TradeTemplateDao {
    @Query("SELECT * FROM trade_templates ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<TradeTemplateEntity>>

    @Query("SELECT * FROM trade_templates ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<TradeTemplateEntity>

    @Query("SELECT COUNT(*) FROM trade_templates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TradeTemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TradeTemplateEntity>)

    @Update
    suspend fun update(entity: TradeTemplateEntity)

    @Query("DELETE FROM trade_templates WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: Long)
}

@Dao
interface CompanyProfileDao {
    @Query("SELECT * FROM company_profile WHERE id = 1")
    fun observe(): Flow<CompanyProfileEntity?>

    @Query("SELECT * FROM company_profile WHERE id = 1")
    suspend fun get(): CompanyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CompanyProfileEntity)
}
