package com.example.androidapp.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.androidapp.R
import com.example.androidapp.ui.HousekeepingViewModel
import com.example.androidapp.ui.adherence.AdherenceRoute
import com.example.androidapp.ui.components.HousekeepingAlert
import com.example.androidapp.ui.components.LocalWeightUnit
import com.example.androidapp.ui.components.REPLACE_NEW_ID
import com.example.androidapp.ui.components.REPLACE_OLD_ID
import com.example.androidapp.ui.components.REPLACE_SET_IDS
import com.example.androidapp.ui.exercises.ExerciseDetailRoute
import com.example.androidapp.ui.exercises.ExerciseLibraryRoute
import com.example.androidapp.ui.history.WorkoutDetailRoute
import com.example.androidapp.ui.history.WorkoutHistoryRoute
import com.example.androidapp.ui.home.WorkoutsHomeRoute
import com.example.androidapp.ui.measurements.MeasurementsRoute
import com.example.androidapp.ui.programs.ProgramBalanceRoute
import com.example.androidapp.ui.programs.ProgramDeloadRoute
import com.example.androidapp.ui.programs.ProgramEditorRoute
import com.example.androidapp.ui.programs.ProgramProgressionRoute
import com.example.androidapp.ui.programs.ProgramReplaceRoute
import com.example.androidapp.ui.programs.ProgramWeeksRoute
import com.example.androidapp.ui.programs.ProgramsRoute
import com.example.androidapp.ui.settings.DiagnosticsRoute
import com.example.androidapp.ui.settings.SettingsRoute
import com.example.androidapp.ui.settings.WeightUnitViewModel
import com.example.androidapp.ui.statistics.StatisticsRoute
import com.example.androidapp.ui.templates.TemplateEditorRoute
import com.example.androidapp.ui.templates.TemplatesRoute
import com.example.androidapp.ui.weekly.WeeklyReviewRoute
import com.example.androidapp.ui.workout.ActiveWorkoutRoute
import com.example.androidapp.ui.workout.ExercisePickerRoute
import com.example.androidapp.ui.workout.PlanHandOff
import kotlinx.coroutines.launch

/**
 * The app's single navigation graph (ROADMAP F2, P1.2).
 *
 * Destinations are registered by route *type*, so [ExerciseDetail]'s
 * `exerciseId` is read back with `SavedStateHandle.toRoute()` in its ViewModel
 * instead of being plucked out of a stringly-typed bundle.
 *
 * The graph is grouped into one extension per area rather than listed flat here:
 * a single function holding every destination stops being readable long before it
 * stops compiling, and the group is usually what a new screen belongs to.
 *
 * Delete everything replaces the navigation controller **and its host** by a generation, so no saved tab
 * stack can restore a deleted screen; the host is keyed with the controller so the rebuilt entries start
 * their lifecycles rather than sitting at their initial loading state (B502).
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    // A default so a test can supply its own (the compose-rules ViewModelInjection rule); the shell is
    // the one composable that owns the housekeeping notice, so the ViewModel belongs to it.
    housekeepingViewModel: HousekeepingViewModel = hiltViewModel(),
) {
    // B502: Delete everything must not leave a saved tab stack pointing at a deleted program. A new
    // NavHostController drops every saved stack and the ViewModels behind them, so the reset is a
    // generation key rather than a sequence of clears that cannot safely remove the Workouts tab's
    // saved children (its root is also the graph's start destination).
    var navigationGeneration by rememberSaveable { mutableIntStateOf(0) }
    val navController = key(navigationGeneration) { rememberNavController() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    // A pushed detail keeps its tab highlighted, which is what makes the bar a map of where you are
    // rather than five buttons that forget the moment you open something. The rule lives in
    // `TabHighlight` rather than here so it can be asserted without the application graph (B264).
    val highlight = rememberSaveable(saver = TabHighlight.Saver) { TabHighlight() }
    LaunchedEffect(destination?.route) { highlight.onRoute(destination?.route) }

    // B502: the rebuilt graph lands on Home. Its confirmation is the shell's, so it survives the Settings
    // screen that was replaced by the reset.
    val (shellSnackbarHost, onResetNavigation) = rememberShellClearNotice {
        navigationGeneration++
    }

    // The unit every weight is read in, provided once here rather than threaded through every
    // screen between this and the field that shows a number (ROADMAP N64).
    val weightUnit by hiltViewModel<WeightUnitViewModel>().weightUnit.collectAsStateWithLifecycle()

    // A housekeeping pass that could not finish is said once, wherever the lifter is (B324): the state is
    // produced by the database's open, before any screen has a ViewModel, and the retry is the same pass.
    val repairFailure by housekeepingViewModel.failure.collectAsStateWithLifecycle()
    val repairing by housekeepingViewModel.retrying.collectAsStateWithLifecycle()
    HousekeepingAlert(
        failure = repairFailure,
        retrying = repairing,
        onRetry = housekeepingViewModel::retry,
        onDismiss = housekeepingViewModel::dismiss,
        onOpenDiagnostics = {
            // The notice goes as it opens the record: two dialogs over one failure would be one too many.
            housekeepingViewModel.dismiss()
            navController.navigate(Diagnostics)
        },
    )

    val showBar = showsTabBar(destination?.route)
    Scaffold(
        // The shell owns the bar's height and nothing else: each screen keeps its own top bar and its own
        // status-bar inset, which is what stops the two from padding the same content twice.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBar) {
                AppTabBar(
                    selected = highlight.selected,
                    // The tap writes the highlight before the navigation does (N223): a tab restored at a
                    // detail settles on a route that names no tab, so the route cannot say which tab is
                    // showing, and the switch has to be told what was showing to tell a re-tap from a switch.
                    onSelect = { tab -> navController.switchTab(tab, selected = highlight.onTap(tab)) },
                )
            }
        },
        snackbarHost = { SnackbarHost(shellSnackbarHost) },
        modifier = modifier,
    ) { innerPadding ->
        // The shell owns the bottom system inset, exactly once (B358). A tab screen's bar already
        // contains the navigation-bar inset, so the bar's height is the padding; a screen without the
        // bar gets the inset directly. The bar is a sibling of the NavHost, so consuming it here leaves
        // the top status-bar inset for each screen's own top bar.
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val bottom = if (showBar) innerPadding.calculateBottomPadding() else navBottom
        CompositionLocalProvider(LocalWeightUnit provides weightUnit) {
            key(navigationGeneration) {
                NavHost(
                    navController = navController,
                    startDestination = WorkoutsHome,
                    // Applied once here instead of by every screen (ROADMAP N34).
                    modifier = Modifier
                        .padding(bottom = bottom)
                        .consumeWindowInsets(WindowInsets.navigationBars),
                ) {
                    homeDestinations(navController, onResetNavigation)
                    workoutDestinations(navController)
                    templateDestinations(navController)
                    programDestinations(navController)
                    historyDestinations(navController)
                }
            }
        }
    }
}

/**
 * The shell's clear notice and reset action (B502).
 *
 * The Snackbar host sits outside the generation-keyed NavHost, so the notice survives the rebuild. The
 * reset runs before the message is queued so the new graph is what the lifter sees behind it.
 */
@Composable
private fun rememberShellClearNotice(onReset: () -> Unit): Pair<SnackbarHostState, () -> Unit> {
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val message = stringResource(R.string.clear_done)
    return host to {
        onReset()
        scope.launch { host.showSnackbar(message) }
    }
}

/** The week in review, pulled out of the home graph's length (N247, N308). */
private fun NavGraphBuilder.weeklyReviewDestination(navController: NavHostController) {
    composable<WeeklyReview> {
        WeeklyReviewRoute(
            onBack = { navController.popBackStack() },
            onOpenDeload = { programId -> navController.navigate(ProgramDeload(programId)) },
            onDeloadLift = navController::openDeloadConfirm,
            onReplaceLift = { programId, templateId, templateExerciseId ->
                // The plan editor, not this screen, is the replace sheet's parent: the undo lives there.
                navController.navigate(
                    ProgramEditor(
                        programId = programId,
                        replaceTemplateId = templateId,
                        replaceTemplateExerciseId = templateExerciseId,
                    ),
                )
            },
        )
    }
}

/**
 * The plan editor one of the finish's answers opens (ROADMAP N310, N312).
 *
 * A deload hand-off names only the deload confirm and a replace only the sheet: the two are separate
 * questions and a route carrying both would open one and leave the other waiting. The mapping is a
 * function rather than a lambda so it is asserted without building the graph, which needs Hilt.
 */
internal fun planEditorRouteFor(handOff: PlanHandOff): ProgramEditor = ProgramEditor(
    programId = handOff.programId,
    deloadTemplateId = handOff.templateId.takeUnless { handOff.replace },
    deloadTemplateExerciseId = handOff.templateExerciseId.takeUnless { handOff.replace },
    replaceTemplateId = handOff.templateId.takeIf { handOff.replace },
    replaceTemplateExerciseId = handOff.templateExerciseId.takeIf { handOff.replace },
)

/** The stall card's/the finish's hand-off to the plan editor's deload confirm (N307, N310). */
private fun NavHostController.openDeloadConfirm(
    programId: String,
    templateId: String,
    templateExerciseId: String,
) {
    navigate(ProgramEditor(programId, templateId, templateExerciseId))
}

/** Home, the exercise library, one exercise's detail, and the app's settings. */
private fun NavGraphBuilder.homeDestinations(
    navController: NavHostController,
    onResetNavigation: () -> Unit,
) {
    composable<Measurements> { entry ->
        MeasurementsRoute(
            onBack = { navController.popBackStack() },
            openDaily = entry.toRoute<Measurements>().openDaily,
        )
    }

    // Adherence is pushed from Statistics, next to Measurements: both answer a question the tab
    // raises, and neither is a sixth tab (ROADMAP P3.5, N34).
    composable<Adherence> {
        AdherenceRoute(onBack = { navController.popBackStack() })
    }

    weeklyReviewDestination(navController)

    composable<Settings> {
        SettingsRoute(
            onOpenDiagnostics = { navController.navigate(Diagnostics) },
            onResetNavigation = onResetNavigation,
        )
    }

    composable<Diagnostics> {
        DiagnosticsRoute(onBack = { navController.popBackStack() })
    }

    composable<WorkoutsHome> {
        WorkoutsHomeRoute(
            onStartWorkout = { navController.navigate(ActiveWorkout()) },
            // The start action's other half: home offers the choice, the template
            // list makes it (ROADMAP N3).
            onOpenTemplates = { navController.navigate(WorkoutTemplates) },
            // Today's plan starts directly, with the plan's id and the slot it was scheduled as —
            // the same destination the template list reaches (ROADMAP N16, P3.8).
            onStartTemplate = { templateId, slotId ->
                navController.navigate(ActiveWorkout(templateId = templateId, slotId = slotId))
            },
            // The schedule the today's-plan section is read from (ROADMAP P3.3), now a row in the
            // body rather than the overflow it got lost in (N42, N102).
            onOpenPrograms = { navController.navigate(Programs) },
            // Home is where the weight the chart reads gets written, so the way in is here too (N102) —
            // and while today has none, the row above it opens the daily form directly (N114).
            onOpenMeasurements = { navController.navigate(Measurements()) },
            onMeasureToday = { navController.navigate(Measurements(openDaily = true)) },
            onOpenWeeklyReview = { navController.navigate(WeeklyReview) },
        )
    }

    composable<Statistics> {
        StatisticsRoute(
            // Recording and reading are different jobs, so the measurements screen stays a destination of
            // its own — reached from here, which is the tab that answers how everything is going (N35).
            onOpenMeasurements = { navController.navigate(Measurements()) },
            // The aggregate over the session-level plan-versus-actual: how often the scheduled
            // days happened (ROADMAP P3.5).
            onOpenAdherence = { navController.navigate(Adherence) },
        )
    }

    composable<ExerciseLibrary> {
        ExerciseLibraryRoute(
            onExerciseClick = { exerciseId ->
                navController.navigate(ExerciseDetail(exerciseId))
            },
        )
    }

    composable<ExerciseDetail> {
        ExerciseDetailRoute(
            onBack = { navController.popBackStack() },
            // The lift's own trends (ROADMAP N17), reached from the library.
            onOpenTrends = { exerciseId -> navController.navigate(Statistics(exerciseId)) },
        )
    }
}

/** The in-progress workout and the picker it opens. */
private fun NavGraphBuilder.workoutDestinations(navController: NavHostController) {
    composable<ActiveWorkout> {
        ActiveWorkoutRoute(
            onAddExercise = { navController.navigate(ExercisePicker()) },
            onSubstituteExercise = { rowId -> navController.navigate(ExercisePicker(substituteFor = rowId)) },
            onDone = { navController.popBackStack() },
            onBack = { navController.popBackStack() },
            // A **push**, so the session, its rest timer and the draft in the next set's fields are all
            // exactly as they were and one back tap returns to them (ROADMAP N234).
            onOpenExercise = { exerciseId -> navController.navigate(ExerciseDetail(exerciseId)) },
            onOpenPlan = { handOff ->
                // The plan editor owns the confirm/sheet and the undo. A stall hand-off replaces the workout
                // (3a); a pain hand-off is pushed so the workout can ask about its next severe rating (N377).
                navController.navigate(planEditorRouteFor(handOff)) {
                    if (replacesWorkout(handOff)) popUpTo<ActiveWorkout> { inclusive = true }
                }
            },
            // The auto note's Edit (N396) is a push, so the session and its rest stay behind the plan and
            // one back returns. The exercise id opens the block the note named (N228's fold).
            onEditPlan = { templateId, exerciseId, setId ->
                navController.navigate(TemplateEditor(templateId, exerciseId, setId))
            },
        )
    }

    composable<ExercisePicker> {
        ExercisePickerRoute(
            onAddExercise = { navController.popBackStack() },
            onBack = { navController.popBackStack() },
            onPick = { exerciseId ->
                // The replace sheet's browse answer (N308): this entry is its parent, and the sheet reads it.
                navController.previousBackStackEntry?.savedStateHandle?.set("replaceExerciseId", exerciseId)
                navController.popBackStack()
            },
        )
    }

    composable<ProgramReplace> { entry ->
        val route = entry.toRoute<ProgramReplace>()
        ProgramReplaceRoute(
            onBack = { navController.popBackStack() },
            onBrowse = { navController.navigate(ExercisePicker(replaceFor = route.templateExerciseId)) },
            onReplace = { outcome ->
                // The parent plan screen owns the undo (decision 3a); the result travels through its handle,
                // under the keys the shared holder reads (N383).
                val previous = navController.previousBackStackEntry
                previous?.savedStateHandle?.set(REPLACE_OLD_ID, outcome.oldTemplateExerciseId)
                previous?.savedStateHandle?.set(REPLACE_NEW_ID, outcome.newTemplateExerciseId)
                previous?.savedStateHandle?.set(REPLACE_SET_IDS, ArrayList(outcome.newSetIds))
                navController.popBackStack()
            },
        )
    }
}

/** Templates: the list and one template's editor (ROADMAP N3). */
private fun NavGraphBuilder.templateDestinations(navController: NavHostController) {
    composable<WorkoutTemplates> {
        TemplatesRoute(
            onOpenTemplate = { templateId -> navController.navigate(TemplateEditor(templateId)) },
            // Starting from a template is a navigation, not a write: the workout
            // screen opens the session and seeds it, so seeding cannot happen
            // twice and cannot happen with no screen to show it.
            onStartTemplate = { templateId ->
                navController.navigate(ActiveWorkout(templateId = templateId))
            },
            onBack = { navController.popBackStack() },
            // The sibling list (ROADMAP N93). Nothing about the start is said here: the rows below
            // carry the withholding themselves while a session is open (N78, B43).
            onOpenPrograms = { navController.navigate(Programs) },
        )
    }

    composable<TemplateEditor> { entry ->
        TemplateEditorRoute(
            focusExerciseId = entry.toRoute<TemplateEditor>().exerciseId,
            focusSetId = entry.toRoute<TemplateEditor>().setId,
            onAddExercise = { templateId ->
                navController.navigate(ExercisePicker(templateId = templateId))
            },
            onBack = { navController.popBackStack() },
            // The lift behind a planned row (N121): the same destination the library reaches, so a plan and
            // the library cannot show one lift two ways.
            onOpenExercise = { exerciseId -> navController.navigate(ExerciseDetail(exerciseId)) },
            // The same replace sheet a stalled lift uses (N308), with this editor as its parent (N378): the
            // result and its undo come back here, and no program is in scope to exclude from the warning.
            onReplaceLift = { templateId, templateExerciseId ->
                navController.navigate(
                    ProgramReplace(
                        templateId = templateId,
                        templateExerciseId = templateExerciseId,
                    ),
                )
            },
        )
    }
}

/** Programs: the list and one program's editor (ROADMAP P3.3). */
private fun NavGraphBuilder.programDestinations(navController: NavHostController) {
    composable<Programs> {
        ProgramsRoute(
            onOpenProgram = { programId -> navController.navigate(ProgramEditor(programId)) },
            onBack = { navController.popBackStack() },
            // The way across (ROADMAP N93): the two plan screens were siblings with a trip home
            // between them.
            onOpenTemplates = { navController.navigate(WorkoutTemplates) },
        )
    }

    composable<ProgramBalance> {
        ProgramBalanceRoute(onBack = { navController.popBackStack() })
    }

    composable<ProgramDeload> {
        ProgramDeloadRoute(
            onBack = { navController.popBackStack() },
            onOpenWorkouts = { navController.navigate(WorkoutTemplates) },
        )
    }

    composable<ProgramProgression> {
        ProgramProgressionRoute(onBack = { navController.popBackStack() })
    }

    composable<ProgramWeeks> { entry ->
        val programId = entry.toRoute<ProgramWeeks>().programId
        ProgramWeeksRoute(
            onBack = { navController.popBackStack() },
            onBuild = { navController.navigate(ProgramDeload(programId)) },
        )
    }

    composable<ProgramEditor> { entry ->
        val programId = entry.toRoute<ProgramEditor>().programId
        ProgramEditorRoute(
            onBack = { navController.popBackStack() },
            // The program that is open, read as a week (N119).
            onOpenBalance = { navController.navigate(ProgramBalance(programId)) },
            // The same program's deload week, built from its own workouts (N147), from a stall card.
            onOpenDeload = { navController.navigate(ProgramDeload(programId)) },
            // The plan edit's sheet (N308); this screen is its parent, so its result and undo come back here.
            onReplaceLift = { templateId, templateExerciseId ->
                navController.navigate(
                    ProgramReplace(
                        templateId = templateId,
                        templateExerciseId = templateExerciseId,
                        programId = programId,
                    ),
                )
            },
            // Exempt this/next week or build a lighter one (N300).
            onOpenWeeks = { navController.navigate(ProgramWeeks(programId)) },
            onOpenProgression = { navController.navigate(ProgramProgression(programId)) },
            // The way across a program's own schedule: a slot names a workout, and this reaches the workout
            // itself (N120). Templates is where that editor otherwise lives.
            onOpenTemplate = { templateId -> navController.navigate(TemplateEditor(templateId)) },
        )
    }
}

/** Finished workouts and one workout's detail. */
private fun NavGraphBuilder.historyDestinations(navController: NavHostController) {
    composable<WorkoutHistory> {
        WorkoutHistoryRoute(
            onOpenWorkout = { sessionId -> navController.navigate(WorkoutDetail(sessionId)) },
            // The entry point the home-screen repeat button gave up (ROADMAP N48): the workout the
            // row names, copied into a fresh session.
            onRepeatWorkout = { sessionId ->
                navController.navigate(ActiveWorkout(repeatSessionId = sessionId))
            },
            // The missed day's own start, which the question can answer instead of the repeat (B271).
            onStartTemplate = { templateId, slotId ->
                navController.navigate(ActiveWorkout(templateId = templateId, slotId = slotId))
            },
        )
    }

    composable<WorkoutDetail> {
        WorkoutDetailRoute(
            onBack = { navController.popBackStack() },
            // The lift you just did, tapped to see how it is going (ROADMAP N17).
            onOpenExerciseTrends = { exerciseId ->
                navController.navigate(Statistics(exerciseId))
            },
            // Saving a workout as a plan offers to go straight to it (ROADMAP N31) — to the editor,
            // not the list, because the point of the offer is the plan that was just made.
            onOpenTemplate = { templateId -> navController.navigate(TemplateEditor(templateId)) },
            // Scheduling the copy lands in the program it was added to, where its days are set (P3.18).
            onOpenProgram = { programId -> navController.navigate(ProgramEditor(programId)) },
        )
    }
}

/**
 * Whether a plan hand-off replaces the workout rather than leaving it behind (N310, N377).
 *
 * A stall hand-off replaces it; a pain hand-off is pushed so the workout can ask its next severe notice.
 * The decision is here rather than inline in the navigation builder so it has a test of its own.
 */
internal fun replacesWorkout(handOff: PlanHandOff): Boolean = !handOff.returnsForNext
