package com.example.androidapp.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Drops the auto-progression write log (ROADMAP N396, schema 28).
 *
 * N299 added `progression_writes` to make the note's *Undo* possible: each step kept the whole target
 * before and after, so an undo could refuse once the plan had moved. N396 replaced *Undo* with *Edit*, and
 * the editor the button opens owns its own writes — so the log had no reader left and is dropped rather
 * than left as dead storage. Nothing is lost that the plan does not already state: the current targets are
 * the truth a lifter reads, and the baseline the reset restores is a different table (N299).
 */
private const val FROM_VERSION = 27
private const val TO_VERSION = 28

internal val MIGRATION_27_28 = object : Migration(FROM_VERSION, TO_VERSION) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `progression_writes`")
    }
}
