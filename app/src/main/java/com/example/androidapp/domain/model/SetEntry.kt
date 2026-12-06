package com.example.androidapp.domain.model

import java.time.Instant

/**
 * A single logged set (ROADMAP P1.3).
 *
 * [weightGrams] is whole grams — see `Weight` for why that beats kilograms as a
 * `Double`. [setIndex] is the position within its exercise, so a set keeps its
 * place even if an earlier one is deleted (the display renumbers; the identity
 * does not).
 */
data class SetEntry(
    val id: String,
    val sessionExerciseId: String,
    val setIndex: Int,
    val reps: Int,
    val weightGrams: Long,
    /**
     * How much assistance the machine gave, in grams, or 0 for none (ROADMAP N15).
     *
     * Not a signed weight: an assisted pull-up is not negative tonnage. On an ordinary set the load is
     * [weightGrams] and assistance is a fact about the machine; on a bodyweight set it is subtracted from
     * the bodyweight, because there it is the difference between a pull-up and a jump ([loadGrams]).
     */
    val assistanceGrams: Long = 0,
    /**
     * The lifter's own weight when this set was bodyweight-loaded, in grams, or null for an ordinary set
     * (ROADMAP N219).
     *
     * **Snapshotted at logging time, not resolved when the set is read.** A later correction to a
     * measurement says something about the body on the day it was taken; rewriting what an old set weighed
     * would change every trend, record and volume figure that set supports, retroactively and without the
     * lifter asking. Null is "this set was its added weight", which is what every set written before this
     * column, and every ordinary set after it, means.
     */
    val bodyweightGrams: Long? = null,
    /**
     * How long this set was held, in seconds, or null for a counted set (ROADMAP N220).
     *
     * A timed set states **this** instead of reps: [reps] is 0, because a forty-five-second plank is not
     * forty-five of anything, and every total built on reps — volume, records, the trend's rep count — then
     * excludes it without a second rule. Load stays on the set, since a farmer's carry is both.
     */
    val durationSeconds: Int? = null,
    val setType: SetType = SetType.NORMAL,
    /** Perceived effort, 1–10, or null when none was recorded (ROADMAP N6). */
    val rpeHalves: Int? = null,
    /**
     * A short comment on the set, or null (ROADMAP N6).
     *
     * Separate from `workout_sessions.notes`: one is about this set, the other
     * about the workout.
     */
    val note: String? = null,
)

/**
 * The load a set was performed at, in grams (ROADMAP N219).
 *
 * An ordinary set is its added weight, exactly as before. A **bodyweight** set is the lifter plus what was
 * added, less what the machine took off: 75 kg of bodyweight with a 20 kg belt is 95 kg, and an assisted
 * pull-up taking 30 kg off is 45 kg. The floor at zero is deliberate — a heavily assisted set is still a
 * set, and a negative load would silently subtract from every total built on it.
 *
 * One function for the whole app, because volume, the 1RM estimate and the record check all have to agree
 * about what "the load" is, and the previous shape of this rule was `weightGrams * reps` written out at
 * each of them.
 */
fun loadGrams(weightGrams: Long, bodyweightGrams: Long?, assistanceGrams: Long): Long =
    if (bodyweightGrams == null) {
        weightGrams
    } else {
        (bodyweightGrams + weightGrams - assistanceGrams).coerceAtLeast(0L)
    }

/** The largest rep count a set or a plan may state. */
const val MAX_REPS = 10_000

/**
 * What kind of set this was: a set of its own, or a *rung* of the group above it (ROADMAP N79).
 *
 * Warm-ups and rungs are excluded from records (P2.2, N79), and neither is rated on its own.
 */
enum class SetType(val label: String) {
    NORMAL("Working"),
    WARMUP("Warm-up"),

    /**
     * The heavy single the rest of the session is built around (ROADMAP N14).
     *
     * Added for *planned* sets and available to performed ones, because a plan that
     * says "top set" and a log that cannot is two vocabularies for one idea. Stored
     * by name like every other enum, so adding it touched no row already on disk.
     */
    TOP_SET("Top set"),

    /**
     * A set taken at a lighter load straight after the one above it (ROADMAP N14, N79).
     *
     * Its weight is not its own: it is the anchor's less a stored drop value, once per rung, so the
     * ladder moves when the anchor does (N79).
     */
    DROP("Drop"),

    /**
     * Sets repeated at the anchor's own weight after a short break (ROADMAP N79).
     *
     * The same shape as [DROP] — a member of the group above it rather than a set of its own — and the
     * one rule between them is the load: a cluster rung carries the anchor's weight itself, a drop rung
     * the anchor's less the run's drop value. Stored by name like every other enum, so adding it
     * touched no row already on disk.
     */
    CLUSTER("Cluster"),

    /**
     * The reps squeezed out after the working set, at that set's own load (ROADMAP N79).
     *
     * A third kind of rung and the same shape as [CLUSTER]: it carries no target of its own, its whole load
     * is the anchor's, and it moves when the anchor moves. The difference is what the set is for — a cluster
     * repeats the anchor as written, a partial-reps set is the extra reps after it — and the session is
     * where its count is stated. It is work that is neither judged nor recorded: volume counts it, the
     * progression rule never does (N79, N237).
     */
    PARTIAL("Partial reps"),
    FAILURE("To failure"),

    /**
     * A load that was tried and not completed (ROADMAP N329).
     *
     * A 1RM test can end in a failed attempt, and that attempt is a fact the history should keep: the
     * load tried, no completed rep, and the comment the lifter wrote. It is **not work** and **not rated** —
     * it did not complete a plan set and must not become a record, a volume figure or a 1RM estimate — but
     * it is a row the exercise's history shows. Its reps are fixed at zero; a produced rep belongs to the
     * set that produced it.
     */
    FAILED_ATTEMPT("Failed attempt"),
    ;

    /**
     * Whether this role is a member of a group rather than a set of its own (ROADMAP N79).
     *
     * A rung hangs off the set before it: it carries no target of its own, the group is judged on its
     * first set, and its weight is derived rather than written down — a value off the anchor for a drop,
     * the anchor's whole load for a cluster or a partial-reps set.
     */
    val isRung: Boolean get() = this == DROP || this == CLUSTER || this == PARTIAL

    /**
     * Whether this rung repeats the anchor's whole load rather than taking a value off it (N79).
     *
     * A cluster and a partial-reps set are the same load as the working set above; a drop is that load
     * less the run's value. Read where a rung's load is derived and where the write boundary asks whether
     * it needs a value, so the two questions cannot drift.
     */
    val repeatsTheAnchorLoad: Boolean get() = this == CLUSTER || this == PARTIAL

    /**
     * Whether this role can be logged on a movement that records a **hold** rather than reps (N220, N329).
     *
     * A held set states seconds and no reps, so a role whose meaning is its rep count cannot be stated
     * there: a failed attempt records zero completed reps by definition, and a partial-reps set is the
     * extra reps after the working set. Every other role is a load or a place in the plan, which a hold
     * can still have. The editors ask this before offering a role, and the write boundary asks it again
     * of a row that states a hold, because a plan or a file can name one the picker would not.
     */
    val suitsAHold: Boolean get() = this != FAILED_ATTEMPT && this != PARTIAL

    /**
     * The role a movement can record, or the working set it falls back to (N79, N220, N329).
     *
     * A held movement records seconds and no reps, so a rep-stated role cannot be stated there. The
     * session's prefill, the plan editor's role picker and the plan editor's *Add set* copy all read this,
     * so a picker, a plan or a copy cannot arm a shape the write boundary refuses. A counted movement
     * keeps the role it was given.
     */
    fun armedFor(timed: Boolean): SetType = if (timed && !suitsAHold) NORMAL else this

    /**
     * Whether this role stands as a performance of its own: rated, and able to be a record (N67, N79).
     *
     * A warm-up does not, because it is preparation rather than work — an RPE beside it measures
     * nothing the plan asked for. A rung does not either, and for a different reason: it **is** work,
     * but it is not rated or recorded on its own, because the group is one effort and its first set is
     * what the app reads. The rule lives on the role so the write boundary, the editors, the rows and
     * the record scan all read the same one, rather than each deciding for itself.
     */
    val recordsEffort: Boolean get() = !isRung && this != WARMUP && this != FAILED_ATTEMPT

    /**
     * Whether this role is the plan's work rather than its preparation (ROADMAP N112).
     *
     * A warm-up is preparation, so it takes no set number and counts neither towards the plan's
     * remainder nor against it: five warm-ups and three working sets is a plan of **three**, numbered
     * 1, 2, 3. A **rung is work** — it keeps its number and its place in the count — even though it is
     * not rated on its own. That is what separates this from [recordsEffort]: that one asks what may be
     * recorded, this one asks what the plan asked for.
     */
    val isWork: Boolean get() = this != WARMUP && this != FAILED_ATTEMPT

    /**
     * Whether this role keeps a place in the plan's order (N329, N347).
     *
     * Every role does except a **failed attempt**: it is a row in the session, but it did not perform
     * the next prescribed set, so the "what comes next" index and the last-time read step over it. A
     * warm-up is the opposite case and the reason this cannot be [isWork]: a plan prescribes warm-ups
     * too, so they hold their place in the order even though they are not work.
     */
    val occupiesAPlanPlace: Boolean get() = this != FAILED_ATTEMPT
}

/**
 * What this exercise looked like the last time it was trained.
 *
 * Used to prefill a new set (P1.3): the single most useful thing the app can put
 * on screen mid-workout is "last time you did 60 kg × 8". Empty means this
 * exercise has no completed history yet.
 */
data class PreviousPerformance(
    val sets: List<SetEntry>,
    /**
     * When that session started, or null when there is none (ROADMAP N233).
     *
     * Carried because the same read answers two questions: the workout prefill asks what to put in the
     * fields, and the exercise's own screen asks when the lift was last trained. Asking twice would be two
     * reads that could disagree about which session "last" means.
     */
    val sessionStartedAt: Instant? = null,
)
