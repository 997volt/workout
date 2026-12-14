package com.example.androidapp.ui.workout

import com.example.androidapp.domain.Load
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.example.androidapp.domain.model.runAt

/**
 * One place of the plan as the read-only sheet states it (ROADMAP N402).
 *
 * [place] is the plan's own numbering of the sets that stand on their own (N112), which is the series the
 * notice above the fields already speaks in (N400) — so the sheet and the line name the same set the same
 * number. A **warm-up takes no number**, exactly as it takes none there and in the plan editor, so its
 * [place] is null and the row states its role instead.
 *
 * [position] is the row's 1-based place in the plan's own order, warm-ups included. It is what the sheet's
 * test tag names, because it identifies a row whether or not that row carries a number.
 */
data class PlanSheetRow(
    val place: Int?,
    val position: Int,
    val role: SetType,
    /** What the fields would prefill for this place, or a rung's absent load where it cannot be derived. */
    val target: PlannedTarget,
)

/**
 * The places still to come, in the plan's order, as the sheet states them (ROADMAP N402).
 *
 * Built where the plan and the logged sets are both in hand, from the **same [plannedTargetFor]** the next
 * set's fields read, so the sheet cannot promise a number the fields then contradict. A rung's load comes
 * from its own anchor's bar where that anchor has been lifted, and is absent otherwise: the plan's target
 * for an anchor nobody has trained is a projection the app would have to withdraw, so the row states the
 * shape instead (N79).
 *
 * A logged place is left out rather than dimmed. The sheet is what is left; the sets already written are on
 * the screen behind it, and a list of them would be the one thing the sheet is not for.
 */
internal fun planSheetRows(
    planned: TemplateExercise?,
    loggedSets: List<SetRow>,
    nextIndex: Int,
): List<PlanSheetRow> {
    // The plan's order, stated once, the way `plannedTargetFor` states it: a rung's ladder is read by
    // adjacency, so the ordered list is the one every read below uses.
    val sets = planned?.sets.orEmpty().sortedBy { it.setIndex }
    if (sets.isEmpty()) return emptyList()
    // Numbered from the top of the plan rather than from the sheet's first row, so a sheet opened mid-plan
    // names the place the line above the fields would (N400).
    val places = runningPlaces(sets)

    val rows = PlanRows(planned, sets, liftedLoads(loggedSets), places)

    return (nextIndex until sets.size).mapNotNull { index -> rows.rowAt(index, planAnchorLoad = false) }
}

/**
 * The place **after the pending one**, as the header's *Next* line states it (ROADMAP N407).
 *
 * The sheet's own row, with one difference: a rung whose anchor has not been lifted yet states the plan's
 * target for that anchor, because the line names the plan's next set — the number the plan editor prints —
 * while the sheet keeps its N402 reading of the session's bar. Null when the plan names no place after the
 * pending one.
 */
internal fun planNextRow(
    planned: TemplateExercise?,
    loggedSets: List<SetRow>,
    nextIndex: Int,
): PlanSheetRow? {
    val sets = planned?.sets.orEmpty().sortedBy { it.setIndex }
    if (sets.isEmpty()) return null
    val rows = PlanRows(planned, sets, liftedLoads(loggedSets), runningPlaces(sets))

    return rows.rowAt(nextIndex + 1, planAnchorLoad = true)
}

/** What each place actually lifted, where it was logged: a rung's ladder moves with its anchor's bar (N79). */
private fun liftedLoads(loggedSets: List<SetRow>): List<Load> = loggedSets
    .filter { it.setType.occupiesAPlanPlace }
    .map { Load(it.weightGrams, it.assistanceGrams) }

/** The plan's sets with what their anchors lifted, so a row reads by place without recomputing either. */
private class PlanRows(
    private val planned: TemplateExercise?,
    private val sets: List<TemplateSet>,
    private val lifted: List<Load>,
    private val places: List<Int?>,
) {
    /**
     * The row at [index], or null where the plan has nothing to say about that place.
     *
     * [planAnchorLoad] is the one difference between the sheet and the next line: a rung above an unlifted
     * anchor takes the plan's target for that anchor where the sheet states the shape (N407).
     */
    fun rowAt(index: Int, planAnchorLoad: Boolean): PlanSheetRow? {
        val set = sets.getOrNull(index) ?: return null
        val run = sets.runAt(index)
        val anchor = run?.let { rung ->
            lifted.getOrNull(rung.anchorIndex)
                ?: if (planAnchorLoad) sets.planLoadAt(rung.anchorIndex) else null
        }
        val target = if (run != null && anchor == null) {
            PlannedTarget(reps = null, weightGrams = null, role = set.role)
        } else {
            plannedTargetFor(planned = planned, nextIndex = index, anchorLoad = anchor)
        }
        return target?.let {
            PlanSheetRow(place = places.getOrNull(index), position = index + 1, role = set.role, target = it)
        }
    }
}

/**
 * The load the plan names for the set at [index], or null when it names neither half (ROADMAP N407).
 *
 * Null is *unstated*, not zero: a plan naming no weight has no number a rung can take a value off, and a
 * cluster above it has nothing to repeat. A stated `0` is a real answer (a bodyweight target), which is why
 * the two halves are tested for absence rather than for value.
 */
private fun List<TemplateSet>.planLoadAt(index: Int): Load? {
    val set = getOrNull(index) ?: return null
    return if (set.targetWeightGrams == null && set.targetAssistanceGrams == null) {
        null
    } else {
        Load(set.targetWeightGrams ?: 0L, set.targetAssistanceGrams ?: 0L)
    }
}

/**
 * The number each of the plan's rows states, in the plan's order (N112, N400).
 *
 * A **warm-up takes no number**: it is preparation, and the three lists that number sets already agree on
 * that. So a working set's number is the count of the sets that stand on their own down to it, and a rung
 * keeps its number despite not being rated on its own (N79) — the same rule the notice above the fields
 * reads off `workingSetsLogged` and `plannedSetCount`.
 */
private fun runningPlaces(sets: List<TemplateSet>): List<Int?> {
    var numbered = 0
    return sets.map { set -> if (set.role.isWork) ++numbered else null }
}
