package com.example.androidapp.ui.templates

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.ReplaceOutcome
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.example.androidapp.domain.model.WorkoutTemplate
import com.example.androidapp.domain.model.warmUpRampFor
import com.example.androidapp.domain.repository.SettingsRepository
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.TemplateSetEdit
import com.example.androidapp.ui.components.WriteOutcome
import com.example.androidapp.ui.navigation.TemplateEditor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TemplateEditorUiState(
    val isLoading: Boolean = true,
    val template: WorkoutTemplate? = null,
    val exercises: List<TemplateExercise> = emptyList(),
    /** `A1`/`A2` per planned exercise, or empty when nothing is grouped (ROADMAP B16). */
    val supersetLabels: Map<String, String> = emptyMap(),
    val error: DataError? = null,
    /** A just-removed planned set awaiting undo; the screen shows it as a snackbar (ROADMAP N90). */
    val pendingUndo: TemplateSet? = null,
    /** The versions kept of this template, newest first (ROADMAP N134). */
    val versions: List<WorkoutTemplate> = emptyList(),
    /**
     * The app's own answer to *Done*, which a movement may override (ROADMAP N235).
     *
     * In the state rather than read in the composable: the plan's sentence has to say when a movement
     * answers for itself, and "overrides" means *differs from this*.
     */
    val appProgressionMode: ProgressionMode = ProgressionMode.SUGGEST,
) {
    /** The template was deleted, or never existed — either way there is no editor. */
    val notFound: Boolean get() = !isLoading && template == null

    /**
     * The undo is only offered while its exercise is still in the plan (ROADMAP B3, N90).
     *
     * The same rule the workout's undo follows: removing the whole exercise takes the set with it, and an
     * Undo left standing over a block that is gone would fire a write the restore would refuse. Filtering
     * here is the dismissal.
     */
    val undoableSet: TemplateSet?
        get() = pendingUndo?.takeIf { set -> exercises.any { it.id == set.templateExerciseId } }
}

/**
 * A kept version's plan, read when the version is opened (ROADMAP N134).
 *
 * [exercises] is empty while the read is in flight and after one that returned nothing — the two are
 * told apart by [isLoading], because "this version planned nothing" and "it is not read yet" would
 * otherwise read the same on screen.
 */
data class TemplateVersionPlan(
    val version: WorkoutTemplate,
    val exercises: List<TemplateExercise> = emptyList(),
    val isLoading: Boolean = true,
)

/**
 * One template's name and its ordered exercises (ROADMAP N3).
 *
 * Every write goes through [TemplateRepository] and surfaces a failure rather than
 * swallowing it (F7): a reorder that silently did not happen would leave the user
 * starting a workout in the wrong order.
 */
/** The dialog's open value for a set that does not exist yet; the answer carries it back (B352). */
internal const val ADDING_SET_ID = "__adding__"

@HiltViewModel
class TemplateEditorViewModel @Inject constructor(
    private val repository: TemplateRepository,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val templateId: String = savedStateHandle.toRoute<TemplateEditor>().templateId

    private val error = MutableStateFlow<DataError?>(null)

    /** The planned set a removal just took, awaiting the snackbar's undo (ROADMAP N90). */
    private val pendingUndo = MutableStateFlow<TemplateSet?>(null)

    /** True once the template is gone, so the screen can leave the editor. */
    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted

    /**
     * The replace the snackbar can still undo (ROADMAP N308, opened from here by N378).
     *
     * The sheet is the same one a stalled lift uses, so it leaves the same three ids in this entry's saved
     * state; the plan editor owns the undo for the same reason the program editor does (decision 3a) — the
     * edit is the plan's, and the screen that made it is the one that can take it back.
     */
    private val _replaceUndo = MutableStateFlow<ReplaceOutcome?>(null)
    val replaceUndo: StateFlow<ReplaceOutcome?> = _replaceUndo.asStateFlow()

    private val replaceResult = savedStateHandle.getStateFlow<String?>("replaceOldId", null)

    init {
        viewModelScope.launch {
            replaceResult.collect { old ->
                if (old == null) return@collect
                val newId = savedStateHandle.get<String>("replaceNewId") ?: return@collect
                val ids = savedStateHandle.get<ArrayList<String>>("replaceSetIds").orEmpty()
                savedStateHandle.remove<String>("replaceOldId")
                savedStateHandle.remove<String>("replaceNewId")
                savedStateHandle.remove<ArrayList<String>>("replaceSetIds")
                _replaceUndo.value = ReplaceOutcome(old, newId, ids)
            }
        }
    }

    /** The version being read, or null (ROADMAP N134). */
    private val _openVersion = MutableStateFlow<TemplateVersionPlan?>(null)
    val openVersion: StateFlow<TemplateVersionPlan?> = _openVersion.asStateFlow()

    /** True once a version has just been kept, so the screen can say so and then clear it (N134). */
    private val _versionKept = MutableStateFlow(false)
    val versionKept: StateFlow<Boolean> = _versionKept.asStateFlow()

    /**
     * True when the plan was just hidden, false when it was brought back, null when there is nothing to
     * say (ROADMAP N214).
     *
     * A one-shot like [versionKept]: the edit that happened is a flag on the row, so **nothing else on
     * this screen changes**, and the sentence is the whole of what the lifter sees.
     */
    private val _hiddenChange = MutableStateFlow<Boolean?>(null)
    val hiddenChange: StateFlow<Boolean?> = _hiddenChange.asStateFlow()

    val uiState: StateFlow<TemplateEditorUiState> = combine(
        repository.observeTemplate(templateId),
        repository.observeExercises(templateId),
        error,
        pendingUndo,
        repository.observeVersions(templateId),
    ) { template, exercises, currentError, undo, versions ->
        TemplateEditorUiState(
            isLoading = false,
            template = template,
            exercises = exercises,
            // Giant-set notation, computed where the order is known (ROADMAP B16).
            supersetLabels = exercises.mapNotNull { exercise ->
                val group = exercise.supersetGroup ?: return@mapNotNull null
                val groups = exercises.mapNotNull { it.supersetGroup }.distinct().sorted()
                val letter = 'A' + groups.indexOf(group)
                val member = exercises.filter { it.supersetGroup == group }
                    .indexOfFirst { it.id == exercise.id } + 1
                exercise.id to "$letter$member"
            }.toMap(),
            error = currentError,
            pendingUndo = undo,
            versions = versions,
        )
    }
        // The app's own answer to Done, combined on top rather than as a sixth flow: `combine` has no typed
        // overload past five, and a movement's override is checked against this one value (N235).
        .combine(settingsRepository.observeProgressionMode()) { state, appMode ->
            state.copy(appProgressionMode = appMode)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TemplateEditorUiState(),
        )

    fun onRename(name: String) = write { repository.renameTemplate(templateId, name) }

    fun onRemoveExercise(templateExerciseId: String) = write {
        repository.removeExercise(templateExerciseId)
    }

    /** [delta] -1 moves the exercise up, +1 down. */
    fun onMoveExercise(templateExerciseId: String, delta: Int) = write {
        repository.moveExercise(templateExerciseId, delta)
    }

    /** Appends a planned set to an exercise (ROADMAP N14). */
    fun onAddSet(templateExerciseId: String, edit: TemplateSetEdit) =
        writeSet(ADDING_SET_ID) { repository.addSet(templateExerciseId, edit) }

    /** One quick block in flight at a time, so a second tap cannot append the same block twice (B461). */
    private var addingSets = false

    /**
     * Appends [count] planned sets that share one set of targets (P3.18).
     *
     * The plan's quick entry. Each set is its own row, so this is the single add repeated; a failure
     * part-way leaves the rows it managed and reports the error, the same shape a lifter sees if they add
     * three by hand and the third fails. The flag is taken before the coroutine starts, so two taps in one
     * frame see the first one.
     */
    fun onAddSets(templateExerciseId: String, count: Int, edit: TemplateSetEdit) {
        if (addingSets) return
        addingSets = true
        viewModelScope.launch {
            try {
                var failure: DataError? = null
                repeat(count.coerceIn(1, MAX_QUICK_SETS)) {
                    if (failure == null) {
                        failure = (repository.addSet(templateExerciseId, edit) as? DataResult.Failure)?.error
                    }
                }
                error.value = failure
            } finally {
                addingSets = false
            }
        }
    }

    /**
     * Writes a warm-up ramp in front of what the plan already prescribes (ROADMAP N28).
     *
     * The working weight is the heaviest the plan names for this exercise, so the ramp is derived from
     * the plan rather than from a number typed twice. **The predicate that decides the ramp is the same
     * one the button's guard reads** (B50): a plan with no weight to take a fraction of — bodyweight,
     * assisted, or too light to load a step below the work — gets no ramp, and the call writes nothing
     * rather than reporting a success over no change.
     */
    fun onAddWarmUpSets(templateExerciseId: String, stepGrams: Long) = write {
        val exercise = uiState.value.exercises.firstOrNull { it.id == templateExerciseId }
            ?: return@write DataResult.Failure(DataError.NotFound)

        val ramp = warmUpRampFor(exercise.sets, stepGrams).map { target ->
            TemplateSetEdit(
                role = SetType.WARMUP,
                targetWeightGrams = target.weightGrams,
                targetRepsMin = target.reps,
                targetRepsMax = target.reps,
            )
        }
        // Nothing to ramp from means no write at all, not a write of nothing: the button is hidden in
        // that case, and a call that changes no rows would still be a call.
        if (ramp.isEmpty()) return@write DataResult.Success(Unit)

        // One call, in front of the work: appending the ramp put the warm-ups after the sets they
        // exist to prepare for (ROADMAP B34), and one call also makes it atomic (B27's rule). Its
        // failure is the caller's rather than a success reported over a failed write.
        repository.prependSets(templateExerciseId, ramp)
    }

    fun onUpdateSet(templateSetId: String, edit: TemplateSetEdit) =
        writeSet(templateSetId) { repository.updateSet(templateSetId, edit) }

    /**
     * Removes a planned set, and offers the way back (ROADMAP N90).
     *
     * The removal is a soft delete, so the row is still there to put back — and *where* it comes back is
     * the decision this settles: `TemplateRepository.restoreSet` splices it into the position it held,
     * because a plan's order is the plan. The removed set is held only as long as the snackbar lives: one
     * undo at a time, the shape the workout screen already uses (N7, B3).
     */
    fun onRemoveSet(templateSetId: String) {
        val set = uiState.value.exercises
            .flatMap { it.sets }
            .firstOrNull { it.id == templateSetId }
            ?: return
        viewModelScope.launch {
            when (val result = repository.removeSet(templateSetId)) {
                is DataResult.Success -> {
                    error.value = null
                    pendingUndo.value = set
                }

                is DataResult.Failure -> error.value = result.error
            }
        }
    }

    /** Puts the removed set back where it was (ROADMAP N90). */
    /** Takes the replace back: the new row and its sets go, the old row comes back (N308, decision 4a). */
    fun onUndoReplace() {
        val undo = _replaceUndo.value ?: return
        _replaceUndo.value = null
        viewModelScope.launch {
            when (val read = repository.undoReplaceExercise(undo)) {
                is DataResult.Success -> Unit
                is DataResult.Failure -> error.value = read.error
            }
        }
    }

    /** The snackbar is gone, with or without its action (N308). */
    fun onReplaceUndoShown() {
        _replaceUndo.value = null
    }

    fun onUndoRemoveSet() {
        val set = pendingUndo.value ?: return
        pendingUndo.value = null
        viewModelScope.launch {
            error.value = (repository.restoreSet(set.id) as? DataResult.Failure)?.error
        }
    }

    fun onDismissUndo() {
        pendingUndo.value = null
    }

    /**
     * The rest, cue and one target RPE this exercise's plan prescribes, over the library's (N14, N59).
     *
     * The RPE is the exercise's single number rather than a per-set one: the plan states what it
     * builds to, and the stepper in a workout opens on it.
     */
    fun onSaveExercisePlan(
        templateExerciseId: String,
        restSeconds: Int?,
        techniqueNote: String?,
        targetRpeHalves: Int?,
        findWeight: Boolean,
    ) {
        viewModelScope.launch {
            // One write for the fields and the weightless transition (N309, B426): the repository applies
            // the mark only when it differs, so a later save cannot clear the loads, and a failure leaves
            // neither half behind.
            error.value = (
                repository.setExercisePlan(
                    templateExerciseId,
                    restSeconds,
                    techniqueNote,
                    targetRpeHalves,
                    findWeight = findWeight,
                ) as? DataResult.Failure
                )?.error
        }
    }

    /**
     * Pairs this planned exercise with the one above it, or leaves the group (ROADMAP B16).
     *
     * The same gesture as the workout screen, for the same reason: the order is already on
     * screen, and "these two, together" is what a tap on the second one means.
     */
    fun onToggleSuperset(templateExerciseId: String) {
        val ordered = uiState.value.exercises
        val index = ordered.indexOfFirst { it.id == templateExerciseId }
        if (index < 0) return
        val me = ordered[index]
        val previous = ordered.getOrNull(index - 1)

        val group = when {
            me.supersetGroup != null -> null
            previous?.supersetGroup != null -> previous.supersetGroup
            previous != null -> (ordered.mapNotNull { it.supersetGroup }.maxOrNull() ?: 0) + 1
            else -> null
        }

        write {
            // Leaving takes the whole group apart; joining pulls the exercise above in.
            val changed = if (group == null) {
                ordered.filter { it.supersetGroup == me.supersetGroup }.map { it.id }
            } else {
                listOf(templateExerciseId) +
                    listOfNotNull(previous?.takeIf { it.supersetGroup == null }?.id)
            }
            // One write for the whole group (ROADMAP B27), and its failure is the caller's.
            repository.setSupersetGroup(changed, group)
        }
    }

    fun onDeleteTemplate() {
        viewModelScope.launch {
            when (val result = repository.deleteTemplate(templateId)) {
                is DataResult.Success -> {
                    error.value = null
                    _deleted.value = true
                }

                is DataResult.Failure -> error.value = result.error
            }
        }
    }

    fun onErrorShown() {
        error.value = null
    }

    /**
     * Keeps this plan as it stands, as a version attached to it (ROADMAP N134).
     *
     * The lifter presses this at the moment they decide to change something. Nothing about the live
     * plan moves, so the only new state is the version, and the confirmation is a sentence the screen
     * shows rather than a change to what is on it.
     */
    fun onKeepVersion() {
        viewModelScope.launch {
            when (val result = repository.keepVersion(templateId)) {
                is DataResult.Success -> {
                    error.value = null
                    _versionKept.value = true
                }

                is DataResult.Failure -> error.value = result.error
            }
        }
    }

    /**
     * Hides the plan from the choices, or brings it back (ROADMAP N214).
     *
     * The state is read from the row rather than passed in, so the item that asked for it cannot be
     * out of step with what is stored. **Stays in the editor**: unlike a delete, the plan is still here,
     * so the screen still has something to show and the item flips to *Unhide*.
     */
    fun onToggleHide() {
        val template = uiState.value.template ?: return
        val hide = template.hiddenAt == null
        viewModelScope.launch {
            when (val result = repository.setTemplateHidden(templateId, hidden = hide)) {
                is DataResult.Success -> {
                    error.value = null
                    _hiddenChange.value = hide
                }

                is DataResult.Failure -> error.value = result.error
            }
        }
    }

    /** The hide or unhide sentence has been shown, so it is not shown again. */
    fun onDismissHiddenNotice() {
        _hiddenChange.value = null
    }

    /** The "version kept" sentence has been shown, so it is not shown again. */
    fun onDismissVersionNotice() {
        _versionKept.value = false
    }

    /**
     * Reads one kept version's plan (ROADMAP N134).
     *
     * A read per open rather than a flow per version, the shape the planned-workout preview uses: the
     * dialog is a look at one plan, and a live query behind every version would be a subscription
     * nobody asked for. Only the version that opened it may fill it in, so a dialog closed while the
     * read was in flight does not come back.
     */
    fun onOpenVersion(version: WorkoutTemplate) {
        _openVersion.value = TemplateVersionPlan(version = version)
        viewModelScope.launch {
            val exercises = repository.observeExercises(version.id).first()
            _openVersion.update { current ->
                current?.takeIf { it.version.id == version.id }?.copy(
                    exercises = exercises,
                    isLoading = false,
                )
            }
        }
    }

    fun onDismissVersion() {
        _openVersion.value = null
    }

    private fun write(action: suspend () -> DataResult<Unit>) {
        viewModelScope.launch {
            error.value = (action() as? DataResult.Failure)?.error
        }
    }

    /** The planned set the last write made, so only that set's editor closes (B352/N284). */
    private val setSave = MutableStateFlow<WriteOutcome<String>?>(null)
    val setSaveOutcome: StateFlow<WriteOutcome<String>?> = setSave.asStateFlow()

    /** Takes the outcome once its editor has closed, so the next one does not close itself. */
    fun onDismissSetSave() {
        setSave.value = null
    }

    private fun writeSet(setId: String, action: suspend () -> DataResult<*>) {
        viewModelScope.launch {
            // Clear first, like the workout's set edit: an equal id must be a new emission (B352).
            setSave.value = null
            val result = action()
            error.value = (result as? DataResult.Failure)?.error
            setSave.value = when (result) {
                is DataResult.Success -> WriteOutcome.Written(setId)
                is DataResult.Failure -> WriteOutcome.Refused(setId, result.error)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
