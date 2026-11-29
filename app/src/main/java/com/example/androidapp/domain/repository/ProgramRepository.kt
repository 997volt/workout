package com.example.androidapp.domain.repository

import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.model.PendingOccurrence
import com.example.androidapp.domain.model.PreviousPerformance
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.model.ProgramRun
import com.example.androidapp.domain.model.ProgramSlot
import com.example.androidapp.domain.model.SequenceSchedule
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.shared.Change
import com.example.androidapp.shared.PlanWarning
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

/**
 * Programs, their slots and their missed days (ROADMAP P3.3).
 *
 * Writes return [DataResult] for the same reason every other repository's do (F7): a
 * slot that silently failed to save is a schedule the user thinks they have.
 */
interface ProgramRepository {

    /** Every live program, in the authored order, with its slot count. */
    fun observePrograms(): Flow<List<WorkoutProgram>>

    /** One program, re-emitting when it is renamed, reordered or activated. */
    fun observeProgram(programId: String): Flow<WorkoutProgram?>

    /**
     * Every program home follows, in the authored order (ROADMAP P3.12).
     *
     * A list because more than one may be active. Empty is the state home falls back to the
     * template pins from, and the state in which adherence has no schedule to score.
     */
    fun observeActivePrograms(): Flow<List<WorkoutProgram>>

    /**
     * The first active weekly program that schedules this workout, or null (ROADMAP N305).
     *
     * The finish's stall notice is for a plan being followed: an inactive program is not being run, and a
     * block never answers — its weeks are the creator's own order (N174, N303). A workout trained outside
     * any program answers null.
     */
    suspend fun activeWeeklyProgramForTemplate(templateId: String): DataResult<String?>

    /**
     * The other programs that name any of [templateIds] (ROADMAP N307, N308).
     *
     * An edit that trims or replaces a plan changes every program that schedules it, so the confirm names
     * them — but only when there are any, which is why the answer is a list rather than a boolean. A read's
     * failure is a failure, not "nothing else uses it".
     */
    suspend fun otherProgramNamesUsingTemplates(
        templateIds: List<String>,
        /** The program being edited, or null for a caller with none — the template editor (N378). */
        programId: String?,
    ): DataResult<List<String>>

    /** A program's slots in its own order, each carrying its template's name. */
    fun observeSlots(programId: String): Flow<List<ProgramSlot>>

    /**
     * Stores a new program named [name] and returns its id.
     *
     * Creation asks for the name only, exactly as a template does (N3): the slots are
     * added afterwards. A new program is **not** made active — following one is a
     * deliberate choice, and the editor offers it as one.
     */
    suspend fun createProgram(name: String): DataResult<String>

    suspend fun renameProgram(programId: String, name: String): DataResult<Unit>

    /**
     * Makes this program a week that repeats, or an order that ends (ROADMAP N174, N178).
     *
     * The app's editor authors both halves of a program's schedule, and so may a document: an edit's
     * kind and start are applied (N186). Only `isActive` and `position` stay the device's, because they
     * are the program's place among programs rather than its plan.
     */
    suspend fun setProgramKind(programId: String, kind: ProgramKind): DataResult<Unit>

    /** Sets the day a block begins, or null for the day it was created (ROADMAP N174, N178). */
    suspend fun setProgramStartDate(programId: String, startDate: LocalDate?): DataResult<Unit>

    /** Soft-deletes the program; its rows stay for an export to carry. */
    suspend fun deleteProgram(programId: String): DataResult<Unit>

    /**
     * Starts following this program, **without** stopping any other (ROADMAP P3.12).
     *
     * P3.3's "one active program only" is deliberately amended: a lifting block and a
     * conditioning one are two schedules at once, and the union is what every reader takes.
     */
    suspend fun activateProgram(programId: String): DataResult<Unit>

    /** Stops following this program, leaving the others active (P3.12). */
    suspend fun deactivateProgram(programId: String): DataResult<Unit>

    /** Moves a program one place: [delta] -1 for up, +1 for down. Past either end is a no-op. */
    suspend fun moveProgram(programId: String, delta: Int): DataResult<Unit>

    /**
     * Sets or clears the workout that stands in for one occurrence (ROADMAP P3.11).
     *
     * Keyed by slot and week, so **no other week changes** — which is the whole point, since
     * editing the program would change every week that references the template (N16, inherited by
     * P3.3). A [templateId] of null restores the slot's own workout, because a mis-pick would
     * otherwise be permanent and the record is the lifter's statement rather than the app's.
     *
     * The chosen template must be a live one: a replacement pointing at nothing would be invisible
     * on every screen the moment it was written.
     */
    suspend fun setSubstitution(slotId: String, weekStart: LocalDate, templateId: String?): DataResult<Unit>

    /**
     * Appends a slot for [templateId], on [weekday] or order-only when it is null.
     *
     * [phaseWeek] is the authored week it belongs to, or null for a program without phases
     * (ROADMAP N292). The first phased day gives the program's existing days their implicit week 1,
     * and a null [phaseWeek] on a program that already has phases joins the week it is training
     * today — a program never holds both shapes, because an unphased day in a phased program would
     * never be read.
     *
     * The template must be a live one: a slot pointing at nothing would be invisible on
     * every screen the moment it was written.
     */
    suspend fun addSlot(
        programId: String,
        templateId: String,
        weekday: DayOfWeek? = null,
        phaseWeek: Int? = null,
    ): DataResult<Unit>

    /**
     * Removes one authored week's days and closes the gap in the weeks after it (ROADMAP N292).
     *
     * Soft, like a single day's removal: the templates the days named stay in the library and the
     * history that referenced them stays readable. Removing the last remaining week leaves a program
     * with no days, which is the state its editor already has a message for.
     */
    suspend fun removePhaseWeek(programId: String, week: Int): DataResult<Unit>

    /** Pins a slot to a weekday, or makes it order-only with null (P3.3). */
    suspend fun setSlotWeekday(slotId: String, weekday: DayOfWeek?): DataResult<Unit>

    /** Moves a slot one place: [delta] -1 for up, +1 for down. Past either end is a no-op. */
    suspend fun moveSlot(slotId: String, delta: Int): DataResult<Unit>

    suspend fun removeSlot(slotId: String): DataResult<Unit>

    /**
     * The previous performance of [exerciseId] for **one slot**, before [currentSessionId] (P3.8).
     *
     * A slot's own history rather than the exercise's: two slots may name one template, and the
     * heavy Monday and the light Friday have to progress apart. The session is found the way an
     * occurrence is matched (P3.3) — by template, then attributed to a slot by its own week and
     * weekday — and [zone] is the device's, used only for a session recorded before N25.
     */
    suspend fun slotPreviousPerformance(
        slotId: String,
        exerciseId: String,
        currentSessionId: String,
        zone: ZoneId,
    ): DataResult<PreviousPerformance>

    /**
     * Where one program's run is, or null when it has no slots (ROADMAP P3.9).
     *
     * Derived from finished sessions and recorded skips, never a stored cursor, so editing the
     * program re-derives its place rather than leaving a pointer at a slot that is gone. It
     * re-emits as either source changes.
     */
    fun observeProgramRun(programId: String): Flow<ProgramRun?>

    /**
     * A sequence's next session, its due date and whether the block is done (ROADMAP N175).
     *
     * Null for a weekly program and for a sequence with no slots: neither has a place on a block's
     * calendar. The run reads this for a sequence, and home reads it to decide whether a session is
     * due — the same function, so the card and the editor cannot disagree (N176).
     */
    fun observeSequenceSchedule(programId: String): Flow<SequenceSchedule?>

    /**
     * The occurrences of every active program's current week that were missed (P3.3, unioned
     * by P3.12).
     *
     * [today] and [zone] are the *device's* day and zone, which is what "this week" means
     * when the question is asked now; each session's own week still comes from its own
     * zone (N25). Empty when no program is active — there is then nothing to be late for.
     * With several active, the misses are merged and ordered earliest first.
     */
    suspend fun pendingOccurrences(today: LocalDate, zone: ZoneId): DataResult<List<PendingOccurrence>>

    /**
     * Records a skip for each of [slotIds] in [weekStart]'s week (P3.3).
     *
     * One call for the whole week, because *Continue* settles every pending occurrence at
     * once: asking again for the next one would turn two misses into two interrogations.
     * Idempotent, so a repeated continue cannot double-record.
     */
    suspend fun skipOccurrences(slotIds: List<String>, weekStart: LocalDate): DataResult<Unit>

    /**
     * Records that one block session was consciously skipped on [day] (ROADMAP N195).
     *
     * A weekly program's skip is keyed to its week, because the occurrence is the week's. A block's
     * session happens once, so the day it was let go is the fact its schedule reads, and the column
     * that holds a week's start holds that day instead.
     */
    suspend fun skipBlockSession(slotId: String, day: LocalDate): DataResult<Unit>

    /**
     * One program as a shareable document, or a failure when it is gone (ROADMAP N47).
     *
     * The program's **definition**: its slots, the templates they name, their planned work, and the
     * definition of every exercise those templates reference — a slot prescribes nothing of its own
     * (N73). History
     * — skips, deload weeks and the plans built for them, substitutions — stays behind, because it
     * belongs to the device that trained it.
     */
    suspend fun exportProgramDocument(programId: String): DataResult<String>

    /**
     * Merges a program document: adds what it holds and overwrites nothing (ROADMAP N47).
     *
     * A row whose id is already present is left alone, so loading the same file twice is a no-op
     * rather than a second copy, and a document can never cost the user a program they wrote. An
     * exercise the device does not have is created from the definition the document carries; a
     * planned exercise whose exercise is nowhere is dropped, and the rest of the program arrives.
     *
     * **A document carrying an `edit` marker is applied as an edit instead** (N171): the shared
     * planner decides what changes, this device refuses a stale base, and the write is one
     * transaction over the program's own rows.
     */
    suspend fun importProgramDocument(text: String): DataResult<ProgramImportSummary>

    /**
     * Adds [text] as a **copy** under [name], for a document whose program id another plan holds (N243).
     *
     * The plan arriving is the document's own and every row id is minted, so the copy is a second program
     * rather than a second view of the one already here: the original's workouts are not touched, and its
     * days keep their own targets. The name must be one this device does not hold, so the list stays two
     * programs a lifter can tell apart rather than two of one name.
     */
    suspend fun importProgramDocumentCopy(text: String, name: String): DataResult<ProgramImportSummary>

    /**
     * What [importProgramDocument] would do, without writing anything (ROADMAP N171).
     *
     * A document without an edit marker is [ProgramDocumentPreview.Add] — the insert-only load needs
     * no confirmation beyond the user having picked the file. An edit is previewed here so the screen
     * can state the diff first: the shared planner's changes and warnings, plus the programs that also
     * use a workout this edit names, which is the one consequence a program-scoped document cannot see.
     */
    suspend fun previewProgramDocument(text: String): DataResult<ProgramDocumentPreview>
}

/**
 * What a picked program document would do (ROADMAP N171).
 *
 * [Add] is a document to merge, unchanged from N47. [Edit] is a proposal to change a program the
 * device already holds, already planned by the shared core, so the confirmation and the write read
 * the same decision.
 */
sealed interface ProgramDocumentPreview {
    data object Add : ProgramDocumentPreview

    /**
     * A document to add whose id is already here, holding a different plan (B267, N243).
     *
     * The load adds nothing and cannot be applied — the merge is insert-only (B180) — so the question moves
     * to the lifter: arrive as a second program under a name of its own, or leave the one here alone.
     */
    data class NameTaken(
        /** The name the program here actually holds under the document's id (B320). */
        val name: String,
        /** A name the list does not hold, offered as the rename's starting point. */
        val suggestion: String,
    ) : ProgramDocumentPreview

    data class Edit(
        /** The program as this device names it — what the list and the lifter call it, not the edit's name. */
        val programName: String,
        /** The rows the edit would add, update or remove, as the shared planner named them. */
        val changes: List<Change>,
        val warnings: List<PlanWarning>,
        /** Other programs that use a workout this edit touches, by name (N73). */
        val sharedProgramNames: List<String>,
    ) : ProgramDocumentPreview
}

/**
 * What loading a program document brought in (ROADMAP N47).
 *
 * Counts rather than a sentence: the screen words them. [droppedMovements] is the number of planned
 * exercises whose exercise the device neither had **in its library** nor received — one it deleted
 * here is one of those, so the sentence says the library rather than the device (B51).
 */
data class ProgramImportSummary(
    val programs: Int,
    val templates: Int,
    val exercises: Int,
    val droppedMovements: Int,
    /**
     * True when the document's id was already here **and the plan under it is not this document's** (B267).
     *
     * The load adds nothing either way — the merge is insert-only and never edits a program (B180) — but the
     * two causes are not the same sentence: one is a re-import of the same document, the other is a name a
     * different plan already holds (a pasted table's id is a slug of its program name, so a second table that
     * says *Push Pull Legs* produces the first one's id). Saying "already here" about the second would be
     * false about a program the device has never seen.
     */
    val nameTakenByAnotherPlan: Boolean = false,
) {
    /**
     * True when the load added no row at all, which is the same file loaded a second time (B57).
     *
     * The whole summary rather than `programs` alone: a program whose id is already here but whose
     * templates are not does add templates, and calling that "already here" would be false.
     */
    val addedNothing: Boolean get() = programs == 0 && templates == 0 && exercises == 0
}
