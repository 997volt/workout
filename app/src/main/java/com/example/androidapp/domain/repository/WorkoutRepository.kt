package com.example.androidapp.domain.repository

import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.RestTimer
import com.example.androidapp.domain.model.Activity
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.PersonalRecords
import com.example.androidapp.domain.model.PreviousPerformance
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.SessionExercise
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.model.WorkoutSummary
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

/**
 * The session a workout screen is now in, and whether this call opened it.
 *
 * [isNew] is what lets the readiness prompt fire exactly once per workout
 * (ROADMAP N4): a resumed session has already had its chance.
 */
data class StartedSession(val id: String, val isNew: Boolean)

/**
 * Reading and writing workout sessions (ROADMAP P1.2, P1.3, P1.4, P1.8).
 *
 * Reads return plain flows; writes return [DataResult] so the UI can tell the
 * user when a write did *not* land (F7). Silently dropping a logged set is the
 * failure mode that loses a user's trust in the app, so it is modelled rather
 * than thrown.
 */
interface WorkoutRepository {

    /**
     * The in-progress session, or null. Observed rather than fetched once, so
     * every screen showing "workout in progress" stays in step automatically.
     */
    fun observeActiveSession(): Flow<WorkoutSession?>

    /** Exercises in [sessionId], in their stored order. */
    fun observeSessionExercises(sessionId: String): Flow<List<SessionExercise>>

    /** Every live set in [sessionId], ordered by exercise position then set. */
    fun observeSets(sessionId: String): Flow<List<SetEntry>>

    /**
     * Finished workouts, newest first, with their totals already aggregated
     * (ROADMAP P1.6).
     *
     * Only finished ones: an open session belongs on the workout screen, not in a
     * history you are meant to be reading.
     */
    fun observeHistory(): Flow<List<WorkoutSummary>>

    /** One session by id, so the detail screen observes rather than fetches. */
    fun observeSession(sessionId: String): Flow<WorkoutSession?>

    /**
     * Returns the in-progress session, creating one if there is none.
     *
     * Deliberately idempotent: two concurrent "start workout" taps must not
     * produce two open sessions, which would make "the active session"
     * ambiguous everywhere downstream. [StartedSession.isNew] distinguishes the
     * call that opened it from one that found it already open.
     *
     * When [templateId] is given *and this call opens the session*, that template's
     * exercises are appended in order (ROADMAP N3), through the same append path
     * [addExercise] uses. A resumed session is left alone: it already has the
     * exercises it was started with, and seeding it again would duplicate them.
     *
     * The template is the whole plan since N73: a program slot used to prescribe its own rest, cue
     * and sets over it, and that feature is gone, so there is nothing here to reconcile.
     */
    suspend fun startOrResumeSession(
        templateId: String? = null,
    ): DataResult<StartedSession>

    /**
     * Starts a session holding [sessionId]'s exercises, in their order (ROADMAP N29, N48).
     *
     * **Exercises and order only — not the loads.** Copying last session's weights as targets is the
     * obvious wrong turn: progression (N22) and the "last time" prefill already answer what to lift
     * next, and freezing a week's numbers into a fresh session would put the two in conflict, with the
     * plan-shaped copy quietly winning. What "same as last time" means here is *the same movements*.
     *
     * An exercise whose library row has been deleted since is skipped and the rest repeat; the same
     * exercise performed twice repeats twice, because that is what was performed.
     *
     * **The workout is addressed rather than "the last one"** (N48): History offers the action on the
     * row the user is looking at, so the source session is a parameter. A non-existent one is a
     * `NotFound` rather than an empty session, because silently opening a blank workout from a row
     * that named another would be worse than saying the row is gone.
     *
     * **An already-open session is resumed, not seeded and not refused** — it comes back with
     * `isNew = false` and whatever it already holds, which is the same rule every other start path
     * follows. Said plainly because the obvious reading of "a session is already open" is that the
     * call fails, and it does not.
     */
    suspend fun repeatSession(sessionId: String): DataResult<StartedSession>

    /** Appends [exerciseId] to the end of the session. */
    suspend fun addExercise(sessionId: String, exerciseId: String): DataResult<Unit>

    suspend fun removeExercise(sessionExerciseId: String): DataResult<Unit>

    /**
     * Moves one session exercise one place in the session's own order (ROADMAP N54).
     *
     * [delta] is -1 for up and +1 for down, matching the template editor's own gesture. The order is
     * the **session's**: the template the workout was started from is never written, which is N16's
     * "a session reads it at the start" applied to order rather than to targets. A move from the top
     * or the bottom is nothing to do rather than a failure, and the two positions swap in one
     * transaction so a failure cannot leave the list half-moved.
     */
    suspend fun moveExercise(sessionExerciseId: String, delta: Int): DataResult<Unit>

    /**
     * Marks a session exercise done (ROADMAP N7): no more sets can be logged, its
     * existing sets stop being editable, and any running rest is cleared.
     *
     * Not a delete — the sets stay in history — and reversible through
     * [reopenExercise], because accident protection must not become its own trap.
     */
    suspend fun finishExercise(sessionExerciseId: String): DataResult<Unit>

    /**
     * Writes the workout's own comment (ROADMAP N11), or clears it when [note] is
     * null or blank. Separate from the readiness note, which is about how you felt
     * going *in*: this is about how it went.
     */
    suspend fun setWorkoutNotes(sessionId: String, note: String?): DataResult<Unit>

    /**
     * Makes a session an **activity** — cycling, a swim — or a workout again (ROADMAP N141).
     *
     * The session keeps its identity: the day, the history and the calendar read the same row. What changes is
     * that an activity holds **no sets**, so the screen stops offering to log any.
     */
    suspend fun setSessionActivity(sessionId: String, activity: Activity?): DataResult<Unit>

    /**
     * Stores an activity's optional duration and distance, or clears them with null (N293).
     *
     * Refused on a workout: these are the numbers an activity carries instead of sets.
     */
    suspend fun setActivityMetrics(
        sessionId: String,
        durationSeconds: Int?,
        distanceMeters: Long?,
    ): DataResult<Unit>

    /**
     * Replaces the movement on one session row with [exerciseId], keeping its position (N291).
     *
     * Refused once a set is logged: the existing values describe the old movement, and silently relabelling
     * them would make the review compare the wrong lift. Null clears a substitution by returning to the plan's
     * original exercise.
     */
    suspend fun substituteExercise(sessionExerciseId: String, exerciseId: String): DataResult<Unit>

    /** Reopens a done exercise (ROADMAP N7), restoring logging and editing. */
    suspend fun reopenExercise(sessionExerciseId: String): DataResult<Unit>

    /**
     * Records the step this exercise was offered and did not take (ROADMAP N236).
     *
     * Written when the lifter answers *Not now*, before the exercise finishes: the offer was computed from the
     * plan as it stood, and the plan has moved on since, so nothing can recompute what was there to take. An
     * empty list clears the record, which is what a second decline replaces.
     */
    suspend fun declineProgression(
        sessionExerciseId: String,
        directions: Set<ProgressionDirection>,
    ): DataResult<Unit>

    /**
     * Writes how an exercise felt — muscle feel and the joints that hurt (ROADMAP N8, N63).
     *
     * An empty [joints] clears the picked list and a non-empty one **replaces** it rather than
     * merging, because the editor shows exactly what is stored. Each half is a `Level` or null
     * (N381), so there is no out-of-range value to refuse: the type is the validation.
     *
     * Separate from [finishExercise] rather than folded into it: the ratings are
     * captured *at* Done but are skippable, and they stay editable from the workout
     * detail afterwards, which is a different write on a possibly-finished row.
     */
    suspend fun rateExercise(
        sessionExerciseId: String,
        muscleFeel: Level?,
        joints: List<JointPain>,
    ): DataResult<Unit>

    /** Marks the session complete. It stops being "active" and enters history. */
    suspend fun finishSession(sessionId: String): DataResult<Unit>

    /**
     * Corrects the day a **finished** session happened on, keeping its hour and its length (ROADMAP N266).
     *
     * The start is stamped when the app is opened, so a workout done without the phone — or one logged the
     * next morning — lands on the wrong day, and that day is what the month grid, the week in review and the
     * adherence record read. Both instants move by the same offset, so the workout keeps its duration.
     *
     * A session still running has no finish to keep and a day that has not happened is not a record: both are
     * a [com.example.androidapp.domain.DataError.Invalid], and a row that is gone is `NotFound`.
     */
    suspend fun moveSessionToDay(sessionId: String, day: LocalDate): DataResult<Unit>

    /**
     * Writes the session's readiness note (ROADMAP N4). A blank note is stored as null, so "nothing
     * written" has one representation.
     *
     * **Soreness is not this call's any more** (N113). It is a fact about the body's recovery rather than
     * about the workout, so it is recorded with the day in the measurements screen — where a rest day can
     * report it too, which a session-keyed list never could. Rows an older session recorded stay on it and
     * keep reading in history.
     */
    suspend fun setReadiness(sessionId: String, note: String?): DataResult<Unit>

    /** Soft-deletes the session and everything in it. */
    suspend fun deleteSession(sessionId: String): DataResult<Unit>

    /**
     * Logs a set at the end of [sessionExerciseId] (P1.3).
     *
     * [rpeHalves] and [note] are required rather than defaulted, for [updateSet]'s reason: the caller
     * states what the set is, so a screen that shows an effort cannot forget to write it. The inline
     * *Log set* did exactly that — the field had a number and every set it wrote came back with none
     * (N59).
     */
    suspend fun logSet(
        sessionExerciseId: String,
        reps: Int,
        weightGrams: Long,
        rpeHalves: Int?,
        note: String?,
        setType: SetType = SetType.NORMAL,
        /** The machine's assistance, as a magnitude (ROADMAP N15). */
        assistanceGrams: Long = 0,
        /**
         * The lifter's weight if this is a bodyweight set, or null (ROADMAP N219).
         *
         * Snapshot, not a lookup: the caller resolves it once, when the set is logged, and the set keeps
         * it — see `SetEntry.bodyweightGrams`.
         */
        bodyweightGrams: Long? = null,
        /**
         * How long the set was held, in seconds, or null for a counted set (ROADMAP N220).
         *
         * When present, [reps] must be 0: a timed set states a duration *instead of* reps, and a row
         * carrying both would be two answers to one question.
         */
        durationSeconds: Int? = null,
    ): DataResult<Unit>

    /**
     * Rewrites a logged set, including its RPE and comment (ROADMAP N6).
     *
     * [rpeHalves] and [note] are required rather than defaulted, for [logSet]'s reason: an edit states
     * what the set now says, so a caller cannot clear them by forgetting to pass them. A blank RPE is
     * written as null deliberately, which is how a mistyped one is undone.
     */
    suspend fun updateSet(
        setId: String,
        reps: Int,
        weightGrams: Long,
        rpeHalves: Int?,
        note: String?,
        /** The role the set was performed as (ROADMAP N14). */
        setType: SetType = SetType.NORMAL,
        /** The machine's assistance, as a magnitude (ROADMAP N15). */
        assistanceGrams: Long = 0,
        /** How long the set was held, in seconds, or null for a counted set (ROADMAP N220). */
        durationSeconds: Int? = null,
    ): DataResult<Unit>

    suspend fun deleteSet(setId: String): DataResult<Unit>

    /**
     * What [exerciseId] looked like the last time it was trained (P1.3 prefill).
     *
     * Returns an empty [PreviousPerformance] when there is no history — that is a
     * normal answer, not a failure, so only a storage error is a `Failure`.
     */
    suspend fun previousPerformance(
        exerciseId: String,
        /**
         * The session in progress, which must not be its own predecessor, or **null** for every session
         * (ROADMAP N233): the exercise's own screen asks when the lift was last trained, and no session of
         * its own is running there.
         */
        currentSessionId: String? = null,
        /**
         * The viewed session's finish, when the caller is looking *back* from it (ROADMAP N306, B423).
         *
         * The history detail of an older workout must compare to the session before it, not to whatever
         * was trained most recently; the prefill and the exercise screen leave it null for the latest.
         */
        beforeFinishedAt: Long? = null,
    ): DataResult<PreviousPerformance>

    /**
     * Starts (or restarts) the rest timer on the active session (P1.4), returning
     * the instant it will end.
     *
     * Returning the end instant rather than making the caller re-read it means an
     * alert is scheduled against exactly what was written — no window in which the
     * database and the alarm disagree.
     */
    suspend fun startRest(seconds: Int = RestTimer.DEFAULT_SECONDS): DataResult<Instant>

    /**
     * Puts this exercise in a superset with another, or takes it out (ROADMAP N24).
     *
     * The group is an ordinal shared with the exercises it is performed with; null means
     * "on its own again", which is what every exercise was before N24. **All of [sessionExerciseIds]
     * move together** — one statement — so a failure leaves the group as it was rather than half
     * changed (ROADMAP B27).
     */
    suspend fun setSupersetGroup(
        sessionExerciseIds: List<String>,
        group: Int?,
    ): DataResult<Unit>

    /**
     * The heaviest working set at each rep count for this exercise (ROADMAP N23).
     *
     * [excludingSessionId] is the session in progress: a set must be compared against what
     * came *before* it, or the second set of a session would be checked against the first
     * one's record and every session would look like a breakthrough. `null` includes
     * everything, which is what a records view wants.
     */
    suspend fun personalRecords(
        exerciseId: String,
        excludingSessionId: String? = null,
    ): DataResult<PersonalRecords>

    /** Moves the running rest timer by [deltaSeconds]; a finished rest restarts from now. */
    suspend fun adjustRest(deltaSeconds: Int): DataResult<Instant>

    /** Stops the rest timer. */
    suspend fun clearRest(): DataResult<Unit>
}
