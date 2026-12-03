package com.example.androidapp.domain.model

import com.example.androidapp.domain.WeightUnit
import java.time.Instant

/**
 * A named, reusable workout (ROADMAP N3): a name and an ordered list of exercises,
 * started in one tap.
 *
 * [exerciseCount] is carried on the list rather than derived from [TemplateExercise]s
 * so the list screen can show "5 exercises" without loading the join table.
 *
 * It carries **no weekday** (ROADMAP N56). The N16 pin lived here and was the weaker of two places
 * answering "what am I doing on Tuesday": a template has no order, no next-up and no adherence to
 * belong to. The day belongs to a program's slot, and the column went with the field in v25.
 */
data class WorkoutTemplate(
    val id: String,
    val name: String,
    val exerciseCount: Int = 0,
    /**
     * The template this row is a kept **version** of, or null when it is a template (ROADMAP N134).
     *
     * A version is a template row of its own — its exercises and sets live in the tables they already
     * live in — so this one flag is the whole of the difference, and the templates list reads
     * `versionOf IS NULL` beside `deletedAt IS NULL` so a version never appears among them.
     */
    val versionOf: String? = null,
    /**
     * When a kept version was taken, or null for a live template (ROADMAP N134).
     *
     * Read only for a version: it is what tells two versions of one plan apart in the list, and the
     * templates read leaves it null because a template's age is a fact nothing on screen asks for.
     */
    val keptAt: Instant? = null,
    /**
     * When the lifter hid this workout from the choices, or null (ROADMAP N214).
     *
     * **Hidden is not deleted.** The plan still resolves by id, so a program slot that names it still
     * schedules and starts it; what the flag takes it out of is the templates list and the picker a
     * program's day chooses from. Nothing the app creates starts hidden.
     */
    val hiddenAt: Instant? = null,
)

/**
 * One exercise in a template, at an explicit [position].
 *
 * Carries the library attributes because that is exactly what the editor displays,
 * and fetching them in the same query avoids an N+1 walk over the library.
 */
data class TemplateExercise(
    val id: String,
    val templateId: String,
    val exerciseId: String,
    val position: Int,
    val exerciseName: String,
    /**
     * The muscle this exercise trains, or null when nothing states one (ROADMAP B103, N103).
     *
     * Nullable for [SessionExercise.primaryMuscle]'s reason: the column is, and the read resolves the
     * category the movement is filed under.
     */
    val primaryMuscle: MuscleGroup?,
    /** The equipment, or null when unstated (ROADMAP B103). Never inherited: a family spans equipment. */
    val equipment: Equipment?,
    /**
     * Whether the movement records a hold rather than reps (ROADMAP N220).
     *
     * Read from the library like [weightUnit] and [stepGrams], not prescribed by the plan: the plan editor
     * needs it to withhold a role whose meaning is a rep count, because a held set states seconds and the
     * session would otherwise arm a role it refuses at Log (N79, N329).
     */
    val isTimed: Boolean = false,
    /** A rest this exercise prescribes, or null to use the library's (N14). */
    val restSeconds: Int? = null,
    /** A cue this exercise prescribes, or null to use the library's (N14). */
    val techniqueNote: String? = null,
    /**
     * The effort this exercise's plan builds to, in half-points, or null (N59, amended).
     *
     * One number per exercise rather than one per set: the plan states a single effort to reach.
     */
    val targetRpeHalves: Int? = null,
    /**
     * The superset or circuit this exercise is planned in, or null (ROADMAP N24, B16).
     *
     * The same ordinal a session carries, so starting a workout from this plan groups the
     * exercises without the user pairing them again.
     */
    val supersetGroup: Int? = null,
    /**
     * The library exercise's own display unit, or null to follow the app setting (ROADMAP N64).
     *
     * Read from the library rather than copied onto the plan, like the name: a display preference
     * is not something a plan prescribes, and changing it should reach a plan already on screen.
     */
    val weightUnit: WeightUnit? = null,
    /**
     * The library exercise's own weight step, or null for the unit's (ROADMAP N77).
     *
     * Read from the library for [weightUnit]'s reason, and it is what the warm-up ramp rounds to: a
     * ramp built on a step the machine does not have is a plan nobody can load.
     */
    val stepGrams: Long? = null,
    /**
     * The movement's own answer to *Done*, or null to follow the app setting (ROADMAP N235).
     *
     * Read from the library rather than prescribed by the plan: the sentence this block draws about
     * progression has to know that the movement answers for itself, or it promises a question that will not
     * be asked.
     */
    val progressionMode: ProgressionMode? = null,
    /**
     * The one-shot "find the weight" marker (ROADMAP N309).
     *
     * The plan is weightless on purpose and the next session must not prefill a number from history or the
     * app's default. One session, then the finish's prompt resolves it; the marker is not a prescription,
     * so it does not travel in the shared program document.
     */
    val calibrationPending: Boolean = false,
    /** The planned sets, in order (ROADMAP N14). Empty for a template with none. */
    val sets: List<TemplateSet> = emptyList(),
    /**
     * The other muscles this plan's movement trains, read from the library like [primaryMuscle] (ROADMAP N377).
     *
     * The plan card's recovery gate needs the same taxonomy the workout reads, so a sore secondary muscle
     * withholds the card's offer under the same threshold.
     */
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
)

/**
 * One planned set on a template exercise (ROADMAP N14).
 *
 * A target, not a record: the set the user logs is a separate row and is expected to
 * differ, and nothing verifies the plan. Every target is nullable, because "work up
 * to a heavy single" has no weight to write down and a zero would be a claim the app
 * cannot check.
 */
data class TemplateSet(
    val id: String,
    val templateExerciseId: String,
    val setIndex: Int,
    val role: SetType = SetType.NORMAL,
    val targetWeightGrams: Long? = null,
    /** The assistance the plan prescribes, or null (ROADMAP N15). */
    val targetAssistanceGrams: Long? = null,
    /** The target reps: both ends nullable, since a plan may write only an upper bound. */
    val targetRepsMin: Int? = null,
    val targetRepsMax: Int? = null,
    /**
     * Where in the range the lifter has climbed, or null (ROADMAP N74).
     *
     * The two ends above are the range the plan was authored with, and progression never moves them;
     * this is the number the session is asked for. Null means "the range's floor where it wrote one,
     * its ceiling otherwise" — which is what every plan written before this column existed means.
     */
    val targetRepsCurrent: Int? = null,
    /**
     * The drop value this run takes off the anchor, in grams, or null (ROADMAP N79).
     *
     * Held by the run's first rung, per the group the set belongs to: a drop rung's own weight is
     * `anchor − k × this` rather than a number written down, so the ladder moves when the anchor does.
     * A cluster rung carries none, because it repeats the anchor's load rather than a value off it.
     */
    val dropValueGrams: Long? = null,
    /**
     * The hold this set prescribes, in seconds, or null for a counted set (ROADMAP N242).
     *
     * One or the other, never both with [targetRepsMax]: a plan prescribes the number the set is measured
     * in, and a 45-second carry measured in reps is the workaround this replaces.
     */
    val targetDurationSeconds: Int? = null,
    val note: String? = null,
)
