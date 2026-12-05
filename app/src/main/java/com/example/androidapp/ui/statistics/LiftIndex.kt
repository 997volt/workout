package com.example.androidapp.ui.statistics

import com.example.androidapp.domain.model.Exercise
import java.time.Instant

/**
 * One row of the lift picker's index (ROADMAP N394).
 *
 * [family] is the **category's name**, not its id: it is what the row says under the lift's name when a search
 * found it by family, and what a query is matched against. Null when the movement is filed under nothing.
 */
data class LiftOption(
    val exercise: Exercise,
    val family: String? = null,
    /** When this lift was last trained, or null when it never was (N230). */
    val trainedAt: Instant? = null,
)

/**
 * The lift picker as an index rather than a menu over the library (ROADMAP N394).
 *
 * A real library is a hundred movements, and the chosen control listed every one of them in name order, so
 * this morning's lift sat wherever its name fell. The index ranks what is about to be chosen rather than
 * sorting the whole library:
 *
 * - [current] first — the lift on screen is pinned, whatever its history says, so changing away from it is a
 *   choice beside what is already chosen rather than a scroll to find it;
 * - [trained] next, the movements the library's own last-trained map knows about, newest first;
 * - [rest] last, alphabetically, behind the dialog's *All movements* disclosure.
 *
 * The three lists do not overlap: a lift appears once, in [current] if it is the chosen one, else in the one
 * list its history puts it in.
 */
data class LiftIndex(
    val current: LiftOption? = null,
    val trained: List<LiftOption> = emptyList(),
    val rest: List<LiftOption> = emptyList(),
) {
    /** Every row the index offers, in the order it ranks them: current, trained, then the rest. */
    val all: List<LiftOption> get() = listOfNotNull(current) + trained + rest

    /**
     * The rows a query keeps, in the index's own order.
     *
     * The query reaches the **whole** library whatever the disclosure shows (N394), and matches either the
     * lift's name or its family's — "bench" finds a paused press filed under *Bench Press* even when the
     * movement's own name does not say the word. A blank query keeps every row, which is what the
     * browsing lists read.
     */
    fun matching(query: String): List<LiftOption> {
        val needle = query.trim()
        if (needle.isEmpty()) return all
        return all.filter { option ->
            option.exercise.name.contains(needle, ignoreCase = true) ||
                option.family?.contains(needle, ignoreCase = true) == true
        }
    }
}

/**
 * Builds the picker's index from the lifts the chosen metric offers and the history behind them (N394).
 *
 * [lifts] is already narrowed by the ViewModel's head rule (N97, B98): a category is offered only where the
 * metric reads a family, and this function does not re-decide that. [library] is the **whole** library,
 * needed only to name a movement's family: the category a movement is filed under is dropped from [lifts]
 * where the metric reads one id, and its name is still what the row and the search use.
 *
 * [lastTrained] is the map `ExerciseRepository.observeLastTrained` already provides, and a **failed** read
 * arrives here as an empty map — the caller's decision (B460's opposite: the picker keeps every alphabetical
 * row rather than emptying because a convenience read failed). The chosen lift is pinned even when it has no
 * history, and an id [lifts] does not offer pins nothing: a category the metric can no longer read is not
 * left selected behind a picker that hides it.
 */
internal fun liftIndex(
    lifts: List<Exercise>,
    library: List<Exercise>,
    lastTrained: Map<String, Instant>,
    selectedId: String?,
): LiftIndex {
    val families = library.associate { it.id to it.name }
    val options = lifts.map { lift ->
        LiftOption(
            exercise = lift,
            family = lift.parentId?.let(families::get),
            trainedAt = lastTrained[lift.id],
        )
    }
    val current = options.firstOrNull { it.exercise.id == selectedId }
    val others = options.filterNot { it.exercise.id == selectedId }
    val trained = others.filter { it.trainedAt != null }
        .sortedWith(compareByDescending<LiftOption> { it.trainedAt }.thenBy { it.exercise.name })
    val rest = others.filter { it.trainedAt == null }.sortedBy { it.exercise.name }
    return LiftIndex(current = current, trained = trained, rest = rest)
}
