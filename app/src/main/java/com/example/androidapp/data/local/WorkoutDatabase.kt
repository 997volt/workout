package com.example.androidapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * The app's local database (ROADMAP F5, F14).
 *
 * `exportSchema = true` writes the schema to `app/schemas/` on every build; those
 * JSON files are committed and are what migration tests validate against.
 *
 * **This is 2.0's store, and it starts at schema 1** (ROADMAP N104). 1.x's file — `workout.db` — is
 * deliberately never opened by this build: it is left untouched on the device, where the 1.18 APK is
 * still the way to read it, and the migration chain that would have carried it here went with the
 * 1.x store. See [com.example.androidapp.data.RoomBackupRepository] for what "delete everything" owes
 * a second store.
 *
 * **Schema 2 is N110**, and it is a data migration rather than a structural one: the library's shape became
 * a category over movements and nothing deeper, so a database written under the old shape has to be
 * re-filed. See [MIGRATION_1_2].
 *
 * **Schema 4 is N134**, one nullable column: a template can keep a version, and a version is a template row
 * naming the template it was kept from. See [MIGRATION_3_4].
 *
 * **Schema 5 is N137**, one new table: a metric's goal keeps its past, so a goal is a row per **period**
 * rather than a value in a settings string that was rewritten on every change. See [MIGRATION_4_5].
 *
 * **Schema 6 is N141**, one nullable column: a session can be an **activity** — cycling, a swim — which is
 * a session that holds no sets. See [MIGRATION_5_6].
 *
 * **Schema 7 is N147**, one new table: a marked deload week can name the workouts it prescribes, so the
 * week's own days are rows hanging off the `program_deloads` mark P3.10 already keeps. See [MIGRATION_6_7].
 *
 * 8 adds a program's kind and its authored start date (N174): every row already on disk is WEEKLY,
 * which is the rule it was written under. See [MIGRATION_7_8].
 *
 * **Schema 9 is N214**, one nullable column: a workout can be **hidden** from the choices without being
 * deleted, and every row already on disk is visible, which is what it was. See [MIGRATION_8_9].
 *
 * **Schema 10 is N219**, two columns and no backfill: a movement can say it is **loaded by the body** (not
 * null, defaulting to ordinary) and a set can carry the lifter's weight at the moment it was logged
 * (nullable, because a set written before this had only its added weight — which is what it was). See
 * [MIGRATION_9_10].
 *
 * **Schema 11 is N220**, the same shape again: a movement can say its sets are **held** (not null, defaulting
 * to counted) and a set can carry a duration (nullable, because every set on disk was a counted one). See
 * [MIGRATION_10_11].
 *
 * **Schema 12 is B270**, and it is a data migration: a rating's target was stored in half-points while every
 * reading of it was in points, so the stored values are halved. See [MIGRATION_11_12].
 *
 * **Schema 13** lets a movement answer *Done* its own way (N235): a nullable `progressionMode` holding the
 * answer's name, where null means "follow the app setting" — which is what every row meant before the column
 * existed. See [MIGRATION_12_13].
 *
 * **Schema 14 is N236**, one nullable column: a session exercise records the step directions the lifter
 * declined, as the enum's names, so a build that does not know one skips it rather than reading a different
 * answer. Every row that existed declined nothing. See [MIGRATION_13_14].
 *
 * **Schema 15 is N242**, one nullable column: a planned set can name a hold in seconds beside its reps — one
 * or the other and never both, which the write boundary refuses — and every plan written before it is counted.
 * See [MIGRATION_14_15].
 *
 * **Schema 16 is N238**, one new table: the movement ids a merge retired and the row each became, so a program
 * document exported before the merge resolves through it instead of minting the twin again. Empty on every
 * store that existed, because nothing had merged anything before. See [MIGRATION_15_16].
 *
 * **Schema 17 is B316**, the same table without its `at`: the timestamp was written on every retirement and
 * read by nobody, and dropping it before the release is cheaper than carrying a column nobody reads. The
 * table is recreated and copied, because the supported API levels have no `DROP COLUMN`. See [MIGRATION_16_17].
 *
 * **Schema 18 is B327**, the flags' provenance: a nullable `seedFlagsAt` records that the seed wrote
 * isBodyweight/isTimed, so the one-time repair can raise a row the lifter edited for another reason without
 * overwriting a flag they set. Null for every row that predates it; the next open raises and stamps them. See
 * [MIGRATION_17_18]. **19 adds the restore anchor to `template_sets`**: the survivors renumber when a planned
 * set is removed, so the row above the block is what a later undo follows back to its place (B364). See
 * [MIGRATION_18_19]. **20 adds the session template and measurement date indices** for the program and
 * history reads (B282/N282); see [MIGRATION_19_20]. **21 records the exercise a substituted session row
 * stood in for** (N291); see [MIGRATION_20_21]. **22 adds the optional activity duration/distance** (N293);
 * see [MIGRATION_21_22]. **23 adds a program day's authored phase week** (N292): null on every row
 * already on disk, which is the single repeating week it was, and numbered from one once a program
 * authors more than one week; see [MIGRATION_22_23].
 *
 * **Schema 24 is N299**, one column and two tables: a program can adjust its own plans, each step the
 * app applied keeps the whole target before and after so it can be undone, and the target a set held
 * when the switch went on is what a reset restores. Every program already on disk is manual.
 * See [MIGRATION_23_24].
 *
 * **Schema 25 is N309**, one column: a plan's exercise can be marked "find the weight", so the next
 * session opens its sets blank instead of prefilling from history; the marker is one-shot and a weight
 * the lifter enters clears it. Every plan already on disk is unmarked. See [MIGRATION_24_25].
 *
 * **Schema 26 is B471**, one table: the plan a session exercise started under, one row per prescribed
 * set, so the stall and volume rules judge a past session against the plan it trained rather than
 * today's. Every session already on disk has no snapshot and is read as it was. See
 * [MIGRATION_25_26].
 *
 * **Schema 27 is N381**, four columns: the three ratings — a sore muscle, a painful joint and a
 * session exercise's muscle feel — stop being a 1–10 number and become one of four named levels, so
 * all four tables that hold one are rebuilt and every stored score is carried across with the
 * mapping N381 states (1–2 low, 3–4 medium, 5–7 high, 8–10 very high). No row is dropped and no
 * "none" is invented: absence stays a null feel and an empty list. See [MIGRATION_26_27].
 *
 * **28 removes the auto-progression write log** (N396): the note's Undo is gone, and the log's only
 * reader went with it. The table is dropped; the plan's own targets are the truth, so no training row is
 * lost with it. See [MIGRATION_27_28].
 *
 * There is deliberately **no** `fallbackToDestructiveMigration()`: it would turn
 * a forgotten migration into silent, total data loss for a user's training
 * history. A missing migration must fail loudly in development instead — which is exactly why 2.0
 * starts a *new file* rather than truncating the old one.
 */
@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SetEntryEntity::class,
        TemplateEntity::class,
        TemplateExerciseEntity::class,
        TemplateSetEntity::class,
        MeasurementEntity::class,
        ProgramEntity::class,
        ProgramSlotEntity::class,
        ProgramSkipEntity::class,
        ProgramDeloadEntity::class,
        ProgramDeloadDayEntity::class,
        ProgramSubstitutionEntity::class,
        ProgressionBaselineEntity::class,
        SessionPlanSetEntity::class,
        SessionSoreMuscleEntity::class,
        SessionExerciseJointEntity::class,
        MeasurementSoreMuscleEntity::class,
        MetricGoalEntity::class,
        RetiredMovementEntity::class,
    ],
    version = 28,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class WorkoutDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    abstract fun measurementDao(): MeasurementDao

    /** The muscles a day's measurement reported sore, each with its own level (ROADMAP N113, N381). */
    abstract fun measurementSoreMuscleDao(): MeasurementSoreMuscleDao

    /** The periods each metric's goal went through (ROADMAP N137). */
    abstract fun metricGoalDao(): MetricGoalDao

    abstract fun statisticsDao(): StatisticsDao

    abstract fun sessionExerciseDao(): SessionExerciseDao

    abstract fun workoutDao(): WorkoutDao

    /** Templates and their exercises (ROADMAP N3). */
    abstract fun templateDao(): TemplateDao

    /** A plan's planned sets, split out of [TemplateDao] at schema 9 (ROADMAP N3, N14). */
    abstract fun templateSetDao(): TemplateSetDao

    /** Programs and their slots (ROADMAP P3.3). */
    abstract fun programDao(): ProgramDao

    /** The baseline the auto switch's reset reads (ROADMAP N299; the write log left in N396). */
    abstract fun progressionDao(): ProgressionDao

    /** The plan each session exercise started under (ROADMAP B471). */
    abstract fun sessionPlanSetDao(): SessionPlanSetDao

    /** The writes a duplicate merge makes, and the ids it retired (ROADMAP N238). */
    abstract fun movementMergeDao(): MovementMergeDao

    /** The occurrences a lifter consciously passed over (ROADMAP P3.3, P3.13). */
    abstract fun programSkipDao(): ProgramSkipDao

    /** What moved in one week (ROADMAP N251), split from the history's own DAO. */
    abstract fun weeklyReviewDao(): WeeklyReviewDao

    /** The sessions and skips a program's run is derived from (ROADMAP P3.9). */
    abstract fun programRunDao(): ProgramRunDao

    /** The weeks a program was deliberately backed off (ROADMAP P3.10). */
    abstract fun programDeloadDao(): ProgramDeloadDao

    /** The workouts that stood in for a slot's own, one week at a time (ROADMAP P3.11). */
    abstract fun programSubstitutionDao(): ProgramSubstitutionDao

    /** The muscles a session reported sore, each with its own level (ROADMAP N62, N381). */
    abstract fun sessionSoreMuscleDao(): SessionSoreMuscleDao

    /** The joints a session exercise reported painful, each with its own side and level (ROADMAP N63, N381). */
    abstract fun sessionExerciseJointDao(): SessionExerciseJointDao

    /** Whole-table reads and additive inserts for backup/restore (P1.12). */
    abstract fun backupDao(): BackupDao

    /** The newest tables' half of that (ROADMAP P3.3), split to keep both under the ceiling. */
    abstract fun programBackupDao(): ProgramBackupDao

    /** Updates and soft deletes a program edit needs (ROADMAP N171), apart from the insert-only path. */
    abstract fun programEditDao(): ProgramEditDao

    /** Read-only per-workout aggregates for the trends screen (ROADMAP N13). */
    abstract fun trendsDao(): TrendsDao

    companion object {
        /** This store's file (ROADMAP N104). 1.x's `workout.db` is a different file on purpose. */
        const val NAME = "workout-2.db"

        /** The 1.x store, kept only so "delete everything" can remove it (ROADMAP N104). */
        const val LEGACY_NAME = "workout.db"
    }
}
