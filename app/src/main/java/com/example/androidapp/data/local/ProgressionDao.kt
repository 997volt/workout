package com.example.androidapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * The baseline auto progression keeps beside the plan (ROADMAP N299).
 *
 * Written only through its own repository; this interface is the storage shape and the two reads a
 * reset needs. N396 removed the write log that only the undo read, so the table here is the baseline.
 */
@Dao
interface ProgressionDao {

    @Query("DELETE FROM progression_baselines WHERE programId = :programId")
    suspend fun clearBaselines(programId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaselines(rows: List<ProgressionBaselineEntity>)

    @Query("SELECT * FROM progression_baselines WHERE programId = :programId")
    suspend fun findBaselines(programId: String): List<ProgressionBaselineEntity>

    @Query("SELECT MAX(capturedAt) FROM progression_baselines WHERE programId = :programId")
    suspend fun baselineCapturedAt(programId: String): Long?

    @Query("SELECT * FROM progression_baselines")
    suspend fun allBaselines(): List<ProgressionBaselineEntity>
}
