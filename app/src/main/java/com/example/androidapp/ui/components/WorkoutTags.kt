package com.example.androidapp.ui.components

import com.example.androidapp.domain.model.Activity

/**
 * Tags for the live workout: logging a set, its row and menu, finishing an exercise, rating it, and
 * the readiness note its header carries.
 */
internal interface WorkoutTags {
    val SET_WEIGHT_FIELD: String get() = "set_weight_field"

    val SET_REPS_FIELD: String get() = "set_reps_field"

    /** The hold this set was logged at, which replaces reps on a timed movement (ROADMAP N220). */
    val SET_DURATION_FIELD: String get() = "set_duration_field"

    val SET_INCREASE_DURATION: String get() = "set_increase_duration"

    val SET_DECREASE_DURATION: String get() = "set_decrease_duration"

    /** RPE and the set comment (ROADMAP N6). The RPE is a stepper; the logging path always states a
     *  number, and the edit path shows "Not recorded" for a set that gave none (N59). */
    val SET_RPE_FIELD: String get() = "set_rpe_field"

    val SET_DECREASE_RPE: String get() = "set_decrease_rpe"

    val SET_INCREASE_RPE: String get() = "set_increase_rpe"

    val SET_NOTE_FIELD: String get() = "set_note_field"

    /** A logged set, tappable to edit it. */
    val SET_ROW: String get() = "set_row"

    /** The role a performed set was (ROADMAP N14). */
    val SET_ROLE: String get() = "set_role"

    fun setRole(role: String) = "set_role_$role"

    /** The control that arms the next log, or — with a role — one of its options (N19). */
    fun exercisePendingRole(id: String, role: String? = null) =
        if (role == null) "exercise_pending_role_$id" else "exercise_pending_role_${id}_$role"

    val SET_SAVE: String get() = "set_save"

    val SET_CANCEL: String get() = "set_cancel"

    val SET_INCREASE_WEIGHT: String get() = "set_increase_weight"

    val SET_DECREASE_WEIGHT: String get() = "set_decrease_weight"

    val SET_INCREASE_REPS: String get() = "set_increase_reps"

    val SET_DECREASE_REPS: String get() = "set_decrease_reps"

    /**
     * The correction dialog's own fields (ROADMAP N59).
     *
     * A tag addresses **one** control, and the dialog states a set that exists while the workout
     * screen's own fields state the next one. Both are composed while the dialog is open — it is a
     * window over the screen, not a replacement — so sharing the tags above made each match two
     * nodes. These are the edit path's half; the constants above are the logging path's.
     */
    val SET_EDIT_WEIGHT_FIELD: String get() = "set_edit_weight_field"

    val SET_EDIT_INCREASE_WEIGHT: String get() = "set_edit_increase_weight"

    val SET_EDIT_DECREASE_WEIGHT: String get() = "set_edit_decrease_weight"

    val SET_EDIT_REPS_FIELD: String get() = "set_edit_reps_field"

    /** The correction dialog's hold field (ROADMAP N220). */
    val SET_EDIT_DURATION_FIELD: String get() = "set_edit_duration_field"

    val SET_EDIT_INCREASE_DURATION: String get() = "set_edit_increase_duration"

    val SET_EDIT_DECREASE_DURATION: String get() = "set_edit_decrease_duration"

    val SET_EDIT_INCREASE_REPS: String get() = "set_edit_increase_reps"

    val SET_EDIT_DECREASE_REPS: String get() = "set_edit_decrease_reps"

    val SET_EDIT_RPE_FIELD: String get() = "set_edit_rpe_field"

    val SET_EDIT_INCREASE_RPE: String get() = "set_edit_increase_rpe"

    val SET_EDIT_DECREASE_RPE: String get() = "set_edit_decrease_rpe"

    /**
     * Ending an exercise (ROADMAP N7). The two actions are mutually exclusive, so
     * a test can assert which state a row is in without matching on English.
     */
    val EXERCISE_DONE: String get() = "exercise_done"

    val EXERCISE_REOPEN: String get() = "exercise_reopen"

    val EXERCISE_FINISHED_LABEL: String get() = "exercise_finished_label"

    /** The workout's Finish action, and the comment prompt behind it (ROADMAP N11). */
    val ACTIVE_WORKOUT_FINISH: String get() = "active_workout_finish"

    val ACTIVE_WORKOUT_FINISH_REASON: String get() = "active_workout_finish_reason"

    /**
     * Leaving a workout, empty or not (ROADMAP N41, N87 amended): the overflow that holds the
     * destructive action, the action itself, and the prompt it asks before deleting anything.
     */
    val ACTIVE_WORKOUT_MENU: String get() = "active_workout_menu"

    val ACTIVE_WORKOUT_DISCARD: String get() = "active_workout_discard"

    val ACTIVE_WORKOUT_DISCARD_TEXT: String get() = "active_workout_discard_text"

    val ACTIVE_WORKOUT_DISCARD_PROGRAM: String get() = "active_workout_discard_program"

    val ACTIVE_WORKOUT_DISCARD_CONFIRM: String get() = "active_workout_discard_confirm"

    val ACTIVE_WORKOUT_DISCARD_CANCEL: String get() = "active_workout_discard_cancel"

    /** What an empty workout says, with the add button drawn under it (N82). */
    val ACTIVE_WORKOUT_EMPTY: String get() = "active_workout_empty"

    /** Adding a movement: the FAB over the list until N82, and the list's own last item since. */
    val ACTIVE_WORKOUT_ADD_EXERCISE: String get() = "active_workout_add_exercise"

    /**
     * The way into an activity, and the list of them (ROADMAP N141).
     *
     * The row is drawn only while the session is empty and is not already an activity, and one tag per
     * activity means a test names the one it picks rather than a position.
     */
    val ACTIVE_WORKOUT_ADD_ACTIVITY: String get() = "active_workout_add_activity"

    val ACTIVITY_PICKER: String get() = "activity_picker"

    val ACTIVE_WORKOUT_ACTIVITY: String get() = "active_workout_activity"

    val ACTIVE_WORKOUT_ACTIVITY_CLEAR: String get() = "active_workout_activity_clear"
    val ACTIVE_WORKOUT_ACTIVITY_DURATION: String get() = "active_workout_activity_duration"
    val ACTIVE_WORKOUT_ACTIVITY_DISTANCE: String get() = "active_workout_activity_distance"
    val ACTIVE_WORKOUT_ACTIVITY_SAVE: String get() = "active_workout_activity_save"

    fun activity(activity: Activity) = "activity_${activity.name.lowercase()}"

    /** Removing an exercise, and the confirmation it now asks for (ROADMAP B2). */
    val EXERCISE_REMOVE: String get() = "exercise_remove"

    val EXERCISE_REMOVE_CONFIRM: String get() = "exercise_remove_confirm"

    val EXERCISE_REMOVE_CANCEL: String get() = "exercise_remove_cancel"

    /**
     * One exercise's own overflow menu (ROADMAP N53), which is where [EXERCISE_REMOVE] and
     * [supersetToggle] now live: the rare actions moved rather than changed, so a test reaches them
     * through the menu the way a thumb does.
     */
    fun exerciseMenu(id: String) = "exercise_menu_$id"

    /**
     * The exercise's own block (ROADMAP N389).
     *
     * A note auto progression draws belongs to this block; naming it is how a test tells "inside the
     * exercise" from "somewhere on the screen", which is the whole of N389's placement rule.
     */
    fun exerciseSection(id: String) = "exercise_section_$id"

    /** The substitute-exercise entry on a session row (N291). */
    fun exerciseSubstitute(id: String) = "exercise_substitute_$id"

    /**
     * Moving one exercise in the session's own order (ROADMAP N54).
     *
     * One helper for both directions, the shape [templateMove] already uses, because up and down are
     * one idea and two names for a pair of entries is how they drift.
     */
    fun exerciseMove(id: String, up: Boolean) = "exercise_move_${if (up) "up" else "down"}_$id"

    /**
     * The template editor's *Replace exercise* entry (ROADMAP N378).
     *
     * Per row, like every tag in this menu: a plan lists several exercises and the entry addresses one.
     */
    fun templateReplace(id: String) = "template_replace_$id"

    /**
     * How an exercise felt (ROADMAP N8): the muscle-feel choices, the dialog's buttons, and the workout
     * detail's row that reaches it. The joint half moved into [Rating], because it is a picked list whose
     * controls are addressed by the joint they act on (ROADMAP N63).
     *
     * The feel is **one chip per level plus *None*** (N381): the absence is a choice the lifter makes, not
     * a value the app assumes, and [RATING_MUSCLE_NONE] is how a recorded feel is taken away again. The
     * levels are named by the enum, so a reordering cannot make a test tap the wrong word.
     */
    val RATING_MUSCLE_NONE: String get() = "rating_muscle_none"

    fun ratingMuscleLevel(level: String) = "rating_muscle_level_$level"

    val RATING_SAVE: String get() = "rating_save"

    val RATING_DISMISS: String get() = "rating_dismiss"

    val EXERCISE_RATING_ROW: String get() = "exercise_rating_row"

    /**
     * The readiness note (ROADMAP N4): the prompt/edit dialog and the header row
     * that reaches it after the prompt has been answered or skipped.
     */
    val READINESS_ROW: String get() = "readiness_row"

    val READINESS_NOTE: String get() = "readiness_note"

    val READINESS_SAVE: String get() = "readiness_save"

    val READINESS_DISMISS: String get() = "readiness_dismiss"

    /** The workout comment asked for on Finish (ROADMAP N11), and its row in history. */
    val WORKOUT_NOTE: String get() = "workout_note"

    val WORKOUT_NOTE_SAVE: String get() = "workout_note_save"

    /** A running session's own way into the exercise's screen (ROADMAP N234). */
    fun exerciseOpenExercise(id: String) = "exercise_open_exercise_$id"

    /** The why-line under the next set's fields (P3.17). */
    fun exerciseSuggestionReason(id: String) = "exercise_suggestion_reason_$id"

    /**
     * The run a pending rung belongs to, stated whole before its first rung (ROADMAP N401).
     *
     * Its own line rather than part of the reason line: the reason says where the numbers came from and this
     * says what the group asks, and one is read when the set is new while the other only exists on a rung.
     */
    fun exerciseRunPreview(id: String) = "exercise_run_preview_$id"

    /**
     * The place after the pending set, stated with its role and numbers (ROADMAP N407).
     *
     * Its own tag because a test has to tell the line about the following set from the place line naming
     * the pending one — both carry numbers now.
     */
    fun exerciseNextPlace(id: String) = "exercise_next_place_$id"

    /**
     * The exercise's *Plan* entry, and the read-only sheet behind it (ROADMAP N402).
     *
     * The entry sits in the exercise's own overflow, which N53 made the home of the rare actions — the
     * header is read constantly mid-session. The sheet's rows are tagged by **row**, not by the set's
     * number, because a warm-up states no number (N112) and still has to be addressable.
     */
    fun exercisePlan(id: String) = "exercise_plan_$id"

    fun exercisePlanRow(id: String, row: Int) = "exercise_plan_row_${id}_$row"

    val EXERCISE_PLAN_SHEET: String get() = "exercise_plan_sheet"

    val EXERCISE_PLAN_SHEET_CLOSE: String get() = "exercise_plan_sheet_close"

    /** The record just set (ROADMAP N23). */
    val PERSONAL_RECORD: String get() = "personal_record"

    /** The note auto progression shows inside the exercise it adjusted (ROADMAP N299, N389). */
    val AUTO_PROGRESSION: String get() = "auto_progression"

    /** Opens the plan the batch changed, at the lift the note names (ROADMAP N396). */
    val AUTO_PROGRESSION_EDIT: String get() = "auto_progression_edit"

    /** Hides the note without changing the plan (ROADMAP N299). */
    val AUTO_PROGRESSION_DISMISS: String get() = "auto_progression_dismiss"

    /** The banner a held *Done* shows, naming the reason (ROADMAP N377). */
    val RECOVERY_HOLD: String get() = "recovery_hold"

    /** Hides the hold's reason (ROADMAP N377). */
    val RECOVERY_HOLD_DISMISS: String get() = "recovery_hold_dismiss"

    /** The prompt a bodyweight set raises when no weight is on record (ROADMAP N219). */
    val BODYWEIGHT_FIELD: String get() = "bodyweight_field"

    val BODYWEIGHT_SAVE: String get() = "bodyweight_save"

    val BODYWEIGHT_DISMISS: String get() = "bodyweight_dismiss"

    val EXERCISE_REST_PRESCRIPTION: String get() = "exercise_rest_prescription"

    /** Joining or leaving the superset above (ROADMAP N24). */
    fun supersetToggle(id: String) = "superset_toggle_$id"

    /** The stalled lifts a finished workout is told about (ROADMAP N305). */
    val STALL_DIALOG: String get() = "workout_stall_dialog"
    val CALIBRATION_DIALOG: String get() = "workout_calibration_dialog"

    /**
     * One answered lift's controls, tagged and named for that lift (B447).
     *
     * Both dialogs can list several lifts, so one tag or one label for every copy left TalkBack repeating
     * itself and a test able to address only the first row.
     */
    fun calibrationUse(templateExerciseId: String) = "workout_calibration_use_$templateExerciseId"
    fun calibrationSkip(templateExerciseId: String) = "workout_calibration_skip_$templateExerciseId"
    fun calibrationClose(templateExerciseId: String) = "workout_calibration_close_$templateExerciseId"

    fun stallDialogDeload(templateExerciseId: String) = "workout_stall_dialog_deload_$templateExerciseId"
    fun stallDialogReplace(templateExerciseId: String) = "workout_stall_dialog_replace_$templateExerciseId"

    val STALL_DONE: String get() = "workout_stall_done"

    /** The joint-pain card the finish shows at a severe level (ROADMAP N377, N381). */
    val RECOVERY_DIALOG: String get() = "workout_recovery_dialog"
    fun recoveryDialogDeload(templateExerciseId: String) = "workout_recovery_dialog_deload_$templateExerciseId"
    fun recoveryDialogReplace(templateExerciseId: String) = "workout_recovery_dialog_replace_$templateExerciseId"
    val RECOVERY_DONE: String get() = "workout_recovery_done"

    /** The finish could not read the plans it owed a find-the-weight question (B452). */
    val CALIBRATION_READ_ERROR: String get() = "workout_calibration_read_error"
    val CALIBRATION_READ_OK: String get() = "workout_calibration_read_ok"

    /**
     * The button that writes the next set (ROADMAP N59).
     *
     * It sits beside the fields stating that set, so what it commits is what is on screen.
     */
    val SET_LOG: String get() = "set_log"

    val SET_LOG_REASON: String get() = "set_log_reason"

    /**
     * The workout screen's scrolling exercise list (ROADMAP N53).
     *
     * Tagged so a test can reach a row that is below the fold — an exercise's own overflow is only
     * composed once the row is — rather than asserting on whatever happens to fit.
     */
    val EXERCISE_LIST: String get() = "exercise_list"

    /**
     * The notice that an exercise's planned sets are all written (ROADMAP N52).
     *
     * Beside [SET_LOG], because the two answer one question: the label says the next set is extra,
     * and this says why. The same line states the remainder while there is one (N70), and that state
     * answers to [EXERCISE_PLAN_LEFT] instead: one tag cannot mean "finished" and "not finished yet".
     */
    val EXERCISE_PLAN_DONE: String get() = "exercise_plan_done"

    /** How many planned sets are still to write (ROADMAP N70). */
    val EXERCISE_PLAN_LEFT: String get() = "exercise_plan_left"
}
