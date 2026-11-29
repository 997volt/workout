package com.example.androidapp.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.data.local.ExerciseEntity
import com.example.androidapp.data.local.MetricGoalEntity
import com.example.androidapp.data.local.ProgramDeloadDayEntity
import com.example.androidapp.data.local.ProgramDeloadEntity
import com.example.androidapp.data.local.ProgramEntity
import com.example.androidapp.data.local.ProgramSlotEntity
import com.example.androidapp.data.local.ProgressionBaselineEntity
import com.example.androidapp.data.local.RetiredMovementEntity
import com.example.androidapp.data.local.SessionExerciseJointEntity
import com.example.androidapp.data.local.SessionPlanSetEntity
import com.example.androidapp.data.local.SessionSoreMuscleEntity
import com.example.androidapp.data.local.TemplateEntity
import com.example.androidapp.data.local.TemplateExerciseEntity
import com.example.androidapp.data.local.TemplateSetEntity
import com.example.androidapp.data.local.WorkoutDatabase
import com.example.androidapp.data.transfer.BackupCodec
import com.example.androidapp.data.transfer.GoalPeriodDto
import com.example.androidapp.data.transfer.ProgramDto
import com.example.androidapp.data.transfer.ProgressionBaselineDto
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.ZoneOffsetSource
import com.example.androidapp.domain.model.BodyMeasurement
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MeasurementKind
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.model.RowKind
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.SoreMuscle
import com.example.androidapp.domain.model.WeightGoal
import com.example.androidapp.platform.CrashLog
import com.example.androidapp.platform.CrashLogStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.nio.file.Files
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

/**
 * Instrumented round-trip tests for backup and restore (ROADMAP P1.12).
 *
 * This is the feature's real acceptance test: the file format is only worth
 * anything if a database survives export and re-import through actual SQLite,
 * with the foreign keys and soft deletes intact.
 */
@RunWith(AndroidJUnit4::class)
class BackupRoundTripTest {

    private lateinit var database: WorkoutDatabase
    private lateinit var context: android.content.Context
    private lateinit var repository: RoomBackupRepository

    /** The real delete path, so the test exercises what the UI does. */
    private lateinit var workouts: RoomWorkoutRepository

    /** Kept so a clear can be asserted against the diagnostics as well as the rows. */
    private lateinit var crashLogs: CrashLogStore

    /** The switch the clear has to turn off (B343). */
    private lateinit var settings: PreferencesSettingsRepository

    private val clock = TimeSource { Instant.parse("2026-09-28T08:00:00Z") }

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WorkoutDatabase::class.java,
        ).build()
        context = ApplicationProvider.getApplicationContext()
        settings = PreferencesSettingsRepository(context)
        repository = RoomBackupRepository(
            context = context,
            database = database,
            timeSource = clock,
            // Nothing is recorded here, but the export path has to be built the
            // same way the app builds it.
            crashLogStore = CrashLogStore(Files.createTempDirectory("crash-logs").toFile()).also {
                crashLogs = it
            },
            settings = settings,
        )
        workouts = RoomWorkoutRepository(database, clock, ZoneOffsetSource { 0 })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exportThenImportIntoAnEmptyDatabase_restoresEveryRow() = runTest {
        seedAWorkout()
        val before = counts()

        val json = exportedJson()

        // Simulate the reinstall: the same file, an empty database.
        database.clearAllTables()
        val summary = (repository.import(json) as DataResult.Success).data

        assertEquals(before, counts())
        assertEquals("the summary must account for what came back", before.total, summary.total)

        // The values that matter survived, not just the row counts.
        val set = database.backupDao().allSets().single()
        assertEquals(100_000L, set.weightGrams)
        assertEquals("the assistance survived too", 20_000L, set.assistanceGrams)
        assertEquals(5, set.reps)
        assertEquals(SetType.WARMUP, set.setType)

        // The muscle feel survives the restore.
        val exercise = database.backupDao().allSessionExercises().single()
        assertEquals(Level.VERY_HIGH, exercise.muscleFeel)
    }

    @Test
    fun aFailedMerge_rollsBackWhatItHadAlreadyWritten() = runTest {
        seedAWorkout()
        val json = exportedJson()
        database.clearAllTables()
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER fail_merge_set BEFORE INSERT ON set_entries " +
                "BEGIN SELECT RAISE(ABORT, 'fail'); END",
        )
        try {
            assertTrue(repository.import(json) is DataResult.Failure)
        } finally {
            database.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_merge_set")
        }

        assertEquals("the transaction took every row with it", 0, counts().total)
    }

    @Test
    fun importingTheSameFileTwice_addsNothingTheSecondTime() = runTest {
        seedAWorkout()
        val json = exportedJson()

        // The database already holds everything, as it would after a re-import.
        val second = (repository.import(json) as DataResult.Success).data

        assertTrue("a duplicate import must be a no-op, not a doubled log", second.wasAlreadyComplete)
        assertEquals(0, second.total)
        assertEquals(1, database.backupDao().allSessions().size)
        assertEquals(1, database.backupDao().allSets().size)
    }

    @Test
    fun aMalformedFile_isRejectedWithoutTouchingTheData() = runTest {
        seedAWorkout()
        val before = counts()

        val result = repository.import("not a backup at all")

        val error = (result as DataResult.Failure).error
        assertTrue("a bad file should be Invalid, not a storage error", error is DataError.Invalid)
        assertNotNull((error as DataError.Invalid).message)
        assertEquals("a refused import must leave the database untouched", before, counts())
    }

    @Test
    fun aValueTheAppCannotStore_isRejectedBeforeAnyWrite() = runTest {
        // B342: import bypasses the repositories, so a negative load (which no write boundary accepts)
        // must be caught by the file's own validation, not written and then discovered by a reader.
        seedAWorkout()
        val valid = BackupCodec.decode(exportedJson())
        val corrupted = valid.copy(sets = valid.sets.map { it.copy(weightGrams = -1) })
        database.clearAllTables()

        val result = repository.import(BackupCodec.encode(corrupted))

        assertTrue(
            "a bad value is Invalid, not a storage failure",
            (result as DataResult.Failure).error is DataError.Invalid,
        )
        assertEquals("a refused import writes nothing", 0, counts().total)
    }

    @Test
    fun theMergeMemory_survivesExportAndRestore() = runTest {
        // B347: a pre-merge program document resolves through this table. If a restore dropped it, loading
        // that document could bring the duplicate back that N238 exists to prevent.
        database.movementMergeDao().insertRetiredMovements(
            listOf(RetiredMovementEntity(id = "old-squat", survivorId = "back-squat")),
        )
        val json = exportedJson()
        database.clearAllTables()

        repository.import(json)

        assertEquals(
            mapOf("old-squat" to "back-squat"),
            database.movementMergeDao().retiredMovements().associate { it.id to it.survivorId },
        )
    }

    @Test
    fun softDeletedRowsAreCarried_notDropped() = runTest {
        // Dropping them would restore into a database that differs from the original.
        database.exerciseDao().insertAll(listOf(seedExercise()))
        database.exerciseDao().softDelete("back-squat", deletedAt = 999L)

        val json = exportedJson()
        database.clearAllTables()
        repository.import(json)

        val restored = database.backupDao().allExercises().single()
        assertEquals("the soft delete is data too", 999L, restored.deletedAt)
    }

    @Test
    fun importingAfterDeletingAWorkout_bringsItBack() = runTest {
        // The scenario a user actually has: export, delete something by mistake,
        // import to undo it. The old additive-only import could not do this,
        // because a soft delete leaves the row (and its id) in the database, so
        // INSERT OR IGNORE skipped every row it was meant to restore.
        seedAWorkout()
        val json = exportedJson()
        val sessionId = database.backupDao().allSessions().single().id

        workouts.deleteSession(sessionId)
        assertTrue(
            "the workout should be gone from history first",
            database.workoutDao().observeHistory().first().isEmpty(),
        )

        val summary = (repository.import(json) as DataResult.Success).data

        assertTrue("the import reported nothing to do: $summary", summary.total > 0)
        assertEquals(
            "the deleted workout should be back in history",
            1,
            database.workoutDao().observeHistory().first().size,
        )
    }

    @Test
    fun importingAfterDeletingAMeasurement_bringsBackItAndItsSoreness() = runTest {
        // N113: the daily record's sore rows hang off the entry, and they were given a restore path the
        // entry itself did not have — so an import un-hid the soreness onto a record nothing could read,
        // and counted the rows as restored while the measurement stayed hidden.
        val measurements = RoomMeasurementRepository(database, clock)
        measurements.save(
            BodyMeasurement(
                id = "",
                measuredAt = Instant.parse("2026-09-28T08:00:00Z"),
                kind = MeasurementKind.DAILY,
                weightGrams = 82_000L,
                soreMuscles = listOf(SoreMuscle(MuscleGroup.QUADS, Level.VERY_HIGH)),
            ),
        )
        val json = exportedJson()
        val id = measurements.observeAll().first().single().id

        measurements.delete(id)
        assertTrue(
            "the entry should be gone from the list first",
            measurements.observeAll().first().isEmpty(),
        )

        val summary = (repository.import(json) as DataResult.Success).data

        assertTrue("the import reported nothing to do: $summary", summary.total > 0)
        val restored = measurements.observeAll().first().single()
        assertEquals("the entry comes back, not only its sore rows", id, restored.id)
        assertEquals(
            "and its soreness comes back with it",
            listOf(SoreMuscle(MuscleGroup.QUADS, Level.VERY_HIGH)),
            restored.soreMuscles,
        )
    }

    @Test
    fun importingADayTheDeviceAlreadyHas_keepsItsOwnEntry_andAddsNoSecond() = runTest {
        // B178. The app keeps one entry of each kind per day (N113) and `save` enforces it with
        // `findOnDay`, but an import inserts by id — and a Waistline row's id is a hash of its day while
        // a hand-entered row's is a UUID. The same day therefore gained two live entries, which every
        // read listed and every chart plotted twice. The day the device already has wins.
        val measurements = RoomMeasurementRepository(database, clock)
        val day = Instant.parse("2026-01-01T12:00:00Z")
        measurements.save(
            BodyMeasurement(id = "", measuredAt = day, kind = MeasurementKind.DAILY, bodyFatTenths = 220),
        )
        val json = exportedJson()

        // The reinstall: that day was entered by hand instead, under the app's own id.
        database.clearAllTables()
        measurements.save(
            BodyMeasurement(
                id = "hand-entered",
                measuredAt = day,
                kind = MeasurementKind.DAILY,
                bodyFatTenths = 180,
            ),
        )

        (repository.import(json) as DataResult.Success)

        val dayRows = measurements.observeAll().first()
        assertEquals("one entry of the kind for the day, not two", 1, dayRows.size)
        assertEquals("and it is the device's own", "hand-entered", dayRows.single().id)
        assertEquals("with the device's numbers", 180, dayRows.single().bodyFatTenths)
    }

    @Test
    fun importingAfterAsaveReplacedTheSoreList_doesNotBringTheOldRowsBack() = runTest {
        // B149. A hidden child row has two possible causes and `softDeletedIds` cannot tell them apart: the
        // entry was **deleted**, or its list was **replaced** by a save. An import that restored by id alone
        // read the second as the first, so editing an entry's soreness and then importing gave the entry two
        // live rows for one muscle — "quads 8" and "quads 6" both true, which is the state the editor's own
        // rule forbids. The entry itself never moves here, which is why the delete path's test above did not
        // catch it.
        val measurements = RoomMeasurementRepository(database, clock)
        measurements.save(
            BodyMeasurement(
                id = "",
                measuredAt = Instant.parse("2026-09-28T08:00:00Z"),
                kind = MeasurementKind.DAILY,
                weightGrams = 82_000L,
                soreMuscles = listOf(SoreMuscle(MuscleGroup.QUADS, Level.VERY_HIGH)),
            ),
        )
        val json = exportedJson()
        val id = measurements.observeAll().first().single().id

        // The correction: the same entry, same id, a different sore list. The save replaces the list.
        measurements.save(
            BodyMeasurement(
                id = id,
                measuredAt = Instant.parse("2026-09-28T08:00:00Z"),
                kind = MeasurementKind.DAILY,
                weightGrams = 82_000L,
                soreMuscles = listOf(SoreMuscle(MuscleGroup.QUADS, Level.HIGH)),
            ),
        )

        repository.import(json)

        assertEquals(
            "the replaced list is what stands: one row per site, and the newer score",
            listOf(SoreMuscle(MuscleGroup.QUADS, Level.HIGH)),
            measurements.observeAll().first().single().soreMuscles,
        )
    }

    @Test
    fun importingAfterDeletingAWorkout_bringsBackItsSoreAndJointRows() = runTest {
        // The other side of B149's rule, pinned so the fix cannot become "never restore a child": when the
        // **parent** is the row that was deleted, its children come back with it, because the file's copy of
        // the parent is live too.
        seedAWorkout()
        val sessionId = database.backupDao().allSessions().single().id
        val sessionExerciseId = database.backupDao().allSessionExercises().single().id
        database.sessionSoreMuscleDao().insertAll(
            listOf(
                SessionSoreMuscleEntity(
                    id = "sore-1",
                    sessionId = sessionId,
                    muscle = MuscleGroup.QUADS,
                    severity = Level.HIGH,
                    position = 0,
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    deletedAt = null,
                ),
            ),
        )
        database.sessionExerciseJointDao().insertAll(
            listOf(
                SessionExerciseJointEntity(
                    id = "joint-1",
                    sessionExerciseId = sessionExerciseId,
                    joint = Joint.KNEE,
                    side = Side.LEFT,
                    severity = Level.MEDIUM,
                    position = 0,
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    deletedAt = null,
                ),
            ),
        )
        val json = exportedJson()

        workouts.deleteSession(sessionId)
        assertTrue(
            "the delete hides the children too",
            database.sessionSoreMuscleDao().allForBackup().all { it.deletedAt != null },
        )

        repository.import(json)

        val sore = database.sessionSoreMuscleDao().allForBackup().single()
        val joint = database.sessionExerciseJointDao().allForBackup().single()
        assertNull("the workout's soreness comes back with the workout", sore.deletedAt)
        assertNull("and so do its joints", joint.deletedAt)
    }

    @Test
    fun importing_doesNotOverwriteARowThatIsStillLive() = runTest {
        // The other half of "bring back what is gone; never overwrite what is
        // there": a local edit may be newer than the file, and clobbering it would
        // lose work done after the export.
        seedAWorkout()
        val json = exportedJson()
        val setId = database.backupDao().allSets().single().id

        workouts.updateSet(setId, reps = 20, weightGrams = 100_000L, rpeHalves = null, note = null)

        repository.import(json)

        assertEquals(
            "the local edit must survive an import",
            20,
            database.backupDao().allSets().single().reps,
        )
    }

    @Test
    fun goalPeriods_comeBackFromTheFile_butOneChangedLocallyIsLeftAlone() = runTest {
        // ROADMAP N137: the periods are a goal's past, so a file carrying only the current value would restore
        // the goal and lose the answer to "what was I asking for in March". The goals' **missing-only** import
        // rule went with the preferences string it existed for — a period is a row with an id, so rows merge.
        val goals = RoomGoalRepository(database, clock)
        goals.savePeriod("BODY:WEIGHT", null, LocalDate.of(2026, 1, 1), null, WeightGoal.Target(80_000L))
        goals.savePeriod("BODY:WEIGHT", null, LocalDate.of(2026, 2, 1), null, WeightGoal.Maintain(79_000L))
        val json = exportedJson()
        val exported = database.metricGoalDao().allForBackup()
        assertEquals("the export carries both periods", 2, exported.size)

        // The reinstall: the history is gone, and one period was re-entered differently after the export.
        database.clearAllTables()
        val changed = exported.first().copy(value = 99_000.0)
        database.metricGoalDao().insert(changed)

        repository.import(json)

        val rows = database.metricGoalDao().allForBackup()
        assertEquals("the period the file had and the device did not", 2, rows.size)
        assertEquals(
            "a period changed locally is newer than the file",
            99_000.0,
            rows.single { it.id == changed.id }.value!!,
            0.0001,
        )
        assertEquals(
            "and the kind travels with the value",
            "MAINTAIN",
            rows.single { it.value == 79_000.0 }.kind,
        )
    }

    @Test
    fun thePreview_doesNotCountASnapshotUnderAHiddenExercise() = runTest {
        // B497: the rest of the preview drops the children of a hidden session exercise, and the B489
        // snapshot row must agree — the import still carries the row for a later restore, but it is not
        // one of the visible rows the question counts.
        seedAWorkout()
        database.sessionPlanSetDao().insertAll(
            listOf(
                SessionPlanSetEntity(
                    sessionExerciseId = "se-1",
                    setIndex = 0,
                    role = SetType.NORMAL,
                    targetWeightGrams = 100_000L,
                    targetAssistanceGrams = null,
                    targetRepsMin = 5,
                    targetRepsMax = 8,
                    targetRepsCurrent = 5,
                    targetDurationSeconds = null,
                    targetRpeHalves = 16,
                ),
            ),
        )
        database.workoutDao().softDeleteSessionExercise("se-1", 1_000L)

        val preview = (repository.preview(exportedJson()) as DataResult.Success).data

        assertEquals(0, preview.planSnapshots.inFile)
    }

    @Test
    fun anOldWeeklyProgramWithoutTheSwitch_importsWithoutItsBaseline() = runTest {
        // B495: a pre-B477 file can carry a weekly program with autoProgression false and a baseline for it.
        // The baseline belongs to a switch that is off, so the import must not resurrect the hidden rows.
        seedAWorkout()
        val file = BackupCodec.decode(exportedJson()).copy(
            programs = listOf(
                ProgramDto(
                    id = "old-weekly",
                    name = "Old weekly",
                    kind = ProgramKind.WEEKLY,
                    autoProgression = false,
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            ),
            progressionBaselines = listOf(
                ProgressionBaselineDto(
                    programId = "old-weekly",
                    templateSetId = "template-set-1",
                    weightGrams = 100_000L,
                    repsCurrent = 5,
                    capturedAt = 1L,
                ),
            ),
        )

        assertTrue(repository.import(BackupCodec.encode(file)) is DataResult.Success)

        assertFalse(database.programDao().findProgram("old-weekly")!!.autoProgression)
        assertTrue(database.progressionDao().findBaselines("old-weekly").isEmpty())
    }

    @Test
    fun aBlockFile_doesNotClearALiveWeeklyProgramsBaseline() = runTest {
        // B494: the program row is inserted with IGNORE, so a file block whose id is a live weekly program
        // here must not clear that program's baseline — the merge changed neither its row nor its switch.
        seedAWorkout()
        database.programDao().insertProgram(
            ProgramEntity(
                id = "shared",
                name = "Weekly",
                kind = ProgramKind.WEEKLY,
                autoProgression = true,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )
        database.progressionDao().insertBaselines(
            listOf(
                ProgressionBaselineEntity(
                    programId = "shared",
                    templateSetId = "template-set-1",
                    weightGrams = 100_000L,
                    repsCurrent = 5,
                    durationSeconds = null,
                    capturedAt = 1L,
                ),
            ),
        )
        val file = BackupCodec.decode(exportedJson()).copy(
            programs = listOf(
                ProgramDto(
                    id = "shared",
                    name = "Block now",
                    kind = ProgramKind.SEQUENCE,
                    autoProgression = true,
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            ),
            progressionBaselines = listOf(
                ProgressionBaselineDto(
                    programId = "shared",
                    templateSetId = "template-set-1",
                    weightGrams = 100_000L,
                    repsCurrent = 5,
                    capturedAt = 1L,
                ),
            ),
        )

        assertTrue(repository.import(BackupCodec.encode(file)) is DataResult.Success)

        val program = database.programDao().findProgram("shared")!!
        assertEquals(ProgramKind.WEEKLY, program.kind)
        assertTrue(program.autoProgression)
        assertEquals(1, database.progressionDao().findBaselines("shared").size)
    }

    @Test
    fun importingABlock_dropsTheBaselineTheFileCarries() = runTest {
        // B490: a block's switch is never offered, so a file that names one must not leave a baseline
        // no reset can reach.
        seedAWorkout()
        val file = BackupCodec.decode(exportedJson()).copy(
            programs = listOf(
                ProgramDto(
                    id = "block",
                    name = "Base block",
                    kind = ProgramKind.SEQUENCE,
                    autoProgression = true,
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            ),
            progressionBaselines = listOf(
                ProgressionBaselineDto(
                    programId = "block",
                    templateSetId = "template-set-1",
                    weightGrams = 100_000L,
                    repsCurrent = 5,
                    capturedAt = 1L,
                ),
            ),
        )

        val result = repository.import(BackupCodec.encode(file))

        assertTrue(result is DataResult.Success)
        assertFalse(database.programDao().findProgram("block")!!.autoProgression)
        assertTrue(database.progressionDao().findBaselines("block").isEmpty())
    }

    @Test
    fun thePreview_countsASessionPlanSnapshot_thatWouldBeAdded() = runTest {
        // B489: a file whose sessions and sets are already here but whose snapshot is not used to preview
        // as no change, while the import counted the snapshot as added.
        seedAWorkout()
        database.sessionPlanSetDao().insertAll(
            listOf(
                SessionPlanSetEntity(
                    sessionExerciseId = "se-1",
                    setIndex = 0,
                    role = SetType.NORMAL,
                    targetWeightGrams = 100_000L,
                    targetAssistanceGrams = null,
                    targetRepsMin = 5,
                    targetRepsMax = 8,
                    targetRepsCurrent = 5,
                    targetDurationSeconds = null,
                    targetRpeHalves = 16,
                ),
            ),
        )
        val json = exportedJson()
        database.openHelper.writableDatabase.execSQL("DELETE FROM session_plan_sets")

        val preview = (repository.preview(json) as DataResult.Success).data

        assertEquals(1, preview.planSnapshots.inFile)
        assertEquals(0, preview.planSnapshots.alreadyHere)
        assertEquals(1, preview.planSnapshots.added)
        assertEquals(0, preview.sessions.added)
    }

    @Test
    fun aFreshRestore_writesAPlanSnapshotAfterItsSessionExercise() = runTest {
        // N355: the snapshot's foreign key is immediate, and the import used to insert it before the
        // session exercise it hangs off. On an empty database that failed the whole restore, so a file
        // taken after any template-started workout could not be restored where it mattered.
        seedAWorkout()
        database.sessionPlanSetDao().insertAll(
            listOf(
                SessionPlanSetEntity(
                    sessionExerciseId = "se-1",
                    setIndex = 0,
                    role = SetType.NORMAL,
                    targetWeightGrams = 100_000L,
                    targetAssistanceGrams = null,
                    targetRepsMin = 5,
                    targetRepsMax = 8,
                    targetRepsCurrent = 5,
                    targetDurationSeconds = null,
                    targetRpeHalves = 16,
                ),
            ),
        )
        val json = exportedJson()

        database.clearAllTables()
        val imported = repository.import(json)

        assertTrue("a fresh restore of a session plan must not roll back: $imported", imported is DataResult.Success)
        assertEquals(1, database.sessionPlanSetDao().findFor(listOf("se-1")).size)
    }

    @Test
    fun aRestoreDoesNotLayASecondGoalBoundaryOnADeviceDay() = runTest {
        // B485: the device's row for a day is the newer statement; a file row with another id on that day
        // must not create a second boundary the editor's day rules cannot address.
        val goals = RoomGoalRepository(database, clock)
        goals.savePeriod("BODY:WEIGHT", null, LocalDate.of(2026, 9, 1), null, WeightGoal.Target(80_000L))
        val exported = BackupCodec.decode(exportedJson())
        val text = BackupCodec.encode(
            exported.copy(goalPeriods = exported.goalPeriods.map { it.copy(id = "file-${it.id}") }),
        )

        val summary = (repository.import(text) as DataResult.Success).data

        assertEquals(1, database.metricGoalDao().allForBackup().size)
        assertEquals(0, summary.added)
    }

    @Test
    fun aRestoreWhoseOnlyNewContentIsAGoal_countsIt() = runTest {
        // B144: the periods were written after the import's transaction and never counted, so a restore whose
        // only new content was a goal reported "everything in that file was already here" while it restored it.
        val file = BackupCodec.decode(exportedJson()).copy(
            goalPeriods = listOf(
                GoalPeriodDto(
                    id = "g1",
                    metricId = "BODY:WEIGHT",
                    kind = "TARGET",
                    value = 80_000.0,
                    startedAt = 1L,
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            ),
        )
        val text = BackupCodec.encode(file)

        repository.import(text)
        // Everything but the goal is on the device now, so the second import has exactly one row to bring.
        database.openHelper.writableDatabase.execSQL("DELETE FROM metric_goals")

        val second = (repository.import(text) as DataResult.Success).data

        assertEquals("the goal period is what this restore brought", 1, second.added)
        assertEquals(1, database.metricGoalDao().allForBackup().size)
    }

    @Test
    fun aSequenceProgram_keepsItsKindAndStartDate() = runTest {
        // ROADMAP N174: a block is not a weekly program, and a restore that lost the kind would
        // repeat its nine sessions forever. The backup's schema version moved with the field (N185),
        // and this is the half of that which a device can prove.
        database.exerciseDao().insertAll(listOf(seedExercise()))
        database.templateDao().insertTemplate(
            TemplateEntity(id = "t1", name = "Peak A", createdAt = 1L, updatedAt = 1L, deletedAt = null),
        )
        database.programDao().insertProgram(
            ProgramEntity(
                id = "p2",
                name = "Peak",
                isActive = true,
                position = 0,
                kind = ProgramKind.SEQUENCE,
                startDate = 20_305L,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )
        database.programDao().insertSlot(
            ProgramSlotEntity(
                id = "slot2",
                programId = "p2",
                templateId = "t1",
                position = 0,
                weekday = DayOfWeek.MONDAY,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )

        val json = exportedJson()
        database.clearAllTables()
        val imported = repository.import(json)

        assertTrue("the restore must succeed", imported is DataResult.Success)
        val restored = database.programDao().findProgram("p2")
        assertNotNull(restored)
        assertEquals(ProgramKind.SEQUENCE, restored!!.kind)
        assertEquals(20_305L, restored.startDate)
    }

    @Test
    fun aHiddenWorkout_staysHiddenAfterARestore() = runTest {
        database.exerciseDao().insertAll(listOf(seedExercise()))
        database.templateDao().insertTemplate(
            TemplateEntity(
                id = "hidden-1",
                name = "Autumn plan",
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
                hiddenAt = 2_000L,
            ),
        )

        val json = exportedJson()
        database.clearAllTables()
        assertTrue(repository.import(json) is DataResult.Success)

        assertEquals(
            "which workouts were hidden is the lifter's tidying, and a restore brings it back",
            2_000L,
            database.templateDao().findById("hidden-1")?.hiddenAt,
        )
    }

    private suspend fun exportedJson(): String =
        (repository.export() as DataResult.Success).data

    private suspend fun counts(): Counts = Counts(
        exercises = database.backupDao().allExercises().size,
        sessions = database.backupDao().allSessions().size,
        sessionExercises = database.backupDao().allSessionExercises().size,
        sets = database.backupDao().allSets().size,
        templates = database.backupDao().allTemplates().size,
        templateExercises = database.backupDao().allTemplateExercises().size,
        templateSets = database.backupDao().allTemplateSets().size,
    )

    private data class Counts(
        val exercises: Int,
        val sessions: Int,
        val sessionExercises: Int,
        val sets: Int,
        val templates: Int,
        val templateExercises: Int,
        val templateSets: Int,
    ) {
        val total: Int
            get() = exercises + sessions + sessionExercises + sets + templates +
                templateExercises + templateSets
    }

    private suspend fun seedAWorkout() {
        val exerciseDao = database.exerciseDao()
        val workoutDao = database.workoutDao()

        exerciseDao.insertAll(listOf(seedExercise()))

        val session = workoutDao
            .findOrCreateActiveSession(id = "session-1", now = 1_000L, zoneOffsetMinutes = 0)
            .session
        val sessionExerciseId = "se-1"
        workoutDao.insertSessionExercise(
            com.example.androidapp.data.local.SessionExerciseEntity(
                id = sessionExerciseId,
                sessionId = session.id,
                exerciseId = "back-squat",
                position = 0,
                finishedAt = 2_000L,
                // The rating is a column the hand-written codec has to name explicitly: one
                // missing from the DTO is dropped by export and lost on restore, silently. The
                // round trip is what catches that.
                muscleFeel = Level.VERY_HIGH,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        // A template too (N3): a plan is data the user made, and the export is the
        // only escape hatch, so losing it on restore would be losing work.
        val templateDao = database.templateDao()
        templateDao.insertTemplate(
            TemplateEntity(
                id = "template-1",
                name = "Push day",
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        templateDao.insertTemplateExercise(
            TemplateExerciseEntity(
                id = "template-exercise-1",
                templateId = "template-1",
                exerciseId = "back-squat",
                position = 0,
                // The plan's rest, cue and one target RPE, and the plan's sets: N14's table is the one
                // most easily forgotten, because a plan that loses its sets still
                // restores as a template with the right exercises in it.
                restSeconds = 180,
                techniqueNote = "Slow descent",
                targetRpeHalves = 17,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        database.templateSetDao().insertTemplateSet(
            com.example.androidapp.data.local.TemplateSetEntity(
                id = "template-set-1",
                templateExerciseId = "template-exercise-1",
                setIndex = 0,
                role = SetType.TOP_SET,
                // An assisted plan target: the column the codec must name (N15), and
                // null weight beside it, because a plan's load is one number.
                targetWeightGrams = null,
                targetAssistanceGrams = 20_000L,
                targetRepsMin = 1,
                targetRepsMax = 2,
                targetRepsCurrent = 1,
                note = "grind",
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )

        workoutDao.insertSet(
            com.example.androidapp.data.local.SetEntryEntity(
                id = "set-1",
                sessionExerciseId = sessionExerciseId,
                setIndex = 0,
                reps = 5,
                weightGrams = 100_000L,
                assistanceGrams = 20_000L,
                setType = SetType.WARMUP,
                createdAt = 2_000L,
                updatedAt = 2_000L,
                deletedAt = null,
            ),
        )
        // Finish it: history only holds finished sessions, so without this the
        // workout is never in the history the restore is asserted against.
        workoutDao.markFinished(id = session.id, at = 2_000L)
    }

    private fun seedExercise() = ExerciseEntity(
        id = "back-squat",
        name = "Back Squat",
        primaryMuscle = MuscleGroup.QUADS,
        secondaryMuscles = listOf(MuscleGroup.GLUTES),
        equipment = Equipment.BARBELL,
        movementPattern = MovementPattern.SQUAT,
        createdAt = 1L,
        updatedAt = 1L,
        deletedAt = null,
    )

    @Test
    fun aPlanSurvivesTheRoundTrip_withItsSetsRestAndCue() = runTest {
        // The reason this exists: the codec is hand-written, so a table or column the
        // DTO does not name is dropped on export and lost on restore, in silence
        // (ROADMAP N14 — the same trap N9's location was).
        seedAWorkout()
        val before = counts()

        val json = exportedJson()
        database.clearAllTables()
        repository.import(json)

        assertEquals(before, counts())

        val sets = database.backupDao().allTemplateSets()
        assertEquals(1, sets.size)
        val set = sets.single()
        assertEquals(SetType.TOP_SET, set.role)
        assertNull("an assisted target has no weight of its own", set.targetWeightGrams)
        assertEquals(20_000L, set.targetAssistanceGrams)
        assertEquals(1, set.targetRepsMin)
        assertEquals(2, set.targetRepsMax)
        // The fixture seeded this from the start and nothing asserted it, so the column's round trip was
        // silent (ROADMAP B70).
        assertEquals("the climber's place in the range survives (N74)", 1, set.targetRepsCurrent)
        assertEquals("grind", set.note)

        val exercise = database.backupDao().allTemplateExercises().single()
        assertEquals(180, exercise.restSeconds)
        assertEquals("Slow descent", exercise.techniqueNote)
        assertEquals("the exercise's one target RPE survives (N59, amended)", 17, exercise.targetRpeHalves)
    }

    @Test
    fun aSlotPrescription_survivesTheRoundTrip() = runTest {
        // ROADMAP P3.8: what a slot prescribes is authored setup, and the codec is hand-written —
        // so a table it is not told about is dropped on export and every slot silently returns to
        // the template's targets. The percentage is the target only this table can carry.
        database.exerciseDao().insertAll(listOf(seedExercise()))
        database.templateDao().insertTemplate(
            TemplateEntity(id = "t1", name = "Heavy lower", createdAt = 1L, updatedAt = 1L, deletedAt = null),
        )
        database.programDao().insertProgram(
            ProgramEntity(
                id = "p1",
                name = "Upper/Lower",
                isActive = true,
                position = 0,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )
        database.programDao().insertSlot(
            ProgramSlotEntity(
                id = "slot1",
                programId = "p1",
                templateId = "t1",
                position = 0,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )
        // A deload week (ROADMAP P3.10): authored setup the app cannot recompute, so losing it
        // would restore every backed-off week as a miss.
        database.programDeloadDao().insertDeload(
            ProgramDeloadEntity(
                id = "deload1",
                programId = "p1",
                weekStart = 20_305L,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )
        // The week's own day (ROADMAP N147): the workouts it prescribed are part of the authored setup,
        // and a restore that kept the exemption but lost them would silently rewrite the week.
        database.programDeloadDao().insertDeloadDay(
            ProgramDeloadDayEntity(
                id = "day1",
                deloadId = "deload1",
                templateId = "t1",
                position = 2,
                weekday = DayOfWeek.MONDAY,
                createdAt = 1L,
                updatedAt = 1L,
                deletedAt = null,
            ),
        )
        val json = exportedJson()
        database.clearAllTables()
        // The import must *succeed*, not roll back: a slot names a template through a foreign key,
        // and a restore that inserted the program tables before the templates failed the whole
        // transaction and left an empty database behind. Asserted here rather than trusted to the
        // reads below, so the failure is the import and not a puzzling empty list.
        val imported = repository.import(json)
        assertTrue("a restore into an empty database must not roll back: $imported", imported is DataResult.Success)

        val deload = database.programBackupDao().allProgramDeloads().single()
        assertEquals("the deloaded week survives", 20_305L, deload.weekStart)
        assertEquals("p1", deload.programId)

        val day = database.programBackupDao().allProgramDeloadDays().single()
        assertEquals("the day's workout survives", "t1", day.templateId)
        assertEquals("and the weekday it was offered on", DayOfWeek.MONDAY, day.weekday)
        assertEquals(2, day.position)
    }

    @Test
    fun aSessionsSoreMuscles_surviveTheRoundTrip() = runTest {
        // ROADMAP N62: the list is the lifter's own record, and the codec is hand-written — a table
        // it is not told about is dropped on export and lost on restore, in silence. The order and
        // the score are what a re-read one muscle at a time depends on.
        val session = database.workoutDao()
            .findOrCreateActiveSession(id = "session-1", now = 1_000L, zoneOffsetMinutes = 0)
            .session
        database.sessionSoreMuscleDao().insertAll(
            listOf(
                SessionSoreMuscleEntity(
                    id = "sore-1",
                    sessionId = session.id,
                    muscle = MuscleGroup.QUADS,
                    severity = Level.VERY_HIGH,
                    position = 0,
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    deletedAt = null,
                ),
                SessionSoreMuscleEntity(
                    id = "sore-2",
                    sessionId = session.id,
                    muscle = MuscleGroup.CALVES,
                    severity = Level.MEDIUM,
                    position = 1,
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    deletedAt = null,
                ),
            ),
        )

        val json = exportedJson()
        database.clearAllTables()
        repository.import(json)

        val restored = database.sessionSoreMuscleDao().allForBackup().sortedBy { it.position }
        assertEquals(2, restored.size)
        assertEquals(MuscleGroup.QUADS, restored[0].muscle)
        assertEquals(Level.VERY_HIGH, restored[0].severity)
        assertEquals(MuscleGroup.CALVES, restored[1].muscle)
        assertEquals(Level.MEDIUM, restored[1].severity)
    }

    @Test
    fun anExercisesPainfulJoints_surviveTheRoundTrip() = runTest {
        // ROADMAP N63: the picked joints are the lifter's own record, and the codec is hand-written —
        // a table it is not told about is dropped on export and lost on restore, in silence. The
        // side and the score are what reading one joint back depends on.
        seedAWorkout()
        val sessionExerciseId = database.backupDao().allSessionExercises().single().id
        database.sessionExerciseJointDao().insertAll(
            listOf(
                SessionExerciseJointEntity(
                    id = "joint-1",
                    sessionExerciseId = sessionExerciseId,
                    joint = Joint.KNEE,
                    side = Side.LEFT,
                    severity = Level.HIGH,
                    position = 0,
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    deletedAt = null,
                ),
                SessionExerciseJointEntity(
                    id = "joint-2",
                    sessionExerciseId = sessionExerciseId,
                    joint = Joint.KNEE,
                    side = Side.RIGHT,
                    severity = Level.MEDIUM,
                    position = 1,
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    deletedAt = null,
                ),
            ),
        )

        val json = exportedJson()
        database.clearAllTables()
        repository.import(json)

        val restored = database.sessionExerciseJointDao().allForBackup().sortedBy { it.position }
        assertEquals(2, restored.size)
        assertEquals(Joint.KNEE, restored[0].joint)
        assertEquals("left and right come back apart", Side.LEFT, restored[0].side)
        assertEquals(Level.HIGH, restored[0].severity)
        assertEquals(Side.RIGHT, restored[1].side)
        assertEquals(Level.MEDIUM, restored[1].severity)
    }

    @Test
    fun clearingEverything_leavesNoUserRows_andPutsTheLibraryBack() = runTest {
        // ROADMAP N18's trap, in the form the roadmap asks for it: the seeder runs on
        // *open*, so a clear that only emptied tables would leave the library empty until
        // the process restarted — a clean start that looks broken.
        seedAWorkout()
        RoomGoalRepository(database, clock)
            .savePeriod("BODY:WEIGHT", null, LocalDate.of(2026, 1, 1), null, WeightGoal.Target(80_000L))
        crashLogs.record(
            CrashLog(
                timestamp = 1_000L,
                exceptionClass = "java.lang.IllegalStateException",
                stackTrace = "at example",
                appVersion = "1.5",
                versionCode = 6,
                androidVersion = "36",
                deviceModel = "test",
            ),
        )
        // The clear has to turn the scheduled writer off, or its next empty copy would eventually
        // prune the copies taken before the clear (B343).
        settings.setBackupEnabled(true)
        val before = counts()
        assertTrue("the fixture must have something to clear", before.total > 0)
        // A 1.x store left on the device is user data too (ROADMAP N104): 2.0 never migrates it, so
        // "delete everything" is the one place that has to reach it.
        val legacy = context.getDatabasePath(WorkoutDatabase.LEGACY_NAME)
        legacy.parentFile?.mkdirs()
        legacy.writeBytes(byteArrayOf(1, 2, 3))
        assertTrue("the fixture must look like a device that upgraded", legacy.exists())

        val cleared = repository.clearAllUserData()

        assertTrue("clearing is a value, not a throw", cleared is DataResult.Success)
        assertFalse(
            "automatic backup is off, so the folder's pre-clear copies are not overwritten",
            settings.observeBackupSettings().first().enabled,
        )
        val after = counts()
        assertEquals("sessions", 0, after.sessions)
        assertEquals("session exercises", 0, after.sessionExercises)
        assertEquals("sets", 0, after.sets)
        assertEquals("templates", 0, after.templates)
        assertEquals("template exercises", 0, after.templateExercises)
        assertEquals("planned sets", 0, after.templateSets)
        assertTrue(
            "the exercise library is app content and must come back, not stay empty",
            after.exercises >= SEEDED_LIBRARY_MINIMUM,
        )
        assertEquals("and the crash logs are diagnostics about what just went", 0, crashLogs.all().size)
        assertEquals(
            "a goal is authored content rather than a display preference, so clearing takes it too",
            emptyList<MetricGoalEntity>(),
            database.metricGoalDao().allForBackup(),
        )
        assertFalse("and the 1.x store goes with everything else", legacy.exists())
    }

    @Test
    fun aClearThatFailsAfterTheTablesAreGone_doesNotReArmTheBackup() = runTest {
        // N360/B378: the seeder, the crash-log clear and the legacy delete all run after
        // clearAllTables, and a failure in any of them leaves no user data behind. Re-arming the switch
        // would let the next run write the emptied store and prune a pre-clear copy.
        seedAWorkout()
        settings.setBackupEnabled(true)
        val failingSeed = RoomBackupRepository(
            context = context,
            database = database,
            timeSource = TimeSource { error("the library seeder cannot read the clock") },
            crashLogStore = crashLogs,
            settings = settings,
        )

        val cleared = failingSeed.clearAllUserData()

        assertTrue("the failure is reported rather than swallowed", cleared is DataResult.Failure)
        assertFalse(
            "a failed clear must not schedule a backup of the emptied store",
            settings.observeBackupSettings().first().enabled,
        )
        assertEquals("and the rows are gone, so restoring the switch would protect nothing", 0, counts().sessions)
    }

    @Test
    fun aRestoredPlannedSet_isPutBackInThePlanOrder() = runTest {
        // N361: removing a set renumbers the survivors, so the hidden row's stored index can name a place
        // a live row now holds. Export with A, B, C; remove B (A0, C1 live, B hidden at 1); import. The
        // restored B must sit between A and C, not share C's index.
        seedAWorkout()
        database.templateSetDao().insertTemplateSet(plannedSet("template-set-b", 1))
        database.templateSetDao().insertTemplateSet(plannedSet("template-set-c", 2))
        val json = exportedJson()

        val templates = RoomTemplateRepository(database, clock)
        assertTrue(templates.removeSet("template-set-b") is DataResult.Success)
        assertEquals(
            "the removal renumbered C onto B's old place",
            listOf("template-set-1", "template-set-c"),
            database.templateSetDao().findTemplateSets("template-1").sortedBy { it.setIndex }.map { it.id },
        )

        val imported = repository.import(json)

        assertTrue("a restore must not roll back: $imported", imported is DataResult.Success)
        val live = database.templateSetDao().findTemplateSets("template-1").sortedBy { it.setIndex }
        assertEquals(
            "the restored set is back between the two it was removed from",
            listOf("template-set-1", "template-set-b", "template-set-c"),
            live.map { it.id },
        )
        assertEquals("and one live set holds each place", listOf(0, 1, 2), live.map { it.setIndex })
    }

    @Test
    fun aNewPlannedSetAtATakenIndex_isGivenItsOwnPlace() = runTest {
        // N361/M1: the file's A and a new X at index 1; the device holds A0, B1. The insert cannot know
        // B's place, so the renumber after both halves must put X at 1 and move B to 2.
        seedAWorkout()
        val base = exportedJson()
        database.templateSetDao().insertTemplateSet(plannedSet("template-set-b", 1))
        val file = BackupCodec.decode(base)
        val json = BackupCodec.encode(
            file.copy(
                templateSets = listOf(
                    file.templateSets.single(),
                    file.templateSets.single().copy(id = "template-set-x", setIndex = 1),
                ),
            ),
        )

        val imported = repository.import(json)

        assertTrue("a restore must not roll back: $imported", imported is DataResult.Success)
        val live = database.templateSetDao().findTemplateSets("template-1").sortedBy { it.setIndex }
        assertEquals("one live set per place", listOf(0, 1, 2), live.map { it.setIndex })
        assertEquals(
            "the file's new set takes the place it names, and the device's set moves after it",
            listOf("template-set-1", "template-set-x", "template-set-b"),
            live.map { it.id },
        )
    }

    @Test
    fun aHiddenOnlyRestore_doesNotRenumberALivePlan() = runTest {
        // N361: the file's A and B are already live here (B sits at 2), and only its hidden C is new.
        // No set arrives live, so the live plan keeps the order it has; renumbering to the file's
        // A, B order would have moved B to 1 for an import that changed nothing visible.
        seedAWorkout()
        val base = BackupCodec.decode(exportedJson())
        database.templateSetDao().insertTemplateSet(plannedSet("template-set-b", 2))
        val a = base.templateSets.single()
        val json = BackupCodec.encode(
            base.copy(
                templateSets = listOf(
                    a,
                    a.copy(id = "template-set-b", setIndex = 1),
                    a.copy(id = "template-set-c", setIndex = 2, deletedAt = 5L),
                ),
            ),
        )

        val imported = repository.import(json)

        assertTrue("a restore must not roll back: $imported", imported is DataResult.Success)
        val live = database.templateSetDao().findTemplateSets("template-1").sortedBy { it.setIndex }
        assertEquals("the live plan kept its order", listOf(0, 2), live.map { it.setIndex })
        assertEquals(listOf("template-set-1", "template-set-b"), live.map { it.id })
        assertEquals(
            "and the file's hidden row came in hidden",
            5L,
            database.backupDao().allTemplateSets().single { it.id == "template-set-c" }.deletedAt,
        )
    }

    @Test
    fun anImportedTemplateExercise_atATakenPosition_getsItsOwnPlace() = runTest {
        // N358/N361: the file's A and a new X at position 1, the device holds A0 and B1. The insert
        // cannot know B's place, so the pass after the merge gives the three live exercises 0, 1, 2.
        seedAWorkout()
        val base = BackupCodec.decode(exportedJson())
        database.templateDao().insertTemplateExercise(
            TemplateExerciseEntity(
                id = "template-exercise-b",
                templateId = "template-1",
                exerciseId = "back-squat",
                position = 1,
                restSeconds = null,
                techniqueNote = null,
                targetRpeHalves = null,
                supersetGroup = null,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        val a = base.templateExercises.single()
        val json = BackupCodec.encode(
            base.copy(
                templateExercises = listOf(
                    a,
                    a.copy(id = "template-exercise-x", position = 1),
                ),
            ),
        )

        val imported = repository.import(json)

        assertTrue("a restore must not roll back: $imported", imported is DataResult.Success)
        val live = database.templateDao().findTemplateExercises("template-1")
        assertEquals("one live exercise per place", listOf(0, 1, 2), live.map { it.position })
        assertEquals(3, live.size)
    }

    @Test
    fun anImportedProgramSlot_atATakenPosition_getsItsOwnPlace() = runTest {
        // The same shape for slots: the file's slot 0 and a new X at 1, the device's B at 1.
        seedAWorkout()
        database.programDao().insertProgram(
            ProgramEntity(
                id = "program-1",
                name = "Upper/Lower",
                isActive = false,
                position = 0,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        database.programDao().insertSlot(
            ProgramSlotEntity(
                id = "slot-1",
                programId = "program-1",
                templateId = "template-1",
                position = 0,
                weekday = null,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        val base = BackupCodec.decode(exportedJson())
        database.programDao().insertSlot(
            ProgramSlotEntity(
                id = "slot-b",
                programId = "program-1",
                templateId = "template-1",
                position = 1,
                weekday = null,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )
        val slot = base.programSlots.single()
        val json = BackupCodec.encode(
            base.copy(
                programSlots = listOf(
                    slot,
                    slot.copy(id = "slot-x", position = 1),
                ),
            ),
        )

        val imported = repository.import(json)

        assertTrue("a restore must not roll back: $imported", imported is DataResult.Success)
        val live = database.programDao().findSlots("program-1")
        assertEquals("one live day per place", listOf(0, 1, 2), live.map { it.position })
        assertEquals(3, live.size)
    }

    private fun plannedSet(id: String, index: Int) = TemplateSetEntity(
        id = id,
        templateExerciseId = "template-exercise-1",
        setIndex = index,
        role = SetType.NORMAL,
        targetWeightGrams = 100_000L,
        targetAssistanceGrams = null,
        targetRepsMin = 5,
        targetRepsMax = 5,
        targetRepsCurrent = null,
        note = null,
        createdAt = 1_000L,
        updatedAt = 1_000L,
        deletedAt = null,
    )

    @Test
    fun anExportTakenBeforeAClear_stillImports() = runTest {
        // The whole point of exporting first: platform backup is off, so the file is the
        // only thing that outlives the action — and it has to still work afterwards.
        seedAWorkout()
        val json = exportedJson()
        val before = counts()

        repository.clearAllUserData()
        val summary = (repository.import(json) as DataResult.Success).data

        val after = counts()
        assertEquals("the workouts come back", before.sessions, after.sessions)
        assertEquals(before.sessionExercises, after.sessionExercises)
        assertEquals(before.sets, after.sets)
        assertEquals(before.templates, after.templates)
        assertEquals(before.templateExercises, after.templateExercises)
        assertEquals(before.templateSets, after.templateSets)
        assertTrue("and the summary accounts for them", summary.total > 0)
    }

    private companion object {
        /**
         * The shipped library's size, as a floor rather than an exact count: the seeder
         * tops up, so a later release adding an exercise must not break this.
         */
        const val SEEDED_LIBRARY_MINIMUM = 30
    }

    @Test
    fun theLibraryShape_survivesTheRoundTrip() = runTest {
        // ROADMAP N95, and the reason this is a test rather than an assumption: the backup is a
        // field-for-field copy through a hand-written codec, so a column the DTO does not name is dropped by
        // export and lost on restore **silently** — the file looks complete and the library comes back flat,
        // with every head turned into a lift a picker offers.
        database.exerciseDao().insertAll(
            listOf(
                seedExercise(),
                seedExercise().copy(
                    id = "cat-squat",
                    name = "Squat",
                    rowKind = RowKind.CATEGORY,
                    parentId = null,
                ),
                seedExercise().copy(id = "paused-back-squat", name = "Paused Back Squat", parentId = "cat-squat"),
            ),
        )

        val json = exportedJson()
        database.clearAllTables()
        repository.import(json)

        val restored = database.exerciseDao().observeAll().first().associateBy { it.id }
        assertEquals(
            "a head comes back a head, or every one of them is offered",
            RowKind.CATEGORY,
            restored.getValue("cat-squat").rowKind,
        )
        assertEquals(
            "and a row comes back under the family it was filed in",
            "cat-squat",
            restored.getValue("paused-back-squat").parentId,
        )
        assertEquals(
            "an unfiled movement stays unfiled",
            null,
            restored.getValue("back-squat").parentId,
        )
    }

    @Test
    fun thePreview_countsTheFile_andWhatWouldChange_andWritesNothing() = runTest {
        // ROADMAP N246, N248: the question is what the merge would do, and reading the file must not write.
        seedAWorkout()
        val text = exportedJson()
        val sessions = database.workoutDao().observeHistory().first().size
        val exercises = database.exerciseDao().findAllIncludingDeleted().size

        val preview = (repository.preview(text) as DataResult.Success).data

        assertEquals("the file's sessions are counted", sessions, preview.sessions.inFile)
        assertEquals("and all of them are already here", sessions, preview.sessions.alreadyHere)
        assertEquals(0, preview.sessions.restored)
        assertEquals(0, preview.sessions.added)
        assertEquals("and its movements", exercises, preview.exercises.inFile)
        assertEquals(
            "and the preview wrote nothing",
            sessions,
            database.workoutDao().observeHistory().first().size,
        )
        val summary = (repository.import(text) as DataResult.Success).data
        assertTrue("the preview did not add what the import would have", summary.wasAlreadyComplete)
    }

    @Test
    fun aDeletedSession_isPreviewedAsComingBack_andTheMergeRestoresIt() = runTest {
        // The promise N248 adds: "back" is not a guess about the file, it is what the import's own restore
        // will do with the row.
        seedAWorkout()
        val text = exportedJson()
        val sessionId = database.backupDao().allSessions().single().id
        workouts.deleteSession(sessionId)

        val preview = (repository.preview(text) as DataResult.Success).data

        assertEquals(1, preview.sessions.inFile)
        assertEquals("the deleted session would come back", 1, preview.sessions.restored)
        assertEquals(0, preview.sessions.alreadyHere)
        assertEquals(0, preview.sessions.added)
        assertEquals(
            "the set is drawn through that session, so it is here and becomes visible with it",
            1,
            preview.sets.alreadyHere,
        )
        assertEquals(
            "reading the file wrote nothing",
            0,
            database.workoutDao().observeHistory().first().size,
        )

        repository.import(text)

        assertEquals(
            "and the merge did bring it back",
            1,
            database.workoutDao().observeHistory().first().size,
        )
    }

    @Test
    fun aLiveChildUnderAHiddenParent_isNotCountedByTheSummary() = runTest {
        // B348: a session exercise and a set whose session the file records deleted are written, but the
        // history draws neither, so neither may inflate the summary the import reports.
        seedAWorkout()
        val file = BackupCodec.decode(exportedJson())
        val edited = file.copy(
            sessions = file.sessions.map { it.copy(deletedAt = 10L) },
            sessionExercises = file.sessionExercises.map { it.copy(deletedAt = null) },
            sets = file.sets.map { it.copy(deletedAt = null) },
        )
        val text = BackupCodec.encode(edited)
        database.clearAllTables()

        val preview = (repository.preview(text) as DataResult.Success).data
        assertEquals("the session stays hidden", 0, preview.sessions.inFile)
        assertEquals("so its set is drawn nowhere", 0, preview.sets.inFile)

        val summary = (repository.import(text) as DataResult.Success).data

        assertEquals(
            "the exercise and the plan's three rows are all that became visible",
            4,
            summary.added,
        )
        assertEquals(0, summary.restored)
    }

    @Test
    fun aFileThatRecordsARowDeleted_isCarriedButNotPromised() = runTest {
        // B330: the export carries a soft delete so a restore stays exact, but a row the file itself records
        // as deleted becomes nothing the lifter can find — not "new" on a fresh device and not "back" on one
        // that hid it too. The summary has to say the same thing as the question.
        seedAWorkout()
        val sessionId = database.backupDao().allSessions().single().id
        workouts.deleteSession(sessionId)
        val text = exportedJson()

        database.clearAllTables()

        val preview = (repository.preview(text) as DataResult.Success).data

        assertEquals("the file holds no live session", 0, preview.sessions.inFile)
        assertEquals(0, preview.sessions.added)
        assertEquals(0, preview.sessions.restored)
        assertEquals(
            "the set under it is live, but nothing draws it: its exercise and session stay hidden (N261)",
            0,
            preview.sets.inFile,
        )

        val summary = (repository.import(text) as DataResult.Success).data

        assertEquals(
            "the hidden session and its exercise are carried, not counted, and the set is not drawn: " +
                "the exercise, plan and its two plan rows are what became live",
            4,
            summary.added,
        )
        assertEquals(0, summary.restored)
        assertEquals(1, database.backupDao().allSessions().size)
        assertNotNull(
            "the row is still carried, hidden, so a later restore can bring it back",
            database.backupDao().allSessions().single().deletedAt,
        )
        assertEquals("the set is written anyway", 1, database.backupDao().allSets().size)
        assertNull(
            "and the set itself is live — it is the drawing that fails",
            database.backupDao().allSets().single().deletedAt,
        )
    }

    @Test
    fun aHiddenRowTheFileAlsoRecordsDeleted_isNotPreviewedAsComingBack() = runTest {
        // The same rule on the device that hid the row: the file agrees it is deleted, so the merge restores
        // nothing and the sheet must not say it would (B330).
        seedAWorkout()
        val sessionId = database.backupDao().allSessions().single().id
        workouts.deleteSession(sessionId)
        val text = exportedJson()

        val preview = (repository.preview(text) as DataResult.Success).data

        assertEquals(0, preview.sessions.inFile)
        assertEquals(0, preview.sessions.restored)
        assertEquals(0, preview.sessions.alreadyHere)
    }

    @Test
    fun aSetUnderARemovedExercise_isWrittenButNotCounted() = runTest {
        // N261: removing an exercise hides the session-exercise row and leaves its sets live. The workout is
        // still drawn, so the sheet must not promise sets that history will never show.
        seedAWorkout()
        workouts.removeExercise("se-1")
        val text = exportedJson()

        database.clearAllTables()

        val preview = (repository.preview(text) as DataResult.Success).data

        assertEquals("the workout is live", 1, preview.sessions.inFile)
        assertEquals("but the exercise it hangs off was removed", 0, preview.sets.inFile)

        val summary = (repository.import(text) as DataResult.Success).data

        assertEquals(
            "the session, exercise, plan and its two plan rows became live; the set is written, not drawn",
            5,
            summary.added,
        )
        assertEquals(
            "the set row is there, for a later restore of the exercise",
            1,
            database.backupDao().allSets().size,
        )
    }

    @Test
    fun aRestoredSetWhoseExerciseStaysHidden_isNotCounted() = runTest {
        // N261 on the restore side: the file has the set live, so the merge un-hides it — but the exercise it
        // is drawn through stays hidden, so it is not counted as coming back.
        seedAWorkout()
        workouts.removeExercise("se-1")
        val text = exportedJson()
        database.workoutDao().softDeleteSet("set-1", at = 9_000L)

        val preview = (repository.preview(text) as DataResult.Success).data
        assertEquals("the set would come back, but nothing would draw it", 0, preview.sets.inFile)

        val summary = (repository.import(text) as DataResult.Success).data
        assertEquals("so it is not counted as back", 0, summary.restored)
        assertNull(
            "the row is un-hidden anyway, for a later restore of the exercise",
            database.backupDao().allSets().single().deletedAt,
        )
    }

    @Test
    fun aRestoredSetWhoseExerciseComesBack_isCounted() = runTest {
        // The other half of N261, so the gate is not simply dropping every restored set: with its exercise and
        // session live, the set is drawn and the merge says so.
        seedAWorkout()
        val text = exportedJson()
        database.workoutDao().softDeleteSet("set-1", at = 9_000L)

        val preview = (repository.preview(text) as DataResult.Success).data
        assertEquals(1, preview.sets.inFile)
        assertEquals("the set comes back into a live exercise", 1, preview.sets.restored)

        val summary = (repository.import(text) as DataResult.Success).data
        assertEquals(1, summary.restored)
    }
}
