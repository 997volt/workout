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
    // What each place actually lifted, where it was logged: a rung hangs off the set above it, and that
    // set's bar is the number the ladder moves with (N79).
    val lifted = loggedSets
        .filter { it.setType.occupiesAPlanPlace }
        .map { Load(it.weightGrams, it.assistanceGrams) }
    // Numbered from the top of the plan rather than from the sheet's first row, so a sheet opened mid-plan
    // names the place the line above the fields would (N400).
    val places = runningPlaces(sets)

    return (nextIndex until sets.size).mapNotNull { index ->
        val set = sets[index]
        val anchor = sets.runAt(index)?.let { run -> lifted.getOrNull(run.anchorIndex) }
        val target = if (sets.runAt(index) != null && anchor == null) {
            // A rung with nothing lifted above it yet. `plannedTargetFor` would fall back to the plan's own
            // target for the anchor, which is the projection this sheet refuses: the row states the shape.
            PlannedTarget(reps = null, weightGrams = null, role = set.role)
        } else {
            plannedTargetFor(planned = planned, nextIndex = index, anchorLoad = anchor)
                ?: return@mapNotNull null
        }
        PlanSheetRow(
            place = places[index],
            position = index + 1,
            role = set.role,
            target = target,
        )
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
