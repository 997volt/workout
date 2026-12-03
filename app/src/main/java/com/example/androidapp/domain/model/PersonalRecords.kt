package com.example.androidapp.domain.model

import com.example.androidapp.domain.WeightUnit

/**
 * One performed set, reduced to what the record rule asks (ROADMAP N23).
 *
 * The comparison this type used to feed was deleted with the finish review (N305); records were its second
 * reader, and this is the shape they need: the role, the load, and the reps or the hold.
 */
data class PerformedSetSpec(
    val role: SetType,
    val weightGrams: Long,
    val assistanceGrams: Long = 0,
    val reps: Int,
    /** How long the set was held, or null for a counted set (ROADMAP N220, B243). */
    val durationSeconds: Int? = null,
)

/**
 * The best lift at each rep count (ROADMAP N23).
 *
 * A "rep max" is the honest shape of a record for this app: one number per rep count, so
 * "100 kg × 5" is beaten only by more weight at five reps, not by twelve reps at 90 kg. That
 * is why records are per rep count rather than one best-ever line — and why they are only
 * correct now: warm-up sets became excludable with N14's roles, so a 60 kg warm-up can no
 * longer be mistaken for the work.
 */
data class PersonalRecords(
    /** Heaviest working set at each rep count. */
    val bestByReps: Map<Int, Long> = emptyMap(),
    /**
     * The longest hold, in seconds, or null when this movement has never been held (ROADMAP N233).
     *
     * A hold has no rep count to be the best at, so the record a timed movement has is time: a 45-second
     * carry beaten by a minute is the same sentence a heavier five reps is for a counted movement, and a
     * record list that left holds out would say a lifter who trains carries has never done anything.
     */
    val longestHoldSeconds: Int? = null,
) {
    /** The weight to beat at [reps], or null when nothing has been recorded there. */
    fun bestAt(reps: Int): Long? = bestByReps[reps]

    /**
     * True when this set is a record.
     *
     * Strictly heavier: matching the best is not beating it, and an app that celebrates a
     * repeat devalues the word. A bodyweight or assisted set has no weight to compare, and
     * says nothing either way rather than claiming a record on its assistance.
     *
     * **[role] is a parameter rather than an assumption**, because a warm-up is not a record
     * however heavy it is (ROADMAP B17). Every caller used to leave it out, so the one set
     * path that mattered — the set being logged — was never checked, and a 120 kg warm-up could
     * raise a personal best that the file's own doc said could no longer happen. A **rung** is
     * excluded by the same rule (N79): the record belongs to the set the group hangs off, the one
     * that carries its rating.
     */
    fun isRecord(reps: Int, weightGrams: Long, role: SetType): Boolean =
        role.recordsEffort &&
            reps > 0 &&
            weightGrams > 0L &&
            (bestAt(reps)?.let { weightGrams > it } ?: true)

    /**
     * True when a best at **more reps** is at least as heavy as this set (ROADMAP N374).
     *
     * A record is per rep count, so 100 kg × 4 is a new best at four even when 100 kg × 5 stands. The
     * five-rep set is the stronger performance and already speaks for that weight, so the four-rep best is
     * not worth announcing — it is still recorded, because records derive from the sets and this is only the
     * banner's rule. A *heavier* set at fewer reps is not dominated: 105 kg × 4 beats 100 kg × 5.
     */
    fun dominatedAt(reps: Int, weightGrams: Long): Boolean =
        bestByReps.any { (atReps, best) -> atReps > reps && best >= weightGrams }

    val isEmpty: Boolean get() = bestByReps.isEmpty() && longestHoldSeconds == null

    /**
     * These records and [later] ones together, keeping the heavier at each rep count.
     *
     * Needed because a set is judged against history *and* against what this session has
     * already logged: without the second half, every set after the first would beat the same
     * record and the app would announce a personal best on each of them.
     */
    fun mergedWith(later: PersonalRecords): PersonalRecords = PersonalRecords(
        bestByReps = (bestByReps.keys + later.bestByReps.keys).associateWith { reps ->
            maxOf(bestByReps[reps] ?: 0L, later.bestByReps[reps] ?: 0L)
        },
        longestHoldSeconds = listOfNotNull(longestHoldSeconds, later.longestHoldSeconds).maxOrNull(),
    )

    companion object {
        /**
         * Records from performed sets.
         *
         * Warm-ups are excluded, as they are everywhere else a target is measured (N17, N20,
         * N22), and so are **rungs** — a drop, cluster or partial-reps set is work the group did, not
         * a performance of its own (N79) — while a set with no added weight is not a record at any
         * rep count.
         */
        fun from(sets: List<PerformedSetSpec>): PersonalRecords = PersonalRecords(
            bestByReps = sets
                .filter { it.role.recordsEffort && it.reps > 0 && it.weightGrams > 0L }
                .groupBy { it.reps }
                .mapValues { (_, atReps) -> atReps.maxOf { it.weightGrams } },
            // A hold is measured in time rather than kilos, so it is recorded whether or not the movement
            // adds weight — a bodyweight carry still has a longest one (N233).
            longestHoldSeconds = sets
                .filter { it.role.recordsEffort }
                .mapNotNull { it.durationSeconds }
                .filter { it > 0 }
                .maxOrNull(),
        )
    }
}

/**
 * A record, the moment it happens (ROADMAP N23).
 *
 * The app has the numbers to say "that is the best five reps you have ever done" the second
 * it is true, and a record noticed a week later in a list is a record nobody feels.
 */
data class PersonalRecordMoment(
    val exerciseName: String,
    val reps: Int,
    val weightGrams: Long,
    /** What it beat, or null when nothing had been recorded at this rep count. */
    val previousBestGrams: Long?,
    /** The unit this exercise is read in, or null to follow the app setting (ROADMAP N64). */
    val weightUnit: WeightUnit? = null,
)
