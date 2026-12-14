package com.example.androidapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.ui.components.AppCard
import com.example.androidapp.ui.components.AppRow
import com.example.androidapp.ui.components.AppTextButton
import com.example.androidapp.ui.components.IconTile
import com.example.androidapp.ui.components.SectionHeader
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.longLabel
import com.example.androidapp.ui.components.shortLabel
import com.example.androidapp.ui.theme.TileAccent

/**
 * The home list and the rows it is made of.
 *
 * Its own file because the screen beside it — route, scaffold, dialogs, menu and the start bar
 * — is already at the length this project allows a file to be, and these five composables are a
 * coherent other half: everything here is about drawing one workout, scheduled or done.
 */

/**
 * Today's plans and the ways in, in one list (ROADMAP N16, N102).
 *
 * Split out of the body because the two halves together are long enough to be their own composable — and
 * because "what is scheduled" and "where else can I go" are different questions that happen to share a
 * scroll.
 */
@Composable
internal fun HomeBody(
    state: WorkoutsHomeUiState,
    onStartWorkout: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenMeasurements: () -> Unit,
    onMeasureToday: () -> Unit,
    onOpenWeeklyReview: () -> Unit,
    onStartTemplate: (TodayPlan) -> Unit,
    onSubstitute: (TodayPlan) -> Unit,
    onSkipBlock: (TodayPlan) -> Unit,
    onStartCatchUp: (TodayPlan) -> Unit,
    onSkipOccurrence: (TodayPlan) -> Unit,
    onOpenPlannedWorkout: (TodayPlan) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag(TestTags.HOME_LIST),
        // Rows are cards now, so the list owns the page margins that a plain ListItem used to
        // supply for itself — and the bottom inset is the bar's job, through the scaffold.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val actions = TodayActions(
            onMeasureToday = onMeasureToday,
            onStartTemplate = onStartTemplate,
            onSubstitute = onSubstitute,
            onSkipBlock = onSkipBlock,
            catchUp = CatchUpActions(onStart = onStartCatchUp, onSkip = onSkipOccurrence),
            onOpenPlannedWorkout = onOpenPlannedWorkout,
        )
        // **The day is always at the foot** (N115, amended by B239). The day's work belongs under the
        // thumb, and the record row and the rest-day line are the same block rather than a header, so they
        // travel with it: a lifter who checks "what am I training" and "what did I weigh" finds both in one
        // place, every day. B182 led with the block when the plan was empty, to keep those rows on a compact
        // screen; the cost of this rule is that scroll, and the trade accepts it, because two rows that swap
        // ends from one day to the next are worse than two rows consistently below the fold.
        if (state.isExemptWeek) {
            // The week is exempt, not the work: the cards are still the program's full workouts, so
            // the banner is a statement about the record rather than a label on a session (N300).
            item(key = "exempt_week") { ExemptWeekBanner() }
        }
        wayInItems(
            // Starting is offered only while nothing is running (B101): the bar's Resume pill is the same
            // action, and a second row for it would be the pill under the wrong label.
            showStart = state.activeWorkout == null,
            actions = WayInActions(
                onStartWorkout = onStartWorkout,
                onOpenPrograms = onOpenPrograms,
                onOpenTemplates = onOpenTemplates,
                onOpenMeasurements = onOpenMeasurements,
            ),
        )
        planItems(state, actions)
        // The week's read, at the foot with the day's block: a screen about training is also the place to
        // look back over it (N247).
        item(key = "weekly_review") {
            AppRow(
                headline = stringResource(R.string.weekly_review_entry),
                supporting = stringResource(R.string.weekly_review_entry_hint),
                leading = { IconTile(icon = Icons.Filled.DateRange, accent = ZONE_TODAY) },
                onClick = onOpenWeeklyReview,
                onClickLabel = stringResource(R.string.weekly_review_open),
                testTag = TestTags.HOME_WEEKLY_REVIEW,
            )
        }
    }
}

/** The sentence home owed an exempt week: the training is real, the score is not (ROADMAP N300). */
@Composable
private fun ExemptWeekBanner() {
    AppCard(modifier = Modifier.testTag(TestTags.HOME_EXEMPT_WEEK)) {
        Text(
            text = stringResource(R.string.home_exempt_week_title),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = stringResource(R.string.home_exempt_week_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Today's plan, headed by the weekday (ROADMAP N115, P3.3, N125), or a line saying there is none (N126).
 *
 * **The one answer home gives to "what am I doing today".** Until N125 there was a second — a next-up row
 * per active program with nothing scheduled today — and the two were shown on opposite conditions. The row
 * is gone: a day's workout is the question this screen is for, and a program's position on some other day
 * is an answer nothing on the screen can act on. What that costs is named rather than discovered: a program
 * with no weekday, and every rest day of one that has them, is reached through the Programs screen now
 * (P3.9's home surface is superseded).
 *
 * It sits at the **foot** of the list, always (N115, B239): the day's work belongs under the thumb, and the
 * record row and the "nothing scheduled" line are part of that block rather than a header above the ways in.
 * B182 led with it on an empty day so a compact screen could not push the record row out of sight; that made
 * the same two rows change ends with the calendar, and this rule pays the scroll instead.
 *
 * An empty day used to draw nothing at all, which read as a screen that simply ended; it says which kind of
 * empty it is now, because "nothing is followed" and "followed, and today is rest" are different facts
 * ([WorkoutsHomeUiState.planIsRestDay]).
 */
private fun LazyListScope.planItems(
    state: WorkoutsHomeUiState,
    actions: TodayActions,
) {
    if (state.todaysPlan.isEmpty()) {
        if (state.todayDone) {
            // N408: the day's plan was trained, so it is no longer offered as something still to do — and
            // the empty day says the training is done rather than that nothing was scheduled.
            item(key = "today_done") {
                TodayDoneLine(nextSession = state.nextSession)
            }
        } else {
            // No heading: an empty *Today · Monday* would be a promise the app cannot keep (N115), and the
            // line names the day itself.
            item(key = "no_plan") {
                NoPlanLine(
                    restDay = state.planIsRestDay,
                    nextSession = state.nextSession,
                    finishedBlocks = state.finishedBlocks,
                )
            }
        }
    } else {
        item(key = "today") {
            SectionHeader(text = stringResource(R.string.home_today, state.today.longLabel()))
        }
        items(state.todaysPlan.size, key = { state.todaysPlan[it].id }) { index ->
            val plan = state.todaysPlan[index]
            TodayPlanCard(
                plan = plan,
                onOpen = { actions.onOpenPlannedWorkout(plan) },
                onStart = { actions.onStartTemplate(plan) },
                onSubstitute = { actions.onSubstitute(plan) },
                onSkipBlock = { actions.onSkipBlock(plan) },
            )
        }
    }
    // **The week's own undone work, under the day rather than above it** (N115, N399): the day keeps the
    // place B239 gave it, and a workout that is still there tomorrow is exactly what this card is for. It is
    // drawn on a rest day too, which is when it is most useful.
    state.catchUp?.let { catchUp ->
        item(key = "catch_up:" + catchUp.plan.id) {
            CatchUpCard(
                plan = catchUp.plan,
                remaining = catchUp.remaining,
                onOpen = { actions.onOpenPlannedWorkout(catchUp.plan) },
                onStart = { actions.catchUp.onStart(catchUp.plan) },
                onSkip = { actions.catchUp.onSkip(catchUp.plan) },
            )
        }
    }
    // Under the day's own workout (N138), and still there once the day is written (B182).
    measureTodayRow(recorded = state.todayIsMeasured, onMeasureToday = actions.onMeasureToday)
}

/**
 * The two colour zones this screen reads in (N139).
 *
 * Each row used to carry a colour of its own — Programs teal, Templates sky, Measurements coral, start-empty
 * indigo — which said "four different things" where the screen means two: **the ways in**, and **today**. The
 * accent now says which zone a row is in, so the green ones are places to go and the blue ones are the day.
 */
private val ZONE_WAY_IN = TileAccent.Teal

private val ZONE_TODAY = TileAccent.Sky

/**
 * What the plan surface says on a day with nothing on it (ROADMAP N126).
 *
 * Quiet on purpose: a card here would compete with the ways in above for the day's attention, and this is
 * the absence of a plan rather than a fourth destination.
 */
@Composable
private fun NoPlanLine(
    restDay: Boolean,
    nextSession: NextSession?,
    finishedBlocks: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag(TestTags.HOME_NO_PLAN),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(if (restDay) R.string.home_rest_day else R.string.home_no_plan),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = restHint(restDay, nextSession),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (finishedBlocks.isNotEmpty()) {
            // A block with nothing left is not a rest day: nothing is coming, and that is the fact the
            // line exists for (B197).
            Text(
                text = stringResource(R.string.home_block_finished, finishedBlocks.joinToString(", ")),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The day's own line once its plan has been trained (ROADMAP N408).
 *
 * Not the rest line and not the "nothing planned" line: the work happened, and the day is closed. The next
 * session is named where a program knows it, for the same reason a rest day names it (N177) — the question
 * after "done" is when the next one is.
 */
@Composable
private fun TodayDoneLine(nextSession: NextSession?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag(TestTags.HOME_TODAY_DONE),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.home_today_done),
            style = MaterialTheme.typography.bodyLarge,
        )
        nextSession?.let { next ->
            Text(
                text = stringResource(
                    R.string.home_rest_day_next,
                    next.weekday.longLabel(),
                    next.name,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The line under the rest heading: what is coming, when a program knows (ROADMAP N177).
 *
 * A rest day that names the next session is the sentence a lifter opens the app for on an off day;
 * "your program schedules nothing today" is true and answers nothing. A day with no program followed
 * keeps the line that says how to start one.
 */
@Composable
private fun restHint(restDay: Boolean, nextSession: NextSession?): String = when {
    !restDay -> stringResource(R.string.home_no_plan_hint)
    nextSession == null -> stringResource(R.string.home_rest_day_hint)
    else -> stringResource(
        R.string.home_rest_day_next,
        nextSession.weekday.longLabel(),
        nextSession.name,
    )
}

/**
 * One scheduled workout, as a card.
 *
 * The name is the way into the plan and the button underneath is the way to start it, which is the two
 * gestures **looking and starting** have always been here (N55): the card states what the workout is, and
 * tapping it answers "what is in it" without starting anything (N127). The subtitle names the program when
 * there is one, because two programs can schedule the same workout on the same day (P3.12).
 *
 * The row's two actions sit *under* its name rather than beside it. Beside it they were
 * competing with the name for the width of the card, and "Substitute" plus "Start" left the
 * thing being started with about ninety dp — enough for one short word. Underneath, the name
 * gets the card and the actions get a line of their own.
 */
@Composable
private fun TodayPlanCard(
    plan: TodayPlan,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onSubstitute: () -> Unit,
    onSkipBlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlanCardContent(plan = plan, onOpen = onOpen, modifier = modifier) {
        PlanCardActions(
            plan = plan,
            onStart = onStart,
            onSubstitute = onSubstitute,
            onSkipBlock = onSkipBlock,
        )
    }
}

/**
 * The week's missed workout, kept on the screen the day after it was scheduled (ROADMAP N399).
 *
 * It is an ordinary plan card — the same name, subtitle and preview — with the week's own two answers
 * instead of the day's: **Start**, which goes through the gate marked as the answer to the miss so the
 * question is not asked twice, and **Skip**, which writes the day off the way *Continue* writes off a whole
 * week. Substitute stays on the day's own card: a missed day is either done or let go, and training
 * something else is starting something else.
 */
@Composable
private fun CatchUpCard(
    plan: TodayPlan,
    remaining: Int,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        PlanCardContent(plan = plan, onOpen = onOpen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag(TestTags.Home.skipCatchUp(plan.id)),
                ) {
                    Text(stringResource(R.string.home_catch_up_skip))
                }
                Button(
                    onClick = onStart,
                    // The same tonal container today's Start wears: one action, one colour (N83).
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .testTag(TestTags.Home.startCatchUp(plan.id)),
                ) {
                    Text(stringResource(R.string.home_plan_start))
                }
            }
        }
        if (remaining > 0) {
            // The rest of the week is a count, not a list: a week off must not turn home into a backlog.
            Text(
                text = pluralStringResource(R.plurals.home_catch_up_more, remaining, remaining),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = 16.dp, top = 4.dp)
                    .testTag(TestTags.Home.CATCH_UP_MORE),
            )
        }
    }
}

/**
 * A plan card's name, supporting line and preview gesture, shared by both cards that carry one (N399).
 *
 * The actions are the caller's: the day's card offers substitute and start, the catch-up card offers start
 * and skip, and everything above them is the same sentence about the same kind of thing.
 */
@Composable
private fun PlanCardContent(
    plan: TodayPlan,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
) {
    val exercises = pluralStringResource(
        R.plurals.home_plan_exercises,
        plan.exerciseCount,
        plan.exerciseCount,
    )
    // The whole heading is the field, so the target is the row rather than a caption inside it, and
    // `clickable` carries an `onClickLabel` because the headline names the workout and never the action
    // (the rule every row here follows).
    val openLabel = stringResource(R.string.home_plan_open, plan.name)
    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.Home.planPreview(plan.id))
                .clickable(onClickLabel = openLabel, onClick = onOpen),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(icon = Icons.Filled.FitnessCenter, accent = ZONE_TODAY)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(text = plan.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = planSubtitle(plan, exercises),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        actions()
    }
}

/**
 * A plan card's actions (B195): substitute when the event is keyed to a slot and a week, skip when
 * it is a block's session that happens once, and start always.
 *
 * Extracted from the card because the block's Skip took it past the method ceiling, and because the
 * three are one row: which of them a card offers is the difference between a weekly occurrence and a
 * session in a block.
 */
// The row's three actions and the one confirmation they need; the card was already split here for the
// ceiling (B195), and the dialog is one more branch on the same row.
@Suppress("LongMethod")
@Composable
private fun PlanCardActions(
    plan: TodayPlan,
    onStart: () -> Unit,
    onSubstitute: () -> Unit,
    onSkipBlock: () -> Unit,
) {
    var confirmingSkip by rememberSaveable(plan.id) { mutableStateOf(false) }
    val skipLabel = if (plan.isSequence) {
        stringResource(
            R.string.home_block_skip_label,
            plan.sequencePosition ?: 1,
            plan.sequenceLength ?: 1,
        )
    } else {
        ""
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Only a program slot can be substituted: the event is keyed by slot and week
        // (P3.11), and a pinned plan has no slot to key it by. A block's session offers none
        // either (N176): its slot happens once, so a week-keyed record would never matter.
        if (plan.slotId != null && !plan.isSequence) {
            AppTextButton(
                onClick = onSubstitute,
                modifier = Modifier.testTag(TestTags.homeSubstitute(plan.id)),
            ) {
                Text(stringResource(R.string.home_substitute))
            }
        }
        // A block's session happens once, so the weekly *Continue* is not its skip: this is
        // the one way past a session that cannot be trained (B195).
        if (plan.isSequence && plan.slotId != null) {
            AppTextButton(
                onClick = { confirmingSkip = true },
                modifier = Modifier
                    .testTag(TestTags.homeSkipBlock(plan.id))
                    .semantics { contentDescription = skipLabel },
            ) {
                Text(stringResource(R.string.home_block_skip))
            }
            if (confirmingSkip) {
                AlertDialog(
                    onDismissRequest = { confirmingSkip = false },
                    title = { Text(stringResource(R.string.home_block_skip_title)) },
                    text = { Text(stringResource(R.string.home_block_skip_body, plan.name)) },
                    confirmButton = {
                        AppTextButton(
                            onClick = {
                                confirmingSkip = false
                                onSkipBlock()
                            },
                            modifier = Modifier.testTag(TestTags.homeSkipConfirm(plan.id)),
                        ) {
                            Text(stringResource(R.string.home_block_skip))
                        }
                    },
                    dismissButton = {
                        AppTextButton(
                            onClick = { confirmingSkip = false },
                            modifier = Modifier.testTag(TestTags.homeSkipCancel(plan.id)),
                        ) {
                            Text(stringResource(R.string.action_cancel))
                        }
                    },
                )
            }
        }
        Button(
            // The row's identity is the slot's, and the whole row travels: what starts
            // is the template, and the slot id travels for the prefill history (P3.3, N73).
            onClick = onStart,
            // Today's planned start and the next-up pill are one action on one plan, so they are one
            // colour (N83): the tonal container *Log set* draws, rather than the accent.
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier
                .padding(start = 4.dp)
                .testTag(TestTags.Home.startPlan(plan.id)),
        ) {
            Text(stringResource(R.string.home_plan_start))
        }
    }
}

/**
 * A card's supporting line: what it plans and which program it belongs to (N127, N147).
 *
 * A deload day says so, because it is not the slot's full session even though it starts like one. The
 * rule is here rather than in the card because the card is at the length this project allows.
 */
@Composable
private fun planSubtitle(plan: TodayPlan, exercises: String): String {
    val summary = plan.programName?.let { "$exercises · $it" } ?: exercises
    val missed = plan.missedOn
    return when {
        plan.isSequence -> sequenceSubtitle(plan, summary)
        // A missed day says which day it was, the way a block's card says when it was due (N176, N399).
        missed != null ->
            stringResource(R.string.home_plan_missed, missed.dayOfWeek.longLabel(), summary)

        plan.isDeload -> stringResource(R.string.home_plan_deload_summary, summary)
        else -> summary
    }
}

/**
 * A block's supporting line: its place in the block, what it plans, and the day it was due (N176).
 *
 * "Day 4 of 9 · 3 exercises · Peak · due Friday" is the sentence a block's card needs, and a weekly
 * card has neither a place nor a due date to say.
 */
@Composable
private fun sequenceSubtitle(plan: TodayPlan, summary: String): String {
    val day = stringResource(
        R.string.home_plan_sequence_day,
        plan.sequencePosition ?: 1,
        plan.sequenceLength ?: 1,
    )
    val placed = stringResource(R.string.home_plan_sequence_summary, day, summary)
    val due = plan.dueDate ?: return placed
    val weekday = due.dayOfWeek.shortLabel()
    return stringResource(
        if (plan.isOverdue) {
            R.string.home_plan_sequence_was_due
        } else {
            R.string.home_plan_sequence_due
        },
        placed,
        weekday,
    )
}

/**
 * The ways in: three destinations and the screen's own primary action (ROADMAP N102).
 *
 * These replace the *Recent* list, and they are the row the recent workouts were: a tile, a name, a line
 * under it and a chevron. A chevron promises a screen, so the three destinations carry one and *Start empty
 * workout* does not — it is the action this screen exists for, and it wears the empty start's own accent
 * (N61) rather than reading as a fourth peer.
 *
 * No section header over them: they are the body rather than a category of content, and a heading over four
 * different destinations would be a label for "miscellaneous".
 *
 * **[showStart] is false while a workout is open** (ROADMAP B101), and that is B43's withholding rather than a
 * gap: the bar already carries *Resume* for the session, and an empty start is find-or-create, so a second row
 * reading *Start empty workout* would perform the pill's own act under the wrong label — the same action twice
 * on one screen, which is what N102's own rule cites as what N42 removed. The three destinations stay, because
 * looking is not starting (N78).
 */
private fun LazyListScope.wayInItems(
    showStart: Boolean,
    actions: WayInActions,
) {
    item(key = "way-in-programs") {
        WayInRow(
            headline = stringResource(R.string.home_programs),
            supporting = stringResource(R.string.home_programs_supporting),
            onClickLabel = stringResource(R.string.home_open, stringResource(R.string.home_programs)),
            icon = Icons.Filled.EventAvailable,
            accent = ZONE_WAY_IN,
            testTag = TestTags.HOME_PROGRAMS,
            onClick = actions.onOpenPrograms,
        )
    }
    item(key = "way-in-templates") {
        WayInRow(
            headline = stringResource(R.string.home_templates),
            supporting = stringResource(R.string.home_templates_supporting),
            onClickLabel = stringResource(R.string.home_open, stringResource(R.string.home_templates)),
            icon = Icons.Filled.FitnessCenter,
            accent = ZONE_WAY_IN,
            testTag = TestTags.HOME_TEMPLATES,
            onClick = actions.onOpenTemplates,
        )
    }
    item(key = "way-in-measurements") {
        WayInRow(
            headline = stringResource(R.string.measurements_title),
            supporting = stringResource(R.string.home_measurements_supporting),
            onClickLabel = stringResource(R.string.home_open, stringResource(R.string.measurements_title)),
            icon = Icons.Filled.Straighten,
            accent = ZONE_WAY_IN,
            testTag = TestTags.HOME_MEASUREMENTS,
            onClick = actions.onOpenMeasurements,
        )
    }
    if (showStart) startEmptyRow(onStartWorkout = actions.onStartWorkout)
}

/**
 * Starting a workout with nothing planned (ROADMAP N102).
 *
 * Split out of the ways in with the row below it: together they were past the length this project allows a
 * function, and each carries reasoning of its own.
 */
private fun LazyListScope.startEmptyRow(onStartWorkout: () -> Unit) {
    item(key = "way-in-start") {
        WayInRow(
            // The row names its own action, so its label is that name rather than a second "Open".
            headline = stringResource(R.string.home_start_empty_workout),
            supporting = stringResource(R.string.home_start_supporting),
            onClickLabel = stringResource(R.string.home_start_empty_workout),
            icon = Icons.Filled.Add,
            accent = ZONE_WAY_IN,
            testTag = TestTags.HOME_START,
            onClick = onStartWorkout,
            discloses = false,
        )
    }
}

/**
 * The day's measurements, as a row that is always there (ROADMAP N114, B182).
 *
 * It reads as a prompt while today has no entry and as the way back into the entry once it does — the row
 * used to disappear at that point, so a day already written down looked exactly like a screen that had lost
 * the way in. [recorded] chooses the words, and the destination is the same one either way.
 */
private fun LazyListScope.measureTodayRow(recorded: Boolean, onMeasureToday: () -> Unit) {
    item(key = "today-measure") {
        val headline = stringResource(
            if (recorded) R.string.home_measure_today_recorded else R.string.home_measure_today,
        )
        WayInRow(
            headline = headline,
            supporting = stringResource(
                if (recorded) {
                    R.string.home_measure_today_recorded_supporting
                } else {
                    R.string.home_measure_today_supporting
                },
            ),
            onClickLabel = headline,
            // The measurements destination's own icon, in today's zone: the same place, today's half of it,
            // rather than a fifth destination.
            icon = Icons.Filled.Straighten,
            accent = ZONE_TODAY,
            testTag = TestTags.HOME_MEASURE_TODAY,
            onClick = onMeasureToday,
        )
    }
}

/**
 * What today's rows do (N138): the plan's own actions, and the row that records the day.
 *
 * One bundle rather than four parameters, the shape [WayInActions] has — and the reason is not the ceiling
 * alone: these are one surface's actions, and a caller that wires three of them has wired the surface.
 *
 * The missed day's two answers arrive as [CatchUpActions] rather than beside these: they belong to the card
 * under the day, which is the week's occurrence and not today's, and a caller that wires today has not wired
 * that one (N399).
 */
internal class TodayActions(
    val onMeasureToday: () -> Unit,
    val onStartTemplate: (TodayPlan) -> Unit,
    val onSubstitute: (TodayPlan) -> Unit,
    val onSkipBlock: (TodayPlan) -> Unit,
    val catchUp: CatchUpActions,
    val onOpenPlannedWorkout: (TodayPlan) -> Unit,
)

/** The catch-up card's two answers: start the missed workout, or let the day go (ROADMAP N399). */
internal class CatchUpActions(
    /** The start *is* the answer the gate would ask for, so it is not asked again (N399). */
    val onStart: (TodayPlan) -> Unit,
    /** Records that the missed day was passed over, which takes its card away (N399). */
    val onSkip: (TodayPlan) -> Unit,
)

/**
 * What the ways in do, bundled (ROADMAP N114).
 *
 * Four callbacks passed one by one pushed the list builder past the parameter ceiling this project sets, and
 * they belong together anyway: every one of them is "where a row goes".
 */
internal class WayInActions(
    val onStartWorkout: () -> Unit,
    val onOpenPrograms: () -> Unit,
    val onOpenTemplates: () -> Unit,
    val onOpenMeasurements: () -> Unit,
)

/**
 * One way in: a tile, a name, a line about it, and a chevron where the tap opens a screen.
 *
 * [discloses] is the whole of the difference between the three destinations and the start — a chevron
 * promises somewhere to go, and a row that begins something has nowhere to promise.
 */
@Composable
private fun WayInRow(
    headline: String,
    supporting: String,
    onClickLabel: String,
    icon: ImageVector,
    accent: TileAccent,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    discloses: Boolean = true,
) {
    AppRow(
        headline = headline,
        supporting = supporting,
        leading = { IconTile(icon = icon, accent = accent) },
        trailing = if (discloses) {
            { DiscloseChevron() }
        } else {
            null
        },
        onClick = onClick,
        // A row's headline names the thing and never the action, so the tap says what it does.
        onClickLabel = onClickLabel,
        testTag = testTag,
        modifier = modifier,
    )
}

/**
 * The arrow that says a row opens something.
 *
 * Decorative, so it carries no description: the row's own label already says what the tap does,
 * and a described chevron would be a second, identical announcement.
 */
@Composable
private fun DiscloseChevron(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}
