package com.example.androidapp.ui.testing

import android.content.Context
import android.net.Uri
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.BackupFolder
import com.example.androidapp.domain.model.BackupSchedule
import com.example.androidapp.domain.model.BackupSettings
import com.example.androidapp.domain.model.BodyMeasurement
import com.example.androidapp.domain.model.DeloadWeek
import com.example.androidapp.domain.model.Exercise
import com.example.androidapp.domain.model.LatestWeight
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MeasurementKind
import com.example.androidapp.domain.model.PendingOccurrence
import com.example.androidapp.domain.model.PersonalRecords
import com.example.androidapp.domain.model.PreviousPerformance
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.model.ProgramRun
import com.example.androidapp.domain.model.ProgramSlot
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.SequenceSchedule
import com.example.androidapp.domain.model.SessionExercise
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.StatisticsRange
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSession
import com.example.androidapp.domain.model.TemplateSet
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.model.WorkoutSummary
import com.example.androidapp.domain.model.WorkoutTemplate
import com.example.androidapp.domain.repository.DeloadCreation
import com.example.androidapp.domain.repository.DeloadDayInput
import com.example.androidapp.domain.repository.DeloadRepository
import com.example.androidapp.domain.repository.ExerciseRepository
import com.example.androidapp.domain.repository.MeasurementRepository
import com.example.androidapp.domain.repository.MergeSummary
import com.example.androidapp.domain.repository.ProgramDocumentPreview
import com.example.androidapp.domain.repository.ProgramImportSummary
import com.example.androidapp.domain.repository.ProgramRepository
import com.example.androidapp.domain.repository.ProgressionRepository
import com.example.androidapp.domain.repository.SettingsRepository
import com.example.androidapp.domain.repository.StartedSession
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.TemplateSetEdit
import com.example.androidapp.domain.repository.WorkoutRepository
import com.example.androidapp.platform.DocumentIo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The ports a ViewModel test hands in, written by hand.
 *
 * There is no mocking framework in this project (AGENTS.md), and these are the narrowest implementations
 * the orchestration tests need: what a test drives is a real [MutableStateFlow], and everything the test
 * does not exercise answers with an error rather than something plausible. A method that quietly returns
 * an empty list would let a ViewModel read a source the test never set up, which is how a wiring test
 * passes without proving the wire.
 *
 * Shared rather than copied into each test because four of these tests read the same four ports; they live
 * here instead of in one test's file so the next ViewModel test can reuse them. Nothing here asserts: a
 * fake only records and answers.
 */

/** The workout port, recording the destructive write the Home handlers own. */
internal class FakeWorkoutRepository : WorkoutRepository {

    val activeSession = MutableStateFlow<WorkoutSession?>(null)
    val sessionExercises = MutableStateFlow<List<SessionExercise>>(emptyList())
    val history = MutableStateFlow<List<WorkoutSummary>>(emptyList())

    /** Every session [deleteSession] was asked to remove, in order. */
    val deletedSessions = mutableListOf<String>()

    /** What [deleteSession] answers, so a test can drive the failure branch. */
    var deleteResult: DataResult<Unit> = DataResult.Success(Unit)

    override fun observeActiveSession(): Flow<WorkoutSession?> = activeSession

    override fun observeSessionExercises(sessionId: String): Flow<List<SessionExercise>> = sessionExercises

    override fun observeHistory(): Flow<List<WorkoutSummary>> = history

    override fun observeSets(sessionId: String): Flow<List<SetEntry>> = unused()

    override fun observeSession(sessionId: String): Flow<WorkoutSession?> = unused()

    override suspend fun startOrResumeSession(templateId: String?): DataResult<StartedSession> = unused()

    override suspend fun repeatSession(sessionId: String): DataResult<StartedSession> = unused()

    override suspend fun addExercise(sessionId: String, exerciseId: String): DataResult<Unit> = unused()

    override suspend fun removeExercise(sessionExerciseId: String): DataResult<Unit> = unused()

    override suspend fun moveExercise(sessionExerciseId: String, delta: Int): DataResult<Unit> = unused()

    override suspend fun finishExercise(sessionExerciseId: String): DataResult<Unit> = unused()

    override suspend fun setWorkoutNotes(sessionId: String, note: String?): DataResult<Unit> = unused()

    override suspend fun setActivityMetrics(

        sessionId: String,

        durationSeconds: Int?,

        distanceMeters: Long?,

    ): DataResult<Unit> = DataResult.Success(Unit)

    override suspend fun setSessionActivity(
        sessionId: String,
        activity: com.example.androidapp.domain.model.Activity?,
    ): DataResult<Unit> = unused()

    override suspend fun substituteExercise(sessionExerciseId: String, exerciseId: String): DataResult<Unit> =
        DataResult.Success(Unit)

    override suspend fun reopenExercise(sessionExerciseId: String): DataResult<Unit> = unused()

    override suspend fun declineProgression(
        sessionExerciseId: String,
        directions: Set<ProgressionDirection>,
    ): DataResult<Unit> = unused()

    override suspend fun rateExercise(
        sessionExerciseId: String,
        muscleFeel: Level?,
        joints: List<com.example.androidapp.domain.model.JointPain>,
    ): DataResult<Unit> = unused()

    override suspend fun finishSession(sessionId: String): DataResult<Unit> = unused()

    override suspend fun moveSessionToDay(sessionId: String, day: LocalDate): DataResult<Unit> = unused()

    override suspend fun setReadiness(sessionId: String, note: String?): DataResult<Unit> = unused()

    override suspend fun deleteSession(sessionId: String): DataResult<Unit> {
        deletedSessions += sessionId
        return deleteResult
    }

    override suspend fun logSet(
        sessionExerciseId: String,
        reps: Int,
        weightGrams: Long,
        rpeHalves: Int?,
        note: String?,
        setType: SetType,
        assistanceGrams: Long,
        bodyweightGrams: Long?,
        durationSeconds: Int?,
    ): DataResult<Unit> = unused()

    override suspend fun updateSet(
        setId: String,
        reps: Int,
        weightGrams: Long,
        rpeHalves: Int?,
        note: String?,
        setType: SetType,
        assistanceGrams: Long,
        durationSeconds: Int?,
    ): DataResult<Unit> = unused()

    override suspend fun deleteSet(setId: String): DataResult<Unit> = unused()

    /** What the seed read answers; empty is "the movement has no history" (N308). */
    var previous = PreviousPerformance(emptyList())
    var previousResult: DataResult<PreviousPerformance>? = null

    override suspend fun previousPerformance(
        exerciseId: String,
        currentSessionId: String?,
        beforeFinishedAt: Long?,
    ): DataResult<PreviousPerformance> = previousResult ?: DataResult.Success(previous)

    override suspend fun startRest(seconds: Int): DataResult<Instant> = unused()

    override suspend fun setSupersetGroup(
        sessionExerciseIds: List<String>,
        group: Int?,
    ): DataResult<Unit> = unused()

    override suspend fun personalRecords(
        exerciseId: String,
        excludingSessionId: String?,
    ): DataResult<PersonalRecords> = unused()

    override suspend fun adjustRest(deltaSeconds: Int): DataResult<Instant> = unused()

    override suspend fun clearRest(): DataResult<Unit> = unused()
}

/** The program port: the reads are flows a test sets, the writes it inspects are recorded. */
internal class FakeProgramRepository : ProgramRepository {

    val program = MutableStateFlow<WorkoutProgram?>(null)
    val activePrograms = MutableStateFlow<List<WorkoutProgram>>(emptyList())
    val slots = MutableStateFlow<List<ProgramSlot>>(emptyList())

    /** Slots per program, for a read that names two; falls back to [slots]. */
    var slotsByProgram: Map<String, List<ProgramSlot>> = emptyMap()
    val run = MutableStateFlow<ProgramRun?>(null)
    val sequenceSchedule = MutableStateFlow<SequenceSchedule?>(null)

    var exportResult: DataResult<String> = DataResult.Success("{}")

    /** The slot's own history the creator's read asks for (B397); a test sets what it should find. */
    var slotPrevious: PreviousPerformance = PreviousPerformance(emptyList())
    val slotPreviousCalls = mutableListOf<Pair<String, String>>()
    var renameResult: DataResult<Unit> = DataResult.Success(Unit)
    var deleteResult: DataResult<Unit> = DataResult.Success(Unit)
    var writeResult: DataResult<Unit> = DataResult.Success(Unit)

    /** Every rename as the id and the new name, in the order the ViewModel asked. */
    val renames = mutableListOf<Pair<String, String>>()
    val deletions = mutableListOf<String>()

    /** Every substitution as the slot, its week and the stand-in (null is the restore). */
    val substitutions = mutableListOf<Triple<String, LocalDate, String?>>()

    /**
     * The week's missed days, for the screens that offer them (ROADMAP N399).
     *
     * Empty is the ordinary day, and it is the default because most orchestrations have nothing to miss
     * against — home reads this port now, so a fake that threw here failed every home test at once. A
     * landed skip takes its occurrence out of this list, the way the real query stops naming a skipped
     * day: a fake that kept it could not tell a screen that re-reads from one that never does.
     */
    var pending: List<PendingOccurrence> = emptyList()

    /** Every skip as the slots and the week they were written off for (N399). */
    val skips = mutableListOf<Pair<List<String>, LocalDate>>()

    /** Every skipped block session and the day the ViewModel dated it. */
    val blockSkips = mutableListOf<Pair<String, LocalDate>>()

    /** Every day added, as the template and the week it was authored in (ROADMAP N292). */
    val addedSlots = mutableListOf<Triple<String, String, Int?>>()

    /** Every removed phase week as the program and the week (ROADMAP N292). */
    val removedWeeks = mutableListOf<Pair<String, Int>>()

    override fun observePrograms(): Flow<List<WorkoutProgram>> = unused()

    override fun observeProgram(programId: String): Flow<WorkoutProgram?> = program

    override fun observeActivePrograms(): Flow<List<WorkoutProgram>> = activePrograms

    /** What the finish's activity lookup answers: the first active weekly program naming a template. */
    var activeWeeklyForTemplate: String? = null

    override suspend fun activeWeeklyProgramForTemplate(templateId: String): DataResult<String?> =
        DataResult.Success(activeWeeklyForTemplate)

    /** The other programs the confirm names, for the per-lift deload/replace warning (N307, N308). */
    var otherProgramNames: List<String> = emptyList()
    var otherProgramNamesResult: DataResult<List<String>>? = null

    /** Every sharing read, so a test can assert which plan and program were asked about (N319). */
    val otherProgramNameReads = mutableListOf<Pair<List<String>, String?>>()

    override suspend fun otherProgramNamesUsingTemplates(
        templateIds: List<String>,
        programId: String?,
    ): DataResult<List<String>> {
        otherProgramNameReads += templateIds to programId
        return otherProgramNamesResult ?: DataResult.Success(otherProgramNames)
    }

    override fun observeSlots(programId: String): Flow<List<ProgramSlot>> =
        slotsByProgram[programId]?.let { flowOf(it) } ?: slots

    override fun observeProgramRun(programId: String): Flow<ProgramRun?> = run

    override fun observeSequenceSchedule(programId: String): Flow<SequenceSchedule?> = sequenceSchedule

    override suspend fun createProgram(name: String): DataResult<String> = unused()

    override suspend fun renameProgram(programId: String, name: String): DataResult<Unit> {
        renames += programId to name
        return renameResult
    }

    override suspend fun setProgramKind(programId: String, kind: ProgramKind): DataResult<Unit> = unused()

    override suspend fun setProgramStartDate(
        programId: String,
        startDate: LocalDate?,
    ): DataResult<Unit> = unused()

    override suspend fun deleteProgram(programId: String): DataResult<Unit> {
        deletions += programId
        return deleteResult
    }

    override suspend fun activateProgram(programId: String): DataResult<Unit> = unused()

    override suspend fun deactivateProgram(programId: String): DataResult<Unit> = unused()

    override suspend fun moveProgram(programId: String, delta: Int): DataResult<Unit> = unused()

    override suspend fun setSubstitution(
        slotId: String,
        weekStart: LocalDate,
        templateId: String?,
    ): DataResult<Unit> {
        substitutions += Triple(slotId, weekStart, templateId)
        return writeResult
    }

    override suspend fun addSlot(
        programId: String,
        templateId: String,
        weekday: DayOfWeek?,
        phaseWeek: Int?,
    ): DataResult<Unit> {
        addedSlots += Triple(programId, templateId, phaseWeek)
        return writeResult
    }

    override suspend fun removePhaseWeek(programId: String, week: Int): DataResult<Unit> {
        removedWeeks += programId to week
        return writeResult
    }

    override suspend fun setSlotWeekday(slotId: String, weekday: DayOfWeek?): DataResult<Unit> = unused()

    override suspend fun moveSlot(slotId: String, delta: Int): DataResult<Unit> = unused()

    override suspend fun removeSlot(slotId: String): DataResult<Unit> = unused()

    override suspend fun slotPreviousPerformance(
        slotId: String,
        exerciseId: String,
        currentSessionId: String,
        zone: ZoneId,
    ): DataResult<PreviousPerformance> {
        slotPreviousCalls += slotId to exerciseId
        return DataResult.Success(slotPrevious)
    }

    override suspend fun pendingOccurrences(
        today: LocalDate,
        zone: ZoneId,
    ): DataResult<List<PendingOccurrence>> = DataResult.Success(pending)

    override suspend fun skipOccurrences(
        slotIds: List<String>,
        weekStart: LocalDate,
    ): DataResult<Unit> {
        skips += slotIds to weekStart
        // The write settles the day, so the next read does not name it — the real query's own answer.
        pending = pending.filterNot { it.slotId in slotIds }
        return DataResult.Success(Unit)
    }

    override suspend fun skipBlockSession(slotId: String, day: LocalDate): DataResult<Unit> {
        blockSkips += slotId to day
        return writeResult
    }

    override suspend fun exportProgramDocument(programId: String): DataResult<String> = exportResult

    override suspend fun importProgramDocument(text: String): DataResult<ProgramImportSummary> = unused()

    override suspend fun importProgramDocumentCopy(
        text: String,
        name: String,
    ): DataResult<ProgramImportSummary> = unused()

    override suspend fun previewProgramDocument(text: String): DataResult<ProgramDocumentPreview> = unused()
}

/** The template port: names and their planned exercises, each read by template id. */
internal class FakeTemplateRepository : TemplateRepository {

    val templates = MutableStateFlow<List<WorkoutTemplate>>(emptyList())

    /** Planned exercises by template id, which is what a balance read flattens. */
    val exercises = MutableStateFlow<Map<String, List<TemplateExercise>>>(emptyMap())

    /** Planned sets by template id, for the per-lift deload's preview and undo (N307). */
    val sets = MutableStateFlow<Map<String, List<TemplateSet>>>(emptyMap())

    /** Every deload the editor asked for, with the edit it applied. */
    val deloads = mutableListOf<Pair<String, com.example.androidapp.domain.model.ExerciseDeload>>()

    /** Every restored set and rewritten target, in the order the undo asked. */
    val restoredSets = mutableListOf<String>()
    val updatedSets = mutableListOf<Pair<String, TemplateSetEdit>>()

    /** Every replace as the old exercise row and the new movement's id (N308). */
    val replacements = mutableListOf<Pair<String, String>>()

    /** What the write was told to seed and whether Empty was chosen (N319). */
    val replacementSeeds = mutableListOf<List<com.example.androidapp.domain.model.ReplacementSeed?>>()
    val replacementEmpty = mutableListOf<Boolean>()

    /** Every replace the undo took back. */
    val undoneReplacements = mutableListOf<com.example.androidapp.domain.model.ReplaceOutcome>()

    /** The marker writes and the calibration adoptions the plan asked for (N309). */
    val calibrationMarks = mutableListOf<Pair<String, Boolean>>()
    val calibrations = mutableListOf<Pair<String, List<com.example.androidapp.domain.model.CalibrationTarget>>>()
    var replaceResult: DataResult<com.example.androidapp.domain.model.ReplaceOutcome>? = null

    override fun observeTemplates(includeHidden: Boolean): Flow<List<WorkoutTemplate>> = templates

    override fun observeDeletedTemplates(): Flow<List<WorkoutTemplate>> = unused()

    override fun observeTemplate(templateId: String): Flow<WorkoutTemplate?> = unused()

    override fun observeVersions(templateId: String): Flow<List<WorkoutTemplate>> = unused()

    override fun observeTemplateName(templateId: String): Flow<String?> = unused()

    override fun observeExercises(templateId: String): Flow<List<TemplateExercise>> =
        exercises.map { byTemplate -> byTemplate[templateId].orEmpty() }

    override fun observeSets(templateId: String): Flow<List<TemplateSet>> =
        sets.map { byTemplate -> byTemplate[templateId].orEmpty() }

    override suspend fun keepVersion(templateId: String): DataResult<Unit> = unused()

    override suspend fun createTemplate(name: String): DataResult<String> = unused()

    override suspend fun createTemplateFromSession(
        sessionId: String,
        name: String,
    ): DataResult<String> = unused()

    override suspend fun renameTemplate(templateId: String, name: String): DataResult<Unit> = unused()

    override suspend fun setTemplateHidden(templateId: String, hidden: Boolean): DataResult<Unit> = unused()

    override suspend fun deleteTemplate(templateId: String): DataResult<Unit> = unused()

    override suspend fun restoreTemplate(templateId: String): DataResult<Unit> = unused()

    override suspend fun setSupersetGroup(
        templateExerciseIds: List<String>,
        group: Int?,
    ): DataResult<Unit> = unused()

    override suspend fun addExercise(templateId: String, exerciseId: String): DataResult<Unit> = unused()

    override suspend fun removeExercise(templateExerciseId: String): DataResult<Unit> = unused()

    override suspend fun prependSets(
        templateExerciseId: String,
        edits: List<TemplateSetEdit>,
    ): DataResult<Unit> = unused()

    /** Every set removal, so a volume undo can be checked (B436). */
    val removedSets = mutableListOf<String>()

    /** Every set the volume cards appended, so a double press can be told from one (B449). */
    val addedSets = mutableListOf<Pair<String, TemplateSetEdit>>()

    /** Refuses the next Add, for a section's failure line (B439, N313). */
    var failAddSet = false

    override suspend fun addSet(templateExerciseId: String, edit: TemplateSetEdit): DataResult<String> {
        if (failAddSet) return DataResult.Failure(DataError.Storage(java.io.IOException("locked")))
        addedSets += templateExerciseId to edit
        return DataResult.Success("new-set")
    }

    override suspend fun updateSet(templateSetId: String, edit: TemplateSetEdit): DataResult<Unit> {
        updatedSets += templateSetId to edit
        return DataResult.Success(Unit)
    }

    override suspend fun removeSet(templateSetId: String): DataResult<Unit> {
        removedSets += templateSetId
        return DataResult.Success(Unit)
    }

    /** Refuses the next deload, for the editor's failure path (N318). */
    var failDeload = false

    override suspend fun deloadExercise(
        templateExerciseId: String,
        stepGrams: Long,
    ): DataResult<com.example.androidapp.domain.model.ExerciseDeload> {
        if (failDeload) return DataResult.Failure(DataError.Storage(java.io.IOException("locked")))
        val planned = sets.value.values.flatten().filter { it.templateExerciseId == templateExerciseId }
        val plan = com.example.androidapp.domain.model.deloadOf(planned, stepGrams)
        deloads += templateExerciseId to plan
        return DataResult.Success(plan)
    }

    override suspend fun replaceExercise(
        templateExerciseId: String,
        newExerciseId: String,
        seeds: List<com.example.androidapp.domain.model.ReplacementSeed?>,
        empty: Boolean,
    ): DataResult<com.example.androidapp.domain.model.ReplaceOutcome> {
        replacements += templateExerciseId to newExerciseId
        replacementSeeds += seeds
        replacementEmpty += empty
        return replaceResult
            ?: DataResult.Success(
                com.example.androidapp.domain.model.ReplaceOutcome(
                    oldTemplateExerciseId = templateExerciseId,
                    newTemplateExerciseId = "new-$templateExerciseId",
                    newSetIds = emptyList(),
                ),
            )
    }
    override suspend fun undoReplaceExercise(
        outcome: com.example.androidapp.domain.model.ReplaceOutcome,
    ): DataResult<Unit> {
        undoneReplacements += outcome
        return DataResult.Success(Unit)
    }
    override suspend fun setCalibration(
        templateExerciseId: String,
        pending: Boolean,
    ): DataResult<Unit> {
        calibrationMarks += templateExerciseId to pending
        return DataResult.Success(Unit)
    }
    override suspend fun calibrateExercise(
        templateExerciseId: String,
        targets: List<com.example.androidapp.domain.model.CalibrationTarget>,
    ): DataResult<Unit> {
        calibrations += templateExerciseId to targets
        return DataResult.Success(Unit)
    }

    /** Every deload undo, as the removed ids and the kept before-state it was given (B432). */
    val undoDeloads = mutableListOf<Pair<List<String>, List<com.example.androidapp.domain.model.TemplateSet>>>()

    override suspend fun undoDeload(
        removedSetIds: List<String>,
        keptBefore: List<com.example.androidapp.domain.model.TemplateSet>,
    ): DataResult<Unit> {
        undoDeloads += removedSetIds to keptBefore
        return DataResult.Success(Unit)
    }

    override suspend fun restoreSet(templateSetId: String): DataResult<Unit> {
        restoredSets += templateSetId
        return DataResult.Success(Unit)
    }

    override suspend fun setExercisePlan(
        templateExerciseId: String,
        restSeconds: Int?,
        techniqueNote: String?,
        targetRpeHalves: Int?,
        findWeight: Boolean?,
    ): DataResult<Unit> = unused()

    override suspend fun moveExercise(templateExerciseId: String, delta: Int): DataResult<Unit> = unused()
}

/** The library port, as the [DataResult] the balance read receives. */
internal class FakeExerciseRepository : ExerciseRepository {

    val library = MutableStateFlow<DataResult<List<Exercise>>>(DataResult.Success(emptyList()))

    override fun observeExercises(): Flow<DataResult<List<Exercise>>> = library

    override suspend fun getExercise(id: String): DataResult<Exercise?> = unused()

    override suspend fun getAllIncludingDeleted(): DataResult<List<Exercise>> = unused()

    override suspend fun sessionCounts(): DataResult<Map<String, Int>> = unused()

    override fun observeLastTrained(): Flow<DataResult<Map<String, Instant>>> = unused()

    override suspend fun createCustomExercise(name: String): DataResult<Exercise> = unused()

    override suspend fun createCategory(name: String): DataResult<Exercise> = unused()

    override suspend fun updateExercise(exercise: Exercise): DataResult<Unit> = unused()

    override suspend fun mergeExercises(sourceId: String, survivorId: String): DataResult<MergeSummary> =
        unused()
}

/** The body-measurement port, which home reads to decide whether today has an entry. */
internal class FakeMeasurementRepository : MeasurementRepository {

    val measurements = MutableStateFlow<List<BodyMeasurement>>(emptyList())

    override fun observeAll(): Flow<List<BodyMeasurement>> = measurements

    override suspend fun save(measurement: BodyMeasurement): DataResult<Unit> = unused()

    override suspend fun latestWeight(): DataResult<LatestWeight?> = unused()

    /**
     * The newest daily entry at or before [at], as the real repository answers it (N377).
     *
     * The recovery-gate tests seed [measurements] and read through the production rule, so this fake mirrors
     * the query's at-or-before and daily-kind filter rather than returning a fixed value.
     */
    override suspend fun latestDailyAtOrBefore(at: Instant): DataResult<BodyMeasurement?> =
        DataResult.Success(
            measurements.value
                .filter { it.kind == MeasurementKind.DAILY && !it.measuredAt.isAfter(at) }
                .maxByOrNull { it.measuredAt },
        )

    override suspend fun setDailyWeight(at: Instant, grams: Long): DataResult<Unit> = unused()

    override suspend fun delete(id: String): DataResult<Unit> = unused()

    override suspend fun restore(id: String): DataResult<Unit> = unused()
}

/** The deload port, whose empty answer is the ordinary week home has always shown. */
internal class FakeDeloadRepository : DeloadRepository {

    val weeks = MutableStateFlow<List<DeloadWeek>>(emptyList())

    /** The programs marked in each week, as the store holds them (N300); an absent week is unmarked. */
    val marksByWeek = MutableStateFlow<Map<LocalDate, Set<String>>>(emptyMap())

    /** The templates a test says are days of a built deload week (B400). */
    val deloadWorkouts = mutableSetOf<String>()
    var lastPlan: DeloadWeek? = null
    var lastMark: LocalDate? = null

    override fun observeWeekPlans(weekStart: LocalDate): Flow<List<DeloadWeek>> =
        weeks.map { built -> built.filter { it.weekStart == weekStart } }

    override fun observeMarkedPrograms(weekStart: LocalDate): Flow<Set<String>> =
        marksByWeek.map { it[weekStart].orEmpty() }

    override fun observeDeloadWorkout(templateId: String): Flow<Boolean> =
        flowOf(templateId in deloadWorkouts)

    override suspend fun createDeload(
        programId: String,
        weekStart: LocalDate,
        days: List<DeloadDayInput>,
    ): DataResult<DeloadCreation> = unused()

    override suspend fun findLastPlan(programId: String, beforeWeek: LocalDate): DeloadWeek? = lastPlan

    override suspend fun findLastMark(programId: String, beforeWeek: LocalDate): LocalDate? = lastMark
}

/** The settings port, holding the weight unit the shell follows. */
internal class FakeSettingsRepository : SettingsRepository {

    val weightUnit = MutableStateFlow(WeightUnit.KILOGRAMS)
    val deloadSuggestion = MutableStateFlow(0)

    override fun observeWeightUnit(): Flow<WeightUnit> = weightUnit

    override fun observeDefaultRestSeconds(): Flow<Int> = unused()

    override suspend fun setDefaultRestSeconds(seconds: Int): DataResult<Unit> = unused()

    override fun observeRestCueEnabled(): Flow<Boolean> = unused()

    override suspend fun setRestCueEnabled(enabled: Boolean): DataResult<Unit> = unused()

    override fun observeKeepScreenOn(): Flow<Boolean> = unused()

    override suspend fun setKeepScreenOn(enabled: Boolean): DataResult<Unit> = unused()

    override fun observeRestTimerEnabled(): Flow<Boolean> = unused()

    override suspend fun setRestTimerEnabled(enabled: Boolean): DataResult<Unit> = unused()

    override fun observeProgressionMode(): Flow<ProgressionMode> = unused()

    override suspend fun setProgressionMode(mode: ProgressionMode): DataResult<Unit> = unused()

    override fun observeDeloadSuggestionWeeks(): Flow<Int> = deloadSuggestion

    override suspend fun setDeloadSuggestionWeeks(weeks: Int): DataResult<Unit> {
        deloadSuggestion.value = weeks
        return DataResult.Success(Unit)
    }

    override suspend fun setWeightUnit(unit: WeightUnit): DataResult<Unit> = unused()

    override fun observeStatisticsRange(): Flow<StatisticsRange> = unused()

    override suspend fun setStatisticsRange(range: StatisticsRange): DataResult<Unit> = unused()

    override fun observeRecentSeries(): Flow<List<String>> = unused()

    override suspend fun setRecentSeries(entries: List<String>): DataResult<Unit> = unused()

    override fun observeFavouriteSeries(): Flow<List<String>> = unused()
    override suspend fun setFavouriteSeries(entries: List<String>): DataResult<Unit> = unused()

    override fun observeBackupSettings(): Flow<BackupSettings> = unused()

    override suspend fun setBackupEnabled(enabled: Boolean): DataResult<Unit> = unused()

    override suspend fun setBackupSchedule(schedule: BackupSchedule): DataResult<Unit> = unused()

    override suspend fun setBackupFolder(folder: BackupFolder?): DataResult<Unit> = unused()

    override suspend fun recordBackupResult(
        at: Instant?,
        attemptAt: Instant,
        failed: Boolean,
    ): DataResult<Unit> = unused()
}

/** The trends port: the stall finder asks it only for a plan that has slots, which these tests do not. */
internal class FakeTrendsRepository : com.example.androidapp.domain.repository.TrendsRepository {

    override fun observeExerciseTrends(
        exerciseIds: List<String>,
        limit: Int,
    ): Flow<DataResult<List<com.example.androidapp.domain.model.ExerciseTrendPoint>>> = unused()

    override fun observeTrends(
        limit: Int,
    ): Flow<DataResult<List<com.example.androidapp.domain.model.TrendPoint>>> = unused()

    /** What the stall rule reads, or null when this test never asks (N305). */
    var templateSessions: DataResult<List<TemplateSession>>? = null

    /** Sessions per template, for a read that asks about more than one; falls back to [templateSessions]. */
    var sessionsByTemplate: Map<String, DataResult<List<TemplateSession>>> = emptyMap()

    override suspend fun templateSessions(
        templateId: String,
        limit: Int,
    ): DataResult<List<TemplateSession>> =
        sessionsByTemplate[templateId] ?: templateSessions ?: unused()

    /** The prescription each session exercise started under, for the rules that read history (B471). */
    var prescriptions: Map<String, List<com.example.androidapp.domain.model.ProgressionPlanSet>> = emptyMap()

    /** Every prescription read's ids, so a test can assert which sessions were asked about. */
    val prescriptionReads = mutableListOf<List<String>>()

    override suspend fun prescriptions(
        sessionExerciseIds: List<String>,
    ): DataResult<Map<String, List<com.example.androidapp.domain.model.ProgressionPlanSet>>> {
        prescriptionReads += sessionExerciseIds
        return DataResult.Success(
            sessionExerciseIds.mapNotNull { id -> prescriptions[id]?.let { id to it } }.toMap(),
        )
    }
}

/** The document port, proving a write without a content resolver. */
internal class FakeDocumentIo : DocumentIo {

    val written = mutableListOf<String>()
    var writeSucceeds = true

    override suspend fun write(context: Context, uri: Uri, text: String): Boolean {
        written += text
        return writeSucceeds
    }

    override suspend fun read(context: Context, uri: Uri): String? = unused()
}

/** A method the test never sets up is a bug in the test rather than a plausible empty answer. */
private fun unused(): Nothing = error("this port is not used by the orchestration under test")

/** The auto progression port: the workout's read and the switch screen's writes (N299). */
internal class FakeProgressionRepository : ProgressionRepository {

    /** The program each template resolves to, or absent for a template no auto program names. */
    val autoPrograms = mutableMapOf<String, String>()

    /** Set to drive a failed read, rather than the map above. */
    var autoReadResult: DataResult<String?>? = null

    var setAutoResult: DataResult<Unit> = DataResult.Success(Unit)
    var baseline: Long? = null
    var resetResult: DataResult<Int> = DataResult.Success(0)

    val toggles = mutableListOf<Pair<String, Boolean>>()
    var resets = 0

    override suspend fun setAutoProgression(programId: String, enabled: Boolean): DataResult<Unit> {
        toggles += programId to enabled
        return setAutoResult
    }

    override suspend fun autoProgramForTemplate(templateId: String): DataResult<String?> =
        autoReadResult ?: DataResult.Success(autoPrograms[templateId])

    override suspend fun baselineCapturedAt(programId: String): DataResult<Long?> =
        DataResult.Success(baseline)

    override suspend fun resetToBaseline(programId: String): DataResult<Int> {
        resets++
        return resetResult
    }

}
