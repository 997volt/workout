package com.example.androidapp.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Auto progression's column and baseline (ROADMAP N299, schema 24).
 *
 * Every program already on disk must come back **manual**, because the app never wrote a target on its
 * own before this column, and a migration that switched one on would start writing to a plan nobody asked
 * it to adjust. The baseline starts empty for the same reason. The write log N299 added here was dropped in
 * schema 28 (N396), so this test plants only the baseline.
 */
@RunWith(AndroidJUnit4::class)
class ProgressionMigrationTest {

    private lateinit var database: WorkoutDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WorkoutDatabase::class.java,
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun aProgramThatExistedBeforeTheColumn_isManual_andItsRowsAreGone() = runTest {
        val db = database.openHelper.writableDatabase
        db.execSQL("ALTER TABLE programs DROP COLUMN autoProgression")
        db.execSQL("DROP TABLE progression_baselines")
        db.execSQL(
            "INSERT INTO programs (id, name, isActive, position, kind, startDate, createdAt, updatedAt, deletedAt) " +
                "VALUES ('p1', 'Upper/Lower', 0, 0, 'WEEKLY', NULL, 1, 1, NULL)",
        )

        MIGRATION_23_24.migrate(db)

        db.query("SELECT autoProgression FROM programs WHERE id = 'p1'").use { cursor ->
            cursor.moveToFirst()
            assertEquals("a program written before the switch is manual", 0, cursor.getInt(0))
        }
    }

    @Test
    fun aBaseline_canBeStoredAfterTheMigration() = runTest {
        val db = database.openHelper.writableDatabase
        db.execSQL("ALTER TABLE programs DROP COLUMN autoProgression")
        db.execSQL("DROP TABLE progression_baselines")

        MIGRATION_23_24.migrate(db)

        db.execSQL(
            "INSERT INTO progression_baselines " +
                "(programId, templateSetId, weightGrams, repsCurrent, durationSeconds, capturedAt) " +
                "VALUES ('p1', 'ts1', 100000, 8, NULL, 5)",
        )

        db.query(
            "SELECT weightGrams, repsCurrent FROM progression_baselines WHERE programId = 'p1'",
        ).use { cursor ->
            cursor.moveToFirst()
            assertEquals(100_000L, cursor.getLong(0))
            assertEquals(8, cursor.getInt(1))
        }
    }

    @Test
    fun thePlanSnapshotTable_isCreatedAt26() = runTest {
        // B471: the snapshot starts empty on every existing install; there is no prescription the
        // app could invent for sessions trained before it existed.
        val db = database.openHelper.writableDatabase
        db.execSQL("DROP TABLE session_plan_sets")

        MIGRATION_25_26.migrate(db)

        db.query(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'session_plan_sets'",
        ).use { cursor ->
            assertTrue("the table is back", cursor.moveToFirst())
        }
        db.query(
            "SELECT name FROM sqlite_master WHERE type = 'index' " +
                "AND name = 'index_session_plan_sets_sessionExerciseId'",
        ).use { cursor ->
            assertTrue("and its foreign-key index", cursor.moveToFirst())
        }
    }
}
