package com.example.androidapp.ui.components

internal object HomeCardTags {
    /**
     * Today's card's *Start* (ROADMAP N16).
     *
     * The card's own name is tagged by [planPreview], which is the separate gesture: looking and
     * starting stopped being the same thing (N55, N127), so a test says which one it means.
     */
    fun startPlan(id: String) = "home_start_plan_$id"

    /**
     * The field that opens what a card has planned, without starting it (ROADMAP N55, N127).
     *
     * Per card, because a day can carry slots from more than one program (P3.12) and two cards can
     * name the same workout.
     */
    fun planPreview(id: String) = "home_plan_preview_$id"

    /**
     * The catch-up card's two answers (ROADMAP N399): starting the missed day, or letting it go.
     *
     * Per card like [startPlan], because the card is one of the week's occurrences rather than a fixture of
     * the screen — and separate from [startPlan] because the two starts differ in exactly the way that
     * matters: one is the answer the gate would otherwise ask for.
     */
    fun startCatchUp(id: String) = "home_start_catch_up_$id"

    fun skipCatchUp(id: String) = "home_skip_catch_up_$id"

    /** The line under the card counting the week's other misses (ROADMAP N399). */
    const val CATCH_UP_MORE = "home_catch_up_more"

    /** What is planned, opened from a card (ROADMAP N55). */
    const val PLANNED_WORKOUT = "home_planned_workout"
    const val PLANNED_WORKOUT_TITLE = "home_planned_workout_title"
    const val PLANNED_WORKOUT_EMPTY = "home_planned_workout_empty"
    const val PLANNED_WORKOUT_CLOSE = "home_planned_workout_close"
}
