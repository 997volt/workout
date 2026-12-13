package com.example.androidapp.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes (ROADMAP F2).
 *
 * Navigation Compose derives each destination's arguments from the properties
 * of these types, so a missing or misspelled argument is a compile error rather
 * than a crash at runtime. The generated route strings are an implementation
 * detail we never hand-write.
 */

/** Home: recent workouts and the start action (ROADMAP N1). The start destination. */
@Serializable
data object WorkoutsHome

/** The week in review (ROADMAP N247): planned against done, and what stalled. */
@Serializable
data object WeeklyReview

/** The exercise library: a reference you navigate to, not where the app opens. */
@Serializable
data object ExerciseLibrary

/** Detail for a single exercise. */
@Serializable
data class ExerciseDetail(val exerciseId: String)

/**
 * The Statistics tab (ROADMAP N35).
 *
 * It replaced both the workout-trends screen and the per-lift one, which are the two screens the registry's
 * series came from: keeping them would be three screens answering one question.
 *
 * [exerciseId] preselects a lift, which is what "how is my bench going" arrives with — from the library or
 * from the lift you just did.
 */
@Serializable
data class Statistics(val exerciseId: String? = null)

/**
 * The app's settings (ROADMAP N21).
 *
 * `@Serializable` is what makes this navigable at all: every destination's route is
 * serialised by the type-safe navigation API, and a missing annotation is a crash the first
 * time the destination is reached — not a compile error, which is how it got as far as a
 * device.
 */
@Serializable
data object Settings

/**
 * Diagnostics: the last crash and the last failed housekeeping pass (ROADMAP N244).
 *
 * Reached from Settings → Support rather than a sixth tab: it is about this device's records, not training.
 */
@Serializable
data object Diagnostics

/**
 * Body measurements (ROADMAP N32).
 *
 * [openDaily] is the home row's shortcut (N114): it opens the screen with the **daily** form already up,
 * rather than leaving the lifter to find the FAB and answer which of the two records they meant. A default
 * rather than a second destination, so both entries are one screen and a dismiss lands on the list either way.
 */
@Serializable
data class Measurements(val openDaily: Boolean = false)

/**
 * One program's planned work per muscle (ROADMAP N119).
 *
 * Pushed from the program editor's overflow rather than being a sixth tab: it is about the program that is
 * open, and N34's five surfaces stand.
 */
@Serializable
data class ProgramBalance(val programId: String)

/**
 * Adherence: how often the scheduled days happened, over the month the grid shows (ROADMAP P3.5).
 *
 * A destination of its own, reached from Statistics the way Measurements already is, because
 * N34's five surfaces stand — one screen does not earn a sixth tab.
 */
@Serializable
data object Adherence

/**
 * The in-progress workout (ROADMAP P1.2).
 *
 * Carries no session id: the open session is already the single source of truth
 * in the database — which is precisely what makes recovery after process death
 * work (P1.8) — so copying it into the back stack would only create a second,
 * staleable answer to "which workout am I in".
 *
 * [templateId] is the exception, and it is not session state: it records *how this
 * workout was asked to begin* (ROADMAP N3). It is consumed once, when the session is
 * actually opened, and a resumed session ignores it — which is why it can live in
 * the back stack without becoming a second source of truth.
 */
@Serializable
data class ActiveWorkout(
    val templateId: String? = null,
    /**
     * Start from one finished workout's exercises instead of an empty session (ROADMAP N29, N48).
     *
     * The *workout* is named rather than a "repeat last" flag: History offers the action on the row
     * the user is looking at, so the source is an argument like any other start argument, consumed
     * once when the session is opened. A flag would have said "the newest one", which is all a
     * button on the home screen could ever mean and is not what a History row says.
     */
    val repeatSessionId: String? = null,
    /**
     * The program slot this workout was started from, if any (ROADMAP P3.8).
     *
     * A start argument, not a stored fact: home already knows which slot it is starting, so the
     * route carries the id for the session's own prefill history to read (N73) — a slot prescribes
     * nothing of its own (N73) — and the session still records only the template (P3.3), so
     * provenance and occurrence matching are unchanged. A resumed session ignores it, exactly as it
     * ignores [templateId].
     */
    val slotId: String? = null,
)

/**
 * Exercise picker, shown over an active workout.
 *
 * [templateId] retargets the same picker at a template's exercise list (ROADMAP N3)
 * instead of at the open session: one screen, one search, two destinations, rather
 * than a second near-identical picker.
 */
@Serializable
data class ExercisePicker(
    val templateId: String? = null,
    /** The session row this pick substitutes for, or null to append a movement (N291). */
    val substituteFor: String? = null,
    /**
     * Set when the picker is only choosing a movement for the replace sheet (N308): a tap answers with
     * the id instead of appending it to a plan or a session.
     */
    val replaceFor: String? = null,
)

/** The template list (ROADMAP N3). */
@Serializable
data object WorkoutTemplates

/** One template: its name and its ordered exercises. */
@Serializable
data class TemplateEditor(
    val templateId: String,
    /**
     * A planned exercise to open on entry, or null for the ordinary editor (ROADMAP N396).
     *
     * The auto-progression note's *Edit* names the lift its batch changed; opening that block means a plan
     * with many exercises does not hide the thing the note is about. Null is every other entry.
     */
    val exerciseId: String? = null,
    /**
     * A planned set to open the editor on, or null for the block alone (ROADMAP N405).
     *
     * The auto-progression note's *Edit* names the set its batch moved, so the plan opens where the range
     * the note changed is edited rather than one level above it.
     */
    val setId: String? = null,
)

/**
 * The program list (ROADMAP P3.3).
 *
 * Programs live under Workouts, like templates: a program is a set of plans in the order
 * they are trained, so it is part of working out rather than a tab of its own.
 */
@Serializable
data object Programs

/** One program: its name, its ordered slots, and whether it is the active one (P3.3). */
@Serializable
data class ProgramEditor(
    val programId: String,
    /**
     * A stall card's or the finish's hand-off: the plan to open the deload confirm for (N307, N310).
     *
     * Both are null for the ordinary editor. The ViewModel clears them once it has opened the confirm, so a
     * rotation cannot re-open a decision the lifter has already made.
     */
    val deloadTemplateId: String? = null,
    val deloadTemplateExerciseId: String? = null,
    /** The same hand-off for the replace sheet (N308), opened after the deload one has been read. */
    val replaceTemplateId: String? = null,
    val replaceTemplateExerciseId: String? = null,
)

/**
 * Replacing one plan's movement with another (N308, N378).
 *
 * A null [programId] is the **template editor's** entry (N378): the plan is edited on its own, with no
 * program in scope, so the sheet names every program that schedules it rather than excluding one. The
 * sheet, its result and its undo are the same either way — that is why this is one route, not two.
 */
@Serializable
data class ProgramReplace(
    val templateId: String,
    val templateExerciseId: String,
    val programId: String? = null,
)

/**
 * Building one program's deload week (ROADMAP N147).
 *
 * Pushed from the program editor's overflow, because what it builds is a plan over that program's own
 * workouts — the editor is where the schedule is read, and this is the one week it rewrites.
 */
@Serializable
data class ProgramDeload(val programId: String)

/**
 * One program's auto progression switch and preflight (ROADMAP N299).
 *
 * Pushed from the program editor's overflow: the switch belongs to the program, and the preflight
 * reads the plans that program schedules, so the editor is where it is understood.
 */
@Serializable
data class ProgramProgression(val programId: String)

/** The week actions for one program: exempt this/next week, or build a lighter one (ROADMAP N300). */
@Serializable
data class ProgramWeeks(val programId: String)

/** The history list (ROADMAP P1.6). */
@Serializable
data object WorkoutHistory

/** One past workout, read-only. */
@Serializable
data class WorkoutDetail(val sessionId: String)
