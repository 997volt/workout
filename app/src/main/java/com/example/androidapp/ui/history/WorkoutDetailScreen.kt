package com.example.androidapp.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidapp.R
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.SoreMuscle
import com.example.androidapp.domain.model.WorkoutProgram
import com.example.androidapp.domain.model.WorkoutSession
import com.example.androidapp.domain.model.loadGrams
import com.example.androidapp.domain.model.sentenceLabel
import com.example.androidapp.domain.model.zoneIdOrNull
import com.example.androidapp.ui.components.AppTextButton
import com.example.androidapp.ui.components.CenteredMessage
import com.example.androidapp.ui.components.DatePrompt
import com.example.androidapp.ui.components.ExerciseRatingSection
import com.example.androidapp.ui.components.LocalWeightUnit
import com.example.androidapp.ui.components.SetEditorDialog
import com.example.androidapp.ui.components.SetNumber
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.WriteOutcome
import com.example.androidapp.ui.components.dataErrorMessage
import com.example.androidapp.ui.components.exerciseWeightUnit
import com.example.androidapp.ui.components.label
import com.example.androidapp.ui.components.rpeMarker
import com.example.androidapp.ui.components.setNumbers
import com.example.androidapp.ui.components.setRoleMarker
import com.example.androidapp.ui.components.setSummaryText
import com.example.androidapp.ui.theme.AndroidAppTheme
import com.example.androidapp.ui.workout.SetWrite
import com.example.androidapp.ui.workout.WorkoutFormat
import com.example.androidapp.ui.workout.activityLabel
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun WorkoutDetailRoute(
    onBack: () -> Unit,
    onOpenExerciseTrends: (String) -> Unit,
    onOpenTemplate: (String) -> Unit,
    /** P3.18: where the schedule offer lands, the program the plan was just added to. */
    onOpenProgram: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorkoutDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val savedTemplate by viewModel.savedTemplate.collectAsStateWithLifecycle()
    val programs by viewModel.programs.collectAsStateWithLifecycle()
    val scheduledProgram by viewModel.scheduledProgram.collectAsStateWithLifecycle()
    val movedDay by viewModel.movedDay.collectAsStateWithLifecycle()
    val setWriteOutcome by viewModel.setWriteOutcome.collectAsStateWithLifecycle()
    val currentOnOpenProgram by rememberUpdatedState(onOpenProgram)

    LaunchedEffect(scheduledProgram) {
        scheduledProgram?.let { programId ->
            viewModel.onDismissSavedTemplate()
            viewModel.onScheduledHandled()
            currentOnOpenProgram(programId)
        }
    }

    // Deleting the workout leaves nothing to look at, so the screen closes itself
    // rather than sitting on "no longer stored".
    val currentOnBack by rememberUpdatedState(onBack)
    LaunchedEffect(deleted) {
        if (deleted) currentOnBack()
    }

    WorkoutDetailScreen(
        onOpenExerciseTrends = onOpenExerciseTrends,
        state = state,
        onUpdateSet = viewModel::onUpdateSet,
        onDeleteSet = viewModel::onDeleteSet,
        onRateExercise = viewModel::onRateExercise,
        onDeleteWorkout = viewModel::onDeleteWorkout,
        onMoveToDay = viewModel::onMoveToDay,
        onBack = onBack,
        modifier = modifier,
        savedTemplate = savedTemplate,
        onSaveAsTemplate = viewModel::onSaveAsTemplate,
        onDismissSavedTemplate = viewModel::onDismissSavedTemplate,
        onOpenTemplate = onOpenTemplate,
        programs = programs,
        onScheduleTemplate = viewModel::onScheduleTemplate,
        movedDay = movedDay,
        onDismissMovedDay = viewModel::onDismissMovedDay,
        onDismissError = viewModel::onErrorShown,
        setWriteOutcome = setWriteOutcome,
    )
}

/**
 * The screen's own sentences: a write's failure, and the day a correction landed on (F7, N267).
 *
 * One composable because both are the same shape — a line that states and is taken — and because the screen
 * around them is at the length this project allows. The moved-to sentence **is** the confirmation: the write's
 * whole effect is the header's date, and a line that quietly changes its text is not announced. Keyed on the day,
 * so a second correction says its own piece rather than being swallowed as "the same value" (B3's rule).
 */
@Composable
private fun DetailNotices(
    state: WorkoutDetailUiState,
    movedDay: LocalDate?,
    host: SnackbarHostState,
    onDismissMovedDay: () -> Unit,
    onDismissError: () -> Unit,
) {
    state.error?.let { error ->
        val message = dataErrorMessage(error)
        val currentOnDismiss by rememberUpdatedState(onDismissError)
        // Keyed on the error, not only its sentence (B462): every storage failure maps to the same
        // resource, so a second failure used to find the effect already completed and say nothing. The
        // snackbar is acknowledged when it goes, so the next failure is a fresh key.
        LaunchedEffect(error) {
            host.showSnackbar(message)
            currentOnDismiss()
        }
    }

    val zone = state.session?.zoneIdOrNull() ?: ZoneId.systemDefault()
    val movedTo = movedDay?.let { day ->
        stringResource(
            R.string.history_detail_moved_to,
            HistoryFormat.date(day.atStartOfDay(zone).toInstant(), zone = zone),
        )
    }
    val currentOnDismiss by rememberUpdatedState(onDismissMovedDay)
    LaunchedEffect(movedDay) {
        if (movedTo != null) {
            host.showSnackbar(movedTo)
            currentOnDismiss()
        }
    }
}

// A parameter hub for one screen: the split is N285, and the method ceiling is about its size.
@Suppress("LongMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    state: WorkoutDetailUiState,
    onUpdateSet: (String, Int, Long, Int?, String?, SetType, Long, Int?) -> Unit,
    onDeleteSet: (String) -> Unit,
    onRateExercise: (String, Level?, List<JointPain>) -> Unit,
    onDeleteWorkout: () -> Unit,
    /** Corrects the day the workout happened on (ROADMAP N266). */
    onMoveToDay: (LocalDate) -> Unit,
    onBack: () -> Unit,
    onOpenExerciseTrends: (String) -> Unit,
    onSaveAsTemplate: (String) -> Unit,
    onDismissSavedTemplate: () -> Unit,
    onOpenTemplate: (String) -> Unit,
    onScheduleTemplate: (String, DayOfWeek?) -> Unit,
    modifier: Modifier = Modifier,
    /** ROADMAP N31: the plan this workout was saved as, or null while there is nothing to offer. */
    savedTemplate: String? = null,
    /** P3.18: the programs the saved plan can be scheduled into. */
    programs: List<WorkoutProgram> = emptyList(),
    /** The day the workout was last moved to, so the correction can be said (N267). */
    movedDay: LocalDate? = null,
    /** Called once that sentence has been read. */
    onDismissMovedDay: () -> Unit = {},
    onDismissError: () -> Unit = {},
    /** The last set edit's answer, so its editor closes only on success (B350). */
    setWriteOutcome: SetWrite? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    DetailNotices(state, movedDay, snackbarHostState, onDismissMovedDay, onDismissError)

    // The id, not the data class: a rotation must be able to reopen the same editor (B376), and the row
    // itself is derived from the loaded state so a write refresh keeps it current.
    var editingSetId by rememberSaveable { mutableStateOf<String?>(null) }
    val editing = editingSetId?.let { id ->
        state.exercises.asSequence().flatMap { it.sets.asSequence() }.firstOrNull { it.id == id }
    }
    // Saveable for the same reason the menu and the edit mode are (N363): this activity declares no
    // `configChanges`, so a rotation would otherwise dismiss the delete question, the save-as-plan
    // dialog and the change-day calendar mid-decision.
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }
    var savingAsPlan by rememberSaveable { mutableStateOf(false) }
    var changingDay by rememberSaveable { mutableStateOf(false) }
    // Reading or editing (N84). `rememberSaveable`, unlike the three above: a data class is not something a
    // Bundle can hold, but a mode the user chose is, and this activity declares no `configChanges` — so a
    // rotation would otherwise put the workout back into reading and switch every edit off under them.
    var editingWorkout by rememberSaveable { mutableStateOf(false) }

    PlanDialogsHost(
        savingAsPlan = savingAsPlan,
        savedTemplate = savedTemplate,
        programs = programs,
        onSaveAsTemplate = { name ->
            savingAsPlan = false
            onSaveAsTemplate(name)
        },
        onDismissName = { savingAsPlan = false },
        onDismissSavedTemplate = onDismissSavedTemplate,
        onOpenTemplate = onOpenTemplate,
        onScheduleTemplate = onScheduleTemplate,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DetailTopBar(
                session = state.session,
                templateName = state.templateName,
                editing = editingWorkout,
                onToggleEdit = { editingWorkout = !editingWorkout },
                onDelete = { confirmingDelete = true },
                onBack = onBack,
                // Offered only when there is something to copy; the rule is enforced again by the
                // repository, which refuses an empty workout rather than making an empty plan.
                onSaveAsPlan = if (state.exercises.isEmpty()) null else { { savingAsPlan = true } },
                onChangeDay = { changingDay = true },
            )
        },
    ) { innerPadding ->
        DetailContent(
            onOpenExerciseTrends = onOpenExerciseTrends,
            state = state,
            editing = editingWorkout,
            onEditSet = { set -> editingSetId = set.id },
            onDeleteSet = onDeleteSet,
            onRate = onRateExercise,
            modifier = Modifier.padding(innerPadding),
        )
    }

    editing?.let {
        EditSetDialog(
            set = it,
            onDismiss = { editingSetId = null },
            onUpdateSet = onUpdateSet,
            setWriteOutcome = setWriteOutcome,
        )
    }

    if (confirmingDelete) {
        DeleteWorkoutDialog(
            onDismiss = { confirmingDelete = false },
            onConfirm = {
                confirmingDelete = false
                onDeleteWorkout()
            },
        )
    }

    // A correction is a calendar rather than a text field (B217, N266).
    if (changingDay) ChangeDayPrompt(state.session, onDismiss = { changingDay = false }, onPick = onMoveToDay)
}

/**
 * The calendar a workout's day is corrected with (ROADMAP N266).
 *
 * The day is read in the session's own zone — the frame the header prints it in — and the calendar stops at
 * today, because a workout that has not happened is not a record (B212's rule).
 */
@Composable
private fun ChangeDayPrompt(
    session: WorkoutSession?,
    onDismiss: () -> Unit,
    onPick: (LocalDate) -> Unit,
) {
    val zone = session?.zoneIdOrNull() ?: ZoneId.systemDefault()
    DatePrompt(
        initial = session?.startedAt?.atZone(zone)?.toLocalDate(),
        latestDay = LocalDate.now(zone),
        confirmTestTag = TestTags.HISTORY_DETAIL_CHANGE_DAY_CONFIRM,
        onDismiss = onDismiss,
        onPick = onPick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(
    session: WorkoutSession?,
    templateName: String?,
    editing: Boolean,
    onToggleEdit: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    /** Corrects the day the workout happened on (ROADMAP N266). */
    onChangeDay: () -> Unit,
    /** Null when the workout has nothing to copy (ROADMAP N31). */
    onSaveAsPlan: (() -> Unit)? = null,
) {
    val date = session?.let {
        HistoryFormat.date(it.startedAt, zone = it.zoneIdOrNull() ?: ZoneId.systemDefault())
    }
    val activity = session?.activity

    TopAppBar(
        title = {
            // The plan's name is the title and the date is what happened, under it (N84). The history
            // *list* states the same two the other way round — date first — because a list is scanned by
            // when things happened, while a single workout is named by what it was (N58). A workout with
            // no plan behind it has no name, so its date stays the title, as it always was.
            Column {
                Text(
                    // An activity is named first: it is what the session was, and its template is null
                    // (B167). The date still says when.
                    text = activity?.let { stringResource(activityLabel(it)) }
                        ?: templateName
                        ?: date
                        ?: stringResource(R.string.history_detail_title),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .testTag(TestTags.HISTORY_DETAIL_TITLE)
                        .semantics { heading() },
                )
                if ((activity != null || templateName != null) && date != null) {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag(TestTags.HISTORY_DETAIL_DATE),
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.nav_back),
                )
            }
        },
        actions = {
            // Only offer the menu once there is a workout for its entries to act on.
            if (session != null) {
                DetailMenu(
                    editing = editing,
                    onToggleEdit = onToggleEdit,
                    onSaveAsPlan = onSaveAsPlan,
                    onChangeDay = onChangeDay,
                    onDelete = onDelete,
                )
            }
        },
    )
}

/**
 * The one ⋮ on a past workout: the mode, the copy, the correction, and the destruction (ROADMAP N84, N266).
 *
 * N53's rule, at screen level: what writes is rare and what reads is constant, so the edits stopped being
 * live controls on every row and became one menu entry. The order and the colour are the exercise menu's
 * (`ExerciseActionsMenu`): the mode first because it is the entry reached for most, then the constructive
 * ones, then the destructive one last and coloured — and the confirmation behind it stays (B2), because the
 * delete takes the workout and there is no undo to reach for.
 *
 * **Changing the date** sits beside saving as a plan rather than in the edit mode: it corrects the row, not
 * the sets, and it is the one write a workout logged after the fact needs. `rememberSaveable` for the open
 * state, the same rule that menu follows: this activity declares no `configChanges`, so rotation rebuilds it
 * and a menu that was open would vanish mid-decision.
 */
@Composable
private fun DetailMenu(
    editing: Boolean,
    onToggleEdit: () -> Unit,
    onSaveAsPlan: (() -> Unit)?,
    onChangeDay: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            onClick = { menuOpen = true },
            modifier = Modifier.testTag(TestTags.HISTORY_DETAIL_MENU),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.history_detail_more),
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            EditModeItem(editing = editing) {
                menuOpen = false
                onToggleEdit()
            }
            onSaveAsPlan?.let { save ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.detail_save_as_plan)) },
                    onClick = {
                        menuOpen = false
                        save()
                    },
                    modifier = Modifier.testTag(TestTags.DETAIL_SAVE_AS_PLAN),
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_detail_change_day)) },
                onClick = {
                    menuOpen = false
                    onChangeDay()
                },
                modifier = Modifier.testTag(TestTags.HISTORY_DETAIL_CHANGE_DAY),
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.history_delete_workout),
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    menuOpen = false
                    onDelete()
                },
                modifier = Modifier.testTag(TestTags.HISTORY_DETAIL_DELETE),
            )
        }
    }
}

/**
 * The menu's first entry: the edit mode, whose label states the state it is in (N7, N69).
 *
 * Its own composable because the menu around it is at the length this project allows, and the label's two
 * branches are the reason it is not a one-line item.
 */
@Composable
private fun EditModeItem(editing: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Text(
                stringResource(
                    if (editing) R.string.history_detail_edit_done else R.string.history_detail_edit,
                ),
            )
        },
        onClick = onClick,
        modifier = Modifier.testTag(TestTags.HISTORY_DETAIL_EDIT),
    )
}

@Composable
private fun DetailContent(
    state: WorkoutDetailUiState,
    /** Whether the workout is being edited (N84), which is what the rows' write affordances answer to. */
    editing: Boolean,
    onEditSet: (HistorySet) -> Unit,
    onDeleteSet: (String) -> Unit,
    onRate: (String, Level?, List<JointPain>) -> Unit,
    onOpenExerciseTrends: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> DetailMessage(
            text = stringResource(R.string.history_loading),
            modifier = modifier,
        )

        state.notFound -> DetailMessage(
            text = stringResource(R.string.history_detail_missing),
            modifier = modifier,
        )

        else -> {
            // The session's own zone, the frame the header prints the date in (B38): the "vs last time"
            // dates below are the same reading (N306).
            val zone = state.session?.zoneIdOrNull() ?: ZoneId.systemDefault()
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                item(key = "totals") {
                    Totals(state)
                    HorizontalDivider()
                }
                // The readiness the workout opened with rides through history (ROADMAP N4, N62): its
                // free-text note and the muscles it named sore. Only shown when there is one of the
                // two — an empty block on every past workout would be noise, not information.
                val readinessNote = state.session?.readinessNote
                val soreMuscles = state.session?.soreMuscles.orEmpty()
                if (readinessNote != null || soreMuscles.isNotEmpty()) {
                    item(key = "readiness") {
                        ReadinessBlock(note = readinessNote, soreMuscles = soreMuscles)
                        HorizontalDivider()
                    }
                }
                // The workout's own comment (ROADMAP N11), on the same terms as the
                // readiness note: shown only when there is one.
                state.session?.notes?.let { comment ->
                    item(key = "comment") {
                        NoteBlock(
                            title = stringResource(R.string.workout_note_row),
                            note = comment,
                        )
                        HorizontalDivider()
                    }
                }
                items(items = state.exercises, key = { it.id }) { exercise ->
                    ExerciseBlock(
                        onOpenTrends = onOpenExerciseTrends,
                        exercise = exercise,
                        editing = editing,
                        zone = zone,
                        onEditSet = onEditSet,
                        onDeleteSet = { onDeleteSet(it.id) },
                        onRate = onRate,
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

/**
 * Confirms before a destructive, in-app-irreversible action.
 *
 * The delete is a soft one, so an exported backup would carry the rows — but there
 * is no restore in the UI, so from the user's side this is permanent.
 */
@Composable
private fun DeleteWorkoutDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.history_delete_confirm_title)) },
        text = { Text(stringResource(R.string.history_delete_confirm_text)) },
        confirmButton = {
            AppTextButton(onClick = onConfirm) {
                Text(stringResource(R.string.history_delete_confirm))
            }
        },
        dismissButton = {
            AppTextButton(onClick = onDismiss) {
                Text(stringResource(R.string.history_cancel))
            }
        },
    )
}

/** A free-text note on the workout: its comment (N11). */
@Composable
private fun NoteBlock(title: String, note: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = note, style = MaterialTheme.typography.bodyLarge)
    }
}

/**
 * What the workout opened with (ROADMAP N4, N62): its readiness note and the muscles it named sore.
 *
 * One block rather than two, because they answered the same question and were captured in the same
 * dialog. Either half may be absent — a note with no soreness, or soreness with no note — and each
 * is simply not drawn, exactly as the note alone used to be.
 */
@Composable
private fun ReadinessBlock(
    note: String?,
    soreMuscles: List<SoreMuscle>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = stringResource(R.string.readiness_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        note?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
        soreMuscles.forEach { sore ->
            Text(
                text = stringResource(R.string.readiness_sore_line, sore.muscle.label, sore.severity.sentenceLabel),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag(TestTags.Readiness.soreLine(sore.muscle.name)),
            )
        }
    }
}

@Composable
private fun Totals(state: WorkoutDetailUiState, modifier: Modifier = Modifier) {
    val duration = state.duration?.let { WorkoutFormat.elapsed(it) }.orEmpty()
    val activity = state.session?.activity

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = duration, style = MaterialTheme.typography.titleMedium)
        if (activity != null) {
            // An activity has no sets and no volume; the totals are its name and its duration, not two
            // zeroes that read as a forgotten workout (B167).
            Text(
                text = stringResource(activityLabel(activity)),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            val sets = pluralStringResource(R.plurals.history_sets, state.setCount, state.setCount)
            Text(text = sets, style = MaterialTheme.typography.bodyMedium)
            val unit = LocalWeightUnit.current
            Text(
                // The workout's total, so it follows the app setting rather than any one exercise (N64).
                text = stringResource(
                    R.string.history_volume,
                    Weight.format(state.volumeGrams, unit),
                    unit.label(),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ExerciseBlock(
    exercise: HistoryExercise,
    /** Whether this block's sets and rating can be written, or are only being read (N84). */
    editing: Boolean,
    /** The session's own zone, so the previous training is dated the way the header is (B38). */
    zone: ZoneId,
    onEditSet: (HistorySet) -> Unit,
    onDeleteSet: (HistorySet) -> Unit,
    onRate: (String, Level?, List<JointPain>) -> Unit,
    onOpenTrends: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val editLabel = stringResource(R.string.set_edit_action)
    val trendsLabel = stringResource(R.string.exercise_trends_open)
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .testTag(TestTags.historyExerciseTrends(exercise.id))
                .clickable(onClickLabel = trendsLabel) { onOpenTrends(exercise.exerciseId) },
        )

        // What the movement did the last time it was trained (N306). The date is stated once per
        // exercise; each set below carries only its own change.
        exercise.previous?.let { previous ->
            Text(
                text = previous.startedAt?.let { startedAt ->
                    stringResource(R.string.history_vs_last_time, HistoryFormat.date(startedAt, zone))
                } ?: stringResource(R.string.history_vs_last_time_unknown),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(TestTags.HISTORY_VS_LAST_TIME),
            )
        }

        // Numbered by the same rule the workout screen numbers by, so one session does not read two
        // ways: a warm-up takes no number (N112).
        val numbers = exercise.sets.setNumbers { it.setType }
        // The counterpart is matched by work place, not by raw list position: the previous read has no
        // failed attempts in it, while this session still shows them (N329, N335).
        val previousSets = previousByPlace(exercise.sets, exercise.previous?.sets.orEmpty())
        exercise.sets.forEachIndexed { index, set ->
            HistorySetRow(
                set = set,
                number = numbers[index],
                // The by-place counterpart in the previous session, if its order reached this far (N306).
                previous = previousSets[index],
                editLabel = editLabel,
                editable = editing,
                onEditSet = onEditSet,
                onDeleteSet = onDeleteSet,
            )
        }
        OneRepMaxTestCard(exercise.sets, exerciseWeightUnit(exercise.sets.firstOrNull()?.weightUnit))

        // A step was there and the lifter passed (ROADMAP N236), in the same sentence the review uses.
        declinedStepText(exercise.declinedDirections)?.let { declined ->
            Text(
                text = declined,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(TestTags.HISTORY_STEP_DECLINED),
            )
        }

        ExerciseRatingSection(
            muscleFeel = exercise.muscleFeel,
            joints = exercise.joints,
            // Read-only while reading (N84). N8 and N50 went out of their way to make the ratings something
            // the lifter opens, so what stays on the screen is the *reading* of them — a summary with no
            // tap — rather than a block that disappears behind the mode. The exercise's name above is not
            // gated either: it opens that movement's trends, a way out rather than a write.
            onRate = if (editing) {
                { feel, joints -> onRate(exercise.id, feel, joints) }
            } else {
                null
            },
        )
    }
}

/** One logged set on the detail screen: its numbers, its N6 extras, and its delete. */
@Composable
private fun HistorySetRow(
    set: HistorySet,
    /** The set's place among the sets that stand on their own, or null for a warm-up (N112). */
    number: Int?,
    /** The same place in the previous session, or null when it has no counterpart (N306). */
    previous: PastSet?,
    editLabel: String,
    /** False while the workout is only being read: the row stops being tappable (N84). */
    editable: Boolean,
    onEditSet: (HistorySet) -> Unit,
    onDeleteSet: (HistorySet) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HistorySetNumbers(
            set = set,
            number = number,
            previous = previous,
            modifier = Modifier
                .weight(1f)
                .testTag(TestTags.SET_ROW)
                // Without a label a screen reader announces the row and gives no hint that tapping it
                // edits the set, so the label and the action both go when the workout is only being
                // read — the rule a done exercise's sets already follow (N7, N84).
                .let { column ->
                    if (editable) {
                        column.clickable(onClickLabel = editLabel) { onEditSet(set) }
                    } else {
                        column
                    }
                },
        )
        if (editable) {
            IconButton(onClick = { onDeleteSet(set) }) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.set_delete),
                )
            }
        }
    }
}

/**
 * What one logged set says: its number, its load and reps, its effort, its role and its note
 * (N6, N112).
 *
 * Split out of [HistorySetRow] when N84's read-only branch pushed that function past the length this
 * project allows, and it is the piece that reads on its own — the write affordances around it are the
 * other half.
 */
@Composable
private fun HistorySetNumbers(
    set: HistorySet,
    number: Int?,
    /** The same place last time, or null when the previous session had no set there (N306). */
    previous: PastSet?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // A warm-up leaves this column blank rather than taking a number (N112).
            SetNumber(number)
            // A screen reader gets the hold in words, not as digits around a colon (B252).
            val spoken = if (set.durationSeconds != null) {
                setSummaryText(
                    weightGrams = set.weightGrams,
                    assistanceGrams = set.assistanceGrams,
                    bodyweightGrams = set.bodyweightGrams,
                    durationSeconds = set.durationSeconds,
                    reps = set.reps,
                    unit = exerciseWeightUnit(set.weightUnit),
                    spokenDuration = true,
                    setType = set.setType,
                )
            } else {
                null
            }
            Text(
                // The same sentence the workout screen states (N220, B245): a hold says how long, and a
                // bodyweight set reads at the load it counted.
                text = setSummaryText(
                    weightGrams = set.weightGrams,
                    assistanceGrams = set.assistanceGrams,
                    bodyweightGrams = set.bodyweightGrams,
                    durationSeconds = set.durationSeconds,
                    reps = set.reps,
                    unit = exerciseWeightUnit(set.weightUnit),
                    setType = set.setType,
                ),
                modifier = spoken?.let { description ->
                    Modifier.semantics { contentDescription = description }
                } ?: Modifier,
                style = MaterialTheme.typography.bodyLarge,
            )
            // The detail is where the full text lives (N6); the workout row only carries a marker. A
            // warm-up carries no effort to read back (N67).
            set.rpeHalves?.takeIf { set.setType.recordsEffort }?.let { rpeHalves ->
                Text(
                    text = rpeMarker(rpeHalves),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // What the set was, which this row never used to say (N112): with a warm-up no longer
            // numbered, a role marker is the only thing left that says it was preparation.
            setRoleMarker(set.setType)?.let { role ->
                Text(
                    text = role,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // The change from the same place last time (N306).
        SetDeltaLine(set = set, previous = previous)
        set.note?.let { comment ->
            Text(
                text = comment,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The 1RM test a session describes (N330, N329): its warm-ups, the made single that is the result, and
 * **every** failed attempt above it.
 *
 * A failed attempt above the best single identifies the test. A **successful** test has no such attempt, so
 * it is read only when **at least two singles were made and every working set is a single**: one heavy single
 * is a heavy single, and a single among ordinary working sets is a workout, not a test. Warm-ups are stated
 * when they exist but are not required: two attempts are the evidence. A failed set below a working single
 * with no such shape is still not dressed as a test.
 */
@Composable
private fun OneRepMaxTestCard(sets: List<HistorySet>, unit: WeightUnit) {
    val failed = sets.filter { it.setType == SetType.FAILED_ATTEMPT }
    val work = sets.filter { it.setType.isWork && !it.setType.isRung }
    val best = work
        .filter { it.reps == 1 }
        .maxByOrNull { loadGrams(it.weightGrams, it.bodyweightGrams, it.assistanceGrams) }
        ?: return
    val bestLoad = loadGrams(best.weightGrams, best.bodyweightGrams, best.assistanceGrams)
    val attempts = failed.filter {
        loadGrams(it.weightGrams, it.bodyweightGrams, it.assistanceGrams) > bestLoad
    }
    val warmUps = sets.count { it.setType == SetType.WARMUP }
    // Two made singles are the evidence for a successful test; one might be an ordinary top set.
    val successfulTest = attempts.isEmpty() && work.all { it.reps == 1 } && work.size >= 2
    if (attempts.isEmpty() && !successfulTest) return
    val label = unit.label()
    Column(
        modifier = Modifier.testTag(TestTags.HISTORY_ONE_REP_MAX_TEST),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.history_one_rep_max_title),
            style = MaterialTheme.typography.titleSmall,
        )
        if (warmUps > 0) {
            Text(
                text = pluralStringResource(R.plurals.history_one_rep_max_warmups, warmUps, warmUps),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(
                R.string.history_one_rep_max_best,
                Weight.display(bestLoad, 0L, unit),
                label,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        attempts.forEach { attempt ->
            val load = loadGrams(attempt.weightGrams, attempt.bodyweightGrams, attempt.assistanceGrams)
            Text(
                text = stringResource(
                    R.string.history_one_rep_max_attempt,
                    Weight.display(load, 0L, unit),
                    label,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DetailMessage(text: String, modifier: Modifier = Modifier) {
    CenteredMessage(text = text, modifier = modifier)
}

@Preview(showBackground = true)
@Composable
private fun WorkoutDetailScreenPreview() {
    AndroidAppTheme {
        WorkoutDetailScreen(
            state = WorkoutDetailUiState(
                isLoading = false,
                session = WorkoutSession(
                    id = "a",
                    startedAt = Instant.parse("2026-09-28T07:00:00Z"),
                    finishedAt = Instant.parse("2026-09-28T08:05:00Z"),
                    readinessNote = "Slept badly, legs heavy",
                ),
                exercises = listOf(
                    HistoryExercise(
                        id = "se1",
                        exerciseId = "back-squat",
                        name = "Back Squat",
                        sets = listOf(
                            HistorySet("1", reps = 5, weightGrams = 100_000),
                            HistorySet("2", reps = 5, weightGrams = 100_000),
                        ),
                    ),
                ),
            ),
            onUpdateSet = { _, _, _, _, _, _, _, _ -> },
            onDeleteSet = {},
            onRateExercise = { _, _, _ -> },
            onDeleteWorkout = {},
            onMoveToDay = {},
            onBack = {},
            onOpenExerciseTrends = {},
            onSaveAsTemplate = { _ -> },
            onDismissSavedTemplate = {},
            onOpenTemplate = {},
            onScheduleTemplate = { _, _ -> },
        )
    }
}

/**
 * The editor for one logged set (ROADMAP N6), and the reason it is its own composable: the
 * screen around it is at the length this project allows, and the parameters it must be given
 * are the ones B14 showed matter — the stored role and assistance among them.
 */
@Composable
private fun EditSetDialog(
    set: HistorySet,
    onDismiss: () -> Unit,
    onUpdateSet: (String, Int, Long, Int?, String?, SetType, Long, Int?) -> Unit,
    modifier: Modifier = Modifier,
    setWriteOutcome: SetWrite? = null,
) {
    var saving by rememberSaveable(set.id) { mutableStateOf(false) }
    val dismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(setWriteOutcome) {
        if (saving && setWriteOutcome == WriteOutcome.Written(set.id)) {
            saving = false
            dismiss()
        }
    }
    SetEditorDialog(
        saveKey = set.id,
        modifier = modifier,
        initialUnit = exerciseWeightUnit(set.weightUnit),
        initialReps = set.reps,
        initialWeightGrams = set.weightGrams,
        initialRpe = set.rpeHalves,
        initialNote = set.note,
        initialSetType = set.setType,
        initialAssistanceGrams = set.assistanceGrams,
        // The exercise's own step, so the ± buttons here move the way they do in the workout this set
        // came from (ROADMAP N77, B65): the same correction made in two places must step the same.
        initialStepGrams = set.stepGrams,
        // The set's own shape decides the field: a hold is edited as a hold (N220), and a bodyweight
        // movement's weight field says what it holds (B245).
        initialDurationSeconds = set.durationSeconds,
        initialBodyweight = set.isBodyweight,
        onDismiss = onDismiss,
        onSave = { edit ->
            saving = true
            onUpdateSet(
                set.id,
                edit.reps,
                edit.weightGrams,
                edit.rpeHalves,
                edit.note,
                edit.setType,
                edit.assistanceGrams,
                edit.durationSeconds,
            )
        },
    )
}
