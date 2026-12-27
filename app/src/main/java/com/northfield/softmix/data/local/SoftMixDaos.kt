package com.northfield.softmix.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RigPresetDao {
    @Query("SELECT * FROM rig_presets ORDER BY isPinnedToWidget DESC, updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<RigPresetEntity>>

    @Query("SELECT * FROM rig_presets ORDER BY isPinnedToWidget DESC, updatedAtEpochMs DESC")
    suspend fun getAllSnapshot(): List<RigPresetEntity>

    @Query("SELECT * FROM rig_presets WHERE isPinnedToWidget = 1 LIMIT 1")
    suspend fun getPinnedRig(): RigPresetEntity?

    @Upsert
    suspend fun upsert(preset: RigPresetEntity)

    @Upsert
    suspend fun upsertAll(presets: List<RigPresetEntity>)

    @Query("UPDATE rig_presets SET isPinnedToWidget = (id = :presetId)")
    suspend fun pinSingleRig(presetId: String)

    @Query("DELETE FROM rig_presets WHERE id = :presetId")
    suspend fun deleteById(presetId: String)
}

@Dao
interface WashQuoteDao {
    @Query("SELECT * FROM wash_quotes ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<WashQuoteEntity>>

    @Query("SELECT * FROM wash_quotes ORDER BY createdAtEpochMs DESC")
    suspend fun getAllSnapshot(): List<WashQuoteEntity>

    @Upsert
    suspend fun upsert(quote: WashQuoteEntity)

    @Upsert
    suspend fun upsertAll(quotes: List<WashQuoteEntity>)

    @Query("DELETE FROM wash_quotes WHERE id = :quoteId")
    suspend fun deleteById(quoteId: String)
}

@Dao
interface AiAdvisoryDao {
    @Query("SELECT * FROM ai_advisories ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<AiAdvisoryEntity>>

    @Query("SELECT * FROM ai_advisories ORDER BY createdAtEpochMs DESC")
    suspend fun getAllSnapshot(): List<AiAdvisoryEntity>

    @Upsert
    suspend fun upsert(advisory: AiAdvisoryEntity)

    @Query("DELETE FROM ai_advisories WHERE id = :advisoryId")
    suspend fun deleteById(advisoryId: String)
}
