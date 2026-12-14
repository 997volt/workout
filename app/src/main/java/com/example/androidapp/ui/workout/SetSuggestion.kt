package com.example.androidapp.ui.workout

import com.example.androidapp.domain.Load
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.model.PreviousPerformance
import com.example.androidapp.domain.model.RungPreview
import com.example.androidapp.domain.model.RungRefusal
import com.example.androidapp.domain.model.SetEntry
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.rungLoadAt
import com.example.androidapp.domain.model.rungRefusalFor

/**
 * The values the next set is shown with, before the lifter changes anything (ROADMAP N59).
 *
 * These are what the workout screen's **Log set** commits, so the rule for choosing them is "what did I
 * do, or what does the plan say" — never "what does the app think I should do next" (ROADMAP N33). The
 * fields that show them *are* the editor (N59), so there is nothing separate to accept: what is on
 * screen is what is written, and disagreeing with it is editing a field.
 */
data class SetSuggestion(
    val reps: Int,
    val weightGrams: Long,
    /** The assistance to prefill, or 0 for none (ROADMAP N15). */
    val assistanceGrams: Long = 0,
    /**
     * Whether the weight is known (ROADMAP N309).
     *
     * False for the first set of a marked plan: the field opens empty, the history and the 20 kg
     * default are ignored, and *Log set* waits for a number. The next set is "what you just did" again.
     */
    val weightKnown: Boolean = true,
    /**
     * The hold to prefill for a timed movement, or null for a counted one (ROADMAP N220).
     *
     * "What I did" like reps: the last set of this movement, then last time's, then nothing — a plan cannot
     * prescribe a hold yet, because a plan's targets are reps (N220's boundary).
     */
    val durationSeconds: Int? = null,
    /**
     * The role the pending set is armed with (ROADMAP B48).
     *
     * The plan's next unlogged set decides it, carried the way reps and weight already are: a
     * template that opens with a ramp would otherwise record its warm-ups as working sets, which
     * both inflates volume and can set a personal record against a bar nobody cleared. With no
     * plan — or a plan that names nothing for this set — the old default stands, and the picker
     * beside the fields still overrides it for the one set.
     */
    val setType: SetType = SetType.NORMAL,
    /**
     * What the plan asks this set to feel like, in half-points, or null (ROADMAP N59).
     *
     * **The value the RPE stepper opens on.** N59 first kept it beside an optional field so a
     * prescription could not be recorded as a measurement; it is now written into the field, because
     * the lifter reads the plan's own number and changes it when the set felt different — what is
     * recorded is still what the set was. A plan that names none leaves the field on 9.0.
     */
    val targetRpeHalves: Int? = null,
    /**
     * The run this pending set belongs to, or null when it is not a rung (ROADMAP N401).
     *
     * The whole remaining ladder rather than the one set the fields state: a rung's load is derived from its
     * anchor, so the rest of the run is already knowable — and deciding whether to start a run is a decision
     * about all of it.
     */
    val run: RungPreview? = null,
    /**
     * The run whose anchor is this pending set, or null when none follows it (ROADMAP N407).
     *
     * Stated before the anchor is done, because its rungs follow it without a rest (N79) and the anchor is
     * the last moment the lifter can decide for them. Its loads are absent until the anchor is lifted, the
     * rule [run] already holds, so the line states the role, the rungs left and the shape.
     */
    val runAfter: RungPreview? = null,
    /** Why these numbers, for the screen to state (P3.17). */
    val reason: SuggestionReason? = null,
)

/**
 * Why the next set is shown the numbers it is (P3.17).
 *
 * The raw halves, not a sentence: the prefill's sources are "what this lift did last time" and "what the plan
 * asks for", and the screen words them in the lifter's unit. Null when neither source says anything.
 */
data class SuggestionReason(
    val lastReps: Int? = null,
    val lastWeightGrams: Long? = null,
    val lastRpeHalves: Int? = null,
    val planReps: Int? = null,
    val planWeightGrams: Long? = null,
    val planRpeHalves: Int? = null,
    /**
     * The plan's authored rep range, from its "Reps from"/"Reps to" ends, or null (N74).
     *
     * Carried beside [planReps] because they answer different questions. [planReps] is where the climb
     * stands — 5 after a load step resets a 5–10 range to its floor — while the range is what the
     * lifter may still add reps within at the new load. Before this the line read "Plan 5 reps @ 102.5
     * kg", which hid the ceiling the lifter had just reached.
     */
    val planRepsMin: Int? = null,
    val planRepsMax: Int? = null,
    /** The hold the plan prescribes, in seconds, or null (N242, N376). */
    val planDurationSeconds: Int? = null,
    /** The hold the last set held, in seconds, or null (N376). */
    val lastDurationSeconds: Int? = null,
)

/**
 * The one source behind a prefill, or null when neither says anything (P3.17, amended by N376).
 *
 * **One source, not two** (N376): where the planned set states a target the line states the plan alone; where
 * it states nothing — no plan, a plan row that names no number, or a rung whose targets are derived — it
 * states the last performance alone. The plan is the prescription and the history is the fallback, so the
 * lifter reads one origin for the numbers on screen. A plan that names reps but no load therefore leaves the
 * field's load unlabelled: that is the cost of one source, accepted.
 *
 * The set named is the one the prefill read: for an ordinary set that is [PreviousPerformance]'s last set —
 * [suggestionForNextSet]'s `lastTime` — and for a **rung** it is the same place last time, which is where
 * that row's reps came from (N79, N168). Not the best set of the session, so the line explains the number
 * on screen rather than a more impressive one.
 */
fun suggestionReason(
    previous: PreviousPerformance?,
    planned: PlannedTarget?,
    /** This same set's last performance, which only a rung reads (N79). */
    sameSetLastTime: SetEntry? = null,
): SuggestionReason? {
    val last = if (planned?.role?.isRung == true) {
        sameSetLastTime ?: previous?.sets?.lastOrNull()
    } else {
        previous?.sets?.lastOrNull()
    }
    val plan = planned?.takeIf {
        it.reps != null || it.weightGrams != null || it.rpeHalves != null ||
            it.repsMin != null || it.repsMax != null || it.durationSeconds != null
    }
    return when {
        plan != null -> SuggestionReason(
            planReps = plan.reps,
            planWeightGrams = plan.weightGrams,
            planRpeHalves = plan.rpeHalves,
            planRepsMin = plan.repsMin,
            planRepsMax = plan.repsMax,
            planDurationSeconds = plan.durationSeconds,
        )

        last != null -> SuggestionReason(
            lastReps = last.reps,
            lastWeightGrams = last.weightGrams,
            lastRpeHalves = last.rpeHalves,
            lastDurationSeconds = last.durationSeconds,
        )

        else -> null
    }
}

/**
 * What a plan prescribes for one set, or nulls where it prescribes nothing
 * (ROADMAP N14).
 *
 * Every field nullable, because a plan may say "work up to a heavy single" and mean
 * it: there is no weight to prefill, and a zero would be a claim.
 */
data class PlannedTarget(
    val reps: Int?,
    val weightGrams: Long?,
    /** The assistance the plan prescribes, or null (ROADMAP N15). */
    val assistanceGrams: Long? = null,
    /** The role the plan gives this set, or null when there is no plan (ROADMAP B48). */
    val role: SetType? = null,
    /** The RPE the plan asks for, in half-points, or null (ROADMAP N59). */
    val rpeHalves: Int? = null,
    /** The hold the plan prescribes, in seconds, or null (ROADMAP N242). */
    val durationSeconds: Int? = null,
    /**
     * The plan's authored rep range, from its "Reps from" and "Reps to" ends (N74).
     *
     * Null for a rung, which carries no targets of its own, and for a plan that named neither end.
     * [reps] stays where the climb stands; these are what the step at the ceiling restarts from, so a
     * load step that resets a 5–10 set to 5 still names 5–10.
     */
    val repsMin: Int? = null,
    val repsMax: Int? = null,
)

/**
 * Chooses what the next set is shown with (ROADMAP P1.3, N14, N59).
 *
 * **The prefill is history, not a proposal.** A plan's target for *this* set wins where it says
 * something — a ramp of 100/105/110 kg only works if the second and third sets take their numbers from
 * the plan — then what you just did in this session, then **what you did last time, unchanged**, and only
 * then a default. The plan's RPE is carried the same way (N59's reversal): it fills the RPE stepper,
 * which the lifter changes when the set felt different rather than starting from a blank field.
 *
 * Pure, so the precedence is covered by fast JVM tests rather than by tapping.
 */
fun suggestionForNextSet(
    loggedSets: List<SetRow>,
    previous: PreviousPerformance?,
    planned: PlannedTarget? = null,
    /**
     * What **this same set** did in the previous training, or null (ROADMAP N79).
     *
     * Read only for a rung. A rung carries no rep target of its own — the group's is the anchor's — so
     * "what you just did" would answer with the anchor's reps, and for a drop that is the wrong number
     * entirely: last time's 60 kg rung at 10 reps is a better guess for this one than the 5 the bar
     * above it just did. Null where the set has never been performed, which leaves the old fallback.
     */
    sameSetLastTime: SetEntry? = null,
    /**
     * Whether the movement is loaded by the body, so its weight field holds what was *added* (N219).
     *
     * Only the fallback reads it: with no plan and no history there is nothing to add, and the 20 kg a
     * brand-new exercise starts at would be an added load nobody entered (B242).
     */
    bodyweight: Boolean = false,
    /** Whether a set of this movement is held rather than counted (N220) — same reason, and a plank is
     * not a loaded lift either. */
    timed: Boolean = false,
    /** True for a plan whose weight is being found (N309): the first set has no number to start from. */
    calibrationPending: Boolean = false,
    /** The run the pending set belongs to, or null when it is not a rung (N401). */
    run: RungPreview? = null,
): SetSuggestion {
    val prefill = prefillFor(loggedSets, previous, bodyweight = bodyweight, timed = timed)

    // A plan's load is *one* number: `-20` is 20 kg of help and no added weight, and `100` is 100 kg and
    // no help. Taking the half it names and the other half from the fallback would build a set that is
    // both — which would count the default 20 kg as volume on an assisted set, the exact corruption a
    // signed weight was rejected for (ROADMAP N15).
    val plannedLoad = planned?.let { plannedLoadFor(it) }

    // A rung has no target to answer to, so its reps come from the same set's last performance where
    // there is one, and from what was just done where there is not (ROADMAP N79).
    val rungReps = if (planned?.role?.isRung == true) sameSetLastTime?.reps else null

    // The plan is weightless on purpose, so the first set is not given history's number or the default:
    // the field starts blank and Log set waits. Once a set is done, "what you just did" is the answer.
    val blankWeight = calibrationPending && loggedSets.isEmpty()
    val load = prefillLoad(plannedLoad, prefill, blankWeight)

    return SetSuggestion(
        // The upper bound is the one that matters in a written plan (`max 2`).
        reps = planned?.reps ?: rungReps ?: prefill.reps,
        // A rung whose load cannot be derived — the run names no value, or the anchor has no added
        // weight to take one off — falls back to what was just done, deliberately (ROADMAP B71). The
        // plans refuse to *author* that shape, so this is a row written before the rules or an assisted
        // anchor, and in a live session the lifter may have taken the plates off by hand: the number is
        // a starting point they edit, not a claim the app derived. The plan's own row says why it has
        // none; here the fields must hold something, because what is on screen is what *Log set* writes.
        weightGrams = load.weightGrams,
        assistanceGrams = load.assistanceGrams,
        weightKnown = !blankWeight,
        // The armed role follows the plan, so a template's ramp is recorded as warm-ups without a
        // tap per set (B48); with no plan the pending set stays a working set. A held movement records
        // seconds and no reps, so a plan's rep-stated role cannot be armed there (N79, N329): the set opens
        // as the role the session can write rather than arming a refusal.
        setType = (planned?.role ?: prefill.setType).armedFor(timed),
        targetRpeHalves = planned?.rpeHalves,
        run = run,
        // The plan's hold wins over what the movement did last time, the way its reps do: a 45-second
        // carry prescribed for this set opens on 45 (ROADMAP N242).
        durationSeconds = planned?.durationSeconds ?: prefill.durationSeconds,
    )
}

/**
 * "What you just did" beats "what you did last time": within a session the set before is the best
 * evidence there is, and a **failed attempt** counts only for its load (N329, N339). The bar it tried
 * is a useful starting point; its zero reps are not a rep count for the next set, and prefilling them
 * made the next set unloggable until the lifter typed over the zero. A duration follows the last work
 * row for the same reason — an attempt is never a hold.
 */
private fun prefillFor(
    loggedSets: List<SetRow>,
    previous: PreviousPerformance?,
    bodyweight: Boolean,
    timed: Boolean,
): SetSuggestion {
    val logged = loggedSets.lastOrNull()
    val lastWork = loggedSets.lastOrNull { it.setType.occupiesAPlanPlace }
    val lastTime = previous?.sets?.lastOrNull()
    return when {
        logged != null -> SetSuggestion(
            reps = lastWork?.reps ?: lastTime?.reps ?: DEFAULT_REPS,
            weightGrams = logged.weightGrams,
            assistanceGrams = logged.assistanceGrams,
            durationSeconds = lastWork?.durationSeconds ?: logged.durationSeconds,
        )

        lastTime != null -> SetSuggestion(
            reps = lastTime.reps,
            weightGrams = lastTime.weightGrams,
            assistanceGrams = lastTime.assistanceGrams,
            durationSeconds = lastTime.durationSeconds,
        )

        else -> SetSuggestion(
            reps = DEFAULT_REPS,
            weightGrams = if (bodyweight || timed) 0L else Weight.DEFAULT_GRAMS,
        )
    }
}

/**
 * The load the next set opens with, or a blank one for a plan that is finding its weight (N309).
 *
 * The plan's half wins where it states one; otherwise the prefill's. A marked plan's first set has neither:
 * zero is only the field's placeholder, and [SetSuggestion.weightKnown] is what keeps it from being a claim.
 */
private fun prefillLoad(planned: Load?, prefill: SetSuggestion, blank: Boolean): Load =
    if (blank) {
        Load(0L, 0L)
    } else {
        Load(
            weightGrams = planned?.weightGrams ?: prefill.weightGrams,
            assistanceGrams = planned?.assistanceGrams ?: prefill.assistanceGrams,
        )
    }

/**
 * Which roles the next set may be logged as (ROADMAP N79, B63, B64).
 *
 * The same rule the write boundary holds, asked **before the tap** so the picker offers only what can
 * be saved: a run is contiguous and its rows share a role, so a rung's anchor is the set above the
 * run's first row, and that set has to stand on its own. A warm-up does not stand on its own, which is
 * why the first set of an exercise cannot be a rung and neither can one that follows a ramp — and the
 * pending set is always appended, so the walk starts at the end of this list.
 *
 * The boundary asks the same question of the same rows in `RoomWorkoutRepository.canBePerformedAs`;
 * this side answers the picker, and both read `recordsEffort` as the one rule that says what an anchor
 * is. A role that is not a rung is always available: it is what the set is when it is not a member.
 */
internal fun List<SetRow>.canLogAs(role: SetType): Boolean = refusalForLoggingAs(role) == null

/**
 * Why this role cannot be logged here, or null when it can (N145).
 *
 * The rule is one sentence, but it is not one *fault*: the set above may be missing entirely, may be a warm-up,
 * may be a failed attempt (N329/N346), or may already be another kind of rung — and the boundary used to
 * answer the first cases with "A drop set follows the set above it", which tells the lifter what a drop set is
 * rather than what is wrong with the place they tapped. They are told apart here so the boundary can say which
 * one it is.
 *
 * File-level and pure, like [canLogAs], because it is a question about rows: the session's list answers it, and
 * `RoomWorkoutRepository` asks the same one of the same rows.
 */
internal fun List<SetRow>.refusalForLoggingAs(role: SetType): RungRefusal? {
    var start = size
    while (start > 0 && this[start - 1].setType == role) start--
    return rungRefusalFor(role, getOrNull(start - 1)?.setType)
}

/**
 * What one entry of the plan prescribes for the next set of its exercise (N14, N54).
 *
 * Takes the entry the caller has **already resolved** to this exercise rather than a position: the
 * session's order is its own once N54 lets it be edited, so a position stopped being a name for a
 * plan entry, and matching on it pointed a moved exercise at its neighbour's targets. Pairing a
 * session's rows with the plan's is [planEntriesFor]'s one job, and it matches by movement instead.
 * A plan that has nothing to say about this set — or no entry at all — is null, which leaves the
 * older rule below to decide.
 *
 * **[nextIndex] names a place in the plan, not a stored `setIndex`** (B72, B257). The two are the same
 * number for every plan this app writes, because it keeps them contiguous from zero — but a plan can
 * arrive from a document that numbered its rows from one, and matching the stored number against the
 * count of logged sets then found nothing for the first set and the row above it for every later one:
 * the first set lost its targets and each set wore the previous one's.
 */
fun plannedTargetFor(
    planned: TemplateExercise?,
    nextIndex: Int,
    /**
     * What this set's *anchor* actually loaded, or null (ROADMAP N79).
     *
     * A drop is taken off the bar in front of you, so a rung's load is derived from what the anchor did
     * in this session rather than from the plan's number for it — which is also why this is a parameter
     * here: the plan alone cannot answer it.
     */
    anchorLoad: Load? = null,
): PlannedTarget? {
    // The plan's order, stated once: a rung's ladder and its anchor are read by adjacency, so anything
    // below reads the same ordered list rather than the order the rows happened to arrive in.
    val sets = planned?.sets.orEmpty().sortedBy { it.setIndex }
    val index = nextIndex
    val set = sets.getOrNull(index) ?: return null

    // A rung carries no targets of its own (ROADMAP N79): its load is derived, and its reps are the
    // caller's business — the same set's last performance — so both are answered as absent here.
    return if (set.role.isRung) {
        // **Both halves of the derived load** (B153): a cluster rung repeats the anchor's load assistance
        // included, so handing on only its weight read a machine-assisted anchor as a stated 0 kg —
        // `plannedLoadFor` reads a non-null 0 as *the plan said 0*, so the 20 kg the machine was giving never
        // reached the field and the set was logged as bodyweight. A drop rung is unchanged: its ladder exists
        // only on an anchor with added weight, so it still derives a weight and no assistance.
        val derived = sets.rungLoadAt(index, anchorLoad)
        PlannedTarget(
            reps = null,
            weightGrams = derived?.weightGrams,
            assistanceGrams = derived?.assistanceGrams,
            role = set.role,
            rpeHalves = null,
        )
    } else {
        PlannedTarget(
            // The number the lifter has climbed to, or the range's floor where progression has not moved
            // it yet (ROADMAP N74) — the upper bound is only what a plan that wrote no floor means.
            reps = set.targetRepsCurrent ?: set.targetRepsMin ?: set.targetRepsMax,
            weightGrams = set.targetWeightGrams,
            assistanceGrams = set.targetAssistanceGrams,
            // A planned set's role travels with its targets, so the ramp is armed, not retyped (B48).
            role = set.role,
            // The exercise's one target RPE is what the stepper opens on (N59).
            rpeHalves = planned?.targetRpeHalves,
            // A planned hold opens the session on its seconds, which is the whole point of prescribing
            // one (ROADMAP N242).
            durationSeconds = set.targetDurationSeconds,
            // The authored ends travel beside the current place, so a load step that restarts the range
            // still tells the lifter what the range is (N74, B478).
            repsMin = set.targetRepsMin,
            repsMax = set.targetRepsMax,
        )
    }
}

/** Typical working-set reps when there is nothing to go on. */
const val DEFAULT_REPS = 8

/**
 * The load a plan names, as the split the app stores.
 *
 * A plan's load is *one* number: `-20` is 20 kg of help and no added weight, and `100` is
 * 100 kg and no help. Taking the half it names and the other half from the fallback would
 * build a set that is both — which would count the default 20 kg as volume on an assisted
 * set, the exact corruption a signed weight was rejected for (ROADMAP N15).
 */
private fun plannedLoadFor(planned: PlannedTarget): Load? = when {
    planned.assistanceGrams != null && planned.assistanceGrams > 0L ->
        Load(weightGrams = 0L, assistanceGrams = planned.assistanceGrams)

    planned.weightGrams != null -> Load(planned.weightGrams, assistanceGrams = 0L)

    else -> null
}
