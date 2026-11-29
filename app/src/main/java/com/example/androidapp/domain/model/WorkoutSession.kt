package com.example.androidapp.domain.model

import com.example.androidapp.domain.WeightUnit
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The zone this session was performed in, or null when it predates the column (ROADMAP N25).
 *
 * Null is answered by the caller, and the only honest answer is the current zone — which is what
 * every screen showed before this existed. Two readers want slightly different things from it, so it
 * is a function rather than a property: a row's own time, and the month or day it belongs to.
 */
fun WorkoutSession.zoneIdOrNull(): ZoneId? = storedZoneOrNull(zoneOffsetMinutes)

/**
 * What correcting a session's day produced (ROADMAP N266, B337).
 *
 * **Two refusals rather than one null**, because they are different facts and the sentence a lifter reads has
 * to be the one that is true: a session still running has no finish to keep, while a move that would end after
 * now describes a workout that has not happened — and the second is reachable through the calendar's own
 * bound, where today has begun but the session's hour of it has not.
 */
sealed interface DayCorrection {
    /** The session, with both instants moved. */
    data class Moved(val session: WorkoutSession) : DayCorrection

    /** Still running, so there is no finish to keep and no day to correct. */
    data object StillRunning : DayCorrection

    /** That day would end the session after [movedToDay]'s `now`, so it has not happened yet. */
    data object NotYetHappened : DayCorrection
}

/**
 * This session on [day], keeping its hour of day and the length it had (ROADMAP N266).
 *
 * A **correction, not a re-statement**: the session happened, and the day the app wrote is the day the app was
 * opened. Both instants travel by the same offset, so the workout keeps its duration — moving only the start
 * would stretch or invert it.
 *
 * The two ways there is nothing to correct are told apart in [DayCorrection], because the caller says which one
 * it is: a session still running, and a move that would end the session after [now] — a workout that has not
 * happened is not a record, the rule a measurement day already holds (B212). The zone is the session's own where
 * it recorded one, because that is the frame its day is read in everywhere else; the caller answers for an old
 * row with the device's.
 */
fun WorkoutSession.movedToDay(day: LocalDate, zone: ZoneId, now: Instant): DayCorrection {
    val finished = finishedAt ?: return DayCorrection.StillRunning
    val movedStart = startedAt.withDay(day, zone)
    val movedFinish = finished.plus(Duration.between(startedAt, movedStart))
    return if (movedFinish.isAfter(now)) {
        DayCorrection.NotYetHappened
    } else {
        DayCorrection.Moved(copy(startedAt = movedStart, finishedAt = movedFinish))
    }
}

/**
 * A training session (ROADMAP P1.2).
 *
 * `java.time.Instant` rather than an epoch `Long` in the domain: `minSdk` 26 was
 * chosen partly so `java.time` is available natively (ROADMAP F9), and the richer
 * type makes duration arithmetic obvious. Only the *entity* stores a Long.
 *
 * [finishedAt] being null is what makes a session "active" — and is the whole
 * basis of crash recovery (P1.8): the row is written the moment a workout starts,
 * so a process death leaves it open rather than losing it.
 */
data class WorkoutSession(
    val id: String,
    val startedAt: Instant,
    val finishedAt: Instant? = null,
    /** When the current rest ends, or null when not resting (P1.4). */
    val restEndsAt: Instant? = null,
    /**
     * What was not recovered today (ROADMAP N4). Free text, prompted once when the
     * session opens and editable afterwards from the workout header.
     */
    val readinessNote: String? = null,
    /**
     * The activity this session is, or null for a workout (ROADMAP N141).
     *
     * An activity holds **no sets**: it answers "was the day trained" without claiming work was done, which is
     * why it can be a session at all rather than a record type of its own.
     */
    val activity: Activity? = null,
    /** An activity's manually stated duration, in seconds, or null (N293). */
    val activityDurationSeconds: Int? = null,
    /** An activity's manually stated distance, in metres, or null (N293). */
    val activityDistanceMeters: Long? = null,
    /**
     * The muscles today's readiness note reported sore, each with its own [Level] (ROADMAP N62).
     *
     * Beside [readinessNote] rather than replacing it: the note stays the free-text line for what a
     * list cannot say, and this is the structured fact — "quads high, calves low" — that can be read
     * one muscle at a time later. Empty means nothing was reported, which is also what a skipped
     * prompt writes.
     */
    val soreMuscles: List<SoreMuscle> = emptyList(),
    /**
     * The zone the session was performed in, in minutes from UTC, or null when it is not known
     * (ROADMAP N25).
     *
     * Null is not a missing value to be filled in later: it means the session predates this column,
     * and the honest answer for those is the current zone — which is what every screen showed before.
     */
    val zoneOffsetMinutes: Int? = null,
    /**
     * The workout's own comment (ROADMAP N11), or null.
     *
     * The column has existed since v1 and was reserved for exactly this; it is the
     * one free-text field about the workout as a whole, as distinct from
     * [readinessNote], which is about how you felt going in, and a set's note
     * (N6), which is about one set.
     */
    val notes: String? = null,
    /**
     * The plan this session was started from, or null for a workout that began from nothing (N58).
     *
     * Provenance rather than prescription, and the domain's half of what the history list joins for. The
     * *name* behind it is deliberately not carried here: it is read live from the template row, so
     * renaming a plan relabels the past and a plan that has been deleted still names the workout it was
     * (N58, N84).
     */
    val templateId: String? = null,
)

/**
 * An exercise as it appears *within* a session, at an explicit [position].
 *
 * Carries the library attributes ([exerciseName], [primaryMuscle], [equipment])
 * because that is exactly what the workout screen displays, and fetching them in
 * the same query avoids an N+1 walk over the library while the user is mid-set.
 *
 * [position] is stored rather than inferred from insertion order, so reordering a
 * workout never depends on row ids sorting usefully.
 */
data class SessionExercise(
    val id: String,
    val sessionId: String,
    val exerciseId: String,
    /** The planned exercise this row stands in for, or null (N291). */
    val substitutedFromExerciseId: String? = null,
    val position: Int,
    /**
     * Which superset or circuit this exercise is performed in, or null (ROADMAP N24).
     *
     * Exercises sharing a number are done in rounds: a set of each in turn, and the rest
     * belongs to the round rather than to the set.
     */
    val supersetGroup: Int? = null,
    val exerciseName: String,
    /**
     * The muscle this exercise trains, or null when nothing states one (ROADMAP B103, N103).
     *
     * Nullable because the column is: a custom exercise starts with a name and nothing else, and a
     * movement may leave the fact to the category it is filed under. The read resolves that parent, so
     * this is what the exercise effectively trains, and null means nothing above it states one.
     */
    val primaryMuscle: MuscleGroup?,
    /** The equipment, or null when unstated (ROADMAP B103). Never inherited: a family spans equipment. */
    val equipment: Equipment?,
    /** The library exercise's own rest, or null for the app default (ROADMAP N5). */
    val restSeconds: Int? = null,
    /** A cue to show under the name while lifting (ROADMAP N5). */
    val techniqueNote: String? = null,
    /**
     * This exercise's own display unit, or null to follow the app setting (ROADMAP N64).
     *
     * Carried on the row so every number that belongs to the exercise — its logged sets, its
     * plan's targets, its review line — can be read in the unit it is set to.
     */
    val weightUnit: WeightUnit? = null,
    /**
     * The library exercise's own weight step, or null for the unit's (ROADMAP N77).
     *
     * Read from the library like [weightUnit] rather than snapshotted onto the session: the step is a
     * fact about the equipment, and correcting it should reach a workout that is already open.
     */
    val stepGrams: Long? = null,
    /**
     * Whether the movement is loaded by the body (ROADMAP N219).
     *
     * Read from the library like [stepGrams] rather than snapshotted: it decides what the *next* set's
     * weight field means, which is a fact about the movement today.
     */
    val isBodyweight: Boolean = false,
    /**
     * Whether a set of this movement is held rather than counted (ROADMAP N220).
     *
     * Read from the library like [isBodyweight]: it decides which number the *next* set's fields state.
     */
    val isTimed: Boolean = false,
    /**
     * The movement's own answer to *Done*, or null to follow the app setting (ROADMAP N235).
     *
     * Read from the library like [isTimed]: it decides whether *Done* opens the next-step question or
     * closes the exercise, which is a fact about the movement today rather than something the session
     * agreed to when it started.
     */
    val progressionMode: ProgressionMode? = null,
    /**
     * The directions of a step this exercise was offered and did not take (ROADMAP N236).
     *
     * Written when the lifter answers *Not now*, and empty for every exercise that was never offered one. A
     * decline is **not a miss**: the sets failed nothing, so the deload rule counts the work rather than this.
     */
    val declinedDirections: Set<ProgressionDirection> = emptySet(),
    /**
     * When this exercise was marked done (ROADMAP N7), or null while it is open.
     *
     * Deliberately not a delete: [finishedAt] set means no more sets are added and
     * the existing ones cannot be edited until it is reopened.
     */
    val finishedAt: Instant? = null,
    /**
     * How well the target muscle was worked, as one of four [Level]s, or null (ROADMAP N8, N381).
     *
     * Stored per session exercise rather than per library exercise, so the same movement is measured
     * differently on different days. Skippable, and null is the only form absence takes: a rating
     * nobody gave is not a level, so there is no "none" value to store.
     */
    val muscleFeel: Level? = null,
    /**
     * The joints that hurt, each with its side and its own severity (ROADMAP N63).
     *
     * One severity per picked joint, left and right apart. Empty means no joint was picked, which is
     * also what a skipped rating writes. It replaced the single joint-pain number and its free text,
     * which are gone with the store that could carry them (N105).
     */
    val joints: List<JointPain> = emptyList(),
    /**
     * The other muscles this movement trains, read from the library like [primaryMuscle] (ROADMAP N377).
     *
     * The recovery gate maps the day's soreness through these: a sore muscle the lift assists needs a
     * higher level before it holds anything, and a sore muscle it does not train at all is not its
     * business. The list is the movement's own, as the library reads it — a fact about the movement today,
     * not something the session agreed to.
     */
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
) {
    val isFinished: Boolean get() = finishedAt != null
}
