package com.example.watermark.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WatermarkTemplateDao {
    @Query("SELECT * FROM watermark_templates ORDER BY updatedAtEpochMs DESC")
    fun getAllFlow(): Flow<List<WatermarkTemplateEntity>>

    @Query("SELECT * FROM watermark_templates ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<WatermarkTemplateEntity>

    @Query("SELECT * FROM watermark_templates WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WatermarkTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WatermarkTemplateEntity): Long

    @Update
    suspend fun update(entity: WatermarkTemplateEntity)

    @Query("DELETE FROM watermark_templates WHERE id = :id")
    suspend fun deleteById(id: Long)
}

