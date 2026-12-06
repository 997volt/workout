package com.example.androidapp.data.local

import androidx.room.Entity
import androidx.room.Index

/**
 * The target one planned set held when auto progression was switched on (ROADMAP N299).
 *
 * Keyed by **program and set**, because the baseline belongs to the program that was switched on,
 * not to the plan (a template can be shared). The three targets are the ones a step can move; the
 * range's ends and the set's role are the authored plan and reset is not allowed to rewrite them.
 */
@Entity(
    tableName = "progression_baselines",
    primaryKeys = ["programId", "templateSetId"],
    indices = [Index("programId")],
)
data class ProgressionBaselineEntity(
    val programId: String,
    val templateSetId: String,
    val weightGrams: Long?,
    val repsCurrent: Int?,
    val durationSeconds: Int?,
    val capturedAt: Long,
)
