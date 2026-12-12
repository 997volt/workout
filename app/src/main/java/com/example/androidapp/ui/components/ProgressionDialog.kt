package com.example.androidapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.DurationFormat
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.PendingProgression
import com.example.androidapp.domain.model.ProgressionDirection
import com.example.androidapp.domain.model.ProgressionMiss
import com.example.androidapp.domain.model.ProgressionPlanSet
import com.example.androidapp.domain.model.ProgressionSetPrompt

/**
 * The next step each planned set earned, as the lifter's decision (ROADMAP N50, N74).
 *
 * *Done* opens this where a plan can answer it, with **one row per working set**: what the plan
 * asked, what was done, and — where there is one — the step that set earned on its own. A set below
 * its rep range's ceiling offers the **rep**, a set at the ceiling offers the **weight** that starts
 * the range again, and a set that earned nothing says why rather than standing empty.
 *
 * **Picking is not writing.** A tap selects a step — drawn as the value it would set — and only
 * *Done* writes them all and closes the exercise; *Not now*, a tap outside and the back gesture all
 * mean "write nothing", which is the shape the skip prompt already uses. That is what makes the
 * question answerable per set: the lifter reads the whole answer before taking it, and a step written
 * the moment it was tapped would re-arm the very offer it just answered.
 *
 * The rating is not here (N8): *How did that feel?* belongs to the exercise's own row, opened when the
 * lifter reaches for it, so leaving the exercise never asks for one.
 *
 * Every control is addressed by a test tag rather than by its English wording, and each chip's label
 * names what accepting it does — the load it would set and the reps it would restart at, or the rep
 * target it would raise — so a screen reader hears the decision rather than a bare "increase". A
 * chip's selected state is what says which step is picked.
 */
@Composable
fun ProgressionDialog(
    progression: PendingProgression,
    onToggle: (String, ProgressionDirection) -> Unit,
    onSelectAll: (ProgressionDirection) -> Unit,
    onSelectEveryOffer: () -> Unit,
    onConfirm: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        // Dismissing declines rather than choosing: a question that picks for the lifter when they tap
        // away is not a question.
        onDismissRequest = onNotNow,
        title = { Text(stringResource(R.string.progression_title, progression.exerciseName)) },
        text = {
            ProgressionBody(
                progression = progression,
                onToggle = onToggle,
                onSelectAll = onSelectAll,
                onSelectEveryOffer = onSelectEveryOffer,
            )
        },
        confirmButton = {
            AppTextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag(TestTags.Progression.CONFIRM),
            ) {
                Text(stringResource(R.string.progression_confirm))
            }
        },
        dismissButton = {
            AppTextButton(
                onClick = onNotNow,
                modifier = Modifier.testTag(TestTags.Progression.NOT_NOW),
            ) {
                Text(stringResource(R.string.progression_not_now))
            }
        },
    )
}

/**
 * Every working set, and the bulk choices above them.
 *
 * Scrollable because a plan may prescribe more sets than fit a dialog, and a set a lifter cannot
 * reach is a set the question does not ask about.
 */
@Composable
private fun ProgressionBody(
    progression: PendingProgression,
    onToggle: (String, ProgressionDirection) -> Unit,
    onSelectAll: (ProgressionDirection) -> Unit,
    onSelectEveryOffer: () -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BulkChoices(
            progression = progression,
            onSelectAll = onSelectAll,
            onSelectEveryOffer = onSelectEveryOffer,
        )
        // One reason every set missed for is stated once, above them (N226): the rows then carry only what
        // the plan asked and what was done, which is what a lifter reads them for.
        progression.sharedMiss?.let { shared ->
            shared.miss?.let { miss ->
                Text(
                    text = missLine(prompt = shared, miss = miss, unit = progression.unit),
                    modifier = Modifier.testTag(TestTags.Progression.SHARED_MISS),
                )
            }
        }
        progression.sets.forEachIndexed { index, set ->
            SetRow(
                number = index + 1,
                total = progression.sets.size,
                set = set,
                unit = progression.unit,
                sharedMiss = progression.sharedMiss?.miss,
                onToggle = onToggle,
            )
        }
    }
}

/**
 * The plan-wide choices, offered only where the same step fits more than one set (N74).
 *
 * A plan whose sets share a target would otherwise ask for the same tap three times, so each
 * direction gets one control that picks it wherever it is offered — and only there: a set below its
 * ceiling has no weight step to take, and a bodyweight set no load at all.
 */
@Composable
private fun BulkChoices(
    progression: PendingProgression,
    onSelectAll: (ProgressionDirection) -> Unit,
    onSelectEveryOffer: () -> Unit,
) {
    val loads = progression.offering(ProgressionDirection.LOAD)
    val reps = progression.offering(ProgressionDirection.REPS)
    val holds = progression.offering(ProgressionDirection.SECONDS)
    val every = progression.offeringEvery()
    // The mixed plan is what the *every* control exists for: a plan whose sets share one direction is
    // already answered by that direction's own control (P3.17). A plan that mixes holds and counted sets
    // is mixed too — the directions are the three a set can offer.
    val mixed = listOf(loads, reps, holds).count { it > 0 } >= 2 && every >= 2
    // One control per direction that two or more sets share, or the mixed answer.
    val anyBulk = loads >= 2 || reps >= 2 || holds >= 2
    if (!anyBulk && !mixed) return

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (mixed) {
            AppTextButton(
                onClick = onSelectEveryOffer,
                modifier = Modifier.testTag(TestTags.Progression.EVERY),
            ) {
                Text(pluralStringResource(R.plurals.progression_all_every, every, every))
            }
        }
        if (loads >= 2) {
            AppTextButton(
                onClick = { onSelectAll(ProgressionDirection.LOAD) },
                modifier = Modifier.testTag(TestTags.Progression.LOAD_ALL),
            ) {
                Text(pluralStringResource(R.plurals.progression_all_load, loads, loads))
            }
        }
        if (reps >= 2) {
            AppTextButton(
                onClick = { onSelectAll(ProgressionDirection.REPS) },
                modifier = Modifier.testTag(TestTags.Progression.REPS_ALL),
            ) {
                Text(pluralStringResource(R.plurals.progression_all_reps, reps, reps))
            }
        }
        if (holds >= 2) {
            AppTextButton(
                onClick = { onSelectAll(ProgressionDirection.SECONDS) },
                modifier = Modifier.testTag(TestTags.Progression.SECONDS_ALL),
            ) {
                Text(pluralStringResource(R.plurals.progression_all_holds, holds, holds))
            }
        }
    }
}

/**
 * One working set: its number, the plan, what was done, and the step it earned or the reason it
 * earned none (N74).
 *
 * The number is here because the old prompt named no set at all: it stated one plan line and one done
 * line and left the lifter to guess which of their three sets it was talking about.
 */
@Composable
private fun SetRow(
    number: Int,
    total: Int,
    set: PendingProgression.PendingSet,
    unit: WeightUnit,
    /** The reason stated above every row, whose own sentence this row then leaves out (N226). */
    sharedMiss: ProgressionMiss?,
    onToggle: (String, ProgressionDirection) -> Unit,
) {
    val planned = set.prompt.planned
    val planId = set.planId
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.testTag(TestTags.Progression.set(planId ?: "extra-$number")),
    ) {
        Text(
            text = stringResource(R.string.progression_set, number, total),
            style = MaterialTheme.typography.titleSmall,
        )
        planned?.let {
            Text(
                text = stringResource(R.string.progression_plan, plannedLine(it, unit)),
                modifier = Modifier.testTag(TestTags.Progression.plan(it.setId)),
            )
        }
        set.prompt.performed?.let { done ->
            Text(
                text = stringResource(
                    R.string.progression_done,
                    setLine(
                        reps = done.reps,
                        weightGrams = done.weightGrams,
                        assistanceGrams = done.assistanceGrams,
                        rpeHalves = done.rpeHalves,
                        unit = unit,
                        durationSeconds = done.durationSeconds,
                    ),
                ),
                modifier = planId?.let { Modifier.testTag(TestTags.Progression.done(it)) } ?: Modifier,
            )
        }
        when {
            set.applied -> Text(stringResource(R.string.progression_applied))
            set.prompt.offer != null && planId != null ->
                ChoiceChips(set = set, planId = planId, unit = unit, onToggle = onToggle)

            // Stated once above the sets when it is the reason they all share (N226).
            else -> set.prompt.miss?.takeIf { it != sharedMiss }?.let { miss -> Text(missLine(set.prompt, miss, unit)) }
        }
    }
}

/** The two directions one set can offer, each drawn as the value it would write (N74). */
@Composable
private fun ChoiceChips(
    set: PendingProgression.PendingSet,
    planId: String,
    unit: WeightUnit,
    onToggle: (String, ProgressionDirection) -> Unit,
) {
    val offer = set.prompt.offer ?: return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        offer.reps?.let { step ->
            AppFilterChip(
                selected = set.direction == ProgressionDirection.REPS,
                onClick = { onToggle(planId, ProgressionDirection.REPS) },
                label = pluralStringResource(R.plurals.progression_choose_reps, step.to, step.to),
                testTag = TestTags.Progression.reps(planId),
            )
        }
        // A hold's step is seconds (N242), and it is the whole of a hold offer: the same chip the rep and
        // the load get, because a direction the app offers and cannot draw is a step nobody can take.
        offer.seconds?.let { step ->
            AppFilterChip(
                selected = set.direction == ProgressionDirection.SECONDS,
                onClick = { onToggle(planId, ProgressionDirection.SECONDS) },
                label = stringResource(
                    R.string.progression_choose_hold,
                    DurationFormat.ofSeconds(step.to.toLong()),
                ),
                testTag = TestTags.Progression.seconds(planId),
            )
        }
        offer.load?.let { step ->
            val restart = set.prompt.planned?.takeIf { it.restartsAtFloor }?.targetRepsMin
            val weight = Weight.format(step.to, unit)
            AppFilterChip(
                selected = set.direction == ProgressionDirection.LOAD,
                onClick = { onToggle(planId, ProgressionDirection.LOAD) },
                label = if (restart == null) {
                    stringResource(R.string.progression_choose_load, weight, unit.label())
                } else {
                    pluralStringResource(
                        R.plurals.progression_choose_load_restart,
                        restart,
                        weight,
                        unit.label(),
                        restart,
                    )
                },
                testTag = TestTags.Progression.load(planId),
            )
        }
    }
}

/**
 * Why a set earned nothing, as a sentence a lifter can act on (N74, B258).
 *
 * The alternatives are stated with the number the app actually measured — how many reps short, which
 * effort the set went over, how much lighter the bar was, where the range tops out — because "no step"
 * on its own reads as a bug rather than as an answer.
 */
@Composable
internal fun missLine(
    prompt: ProgressionSetPrompt,
    miss: ProgressionMiss,
    unit: WeightUnit,
): String {
    val planned = prompt.planned
    return when (miss) {
        ProgressionMiss.NOT_DONE -> stringResource(R.string.progression_miss_not_done)
        ProgressionMiss.NOT_IN_PLAN -> stringResource(R.string.progression_miss_not_in_plan)
        ProgressionMiss.NO_REP_TARGET -> stringResource(R.string.progression_miss_no_reps)
        ProgressionMiss.NO_TARGET_RPE -> stringResource(R.string.progression_miss_no_rpe)
        ProgressionMiss.UNRATED -> stringResource(R.string.progression_miss_unrated)
        ProgressionMiss.HOLD -> stringResource(R.string.progression_miss_hold)
        ProgressionMiss.HOLD_SHORT -> holdShortLine(prompt, planned)
        ProgressionMiss.REPS_SHORT -> repsShortLine(prompt, planned)
        ProgressionMiss.OVER_TARGET_RPE -> overRpeLine(planned)
        ProgressionMiss.LOAD_SHORT -> loadShortLine(prompt, planned, unit)
        ProgressionMiss.LOAD_IMPLAUSIBLE -> stringResource(R.string.progression_miss_load_implausible)
        ProgressionMiss.RUNG_OF_A_GROUP -> stringResource(R.string.progression_miss_rung)
        ProgressionMiss.TOPPED_OUT -> toppedOutLine(planned)
    }
}

/** "15 seconds short of the plan's hold", with the difference the app measured (ROADMAP N242). */
@Composable
private fun holdShortLine(prompt: ProgressionSetPrompt, planned: ProgressionPlanSet?): String {
    val asked = planned?.targetDurationSeconds ?: 0
    val held = prompt.performed?.durationSeconds ?: 0
    return stringResource(
        R.string.progression_miss_hold_short,
        DurationFormat.ofSeconds((asked - held).coerceAtLeast(1).toLong()),
    )
}

/** "25 kg short of the plan's load", with the difference the app measured (B258). */
@Composable
private fun loadShortLine(
    prompt: ProgressionSetPrompt,
    planned: ProgressionPlanSet?,
    unit: WeightUnit,
): String {
    val asked = planned?.targetWeightGrams ?: 0L
    val short = (asked - (prompt.performed?.weightGrams ?: 0L)).coerceAtLeast(1L)
    return stringResource(
        R.string.progression_miss_load_short,
        Weight.format(short, unit),
        unit.label(),
    )
}

/** "N reps short of the plan", with the number the app measured (N74). */
@Composable
private fun repsShortLine(prompt: ProgressionSetPrompt, planned: ProgressionPlanSet?): String {
    val asked = planned?.targetReps ?: 0
    val short = (asked - (prompt.performed?.reps ?: 0)).coerceAtLeast(1)
    return pluralStringResource(R.plurals.progression_miss_reps_short, short, short)
}

/** The effort the set went over, stated in the halves a lifter could have logged (N131). */
@Composable
private fun overRpeLine(planned: ProgressionPlanSet?): String =
    stringResource(R.string.progression_miss_over_rpe, rpeMarker(planned?.targetRpeHalves ?: 0))

/** The range's own ceiling: there is nowhere left to go (N74). */
@Composable
private fun toppedOutLine(planned: ProgressionPlanSet?): String {
    val top = planned?.targetRepsMax ?: 0
    return pluralStringResource(R.plurals.progression_miss_topped_out, top, top)
}

/** One planned set as a line: "5 reps · 100 kg · RPE 8", with whichever parts the plan wrote. */
@Composable
private fun plannedLine(planned: ProgressionPlanSet, unit: WeightUnit): String = setLine(
    reps = planned.targetReps,
    weightGrams = planned.targetWeightGrams,
    assistanceGrams = planned.targetAssistanceGrams,
    rpeHalves = planned.targetRpeHalves,
    unit = unit,
    durationSeconds = planned.targetDurationSeconds,
)

/**
 * One set as a line: "5 reps · 100 kg · RPE 8", with whichever parts are there.
 *
 * Parts rather than a fixed sentence because the plan and the session can each be missing something —
 * a bodyweight movement names no load, an unrated session no RPE — and a placeholder would read as a
 * value nobody entered.
 *
 * A hold states its time and **not** its reps (N242): a timed set writes `reps = 0`, and "0 reps" beside
 * the hold is the number the row did not perform.
 */
@Composable
private fun setLine(
    reps: Int?,
    weightGrams: Long?,
    assistanceGrams: Long?,
    rpeHalves: Int?,
    unit: WeightUnit,
    durationSeconds: Int? = null,
): String {
    val repsPart = reps?.takeIf { durationSeconds == null }?.let {
        pluralStringResource(R.plurals.progression_reps_value, it, it)
    }
    val weightPart = weightGrams?.let {
        stringResource(
            R.string.progression_weight_value,
            Weight.display(it, assistanceGrams ?: 0L, unit),
            unit.label(),
        )
    }
    val holdPart = durationSeconds?.let {
        stringResource(R.string.set_hold_value, DurationFormat.ofSeconds(it.toLong()))
    }
    val rpePart = rpeHalves?.let { rpeMarker(it) }
    return listOfNotNull(repsPart, weightPart, holdPart, rpePart).joinToString(" · ")
}
