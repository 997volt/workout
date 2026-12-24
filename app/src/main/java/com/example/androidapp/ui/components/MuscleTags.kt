package com.example.androidapp.ui.components

internal object MuscleTags {
    const val FIELD = "exercise_edit_muscle"

    fun option(muscle: String) = "exercise_edit_muscle_$muscle"

    /**
     * The movement's own secondary muscles (ROADMAP N403).
     *
     * Its own tags rather than the primary field's: both are on screen at once, so a tag that named the
     * muscle but not the field would make `onNodeWithTag` ambiguous about which control it means.
     */
    const val SECONDARY_FIELD = "exercise_edit_secondary_muscles"

    /**
     * The primary field's *inherited* answer (N414).
     *
     * Its label names the family's resolved muscle, so the option is addressed by tag rather than by that
     * changing label.
     */
    const val PRIMARY_INHERIT = "exercise_edit_muscle_inherit"

    /** The leading *not stated* chip, which is the whole list's inherit answer rather than one muscle. */
    const val SECONDARY_INHERIT = "exercise_edit_secondary_inherit"

    fun secondaryOption(muscle: String) = "exercise_edit_secondary_$muscle"
}
