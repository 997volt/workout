package com.example.androidapp.data.transfer

import com.example.androidapp.domain.repository.BackupProblem
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The values a backup may not carry into the store (B342).
 *
 * The import writes decoded rows straight to entities, so these are the checks that stand in for the
 * write boundaries it bypasses. A valid app export is the baseline; each case changes one field.
 */
class BackupValidatorTest {

    @Test
    fun anOrdinaryBackup_hasNoProblems() {
        assertThat(BackupValidator.problems(valid())).isEmpty()
    }

    @Test
    fun aWeightGoal_mustBeHeavierThanZero() {
        // B481: zero is not a body; the goal field and the store refuse it, and a file must not smuggle it in.
        val zero = valid().copy(goalPeriods = valid().goalPeriods.map { it.copy(value = 0.0) })

        assertThat(BackupValidator.problems(zero).messages())
            .contains("A weight goal must be heavier than zero.")
    }

    @Test
    fun aGoalKindAndValue_areOneStatement() {
        // B484: a target without a weight reads as no goal, and a direction with a weight silently loses it.
        val noValue = valid().copy(goalPeriods = valid().goalPeriods.map { it.copy(value = null) })
        assertThat(BackupValidator.problems(noValue).messages())
            .contains("A target or maintenance goal needs a weight.")

        val directionWithValue = valid().copy(goalKinds = mapOf("BODY:WEIGHT" to "LOSE"))
        assertThat(BackupValidator.problems(directionWithValue).messages())
            .contains("A direction goal cannot state a weight.")

        val halfWithoutValue = valid().copy(goals = emptyMap())
        assertThat(BackupValidator.problems(halfWithoutValue).messages())
            .contains("A target or maintenance goal needs a weight.")
    }

    @Test
    fun aGoalHalf_mustAgreeWithTheOpenPeriod() {
        // B484: both halves are in the file, so they must describe the same open period.
        val wrongValue = valid().copy(goals = mapOf("BODY:WEIGHT" to 81_000.0))
        assertThat(BackupValidator.problems(wrongValue).messages())
            .contains("The goal value disagrees with its open period.")

        val wrongKind = valid().copy(goalKinds = mapOf("BODY:WEIGHT" to "MAINTAIN"))
        assertThat(BackupValidator.problems(wrongKind).messages())
            .contains("The goal kind disagrees with its open period.")

        // A target with no kind is still a target under the old build's rule, so the half is compatible.
        assertThat(BackupValidator.problems(valid().copy(goalKinds = emptyMap()))).isEmpty()
    }

    @Test
    fun aGoalBoundary_mustBeInThePast_andOnlyOneUndatedPeriodIsAllowed() {
        // B485: a future boundary would become the current goal before its time, and two undated rows give
        // one metric two "before we knew when this started" periods.
        val future = valid().copy(
            goalPeriods = valid().goalPeriods.map { it.copy(startedAt = valid().exportedAt + 1) },
        )
        assertThat(BackupValidator.problems(future).messages())
            .contains("A goal cannot start after the backup was taken.")

        val row = valid().goalPeriods.single()
        val twoUndated = valid().copy(
            goalPeriods = listOf(
                row.copy(id = "goal-1", startedAt = null),
                row.copy(id = "goal-2", startedAt = null),
            ),
        )
        assertThat(BackupValidator.problems(twoUndated).messages())
            .contains("A goal can have only one undated period.")
    }

    @Test
    fun aPlanSnapshot_pair_isUnique() {
        // B493: the table is keyed by (sessionExerciseId,setIndex) and the import inserts with IGNORE, so a
        // duplicate used to drop one row in silence; the validator must refuse the pair instead.
        val row = SessionPlanSetDto(
            sessionExerciseId = "se-1",
            setIndex = 0,
            role = com.example.androidapp.domain.model.SetType.NORMAL,
            targetWeightGrams = 100_000L,
            targetRepsMin = 5,
            targetRepsMax = 8,
            targetRepsCurrent = 5,
            targetRpeHalves = 16,
        )

        assertThat(BackupValidator.problems(valid().copy(sessionPlanSets = listOf(row)))).isEmpty()
        assertThat(
            BackupValidator.problems(valid().copy(sessionPlanSets = listOf(row, row))).messages(),
        ).contains("A plan snapshot repeats a set.")
    }

    @Test
    fun aFailedAttempt_isTheZeroRepSet_andOnlyTheZeroRepSet() {
        // N329: the one counted row that records no completed rep is the role's, not a mistyped normal set.
        val failed = set.copy(reps = 0, setType = com.example.androidapp.domain.model.SetType.FAILED_ATTEMPT)
        assertThat(BackupValidator.problems(valid().copy(sets = listOf(failed)))).isEmpty()

        assertThat(
            BackupValidator.problems(valid().copy(sets = listOf(failed.copy(reps = 1)))).messages(),
        ).contains("A failed attempt records no completed reps.")
        assertThat(
            BackupValidator.problems(valid().copy(sets = listOf(failed.copy(durationSeconds = 30)))).messages(),
        ).contains("A failed attempt records a load, not a hold.")
    }

    @Test
    fun aPartialRepsSet_statesReps_andNotAHold() {
        // N79 with N220: the import bypasses the write boundary, whose `heldShape` refuses the pair, so the
        // file is where the role's own shape has to be refused.
        val partial = set.copy(
            setType = com.example.androidapp.domain.model.SetType.PARTIAL,
            reps = 0,
            durationSeconds = 30,
        )

        assertThat(
            BackupValidator.problems(valid().copy(sets = listOf(partial))).messages(),
        ).contains("A partial-reps set records reps, not a hold.")
    }

    @Test
    fun aFailedAttempt_isNotAPlannedSet() {
        // N329: a plan prescribes work; a failed attempt is something that happened. The validator refuses it
        // in both the plan's own rows and the session's snapshot of them.
        val planned = valid().templateSets.single().copy(
            role = com.example.androidapp.domain.model.SetType.FAILED_ATTEMPT,
        )
        assertThat(
            BackupValidator.problems(valid().copy(templateSets = listOf(planned))).messages(),
        ).contains("A failed attempt is not a planned set.")

        val snapshot = SessionPlanSetDto(
            sessionExerciseId = "se-1",
            setIndex = 0,
            role = com.example.androidapp.domain.model.SetType.FAILED_ATTEMPT,
            targetWeightGrams = 100_000L,
            targetRepsMin = 5,
            targetRepsMax = 8,
            targetRepsCurrent = 5,
            targetRpeHalves = 16,
        )
        assertThat(
            BackupValidator.problems(valid().copy(sessionPlanSets = listOf(snapshot))).messages(),
        ).contains("A failed attempt is not a planned set.")
    }

    @Test
    fun aCountedSet_needsPositiveReps_andAHoldStatesSecondsInstead() {
        val zeroReps = valid().copy(sets = listOf(set.copy(reps = 0)))
        assertThat(BackupValidator.problems(zeroReps).messages())
            .contains("A counted set needs between 1 and 10000 reps.")

        val both = valid().copy(sets = listOf(set.copy(reps = 5, durationSeconds = 30)))
        assertThat(BackupValidator.problems(both).messages())
            .contains("A held set records seconds instead of reps.")

        val longHold = valid().copy(sets = listOf(set.copy(reps = 0, durationSeconds = 86_401)))
        assertThat(BackupValidator.problems(longHold).messages())
            .contains("A hold must be between 1 second and a day.")
    }

    @Test
    fun loadsAndRpe_areWithinTheirRanges() {
        val negative = valid().copy(sets = listOf(set.copy(weightGrams = -1)))
        assertThat(BackupValidator.problems(negative).messages())
            .contains("A load must be between 0 and the app's maximum.")

        val huge = valid().copy(sets = listOf(set.copy(weightGrams = 1_000_001)))
        assertThat(BackupValidator.problems(huge)).isNotEmpty()

        val rpe = valid().copy(sets = listOf(set.copy(rpeHalves = 21)))
        assertThat(BackupValidator.problems(rpe).messages())
            .contains("RPE must be between 1 and 10 in half steps.")
    }

    @Test
    fun bodyPercentages_andTapeLengths_haveCeilings() {
        val fat = valid().copy(measurements = listOf(measurement.copy(bodyFatTenths = 1_001)))
        assertThat(BackupValidator.problems(fat).messages())
            .contains("Body fat must be between 0% and 100%.")

        val tape = valid().copy(measurements = listOf(measurement.copy(waistMm = 5_001)))
        assertThat(BackupValidator.problems(tape).messages())
            .contains("A tape measurement is outside the app's range.")
    }

    @Test
    fun aZoneOffset_andAWeek_mustBeRepresentable() {
        val zone = valid().copy(sessions = listOf(session.copy(zoneOffsetMinutes = 18 * 60 + 1)))
        assertThat(BackupValidator.problems(zone).messages())
            .contains("The stored time-zone offset is outside ±18 hours.")

        val week = valid().copy(
            programSkips = listOf(
                ProgramSkipDto(
                    id = "skip-1",
                    slotId = "slot-1",
                    weekStart = Long.MAX_VALUE,
                    createdAt = 0L,
                    updatedAt = 0L,
                ),
            ),
        )
        assertThat(BackupValidator.problems(week).messages())
            .contains("The week is outside the calendar.")
    }

    @Test
    fun aPlannedSet_cannotStateRepsAndAHoldTogether() {
        val both = valid().copy(
            templateSets = listOf(
                templateSet.copy(targetRepsMin = 5, targetRepsMax = 8, targetDurationSeconds = 30),
            ),
        )
        assertThat(BackupValidator.problems(both).messages())
            .contains("A planned set cannot state reps and a hold together.")
    }

    @Test
    fun aLegacyFile_mayCarryValuesOutsideTheNewCeilings() {
        // B374: these are exactly the values a pre-B359 build could write. The file is accepted as-is
        // and the preview says so; only a current file is held to the current ceilings.
        val legacy = valid().copy(
            limitsVersion = 0,
            sets = listOf(set.copy(reps = 20_000, weightGrams = 2_000_000L)),
            measurements = listOf(measurement.copy(bodyFatTenths = 1_830, waistMm = 9_999)),
        )

        assertThat(BackupValidator.problems(legacy)).isEmpty()
    }

    @Test
    fun aStoredProgressionTarget_isHeldToThePlannedSetRules() {
        // B409: a baseline is what a reset writes into a planned set and a write's before is what an
        // undo writes there, so the import has to refuse the values a plan editor never stores.
        val baseline = ProgressionBaselineDto(
            programId = "program-1",
            templateSetId = "ts-1",
            weightGrams = -1L,
            capturedAt = 0L,
        )
        assertThat(BackupValidator.problems(valid().copy(progressionBaselines = listOf(baseline))).messages())
            .contains("A load must be between 0 and the app's maximum.")

        val zeroReps = baseline.copy(weightGrams = null, repsCurrent = 0)
        assertThat(BackupValidator.problems(valid().copy(progressionBaselines = listOf(zeroReps))).messages())
            .contains("Stored reps must be between 1 and 10000.")

        val both = ProgressionWriteDto(
            id = "write-1",
            templateSetId = "ts-1",
            sessionExerciseId = "se-1",
            afterRepsCurrent = 5,
            afterDurationSeconds = 30,
            appliedAt = 0L,
        )
        assertThat(BackupValidator.problems(valid().copy(progressionWrites = listOf(both))).messages())
            .contains("A target cannot state reps and a hold together.")
    }

    @Test
    fun aValidProgressionRow_hasNoProblems() {
        val write = ProgressionWriteDto(
            id = "write-1",
            templateSetId = "ts-1",
            sessionExerciseId = "se-1",
            afterWeightGrams = 102_500L,
            afterRepsCurrent = 5,
            appliedAt = 0L,
        )
        val baseline = ProgressionBaselineDto(
            programId = "program-1",
            templateSetId = "ts-1",
            weightGrams = 100_000L,
            repsCurrent = 8,
            capturedAt = 0L,
        )

        val file = valid().copy(progressionWrites = listOf(write), progressionBaselines = listOf(baseline))

        assertThat(BackupValidator.problems(file)).isEmpty()
    }

    @Test
    fun aPhasedProgramDay_isAnOrdinaryRow() {
        // N292: the backup carries the authored week like any other field, so an ordinary phased file
        // has nothing to say about it.
        val phased = valid().copy(
            programSlots = listOf(programSlot(week = 2)),
        )

        assertThat(BackupValidator.problems(phased)).isEmpty()
    }

    @Test
    fun aProgramDay_cannotNameWeekZero() {
        val zero = valid().copy(
            programSlots = listOf(programSlot(week = 0)),
        )

        assertThat(BackupValidator.problems(zero).messages())
            .contains("A program week is numbered from 1.")
    }

    @Test
    fun aProgram_thatMixesPhasedAndUnphasedDays_isRefused() {
        // N292: an unphased day in a phased program is never read, so a backup carrying the mixed
        // shape would restore a day the lifter could not see.
        val mixed = valid().copy(
            programSlots = listOf(
                programSlot(week = 1),
                programSlot(week = 1).copy(id = "slot-2", phaseWeek = null, position = 1),
            ),
        )

        assertThat(BackupValidator.problems(mixed).messages())
            .contains("Its days must all name a week, or none of them.")
    }

    private fun programSlot(week: Int) = ProgramSlotDto(
        id = "slot-1",
        programId = "program-1",
        templateId = "template-1",
        position = 0,
        phaseWeek = week,
        createdAt = 0L,
        updatedAt = 0L,
    )

    private fun List<BackupProblem>.messages(): List<String> = map { it.message }

    private fun valid(): BackupFile = BackupFile(
        schemaVersion = BackupCodec.CURRENT_SCHEMA_VERSION,
        limitsVersion = BackupCodec.CURRENT_LIMITS_VERSION,
        exportedAt = 0L,
        exercises = listOf(
            ExerciseDto(
                id = "back-squat",
                name = "Back Squat",
                primaryMuscle = com.example.androidapp.domain.model.MuscleGroup.QUADS,
                secondaryMuscles = emptyList(),
                equipment = com.example.androidapp.domain.model.Equipment.BARBELL,
                movementPattern = com.example.androidapp.domain.model.MovementPattern.SQUAT,
                createdAt = 0L,
                updatedAt = 0L,
            ),
        ),
        sessions = listOf(session),
        sessionExercises = listOf(
            SessionExerciseDto(
                id = "se-1",
                sessionId = "session-1",
                exerciseId = "back-squat",
                position = 0,
                createdAt = 0L,
                updatedAt = 0L,
            ),
        ),
        sets = listOf(set),
        measurements = listOf(measurement),
        programs = listOf(
            ProgramDto(
                id = "program-1",
                name = "Program",
                createdAt = 0L,
                updatedAt = 0L,
            ),
        ),
        templates = listOf(
            TemplateDto(
                id = "template-1",
                name = "Squat day",
                createdAt = 0L,
                updatedAt = 0L,
            ),
        ),
        templateExercises = listOf(
            TemplateExerciseDto(
                id = "te-1",
                templateId = "template-1",
                exerciseId = "back-squat",
                position = 0,
                createdAt = 0L,
                updatedAt = 0L,
            ),
        ),
        templateSets = listOf(templateSet),
        goalPeriods = listOf(
            GoalPeriodDto(
                id = "goal-1",
                metricId = "BODY:WEIGHT",
                kind = "TARGET",
                value = 80_000.0,
                startedAt = 0L,
                createdAt = 0L,
                updatedAt = 0L,
            ),
        ),
        goals = mapOf("BODY:WEIGHT" to 80_000.0),
        goalKinds = mapOf("BODY:WEIGHT" to "TARGET"),
    )

    private companion object {
        val session = SessionDto(
            id = "session-1",
            startedAt = 1_000L,
            finishedAt = 2_000L,
            createdAt = 0L,
            updatedAt = 0L,
        )

        val set = SetDto(
            id = "set-1",
            sessionExerciseId = "se-1",
            setIndex = 0,
            reps = 5,
            weightGrams = 100_000L,
            setType = com.example.androidapp.domain.model.SetType.NORMAL,
            createdAt = 0L,
            updatedAt = 0L,
        )

        val measurement = MeasurementDto(
            id = "measurement-1",
            measuredAt = 1_000L,
            kind = com.example.androidapp.domain.model.MeasurementKind.DAILY,
            createdAt = 0L,
            updatedAt = 0L,
        )

        val templateSet = TemplateSetDto(
            id = "ts-1",
            templateExerciseId = "te-1",
            setIndex = 0,
            role = com.example.androidapp.domain.model.SetType.NORMAL,
            targetRepsMin = 5,
            targetRepsMax = 8,
            createdAt = 0L,
            updatedAt = 0L,
        )
    }
}
