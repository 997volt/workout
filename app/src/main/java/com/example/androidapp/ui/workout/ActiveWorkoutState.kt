package com.example.androidapp.ui.workout

import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.Activity
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMiss
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.ProgressionPrompt
import com.example.androidapp.domain.model.ProgressionSetPrompt
import com.example.androidapp.domain.model.ProgressionTargets
import com.example.androidapp.domain.model.RecoveryHold
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.ui.components.SetEdit
import com.example.androidapp.ui.components.WriteOutcome
import java.time.Instant
import java.time.ZoneId

/** A logged set as the screen shows it: position, weight, reps, and N6's extras. */
data class SetRow(
    val id: String,
    /**
     * The set's place among the sets that stand on their own, or null for a warm-up (ROADMAP N112).
     *
     * Nullable rather than zero: a warm-up takes no number at all, and the row draws a blank column
     * where one would be ([com.example.androidapp.ui.components.SetNumber]) rather than the 1 a zero
     * would read as.
     */
    val number: Int?,
    val reps: Int,
    val weightGrams: Long,
    /** 1–10, or null when none was recorded (ROADMAP N6). */
    val rpeHalves: Int? = null,
    /** A short comment on the set, or null (ROADMAP N6). */
    val note: String? = null,
    /** The role it was performed as (ROADMAP N14). */
    val setType: SetType = SetType.NORMAL,
    /** The machine's assistance, 0 for none (ROADMAP N15). */
    val assistanceGrams: Long = 0,
    /** The bodyweight this set was logged at, or null for an ordinary set (ROADMAP N219). */
    val bodyweightGrams: Long? = null,
    /** How long the set was held, or null for a counted set (ROADMAP N220). */
    val durationSeconds: Int? = null,
    /** The unit this exercise's numbers read in (ROADMAP N64). */
    val weightUnit: WeightUnit = WeightUnit.KILOGRAMS,
    /** The library exercise's own weight step, or null for the unit's (ROADMAP N77). */
    val stepGrams: Long? = null,
)

/**
 * The answer to one set edit (ROADMAP B284/N284): the shared write outcome names the set.
 */
typealias SetWrite = WriteOutcome<String>

/**
 * A bodyweight set held while the lifter says what they weigh (ROADMAP N219).
 *
 * The edit travels with it, because the tap that started it was the *Log set* the fields stated — asking
 * again after the answer would lose what was typed between them.
 */
data class PendingBodyweight(
    val sessionExerciseId: String,
    val exerciseName: String,
    val edit: SetEdit,
    /**
     * How old the newest weigh-in is, in days, when the set is held for being stale, or null when there is
     * no weight at all (B251). The dialog says which question it is asking.
     */
    val staleDays: Long? = null,
)

/**
 * One step auto progression wrote while finishing an exercise (ROADMAP N299).
 *
 * The two targets are the whole set's target, not only the field [direction] names, because a load
 * step also resets the range's place.
 */
data class AutoProgressionStep(
    val direction: ProgressionDirection,
    val before: ProgressionTargets,
    val after: ProgressionTargets,
    /** The set's place in the plan question, 1-based, for the note's "Set 2" (ROADMAP N373). */
    val number: Int,
)

/**
 * One prescribed set as the auto-progression note reads it back (ROADMAP N395).
 *
 * The note used to list only the sets a batch moved, so a three-set plan said either "something moved" or
 * "nothing moved" and the sets that stayed put had no line. Every prescribed set now has one, in the *Done*
 * question's own order and numbering, and [outcome] is what that set's own verdict was.
 */
data class AutoProgressionSet(
    /** The set's place in the *Done* question, 1-based (N373). */
    val number: Int,
    /**
     * The planned set this row is, or null when the row has no plan entry (ROADMAP N405).
     *
     * Carried so the note's *Edit* can open **this set's** editor rather than the block it lives in: the
     * range the batch changed is a tap below the block, and the note already names the set.
     */
    val setId: String? = null,
    val outcome: AutoProgressionOutcome,
)

/** What one auto-progression *Done* did to a prescribed set (ROADMAP N395). */
sealed interface AutoProgressionOutcome {
    /** The batch wrote this set's step, and the step states what the plan now says (N74). */
    data class Moved(val step: AutoProgressionStep) : AutoProgressionOutcome

    /**
     * The rule gave this set no step.
     *
     * [prompt] is the frozen row the reason is measured from — a reps-short sentence needs the numbers —
     * and [miss] is the same verdict the *Done* question would have stated (N74, N226).
     */
    data class Unchanged(val prompt: ProgressionSetPrompt, val miss: ProgressionMiss) : AutoProgressionOutcome

    /**
     * The batch chose this set's step but did not write it.
     *
     * A later write failed part-way through the batch (B472), or a recovery hold stopped the batch before it
     * started (N377). Saying "no change" here would claim the rule judged the set when in fact a write did
     * not reach it.
     */
    data object NotWritten : AutoProgressionOutcome
}

/**
 * What the workout says after auto progression adjusted an exercise (ROADMAP N299, N389, N395).
 *
 * Non-null is what draws the note inside the exercise it names. It holds every prescribed set's outcome
 * from the one *Done*, because one press can move several sets and the note is the read-back of the batch:
 * a list of only the moved ones made the sets that stayed put invisible, and an undo that took back only
 * the last would leave the rest of the exercise adjusted with nothing on screen saying so.
 */
data class AutoProgressionMoment(
    /** The session exercise the batch belongs to, so the note sits in that row and no other. */
    val sessionExerciseId: String,
    val unit: WeightUnit,
    /** Every prescribed set, in the question's order — moved, unchanged or not written (N395). */
    val sets: List<AutoProgressionSet>,
    /**
     * The one reason every prescribed working set shared, or null (N226).
     *
     * The note states it once above the rows, the way the *Done* question does; the rows that share it then
     * say only *no change*.
     */
    val sharedMiss: ProgressionSetPrompt? = null,
    /**
     * The plan entry this exercise is, or null when the session has none (ROADMAP N396).
     *
     * The note's *Edit* opens the plan editor at this block, so the lift the batch changed is the one the
     * editor shows rather than a scroll away in a long plan.
     */
    val planEntryId: String? = null,
    /**
     * The lift's open no-progress run after this *Done*, or zero when it is still moving (N392).
     *
     * The note exists for a batch that wrote, but it also has to speak for a *Done* that wrote nothing —
     * that is the session a stall run grows on. Three is the existing threshold; the note names 1 and 2 and
     * calls the rest stalled. A run is a fact about the lift across sessions, which is why it stays one line
     * above the sets rather than becoming a verdict on one of them (N395).
     */
    val stallRun: Int = 0,
) {
    /** The steps the batch wrote, in the question's order — what the undo takes back (N299). */
    val steps: List<AutoProgressionStep>
        get() = sets.mapNotNull { (it.outcome as? AutoProgressionOutcome.Moved)?.step }
}

/**
 * What a *Done* held instead of writing (ROADMAP N377).
 *
 * The auto path says what it wrote; a hold has to say what it did **not** write, or the silence is
 * indistinguishable from a bug. It carries the reason the gate chose, so the banner names the joint and its
 * level rather than a generic "held".
 */
data class RecoveryHoldMoment(
    val exerciseName: String,
    val hold: RecoveryHold,
)

/** One exercise in the workout, with its sets and what the next set will prefill. */
data class SessionExerciseRow(
    val id: String,
    val exerciseId: String,
    /** The planned exercise this row substitutes, or null (N291). */
    val substitutedFromExerciseId: String? = null,
    val name: String,
    /** `Quads · Barbell`, or null while a custom exercise's taxonomy is unset. */
    val subtitle: String?,
    /** A cue to read while lifting, or null (ROADMAP N5). */
    val techniqueNote: String? = null,
    /**
     * The superset or circuit this exercise is performed in, or null (ROADMAP N24).
     *
     * Exercises sharing it are done in rounds, so the screen labels them A1/A2 and the rest
     * waits for the round to finish.
     */
    val supersetGroup: Int? = null,
    /** `A1`/`A2` for a grouped exercise — giant-set notation, or null (ROADMAP N24). */
    val supersetLabel: String? = null,
    /** This exercise's own rest, or null for the app default (ROADMAP N5). */
    val restSeconds: Int? = null,
    /**
     * The unit every number belonging to this exercise reads in (ROADMAP N64).
     *
     * The exercise's own override where it has one, the app setting otherwise, resolved once here
     * rather than at each of the places that show one of its weights.
     */
    val weightUnit: WeightUnit = WeightUnit.KILOGRAMS,
    /** The library exercise's own weight step, or null for the unit's (ROADMAP N77). */
    val stepGrams: Long? = null,
    /**
     * The plan's places whose run carries on into the next row (ROADMAP N79, B257).
     *
     * A place rather than a stored `setIndex`, because the reader asks "is the run still open after
     * the sets logged so far" — a count — and a plan imported from a document numbered from one used
     * to answer one set late (B257). The rest is the group's, so it starts after the run's last rung
     * rather than between its rungs — and the decision is made while a set is being logged, where the
     * plan is no longer in hand. Empty for a plan with no runs in it, which is every plan before this
     * and most after it.
     */
    val runContinuesAfter: Set<Int> = emptySet(),
    /**
     * Whether this movement's sets are held rather than counted (ROADMAP N220).
     *
     * What the *next* set's fields state: a duration instead of a rep count.
     */
    val isTimed: Boolean = false,
    /** The movement's own answer to *Done*, or null to follow the app setting (ROADMAP N235). */
    val progressionMode: ProgressionMode? = null,
    /** The directions of a step offered and not taken, for the review (ROADMAP N236). */
    val declinedDirections: Set<ProgressionDirection> = emptySet(),
    /**
     * Whether this movement is loaded by the body (ROADMAP N219).
     *
     * What the *next* set's weight field means: on a bodyweight movement it holds what was added, and the
     * lifter's own weight is snapshotted onto the set as it is logged.
     */
    val isBodyweight: Boolean = false,
    /**
     * How many sets the plan behind this workout writes for this exercise, or null when there is no
     * plan (ROADMAP N52).
     *
     * Null is not zero: an empty workout, or one whose exercise was added by hand, has nothing to
     * be done with, so the control never turns into *Log extra set* on a plan that does not exist.
     * A number here is the whole plan for the exercise — a program's slot and a template chosen
     * directly arrive as the same `templateId`, so both count.
     */
    val plannedSetCount: Int? = null,
    /**
     * True once this exercise has been marked done (ROADMAP N7): its Log set button
     * is hidden, its sets are dimmed and not editable, and Reopen restores both.
     */
    val isFinished: Boolean = false,
    /** How well the target muscle was worked, as one of four levels, or null (ROADMAP N8, N381). */
    val muscleFeel: Level? = null,
    /**
     * The joints that hurt, each with its side and its own level (ROADMAP N63, N381).
     *
     * The picked list a new rating writes; empty means none was picked.
     */
    val joints: List<JointPain> = emptyList(),
    val sets: List<SetRow> = emptyList(),
    val suggestion: SetSuggestion = SetSuggestion(DEFAULT_REPS, Weight.DEFAULT_GRAMS),
    /**
     * What *Done* opens with (ROADMAP N50, N74): one row per working set — the plan's target for it,
     * what the session did, and the step those two earned.
     *
     * Empty rather than nullable, because *Done* still has something to say for an exercise with no
     * plan — the rating is behind the same prompt — and it says "no plan" rather than inventing one.
     */
    val progression: ProgressionPrompt = ProgressionPrompt(),
    /**
     * The plan's places still to come, as the read-only sheet states them (ROADMAP N402).
     *
     * Carried on the row rather than read when the sheet opens: the plan and the logged sets are both in
     * hand where this row is built, so the sheet and the fields are one reading of one plan. Empty for a
     * movement the plan does not name.
     */
    val planRows: List<PlanSheetRow> = emptyList(),
    /**
     * The plan's place after the pending one, as the header's *Next* line states it (ROADMAP N407), or null
     * when the plan names none.
     *
     * Built where the plan and the logged sets are in hand, like [planRows]. A rung's load comes off the
     * lifted anchor where there is one and the plan's own target for that anchor otherwise — the number the
     * plan editor prints, where the sheet states the shape (N402).
     */
    val nextPlace: PlanSheetRow? = null,
    /**
     * The effort the exercise's plan asks for, in half-points, or null when it names none (ROADMAP N59, N402).
     *
     * The **exercise's** one target, not the pending set's: a rung carries no rating of its own (N79), so
     * reading this off [suggestion] dropped the sheet's Target RPE line exactly when a run was queued.
     */
    val planRpeHalves: Int? = null,
    /** The plan row this occurrence follows, or null for a movement the plan does not name (B428). */
    val planEntryId: String? = null,
    /**
     * The muscle this movement trains, or null when nothing states one (ROADMAP N377).
     *
     * Carried beside the workout's ratings so the recovery gate can map the day's soreness to the lift
     * without a library read at *Done*. It is the same resolved value [subtitle] already names.
     */
    val primaryMuscle: MuscleGroup? = null,
    /** The other muscles this movement trains, for the same gate (ROADMAP N377). */
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
)

/**
 * The values that change every second (ROADMAP F16).
 *
 * Deliberately **separate** from [ActiveWorkoutUiState]. Folding a one-second
 * ticker into the screen's single state meant every tick produced a new state
 * object, and because that object also holds `List`s — which Compose cannot treat
 * as stable — the exercise list recomposed once a second along with everything
 * else. The clock is read only by the two small composables that display it, so
 * the list is off the per-second path entirely.
 */
data class WorkoutClock(
    val elapsed: String = "",
    val restSecondsRemaining: Int = 0,
) {
    /** One source of truth: "resting" is just "there is time left". */
    val isResting: Boolean get() = restSecondsRemaining > 0
}

data class ActiveWorkoutUiState(
    val isLoading: Boolean = true,
    val sessionId: String? = null,
    /**
     * The plan the session was started from, or null for an empty workout (ROADMAP N299).
     *
     * Carried here rather than read from the start route, because a resumed session has no route
     * arguments and the session's own row is the truth. Auto progression resolves the program through
     * this template.
     */
    val sessionTemplateId: String? = null,
    /**
     * True when this session's workout is a day of a live deload week (ROADMAP B400).
     *
     * *Done* then finishes the exercise without offering a step, whatever the mode says: the lighter week
     * is the point, and a step written on it would make the deload heavier each time it was trained.
     */
    val isDeloadWorkout: Boolean = false,
    /** Fixed for the life of the session, so it does not belong on the clock. */
    val startedAt: String = "",
    /**
     * The session's start and the zone it was performed in (ROADMAP N377).
     *
     * The recovery gate reads the day the session started under. [startedAt] is the formatted hour the header
     * shows; these are the facts the daily-record read needs, kept beside it so no screen asks the store again.
     */
    val startedAtInstant: Instant? = null,
    val sessionZone: ZoneId? = null,
    val exercises: List<SessionExerciseRow> = emptyList(),
    /** A just-deleted set awaiting undo; the screen shows it as a snackbar. */
    val pendingUndo: SetEntry? = null,
    /**
     * An exercise just marked done, awaiting undo (ROADMAP N7). The id is enough:
     * the row is still in [exercises], so the snackbar can name it.
     */
    val pendingFinishedExerciseId: String? = null,
    /** What was not recovered today, or null (ROADMAP N4). */
    val readinessNote: String? = null,
    /**
     * The activity this session is, or null for a workout (ROADMAP N141).
     *
     * An activity holds no sets, so the screen stops offering to log any and what is left is the day's own
     * record: the readiness note and the comment asked for at the end.
     */
    val activity: Activity? = null,
    /** The activity's manually stated duration in seconds, or null (N293). */
    val activityDurationSeconds: Int? = null,
    /** The activity's manually stated distance in metres, or null (N293). */
    val activityDistanceMeters: Long? = null,
    /** Set when a write failed, so the screen can say so instead of lying. */
    val error: DataError? = null,
) {
    /**
     * The deleted set the screen may offer to bring back, or null (ROADMAP B3).
     *
     * An undo is only offered while its subject can still **take** it. The two undo
     * snackbars share one host, so without this a deleted set's Undo can outlive its
     * exercise: the row is gone, the button stays, and the write it fires is refused.
     * The rule lives here, named, rather than in the rendering — and the ViewModel
     * still reports if a tap races through before this turns null.
     *
     * **"Can still take it" is the write's own question, not mere presence** (B160). A finished exercise keeps
     * its row in the list (the screen dims it, and the Done undo reads its name from there), but `logSet`
     * refuses it — `countLoggableSessionExercise` requires `finishedAt IS NULL`. So tapping *Done* and then the
     * still-visible Undo answered "That workout is no longer open" in front of a workout that plainly was, and
     * the set stayed lost. The offer now disappears with the exercise's ability to accept it.
     */
    val undoableSet: SetEntry?
        get() = pendingUndo?.takeIf { set -> exercises.any { it.id == set.sessionExerciseId && !it.isFinished } }

    /** The Done undo, offered on the same terms (ROADMAP B3). */
    val undoableFinishedExerciseId: String?
        get() = pendingFinishedExerciseId?.takeIf { id -> exercises.any { it.id == id } }

    /** An open session with nothing in it — the state a user can abandon. */
    val isEmpty: Boolean get() = !isLoading && sessionId != null && exercises.isEmpty()

    /** No open session at all: finished, discarded, or never started. */
    val hasNoSession: Boolean get() = !isLoading && sessionId == null
}
