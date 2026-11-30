package com.example.androidapp.domain

import com.example.androidapp.domain.model.PlanStall
import com.example.androidapp.domain.model.PrescriptionHistory
import com.example.androidapp.domain.model.TemplateSession
import com.example.androidapp.domain.model.performedOccurrence
import com.example.androidapp.domain.model.progressionSets
import com.example.androidapp.domain.model.stall
import com.example.androidapp.domain.model.stallRun
import com.example.androidapp.domain.repository.ProgramRepository
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.TrendsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The stopped prescriptions in a plan (ROADMAP N237, N304, B351).
 *
 * The rule is the domain's ([stall]); this is the read it needs: each slot's plan, and the sessions that
 * trained each of its movements. Extracted from the program editor so the weekly review can ask the same
 * question of the same rules rather than a second copy (N247), and asked per template by the finish's notice
 * (N305).
 *
 * **A failed read is a failure, not "no stall."** The first cut swallowed the trends error into an empty
 * session list, so a storage fault made the editor and the week review say the plan was moving. The result
 * is a [DataResult] now, and the callers show the error rather than inventing an answer.
 *
 * The program's read answers with **every** stall (N310), because each one is now a decision the card can
 * offer; the finish's notice answers per template for the same reason, and the two surfaces cannot disagree
 * about which lifts stopped.
 */
@Singleton
class PlanStallFinder @Inject constructor(
    private val programs: ProgramRepository,
    private val templates: TemplateRepository,
    private val trends: TrendsRepository,
) {

    /**
     * Every stall in a program's plans, in the program's slot order and each plan's exercise order
     * (ROADMAP N310, amending N237's "one stall, not a list").
     *
     * The stall card now lists them all: each is a decision the lifter can take, and hiding the second one
     * behind the first made the screen say less than it knew. A template used by two slots answers once —
     * the plan is the same plan — so the list is distinct by the plan's exercise row.
     */
    suspend fun stallsForProgram(programId: String): DataResult<List<PlanStall>> = dataResultOf {
        val templateIds = programs.observeSlots(programId).first()
            .mapNotNull { it.templateId }
            .distinct()
        val reads = templateIds.map { stallsForTemplate(it) }
        // Every plan is read before the answer is chosen: one failure is the answer, rather than a
        // short-circuit that would hide a later read's fault behind an earlier "no stall".
        reads.filterIsInstance<DataResult.Failure>()
            .firstOrNull()
            ?.let { throw it.error.asThrowable() }
        reads.filterIsInstance<DataResult.Success<List<PlanStall>>>()
            .flatMap { it.data }
            .distinctBy { it.templateExerciseId }
    }

    /**
     * Every stall in one workout's plan, in the plan's exercise order (N304, N305).
     *
     * Empty is a normal answer: a plan with fewer sessions than the rule needs cannot have one, and a plan
     * with no eligible exercise has nothing to report.
     */
    suspend fun stallsForTemplate(templateId: String): DataResult<List<PlanStall>> = dataResultOf {
        historiesFor(templateId).mapNotNull { history -> history.stall() }
    }

    /**
     * The open no-progress run for each plan row whose run is non-zero (ROADMAP N392).
     *
     * The same walk as [stallsForTemplate], with two differences: it answers before the threshold, so a lift
     * one or two sessions into a run has a mark, and [current] is appended to the stored sessions because the
     * exercise just *Done* is not a finished session yet. A run of zero is omitted — the absence of a mark is
     * what says the plan is still moving. [current] must be the session's own order and exercises, the same
     * shape [TrendsRepository.templateSessions] returns, so a repeated movement pairs by occurrence (B446).
     */
    suspend fun stallRunsForTemplate(
        templateId: String,
        current: TemplateSession? = null,
    ): DataResult<Map<String, Int>> = dataResultOf {
        historiesFor(templateId, current)
            .mapNotNull { history ->
                history.stallRun().takeIf { it > 0 }?.let { run -> history.templateExerciseId to run }
            }
            .toMap()
    }

    /**
     * The rule's histories for this plan, newest session last.
     *
     * [current] is the running session, appended for the note the finish's *Done* reads back (N392). The
     * stored read answers only finished sessions, so without it the mark would lag the session that grew it.
     */
    private suspend fun historiesFor(
        templateId: String,
        current: TemplateSession? = null,
    ): List<PrescriptionHistory> {
        val planned = templates.observeExercises(templateId).first()
        val stored = when (val read = trends.templateSessions(templateId)) {
            is DataResult.Failure -> throw read.error.asThrowable()
            is DataResult.Success -> read.data
        }
        val sessions = (stored.filterNot { it.sessionId == current?.sessionId } + listOfNotNull(current))
            .sortedBy { it.startedAt }
        val prescriptions = prescriptionsFor(sessions)
        // Each plan row reads its own occurrence of the movement (B446): a plan may name it twice (N54), and
        // the second row's history is not the first row's. The rule itself is in [stallRun].
        val occurrences = mutableMapOf<String, Int>()
        return planned.map { exercise ->
            val occurrence = occurrences.getOrDefault(exercise.exerciseId, 0)
            occurrences[exercise.exerciseId] = occurrence + 1
            // One entry per session that **trained** the movement: absence is not a failure.
            val performed = sessions.mapNotNull { session ->
                session.performedOccurrence(exercise.exerciseId, occurrence)
            }
            PrescriptionHistory(
                exerciseName = exercise.exerciseName,
                planned = exercise.progressionSets(),
                performedBySession = performed.map { it.sets },
                // The plan each session was trained under, not the one that has moved since (B471).
                plannedBySession = performed.map { row ->
                    row.sessionExerciseId?.let { prescriptions[it] }
                },
                // The movement's own answer (N235): Off is never counted (N304).
                progressionMode = exercise.progressionMode,
                templateId = exercise.templateId,
                templateExerciseId = exercise.id,
                exerciseId = exercise.exerciseId,
            )
        }
    }

    /** The prescriptions this plan's sessions started under, keyed by session exercise (B471). */
    private suspend fun prescriptionsFor(
        sessions: List<TemplateSession>,
    ) = when (
        val read = trends.prescriptions(
            sessions.flatMap { session -> session.performed.mapNotNull { it.sessionExerciseId } },
        )
    ) {
        is DataResult.Failure -> throw read.error.asThrowable()
        is DataResult.Success -> read.data
    }
}
