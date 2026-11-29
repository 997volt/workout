package com.example.androidapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.androidapp.domain.model.ProgramKind
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

/**
 * Programs, their slots, and the weeks their occurrences were passed over (ROADMAP P3.3).
 *
 * Its own DAO rather than more methods on `TemplateDao`: a program orders templates the
 * way a template orders exercises, but it is a different aggregate — editing a program
 * never edits a plan, and the two only meet when a slot names one.
 *
 * The one query here that reaches outside the program tables is
 * [sessionsStartedBetween], and it has to: an occurrence is settled by the session that
 * was started from its template, so matching is a join between a program's slots and the
 * week's sessions. It lives here rather than in `WorkoutDao` because the program is the
 * thing being resolved; the session is the evidence.
 */
// The number of reads this repository needs, and it reached the ceiling when a refused load gained a name to
// check (N243). Grouping them into nested DAOs would move the count rather than the reads: every query here
// answers a question about one program, and the file is written to be read as that list.
@Suppress("TooManyFunctions")
@Dao
interface ProgramDao {

    /** Every live program, in the authored order (ROADMAP P3.12). */
    @Query(
        """
        SELECT p.id AS id,
               p.name AS name,
               p.isActive AS isActive,
               p.position AS position,
               p.kind AS kind,
               p.startDate AS startDate,
               p.autoProgression AS autoProgression,
               p.createdAt AS createdAt,
               (
                   SELECT COUNT(*) FROM program_slots ps
                   WHERE ps.programId = p.id AND ps.deletedAt IS NULL
               ) AS slotCount
        FROM programs p
        WHERE p.deletedAt IS NULL
        ORDER BY p.position ASC, p.name ASC
        """,
    )
    fun observePrograms(): Flow<List<ProgramSummaryRow>>

    /** The same list, one shot — what reordering needs (ROADMAP P3.12). */
    @Query(
        """
        SELECT p.id AS id,
               p.name AS name,
               p.isActive AS isActive,
               p.position AS position,
               p.kind AS kind,
               p.startDate AS startDate,
               p.autoProgression AS autoProgression,
               p.createdAt AS createdAt,
               (
                   SELECT COUNT(*) FROM program_slots ps
                   WHERE ps.programId = p.id AND ps.deletedAt IS NULL
               ) AS slotCount
        FROM programs p
        WHERE p.deletedAt IS NULL
        ORDER BY p.position ASC, p.name ASC
        """,
    )
    suspend fun findPrograms(): List<ProgramSummaryRow>

    /**
     * Every active program, in the authored order (ROADMAP P3.12).
     *
     * A list rather than one row: more than one program may be followed at once, and the
     * union of their slots is what home, the missed-day question and adherence read.
     */
    @Query(
        """
        SELECT p.id AS id,
               p.name AS name,
               p.isActive AS isActive,
               p.position AS position,
               p.kind AS kind,
               p.startDate AS startDate,
               p.autoProgression AS autoProgression,
               p.createdAt AS createdAt,
               (
                   SELECT COUNT(*) FROM program_slots ps
                   WHERE ps.programId = p.id AND ps.deletedAt IS NULL
               ) AS slotCount
        FROM programs p
        WHERE p.isActive = 1 AND p.deletedAt IS NULL
        ORDER BY p.position ASC, p.name ASC
        """,
    )
    fun observeActivePrograms(): Flow<List<ProgramSummaryRow>>

    @Query(
        """
        SELECT p.id AS id,
               p.name AS name,
               p.isActive AS isActive,
               p.position AS position,
               p.kind AS kind,
               p.startDate AS startDate,
               p.autoProgression AS autoProgression,
               p.createdAt AS createdAt,
               (
                   SELECT COUNT(*) FROM program_slots ps
                   WHERE ps.programId = p.id AND ps.deletedAt IS NULL
               ) AS slotCount
        FROM programs p
        WHERE p.isActive = 1 AND p.deletedAt IS NULL
        ORDER BY p.position ASC, p.name ASC
        """,
    )
    suspend fun findActivePrograms(): List<ProgramSummaryRow>

    /**
     * When the earliest active program was created, or null when none is (ROADMAP P3.15).
     *
     * Read on its own rather than added to [ProgramSummaryRow]: only the streak's walk needs it, and
     * every other screen would carry a column it never reads.
     */
    @Query("SELECT MIN(createdAt) FROM programs WHERE isActive = 1 AND deletedAt IS NULL")
    suspend fun earliestActiveProgramCreatedAt(): Long?

    @Query(
        """
        SELECT p.id AS id,
               p.name AS name,
               p.isActive AS isActive,
               p.position AS position,
               p.kind AS kind,
               p.startDate AS startDate,
               p.autoProgression AS autoProgression,
               p.createdAt AS createdAt,
               (
                   SELECT COUNT(*) FROM program_slots ps
                   WHERE ps.programId = p.id AND ps.deletedAt IS NULL
               ) AS slotCount
        FROM programs p
        WHERE p.id = :id AND p.deletedAt IS NULL
        """,
    )
    fun observeProgram(id: String): Flow<ProgramSummaryRow?>

    @Query("SELECT * FROM programs WHERE id = :id AND deletedAt IS NULL")
    suspend fun findProgram(id: String): ProgramEntity?

    /**
     * Every live program's name (ROADMAP N243).
     *
     * What a renamed load is checked against: two programs a lifter cannot tell apart are worse than the
     * refusal the rename exists to get past. A deleted program's name is left out, because the list does not
     * show it and a name is free once nothing answers to it.
     */
    @Query("SELECT name FROM programs WHERE deletedAt IS NULL")
    suspend fun names(): List<String>

    /**
     * A program's own slots as rows, in order (ROADMAP N47).
     *
     * The entity rather than [ProgramSlotDetail]: a program document carries the slot's raw
     * columns, and the projection joins a template name it does not need.
     */
    @Query(
        """
        SELECT * FROM program_slots
        WHERE programId = :programId AND deletedAt IS NULL
        ORDER BY phaseWeek ASC, position ASC
        """,
    )
    suspend fun findSlots(programId: String): List<ProgramSlotEntity>

    /**
     * A program's slots with their templates, in the program's own order (P3.3).
     *
     * A slot whose template has been deleted drops out with it: the join is the rule that
     * a slot points at a living plan, and there is nothing to start otherwise.
     */
    @Query(
        """
        SELECT ps.id AS id,
               ps.programId AS programId,
               ps.templateId AS templateId,
               ps.position AS position,
               ps.weekday AS weekday,
               ps.phaseWeek AS phaseWeek,
               t.name AS templateName,
               (
                   SELECT COUNT(*) FROM template_exercises te
                   WHERE te.templateId = t.id AND te.deletedAt IS NULL
               ) AS exerciseCount
        FROM program_slots ps
        JOIN templates t ON t.id = ps.templateId
        WHERE ps.programId = :programId
          AND ps.deletedAt IS NULL
          AND t.deletedAt IS NULL
        ORDER BY ps.phaseWeek ASC, ps.position ASC
        """,
    )
    fun observeSlotDetails(programId: String): Flow<List<ProgramSlotDetail>>

    /** The same list, one shot — what occurrence matching needs. */
    @Query(
        """
        SELECT ps.id AS id,
               ps.programId AS programId,
               ps.templateId AS templateId,
               ps.position AS position,
               ps.weekday AS weekday,
               ps.phaseWeek AS phaseWeek,
               t.name AS templateName,
               (
                   SELECT COUNT(*) FROM template_exercises te
                   WHERE te.templateId = t.id AND te.deletedAt IS NULL
               ) AS exerciseCount
        FROM program_slots ps
        JOIN templates t ON t.id = ps.templateId
        WHERE ps.programId = :programId
          AND ps.deletedAt IS NULL
          AND t.deletedAt IS NULL
        ORDER BY ps.phaseWeek ASC, ps.position ASC
        """,
    )
    suspend fun findSlotDetails(programId: String): List<ProgramSlotDetail>

    @Query("SELECT * FROM program_slots WHERE id = :id AND deletedAt IS NULL")
    suspend fun findSlot(id: String): ProgramSlotEntity?

    /** The row whether or not it is deleted, for the phase-backfill regression (N292). */
    @Query("SELECT * FROM program_slots WHERE id = :id")
    suspend fun findSlotIncludingDeleted(id: String): ProgramSlotEntity?

    /**
     * Names of the **other** live programs that schedule one of [templateIds] (ROADMAP N171).
     *
     * A program is a schedule over templates (N73), so editing a workout through one program's
     * document changes it for every program that uses it. This is the fact a program-scoped document
     * cannot carry, and the one the edit confirmation has to state.
     *
     * A **null** [programId] is a caller with no program of its own — the template editor (N381's replace
     * sheet opened from a plan) — and then every program that schedules the plan is worth naming.
     */
    @Query(
        """
        SELECT DISTINCT p.name FROM programs p
        JOIN program_slots ps ON ps.programId = p.id
        WHERE ps.templateId IN (:templateIds)
          AND ps.deletedAt IS NULL
          AND p.deletedAt IS NULL
          AND (:programId IS NULL OR p.id <> :programId)
        ORDER BY p.name ASC
        """,
    )
    suspend fun otherProgramNamesUsingTemplates(templateIds: List<String>, programId: String?): List<String>

    @Insert
    suspend fun insertProgram(row: ProgramEntity)

    @Insert
    suspend fun insertSlot(row: ProgramSlotEntity)

    /** Rows updated: 0 means the program is gone or was already deleted. */
    @Query("UPDATE programs SET name = :name, updatedAt = :at WHERE id = :id AND deletedAt IS NULL")
    suspend fun renameProgram(id: String, name: String, at: Long): Int

    /**
     * A program's kind: a week that repeats, or an order that ends (ROADMAP N174).
     *
     * Its own statement rather than part of an update of the whole row: the two halves of a program —
     * its schedule and its name — are authored in different places, and rewriting one must not
     * rewrite the other.
     */
    @Query("UPDATE programs SET kind = :kind, updatedAt = :at WHERE id = :id AND deletedAt IS NULL")
    suspend fun setProgramKind(id: String, kind: ProgramKind, at: Long): Int

    /** The day a block begins, or null for the day it was created (ROADMAP N174). */
    @Query("UPDATE programs SET startDate = :startDate, updatedAt = :at WHERE id = :id AND deletedAt IS NULL")
    suspend fun setProgramStartDate(id: String, startDate: Long?, at: Long): Int

    /**
     * Switches the program's own progression on or off (ROADMAP N299).
     *
     * One column: the baseline is not written here, because the repository puts the snapshot and the
     * switch in one transaction and a half-applied pair would be a program that says auto is on with
     * nothing to reset to.
     */
    @Query(
        "UPDATE programs SET autoProgression = :enabled, updatedAt = :at " +
            "WHERE id = :id AND deletedAt IS NULL",
    )
    suspend fun setAutoProgression(id: String, enabled: Boolean, at: Long): Int

    /**
     * The first **weekly** program whose switch covers [templateId], or null (ROADMAP N299, N303).
     *
     * The template is what a session records, so it is what decides whether a *Done* is inside a
     * program that adjusts itself. One row even when two auto programs name the same workout: the
     * plan is shared, and the write happens once. A block never answers (N303): its weeks are the
     * creator's own, so the kind is checked here as well as in the editor that offers the switch.
     */
    @Query(
        """
        SELECT p.id FROM programs p
        JOIN program_slots ps ON ps.programId = p.id
        WHERE ps.templateId = :templateId
          AND p.autoProgression = 1
          AND p.kind = 'WEEKLY'
          AND p.deletedAt IS NULL
          AND ps.deletedAt IS NULL
        ORDER BY p.position ASC, p.name ASC
        LIMIT 1
        """,
    )
    suspend fun findAutoProgramForTemplate(templateId: String): String?

    /**
     * The first active weekly program naming this workout's template, or null (ROADMAP N305).
     *
     * The finish's stall notice asks this before saying anything: a stall belongs to a program the lifter is
     * running, only a weekly one qualifies — a block's weeks are the creator's own (N174, N303) — and an
     * inactive program is not a plan being followed. A workout trained outside one answers null.
     */
    @Query(
        """
        SELECT p.id FROM programs p
        JOIN program_slots ps ON ps.programId = p.id
        WHERE ps.templateId = :templateId
          AND p.isActive = 1
          AND p.kind = 'WEEKLY'
          AND p.deletedAt IS NULL
          AND ps.deletedAt IS NULL
        ORDER BY p.position ASC, p.name ASC
        LIMIT 1
        """,
    )
    suspend fun findActiveWeeklyProgramForTemplate(templateId: String): String?

    /**
     * Every live planned set of the workouts this program schedules (ROADMAP N299).
     *
     * The baseline is one row per set across every day the program names; `DISTINCT` keeps a workout
     * used on two days from capturing the same set twice.
     */
    @Query(
        """
        SELECT DISTINCT ts.* FROM template_sets ts
        JOIN template_exercises te ON te.id = ts.templateExerciseId
        JOIN program_slots ps ON ps.templateId = te.templateId
        JOIN templates t ON t.id = ps.templateId
        WHERE ps.programId = :programId
          AND ps.deletedAt IS NULL
          AND te.deletedAt IS NULL
          AND ts.deletedAt IS NULL
          AND t.deletedAt IS NULL
        """,
    )
    suspend fun findProgramSets(programId: String): List<TemplateSetEntity>

    /**
     * Soft-deletes a program and takes it out of use in the same statement (P3.3).
     *
     * Clearing [ProgramEntity.isActive] here matters: a deleted program that stayed
     * active would make "no program is active" false while the home screen, which only
     * reads live rows, showed nothing.
     *
     * Clearing [ProgramEntity.autoProgression] matters for the same reason (B475): a switch the editor
     * can no longer show must not write if a document brings the row back, and deleting a program is
     * not a consent to keep adjusting its plans.
     */
    @Query(
        """
        UPDATE programs
        SET deletedAt = :at, isActive = 0, autoProgression = 0, updatedAt = :at
        WHERE id = :id AND deletedAt IS NULL
        """,
    )
    suspend fun softDeleteProgram(id: String, at: Long): Int

    /**
     * Starts or stops following [id] **without** touching any other program (ROADMAP P3.12).
     *
     * Activation used to be one transaction that cleared the others, which made "at most one
     * active" true by construction; that rule is deliberately gone, so this is a plain write
     * and the rows updated answer whether the program is still there.
     */
    @Query(
        """
        UPDATE programs
        SET isActive = :isActive, updatedAt = :at
        WHERE id = :id AND deletedAt IS NULL
        """,
    )
    suspend fun setProgramActive(id: String, isActive: Boolean, at: Long): Int

    /** Next free program position; -1 on an empty list, so callers add 1. */
    @Query("SELECT COALESCE(MAX(position), -1) FROM programs")
    suspend fun maxProgramPosition(): Int

    @Query(
        """
        UPDATE programs
        SET position = :position, updatedAt = :at
        WHERE id = :id AND deletedAt IS NULL
        """,
    )
    suspend fun setProgramPosition(id: String, position: Int, at: Long): Int

    /**
     * Writes the whole order in one transaction, so a move cannot half-apply (ROADMAP P3.12).
     *
     * The whole list rather than a swap: a database restored from a file written before programs
     * could be ordered carries every row at position 0, and swapping two zeros is a no-op that
     * leaves the up/down controls dead. Re-numbering from the displayed order repairs that on
     * the first move.
     */
    @Transaction
    suspend fun resequencePrograms(order: List<Pair<String, Int>>, at: Long) {
        order.forEach { (id, position) -> setProgramPosition(id = id, position = position, at = at) }
    }

    /**
     * Next free slot position **within one phase week**; -1 when that week has no days.
     *
     * A position is a day's place inside its week (ROADMAP N292), so week 1 and week 2 each start at
     * zero. `IS` rather than `=` because the week is nullable: a program with no phases keeps its
     * single, unnumbered week.
     */
    @Query(
        """
        SELECT COALESCE(MAX(position), -1) FROM program_slots
        WHERE programId = :programId AND phaseWeek IS :phaseWeek
        """,
    )
    suspend fun maxSlotPosition(programId: String, phaseWeek: Int?): Int

    /** How many of a program's live days name a phase week (ROADMAP N292). */
    @Query(
        """
        SELECT COUNT(*) FROM program_slots
        WHERE programId = :programId AND phaseWeek IS NOT NULL AND deletedAt IS NULL
        """,
    )
    suspend fun countPhasedSlots(programId: String): Int

    /**
     * Gives the days of a program without phases their implicit week (ROADMAP N292).
     *
     * Called once, in the transaction that authors the program's first phased day: the old days are
     * week 1, which is exactly what they were. **Deleted rows are included**: they still travel in a
     * backup, and a deleted pre-phase day left null would make the file look mixed and be refused.
     */
    @Query(
        """
        UPDATE program_slots
        SET phaseWeek = 1, updatedAt = :at
        WHERE programId = :programId AND phaseWeek IS NULL
        """,
    )
    suspend fun assignUnphasedToFirstWeek(programId: String, at: Long)

    /** Removes one authored week's days; the templates they name stay in the library (N292). */
    @Query(
        """
        UPDATE program_slots
        SET deletedAt = :at, updatedAt = :at
        WHERE programId = :programId AND phaseWeek = :phaseWeek AND deletedAt IS NULL
        """,
    )
    suspend fun softDeletePhaseWeek(programId: String, phaseWeek: Int, at: Long)

    /** Renumbers the weeks after a removed one, so authored weeks stay contiguous (N292). */
    @Query(
        """
        UPDATE program_slots
        SET phaseWeek = phaseWeek - 1, updatedAt = :at
        WHERE programId = :programId AND phaseWeek > :afterWeek AND deletedAt IS NULL
        """,
    )
    suspend fun shiftPhaseWeeksAfter(programId: String, afterWeek: Int, at: Long)

    /** Pins a slot to a weekday, or makes it order-only (P3.3). */
    @Query(
        """
        UPDATE program_slots
        SET weekday = :weekday, updatedAt = :at
        WHERE id = :id AND deletedAt IS NULL
        """,
    )
    suspend fun setSlotWeekday(id: String, weekday: DayOfWeek?, at: Long): Int

    @Query(
        """
        UPDATE program_slots
        SET position = :position, updatedAt = :at
        WHERE id = :id AND deletedAt IS NULL
        """,
    )
    suspend fun setSlotPosition(id: String, position: Int, at: Long): Int

    @Query(
        """
        UPDATE program_slots
        SET deletedAt = :at, updatedAt = :at
        WHERE id = :id AND deletedAt IS NULL
        """,
    )
    suspend fun softDeleteSlot(id: String, at: Long): Int

    /** Swaps two slots in one transaction, so a reorder cannot half-move (P3.3). */
    @Transaction
    suspend fun swapSlotPositions(
        firstId: String,
        firstPosition: Int,
        secondId: String,
        secondPosition: Int,
        at: Long,
    ) {
        setSlotPosition(id = firstId, position = firstPosition, at = at)
        setSlotPosition(id = secondId, position = secondPosition, at = at)
    }

    /**
     * Every session that was started from a template and began in [fromMillis, toMillis).
     *
     * The range is deliberately generous by a day at each end: a week is taken in the
     * session's own zone (N25), so a session performed near midnight in another zone can
     * belong to a week the device's own clock does not. The exact bucketing happens in
     * Kotlin, where the zone is known per row.
     */
    @Query(QuerySql.SESSIONS_STARTED_BETWEEN)
    suspend fun sessionsStartedBetween(fromMillis: Long, toMillis: Long): List<ProgramSessionRow>

    /**
     * Every **finished** session that began in [fromMillis, toMillis), template or not (P3.5).
     *
     * Unlike [sessionsStartedBetween] this does not filter on `templateId`: a session started by
     * hand still marks a trained day, and the calendar needs no schedule to draw it. It does
     * filter on `finishedAt`, because adherence asks whether the training happened — an
     * abandoned start is a miss, which is deliberately stricter than the prompt's "did you
     * start it". A null `templateId` resolves no occurrence; the caller decides that.
     *
     * `activity` **is** selected here (N142): this is the read the calendar colours a day from, and the
     * column belongs on the row type of the query that feeds it, not on its sibling.
     */
    @Query(
        """
        SELECT id AS sessionId,
               templateId AS templateId,
               startedAt AS startedAt,
               zoneOffsetMinutes AS zoneOffsetMinutes,
               activity AS activity
        FROM workout_sessions
        WHERE deletedAt IS NULL
          AND finishedAt IS NOT NULL
          AND startedAt >= :fromMillis
          AND startedAt < :toMillis
        ORDER BY startedAt ASC
        """,
    )
    suspend fun finishedSessionsBetween(fromMillis: Long, toMillis: Long): List<FinishedSessionRow>

    /**
     * Every **finished** session started from one template, oldest first, excluding [currentSessionId]
     * (ROADMAP P3.8).
     *
     * What a slot's own history is read from: a session names only the template it was started from
     * (P3.3), so which *slot* it belongs to is settled by [ProgramSchedule.sessionAssignments] in
     * Kotlin, where the week and the slot's weekday are known.
     */
    @Query(
        """
        SELECT id AS sessionId,
               templateId AS templateId,
               startedAt AS startedAt,
               zoneOffsetMinutes AS zoneOffsetMinutes
        FROM workout_sessions
        WHERE templateId = :templateId
          AND finishedAt IS NOT NULL
          AND deletedAt IS NULL
          AND id <> :currentSessionId
        ORDER BY startedAt ASC
        """,
    )
    suspend fun finishedSessionsForTemplate(
        templateId: String,
        currentSessionId: String,
    ): List<ProgramSessionRow>
}
