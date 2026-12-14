package com.example.androidapp.domain.model

import com.example.androidapp.domain.Load

/**
 * Where a rung sits in its group (ROADMAP N79).
 *
 * A *rung* is a drop, cluster or partial-reps set, and it hangs off the set above it. The plan stores no
 * link between the two, so the run is read from what is already there: it is **contiguous**, its members
 * share a role, and its anchor is the nearest set above it that stands on its own. That is why this
 * is a lookup rather than a column.
 */
data class RungRun(
    /** The set this run hangs off: the one that carries the group's target and its rating. */
    val anchorIndex: Int,
    /** This rung's place in the run, 1-based — the *k* of `anchor − k × value`. */
    val rung: Int,
    /**
     * The value the run takes off the anchor per rung, in grams, or null.
     *
     * Held by the run's **first rung** and inherited by the rest, so a later rung carrying null is
     * still part of the run and takes the same value. Null on the first rung means the run names no
     * value, which is how a cluster or partial-reps run reads — and how a drop run written before N79
     * reads.
     */
    val dropValueGrams: Long?,
)

/**
 * The run the set at [index] belongs to, or null when it is not a rung (ROADMAP N79).
 *
 * [index] is a position in **stored order**, which is the order the plan reads and writes its sets in.
 * The anchor has to be a set that stands on its own — a working set, a top set or a failure set, never
 * a warm-up and never another kind of rung — so a run that begins with nothing above it, or above
 * another kind of rung, has no anchor and reads as carrying no derived weight rather than failing.
 */
fun List<TemplateSet>.runAt(index: Int): RungRun? {
    val role = getOrNull(index)?.role?.takeIf { it.isRung }
    val start = if (role == null) index else runStart(index, role)

    return if (role != null && isAnchoredAt(index, role)) {
        RungRun(
            anchorIndex = start - 1,
            rung = index - start + 1,
            dropValueGrams = this[start].dropValueGrams,
        )
    } else {
        null
    }
}

/**
 * Whether a set at [index] carrying [role] would have an anchor (ROADMAP N79, B64).
 *
 * The question a picker asks before it offers a rung, answered by the rule [runAt] holds: a run is
 * contiguous and its rows share a role, so the anchor is the set above the run's **first** row, and
 * that set has to stand on its own. [index] may be a position a row *would* take rather than one it
 * holds, which is what lets a dialog ask about the set it is about to add — and why this is a lookup
 * over the plan rather than a property of a row.
 */
fun List<TemplateSet>.isAnchoredAt(index: Int, role: SetType): Boolean =
    !role.isRung || getOrNull(runStart(index, role) - 1)?.role?.recordsEffort == true

/** The first row of the contiguous same-role run that ends at [index]. */
private fun List<TemplateSet>.runStart(index: Int, role: SetType): Int {
    var start = index
    while (start > 0 && this[start - 1].role == role) start--
    return start
}

/**
 * The load one rung carries, given what its anchor loaded (ROADMAP N79).
 *
 * A cluster or partial-reps rung repeats the anchor's load **exactly**, assistance included — it is the
 * same load, so there is nothing to guard. A drop rung is the anchor's added weight less the run's value
 * per rung, which means it only exists where the anchor *has* added weight: `null` comes back for an
 * assisted or bodyweight anchor (there is no 20 kg to take off), for a run that names no value, and for a
 * rung whose ladder has run out. Null is the safe answer rather than a guess — the caller falls back to
 * whatever the set itself carries, so a legacy row or an imported file reads rather than becomes an
 * assisted set with a negative weight.
 */
fun rungLoad(anchor: Load, role: SetType, run: RungRun): Load? = when {
    !role.isRung -> null

    role.repeatsTheAnchorLoad -> anchor

    else -> {
        val added = anchor.weightGrams.takeIf { it > 0L && anchor.assistanceGrams == 0L } ?: return null
        val value = run.dropValueGrams?.takeIf { it > 0L } ?: return null
        (added - value * run.rung).takeIf { it > 0L }?.let { Load(weightGrams = it, assistanceGrams = 0L) }
    }
}

/**
 * What the rung at [index] loads, or null when it is not a rung or nothing can be derived (N79).
 *
 * [anchorLoad] is what the anchor carries — the session passes what it **actually did**, because a drop
 * is taken off the bar in front of you, and the plan passes nothing, which reads the anchor's own
 * target. Null is the same answer as [rungLoad] gives: an anchor with no added weight, a run naming no
 * value, or a ladder that has run out.
 *
 * **The whole load comes back, not its weight half** (B153). A cluster rung repeats the anchor *exactly*,
 * assistance included, so a caller handed only `weightGrams` reads a machine-assisted anchor (weight 0,
 * assistance 20 kg) as a stated 0 kg — and the assistance, which is the entire load, is discarded on the
 * way. A drop rung is unaffected: its ladder only exists on an anchor with added weight.
 */
fun List<TemplateSet>.rungLoadAt(index: Int, anchorLoad: Load? = null): Load? {
    val run = runAt(index) ?: return null
    val anchor = getOrNull(run.anchorIndex)
    val load = anchorLoad
        ?: anchor?.let { Load(it.targetWeightGrams ?: 0L, it.targetAssistanceGrams ?: 0L) }
    return load?.let { rungLoad(it, this[index].role, run) }
}

/**
 * What the rung at [index] loads in added weight, or null when it is not a rung or nothing can be derived.
 *
 * The weight half of [rungLoadAt], for the readers whose subject is the added weight alone — the plan row's
 * "60 kg" beside the run's value.
 */
fun List<TemplateSet>.rungWeightAt(index: Int, anchorLoad: Load? = null): Long? =
    rungLoadAt(index, anchorLoad)?.weightGrams

/**
 * Whether the set at [index] is followed by another rung of its own run (ROADMAP N79).
 *
 * The rest belongs to the group rather than to each set, so it waits for the run to close: an anchor
 * whose next row is its first rung has not finished the group, and each rung but the last has one after
 * it. A set with no run after it — the ordinary case — carries on to nothing and rests as it always has.
 */
fun List<TemplateSet>.continuesItsRunAt(index: Int): Boolean {
    val mine = getOrNull(index)
    val next = getOrNull(index + 1)
    return when {
        mine == null || next == null -> false
        mine.role.isRung -> next.role == mine.role
        else -> next.role.isRung && runAt(index + 1)?.anchorIndex == index
    }
}

/**
 * The places in the plan whose run carries on into the next planned row (ROADMAP N79, B257).
 *
 * A **place**, not the row's stored `setIndex`: the caller asks whether the run carries on after the
 * sets logged so far, which is a position, and a plan imported from a document that numbered its rows
 * from one stored its first row as 1 — so the stored index answered "carry on" one set too late and the
 * rest wait landed between the wrong pair. Places are identical to the stored numbers for every plan
 * this app authored, which is why the answer is unchanged there.
 *
 * Precomputed where the plan is in hand, because the rest is decided while a set is being logged and
 * that path has the row rather than the plan.
 */
fun List<TemplateSet>.runContinuesAfter(): Set<Int> {
    // The adjacency is read on the ordered list, not on whatever order the rows arrived in: a plan is
    // its order (B72), and `continuesItsRunAt` looks at the row above and below.
    val ordered = sortedBy { it.setIndex }
    return ordered.indices.filter { ordered.continuesItsRunAt(it) }.toSet()
}

/**
 * The run a pending set belongs to, as the header states it (ROADMAP N401).
 *
 * The whole remaining ladder rather than the one rung the fields state: a rung's load is the anchor's less
 * the run's value per rung, so the rest of the run is knowable the moment the anchor's is — which is exactly
 * when the first rung's turn comes.
 */
data class RungPreview(
    val role: SetType,
    /** Every rung still to write, in order: the pending one first. */
    val loads: List<Load?>,
    /**
     * What the run hangs off, or null when its load is not known yet.
     *
     * Null is "nothing has been lifted above this run in the session", which is the one case the screen
     * states as a shape rather than a number — the plan's own target for an anchor nobody has logged is a
     * number the app would have to withdraw the moment the anchor was.
     */
    val anchor: Load?,
)

/**
 * The run the set at [index] belongs to, or null when it is not a rung (ROADMAP N401).
 *
 * [anchorLoad] is what the anchor **actually** lifted this session — the same value the fields are
 * prefilled from, so the preview and the next set's number cannot disagree. A rung whose load cannot be
 * derived (an assisted or bodyweight anchor, or a run naming no value) carries null in [RungPreview.loads],
 * which the screen states as the shape rather than a number, the same fallback the field makes.
 */
fun List<TemplateSet>.rungPreviewAt(index: Int, anchorLoad: Load? = null): RungPreview? {
    val role = getOrNull(index)?.role ?: return null
    // The run is contiguous and its members share a role (N79), so what is left of it is the places from
    // here down that still hang off the same anchor.
    val remaining = if (runAt(index) == null) {
        emptyList()
    } else {
        (index until size).takeWhile { at -> getOrNull(at)?.role == role && isAnchoredAt(at, role) }
    }
    return remaining.takeIf { it.isNotEmpty() }?.let { rungs ->
        RungPreview(
            role = role,
            loads = rungs.map { at -> anchorLoad?.let { rungLoadAt(at, it) } },
            anchor = anchorLoad,
        )
    }
}

/**
 * The run that starts after the set at [index], or null when the next place is not a rung of a run this
 * set anchors (ROADMAP N407).
 *
 * The anchor is the last moment a lifter can decide for the run — its rungs follow it with no rest (N79) —
 * so the header states the run while the anchor is pending too, with the preview the first rung will read.
 * **No loads yet**: nothing has been lifted above the run, and the plan's own target for an anchor nobody
 * has logged is the projection `rungPreviewAt` refuses (N401). The list is the plan's order, as there.
 */
fun List<TemplateSet>.rungPreviewAfter(index: Int): RungPreview? =
    if (getOrNull(index)?.role?.recordsEffort == true) rungPreviewAt(index + 1) else null
