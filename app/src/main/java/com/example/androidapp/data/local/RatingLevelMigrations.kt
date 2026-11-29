package com.example.androidapp.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The three ratings become four words (ROADMAP N381).
 *
 * Soreness, joint pain and muscle feel stop being a 1–10 number and become a [com.example.androidapp
 * .domain.model.Level] stored **by name**, which changes the column's type and so rebuilds all four
 * tables that hold one: the two sore lists, a session exercise's picked joints, and the exercise's
 * own muscle feel. Every row is carried across with a mapping — 1–2 low, 3–4 medium, 5–7 high, 8–10
 * very high — the same table [com.example.androidapp.domain.model.levelFromTenPointScore] applies to
 * a backup file written before this change, so a row read from the store and the same row restored
 * from a file land on the same level.
 *
 * **Nothing is dropped.** These are the lifter's own records: the mapping is the closest the four
 * levels can come to the number they gave, and it is stated rather than inferred so a chart drawn
 * from old rows means what it did. A score outside 1–10 lands on the nearest end, because only a
 * build that allowed one could have written it (B374's rule for old files).
 *
 * **The rebuild is create-copy-drop-rename, in that order per table**, because the supported API
 * levels have no `ALTER TABLE … ALTER COLUMN` and no `DROP COLUMN`. Foreign-key enforcement is off
 * for this connection — Room never issues `PRAGMA foreign_keys = ON` and the app's
 * [com.example.androidapp.di.DatabaseModule] does not either — so dropping `session_exercises` while
 * `set_entries`, `session_plan_sets` and `session_exercise_joints` reference it cannot cascade into
 * their rows. That is an assumption this migration cannot assert, so
 * [com.example.androidapp.data.local.MigrationSchemaTest] is what holds it: it plants a row in every
 * table, runs the whole chain under Room and fails when any planted row is missing afterwards.
 *
 * The statements are file-level values rather than lines in [migrate], the shape this project asks
 * of a migration: what happens, in order, with the SQL out of the way.
 */
internal val MIGRATION_26_27 = object : Migration(FROM_VERSION, TO_VERSION) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(CREATE_SESSION_SORE_MUSCLES)
        db.execSQL(COPY_SESSION_SORE_MUSCLES)
        db.execSQL("DROP TABLE session_sore_muscles")
        db.execSQL("ALTER TABLE session_sore_muscles_new RENAME TO session_sore_muscles")
        db.execSQL(SESSION_SORE_MUSCLES_INDEX)

        db.execSQL(CREATE_MEASUREMENT_SORE_MUSCLES)
        db.execSQL(COPY_MEASUREMENT_SORE_MUSCLES)
        db.execSQL("DROP TABLE measurement_sore_muscles")
        db.execSQL("ALTER TABLE measurement_sore_muscles_new RENAME TO measurement_sore_muscles")
        db.execSQL(MEASUREMENT_SORE_MUSCLES_INDEX)

        db.execSQL(CREATE_SESSION_EXERCISE_JOINTS)
        db.execSQL(COPY_SESSION_EXERCISE_JOINTS)
        db.execSQL("DROP TABLE session_exercise_joints")
        db.execSQL("ALTER TABLE session_exercise_joints_new RENAME TO session_exercise_joints")
        db.execSQL(SESSION_EXERCISE_JOINTS_INDEX)

        db.execSQL(CREATE_SESSION_EXERCISES)
        db.execSQL(COPY_SESSION_EXERCISES)
        db.execSQL("DROP TABLE session_exercises")
        db.execSQL("ALTER TABLE session_exercises_new RENAME TO session_exercises")
        db.execSQL(SESSION_EXERCISES_SESSION_INDEX)
        db.execSQL(SESSION_EXERCISES_EXERCISE_INDEX)
    }
}

private const val FROM_VERSION = 26
private const val TO_VERSION = 27

/**
 * One 1–10 rating as the level it becomes (ROADMAP N381).
 *
 * Stated once and interpolated into every copy below, so the four tables cannot map a score
 * differently from one another. It mirrors `levelFromTenPointScore`, which the backup reader uses.
 */
private const val AS_LEVEL =
    "CASE WHEN score <= 2 THEN 'LOW' " +
        "WHEN score <= 4 THEN 'MEDIUM' " +
        "WHEN score <= 7 THEN 'HIGH' " +
        "ELSE 'VERY_HIGH' END"

/** The same, for the one rating that may be absent: a feel nobody gave stays null. */
private const val MUSCLE_FEEL_AS_LEVEL =
    "CASE WHEN muscleFeel IS NULL THEN NULL " +
        "WHEN muscleFeel <= 2 THEN 'LOW' " +
        "WHEN muscleFeel <= 4 THEN 'MEDIUM' " +
        "WHEN muscleFeel <= 7 THEN 'HIGH' " +
        "ELSE 'VERY_HIGH' END"

private val CREATE_SESSION_SORE_MUSCLES = """
    CREATE TABLE session_sore_muscles_new (
        id TEXT NOT NULL,
        sessionId TEXT NOT NULL,
        muscle TEXT NOT NULL,
        severity TEXT NOT NULL,
        position INTEGER NOT NULL,
        createdAt INTEGER NOT NULL,
        updatedAt INTEGER NOT NULL,
        deletedAt INTEGER,
        PRIMARY KEY(id),
        FOREIGN KEY(sessionId) REFERENCES workout_sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
""".trimIndent()

private val COPY_SESSION_SORE_MUSCLES = """
    INSERT INTO session_sore_muscles_new
        (id, sessionId, muscle, severity, position, createdAt, updatedAt, deletedAt)
    SELECT id, sessionId, muscle, $AS_LEVEL, position, createdAt, updatedAt, deletedAt
    FROM session_sore_muscles
""".trimIndent()

private const val SESSION_SORE_MUSCLES_INDEX =
    "CREATE INDEX IF NOT EXISTS `index_session_sore_muscles_sessionId` " +
        "ON `session_sore_muscles` (`sessionId`)"

private val CREATE_MEASUREMENT_SORE_MUSCLES = """
    CREATE TABLE measurement_sore_muscles_new (
        id TEXT NOT NULL,
        measurementId TEXT NOT NULL,
        muscle TEXT NOT NULL,
        severity TEXT NOT NULL,
        position INTEGER NOT NULL,
        createdAt INTEGER NOT NULL,
        updatedAt INTEGER NOT NULL,
        deletedAt INTEGER,
        PRIMARY KEY(id),
        FOREIGN KEY(measurementId) REFERENCES measurements(id) ON UPDATE NO ACTION ON DELETE CASCADE
    )
""".trimIndent()

private val COPY_MEASUREMENT_SORE_MUSCLES = """
    INSERT INTO measurement_sore_muscles_new
        (id, measurementId, muscle, severity, position, createdAt, updatedAt, deletedAt)
    SELECT id, measurementId, muscle, $AS_LEVEL, position, createdAt, updatedAt, deletedAt
    FROM measurement_sore_muscles
""".trimIndent()

private const val MEASUREMENT_SORE_MUSCLES_INDEX =
    "CREATE INDEX IF NOT EXISTS `index_measurement_sore_muscles_measurementId` " +
        "ON `measurement_sore_muscles` (`measurementId`)"

private val CREATE_SESSION_EXERCISE_JOINTS = """
    CREATE TABLE session_exercise_joints_new (
        id TEXT NOT NULL,
        sessionExerciseId TEXT NOT NULL,
        joint TEXT NOT NULL,
        side TEXT NOT NULL,
        severity TEXT NOT NULL,
        position INTEGER NOT NULL,
        createdAt INTEGER NOT NULL,
        updatedAt INTEGER NOT NULL,
        deletedAt INTEGER,
        PRIMARY KEY(id),
        FOREIGN KEY(sessionExerciseId) REFERENCES session_exercises(id)
            ON UPDATE NO ACTION ON DELETE CASCADE
    )
""".trimIndent()

private val COPY_SESSION_EXERCISE_JOINTS = """
    INSERT INTO session_exercise_joints_new
        (id, sessionExerciseId, joint, side, severity, position, createdAt, updatedAt, deletedAt)
    SELECT id, sessionExerciseId, joint, side, $AS_LEVEL, position, createdAt, updatedAt, deletedAt
    FROM session_exercise_joints
""".trimIndent()

private const val SESSION_EXERCISE_JOINTS_INDEX =
    "CREATE INDEX IF NOT EXISTS `index_session_exercise_joints_sessionExerciseId` " +
        "ON `session_exercise_joints` (`sessionExerciseId`)"

private val CREATE_SESSION_EXERCISES = """
    CREATE TABLE session_exercises_new (
        id TEXT NOT NULL,
        sessionId TEXT NOT NULL,
        exerciseId TEXT NOT NULL,
        substitutedFromExerciseId TEXT,
        position INTEGER NOT NULL,
        restSeconds INTEGER,
        techniqueNote TEXT,
        finishedAt INTEGER,
        muscleFeel TEXT,
        supersetGroup INTEGER,
        declinedDirections TEXT,
        createdAt INTEGER NOT NULL,
        updatedAt INTEGER NOT NULL,
        deletedAt INTEGER,
        PRIMARY KEY(id),
        FOREIGN KEY(sessionId) REFERENCES workout_sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(exerciseId) REFERENCES exercises(id) ON UPDATE NO ACTION ON DELETE RESTRICT
    )
""".trimIndent()

private val COPY_SESSION_EXERCISES = """
    INSERT INTO session_exercises_new
        (id, sessionId, exerciseId, substitutedFromExerciseId, position, restSeconds, techniqueNote,
         finishedAt, muscleFeel, supersetGroup, declinedDirections, createdAt, updatedAt, deletedAt)
    SELECT id, sessionId, exerciseId, substitutedFromExerciseId, position, restSeconds, techniqueNote,
           finishedAt, $MUSCLE_FEEL_AS_LEVEL, supersetGroup, declinedDirections, createdAt, updatedAt,
           deletedAt
    FROM session_exercises
""".trimIndent()

private const val SESSION_EXERCISES_SESSION_INDEX =
    "CREATE INDEX IF NOT EXISTS `index_session_exercises_sessionId` ON `session_exercises` (`sessionId`)"

private const val SESSION_EXERCISES_EXERCISE_INDEX =
    "CREATE INDEX IF NOT EXISTS `index_session_exercises_exerciseId` ON `session_exercises` (`exerciseId`)"
