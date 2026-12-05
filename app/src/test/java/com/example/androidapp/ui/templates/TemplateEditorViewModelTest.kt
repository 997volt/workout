package com.example.androidapp.ui.templates

import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.DataError
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.example.androidapp.domain.model.WorkoutTemplate
import com.example.androidapp.domain.repository.SettingsRepository
import com.example.androidapp.domain.repository.TemplateRepository
import com.example.androidapp.domain.repository.TemplateSetEdit
import com.example.androidapp.ui.EmptySettings
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.Instant

/**
 * Under Robolectric rather than plain JVM: the editor reads its template id out of
 * a `SavedStateHandle` through the type-safe route, and that path touches a real
 * `android.os.Bundle`.
 */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class TemplateEditorViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.observe(viewModel: TemplateEditorViewModel) {
        backgroundScope.launch { viewModel.uiState.collect {} }
    }

    private fun viewModelFor(
        repository: TemplateRepository,
        templateId: String = "t1",
        settings: SettingsRepository = FakeEditorSettings(),
    ) = TemplateEditorViewModel(
        repository,
        settings,
        SavedStateHandle(mapOf("templateId" to templateId)),
    )

    /**
     * The app's own answer to *Done* (ROADMAP N235).
     *
     * One question and one reader here, so the fake answers exactly that rather than growing into a second
     * settings screen: what a test needs is the mode the plan's sentence compares a movement's answer to.
     */
    private class FakeEditorSettings(
        private val mode: ProgressionMode = ProgressionMode.SUGGEST,
    ) : SettingsRepository by EmptySettings {
        override fun observeProgressionMode(): Flow<ProgressionMode> = flowOf(mode)
    }

    /** One planned exercise carrying [sets], which is what a removal's undo is about. */
    private fun exerciseWithSets(id: String, vararg sets: TemplateSet) =
        exercise(id, 0, "Back Squat").copy(templateId = "t1", sets = sets.toList())

    private fun plannedSet(id: String, index: Int) = TemplateSet(
        id = id,
        templateExerciseId = "te1",
        setIndex = index,
        targetRepsMax = 5,
    )

    @Test
    fun removingAPlannedSet_offersTheUndo_holdingTheSetThatWent() = runTest(dispatcher) {
        // ROADMAP N90: the editor used to soft-delete the row and say nothing, so a mis-tap was
        // unrecoverable from the screen.
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            exercises.value = listOf(
                exerciseWithSets("te1", plannedSet("s1", 0), plannedSet("s2", 1)),
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onRemoveSet("s1")
        advanceUntilIdle()

        assertEquals(listOf("s1"), repository.removedSets)
        assertEquals("s1", viewModel.uiState.value.undoableSet?.id)
    }

    @Test
    fun theReplaceSheetsResult_becomesTheUndo_andTakingItBack_isTheRepositoriesWrite() = runTest(dispatcher) {
        // ROADMAP N378: the sheet is N308's, so its result arrives the way it does at the program editor —
        // three ids in this entry's saved state — and the plan screen owns the undo (decision 3a).
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            exercises.value = listOf(exerciseWithSets("te1", plannedSet("s1", 0)))
        }
        val handle = SavedStateHandle(
            mapOf(
                "templateId" to "t1",
                "replaceOldId" to "te1",
                "replaceNewId" to "te9",
                "replaceSetIds" to arrayListOf("s9"),
            ),
        )
        val viewModel = TemplateEditorViewModel(repository, FakeEditorSettings(), handle)
        observe(viewModel)
        advanceUntilIdle()

        val undo = viewModel.replaceUndo.value
        assertNotNull("the sheet's result becomes an offered undo", undo)
        assertEquals("te1", undo?.oldTemplateExerciseId)
        assertEquals("te9", undo?.newTemplateExerciseId)
        assertEquals(listOf("s9"), undo?.newSetIds)

        viewModel.onUndoReplace()
        advanceUntilIdle()

        assertEquals(listOf(undo), repository.undoneReplacements)
        assertNull("one undo, offered once", viewModel.replaceUndo.value)
    }

    @Test
    fun theUndo_asksTheRepositoryToPutTheSetBackInItsPlace() = runTest(dispatcher) {
        // N90's decision: a plan's order *is* the plan, so the restore is the repository's splice rather
        // than the workout's append — and it is addressed by the set that went, not by a position.
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            exercises.value = listOf(exerciseWithSets("te1", plannedSet("s1", 0), plannedSet("s2", 1)))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onRemoveSet("s1")
        advanceUntilIdle()

        viewModel.onUndoRemoveSet()
        advanceUntilIdle()

        assertEquals(listOf("s1"), repository.restoredSets)
        assertNull("the offer goes with the tap", viewModel.uiState.value.undoableSet)
    }

    @Test
    fun keepingAVersion_writesIt_andSaysSo() = runTest(dispatcher) {
        // ROADMAP N134: the lifter presses *Keep a version* at the moment they decide to change
        // something; nothing about the live plan changes, so the confirmation is the whole of it.
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onKeepVersion()
        advanceUntilIdle()

        assertEquals(listOf("t1"), repository.keptVersions)
        assertTrue("the screen is told so it can say it", viewModel.versionKept.value)

        viewModel.onDismissVersionNotice()
        assertFalse("and the sentence is not shown twice", viewModel.versionKept.value)
    }

    @Test
    fun aVersionThatCouldNotBeKept_saysWhy_andClaimsNothing() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            failWrites = true
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onKeepVersion()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.error)
        assertFalse("no sentence claims a version was kept", viewModel.versionKept.value)
    }

    @Test
    fun theVersionsKept_comeBackInTheState_readyToOpen() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            versions.value = listOf(
                WorkoutTemplate(id = "v2", name = "Push day", versionOf = "t1"),
                WorkoutTemplate(id = "v1", name = "Push day", versionOf = "t1"),
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        assertEquals(listOf("v2", "v1"), viewModel.uiState.value.versions.map { it.id })
    }

    @Test
    fun openingAVersion_readsItsPlan_thenDismissingForgetsIt() = runTest(dispatcher) {
        // N134: a version opens as a read-only plan, which is a read per open rather than a live query
        // behind every version on the list.
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            exercises.value = listOf(exerciseWithSets("te1", plannedSet("s1", 0)))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        val version = WorkoutTemplate(id = "v1", name = "Push day", versionOf = "t1")

        viewModel.onOpenVersion(version)
        advanceUntilIdle()

        val plan = viewModel.openVersion.value
        assertEquals("v1", plan?.version?.id)
        assertFalse("the read has answered", plan!!.isLoading)
        assertEquals(listOf("te1"), plan.exercises.map { it.id })

        viewModel.onDismissVersion()

        assertNull("closing forgets it rather than keeping it alive", viewModel.openVersion.value)
    }

    @Test
    fun dismissingTheUndo_leavesTheSetRemoved() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            exercises.value = listOf(exerciseWithSets("te1", plannedSet("s1", 0)))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onRemoveSet("s1")
        advanceUntilIdle()

        viewModel.onDismissUndo()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.undoableSet)
        assertTrue("nothing was put back", repository.restoredSets.isEmpty())
    }

    @Test
    fun removingTheWholeExercise_withdrawsTheSetsUndo() = runTest(dispatcher) {
        // B3's rule, one screen over: removing the exercise takes the set with it, so an Undo left
        // standing over a block that is gone would fire a restore the repository would refuse.
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
            exercises.value = listOf(exerciseWithSets("te1", plannedSet("s1", 0)))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onRemoveSet("s1")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.undoableSet)

        viewModel.onRemoveExercise("te1")
        repository.exercises.value = emptyList()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.undoableSet)
    }

    @Test
    fun theTemplateAndItsExercises_comeFromTheRepository() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day", exerciseCount = 1))
            exercises.value = listOf(exercise("te1", 0, "Back Squat"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Push day", state.template?.name)
        assertEquals(listOf("Back Squat"), state.exercises.map { it.exerciseName })
        assertFalse(state.notFound)
    }

    @Test
    fun aTemplateThatIsGone_readsAsNotFound_soTheScreenCanLeave() = runTest(dispatcher) {
        val viewModel = viewModelFor(FakeTemplateRepository())
        observe(viewModel)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.notFound)
    }

    @Test
    fun renaming_passesTheNewNameThrough() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onRename("  Legs  ")
        advanceUntilIdle()

        assertEquals(listOf("t1" to "  Legs  "), repository.renamed)
    }

    @Test
    fun moving_passesTheDirectionThrough() = runTest(dispatcher) {
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onMoveExercise("te1", -1)
        advanceUntilIdle()

        assertEquals(listOf("te1" to -1), repository.moved)
    }

    @Test
    fun removing_asksTheRepositoryToRemoveThatRow() = runTest(dispatcher) {
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onRemoveExercise("te1")
        advanceUntilIdle()

        assertEquals(listOf("te1"), repository.removed)
    }

    @Test
    fun deletingTheTemplate_reportsIt_soTheScreenCanLeave() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onDeleteTemplate()
        advanceUntilIdle()

        assertEquals(listOf("t1"), repository.deleted)
        assertTrue(viewModel.deleted.value)
    }

    @Test
    fun aFailedWrite_surfacesTheError_ratherThanLeavingTheScreenLying() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        repository.failWrites = true

        viewModel.onMoveExercise("te1", 1)
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.error)
        assertFalse("a failed delete must not close the editor", viewModel.deleted.value)
    }

    @Test
    fun theErrorCanBeCleared_onceItHasBeenShown() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply { failWrites = true }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        viewModel.onRemoveExercise("te1")
        advanceUntilIdle()

        viewModel.onErrorShown()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun pairing_plansBothExercisesTogether() = runTest(dispatcher) {
        // ROADMAP B16: a plan could not express a superset at all, so the grouping only ever
        // existed for a session done by hand. This is the plan side of that gap.
        val repository = FakeTemplateRepository()
        repository.exercises.value = listOf(
            exercise("te1", 0, "Back Squat"),
            exercise("te2", 1, "Bench Press"),
        )
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onToggleSuperset("te2")
        advanceUntilIdle()

        val groups = viewModel.uiState.value.exercises.map { it.supersetGroup }
        assertNotNull("the tapped exercise is planned in a group", groups.last())
        assertEquals("and the one above it comes with it", groups.first(), groups.last())
        assertEquals(
            "ROADMAP B27: the plan is paired in one write, so it cannot end up half-paired",
            1,
            repository.supersetGroups.size,
        )
        assertEquals(
            "and that one write covers both rows, the tapped one and the one above it",
            listOf("te2", "te1"),
            repository.supersetGroups.single(),
        )
        assertEquals("which is A1/A2", listOf("A1", "A2"), viewModel.uiState.value.supersetLabels.values.toList())
    }

    @Test
    fun unpairing_aPlannedSuperset_takesTheWholeGroupApart() = runTest(dispatcher) {
        val repository = FakeTemplateRepository()
        repository.exercises.value = listOf(
            exercise("te1", 0, "Back Squat").copy(supersetGroup = 1),
            exercise("te2", 1, "Bench Press").copy(supersetGroup = 1),
        )
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onToggleSuperset("te2")
        advanceUntilIdle()

        assertTrue(
            "a group of one is not a group",
            viewModel.uiState.value.exercises.all { it.supersetGroup == null },
        )
    }

    private fun exercise(id: String, position: Int, name: String) = TemplateExercise(
        id = id,
        templateId = "t1",
        exerciseId = "back-squat",
        position = position,
        exerciseName = name,
        primaryMuscle = MuscleGroup.QUADS,
        equipment = Equipment.BARBELL,
    )

    /** One planned exercise, which is all these tests need to know about it. */

    @Test
    fun hiding_thePlan_writesTheChoice_andSaysItOnce() = runTest(dispatcher) {
        // ROADMAP N214: the edit that happened is a flag on the row, so the sentence is the whole of what
        // the lifter sees — and it is said once, like a kept version's.
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onToggleHide()
        advanceUntilIdle()

        assertEquals(listOf("t1" to true), repository.hiddenWrites)
        assertEquals(true, viewModel.hiddenChange.value)

        viewModel.onDismissHiddenNotice()

        assertNull("the sentence is said once", viewModel.hiddenChange.value)
    }

    @Test
    fun aSecondToggle_bringsThePlanBack() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onToggleHide()
        advanceUntilIdle()
        viewModel.onDismissHiddenNotice()
        viewModel.onToggleHide()
        advanceUntilIdle()

        assertEquals(listOf("t1" to true, "t1" to false), repository.hiddenWrites)
        assertEquals("the item flipped, so the second press brings it back", false, viewModel.hiddenChange.value)
    }

    @Test
    fun aFailedHide_isReported_ratherThanSwallowed() = runTest(dispatcher) {
        val repository = FakeTemplateRepository().apply {
            failWrites = true
            templates.value = listOf(WorkoutTemplate(id = "t1", name = "Push day"))
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onToggleHide()
        advanceUntilIdle()

        assertNotNull("the failure reaches the screen's host", viewModel.uiState.value.error)
        assertNull("and no sentence claims it happened", viewModel.hiddenChange.value)
    }

    private class FakeTemplateRepository : TemplateRepository {

        val weightless = mutableListOf<String>()
        val calibrationMarks = mutableListOf<Pair<String, Boolean>>()

        val templates = MutableStateFlow<List<WorkoutTemplate>>(emptyList())
        val exercises = MutableStateFlow<List<TemplateExercise>>(emptyList())
        val renamed = mutableListOf<Pair<String, String>>()
        val removed = mutableListOf<String>()

        /** The planned sets a removal took, and the ones an undo put back (ROADMAP N90). */
        val removedSets = mutableListOf<String>()
        val restoredSets = mutableListOf<String>()
        val moved = mutableListOf<Pair<String, Int>>()
        val deleted = mutableListOf<String>()
        val addedSets = mutableListOf<Pair<String, TemplateSetEdit>>()
        val savedPlans = mutableListOf<SavedExercisePlan>()
        var failWrites = false

        /** Every hide or unhide, as the id and the state asked for (ROADMAP N214). */
        val hiddenWrites = mutableListOf<Pair<String, Boolean>>()

        /** Every group write, as the ids it covered — one entry per call, which is the point. */
        val supersetGroups = mutableListOf<List<String>>()

        override fun observeTemplates(includeHidden: Boolean): Flow<List<WorkoutTemplate>> = templates
        override fun observeDeletedTemplates(): Flow<List<WorkoutTemplate>> = flowOf(emptyList())

        override fun observeTemplate(templateId: String): Flow<WorkoutTemplate?> =
            templates.map { rows -> rows.firstOrNull { it.id == templateId } }

        override fun observeTemplateName(templateId: String): Flow<String?> =
            templates.map { rows -> rows.firstOrNull { it.id == templateId }?.name }

        /** The versions kept, so a test can read the write back (ROADMAP N134). */
        val versions = MutableStateFlow<List<WorkoutTemplate>>(emptyList())
        val keptVersions = mutableListOf<String>()

        override fun observeVersions(templateId: String): Flow<List<WorkoutTemplate>> = versions

        override suspend fun keepVersion(templateId: String): DataResult<Unit> {
            if (failWrites) return failure()
            keptVersions += templateId
            versions.value = versions.value + WorkoutTemplate(
                id = "v${versions.value.size + 1}",
                name = "Push day",
                versionOf = templateId,
            )
            return DataResult.Success(Unit)
        }

        override fun observeExercises(templateId: String): Flow<List<TemplateExercise>> = exercises
        override fun observeSets(templateId: String): Flow<List<TemplateSet>> = flowOf(emptyList())
        override suspend fun setCalibration(
            templateExerciseId: String,
            pending: Boolean,
        ): DataResult<Unit> {
            calibrationMarks += templateExerciseId to pending
            return DataResult.Success(Unit)
        }
        override suspend fun calibrateExercise(
            templateExerciseId: String,
            targets: List<com.example.androidapp.domain.model.CalibrationTarget>,
        ): DataResult<Unit> = DataResult.Success(Unit)
        override suspend fun replaceExercise(
            templateExerciseId: String,
            newExerciseId: String,
            seeds: List<com.example.androidapp.domain.model.ReplacementSeed?>,
            empty: Boolean,
        ): DataResult<com.example.androidapp.domain.model.ReplaceOutcome> {
            error("these tests do not write a plan")
        }

        /** The replaces taken back, so the sheet's undo can be asserted where it is offered (N378). */
        val undoneReplacements =
            mutableListOf<com.example.androidapp.domain.model.ReplaceOutcome>()

        override suspend fun undoReplaceExercise(
            outcome: com.example.androidapp.domain.model.ReplaceOutcome,
        ): DataResult<Unit> {
            undoneReplacements += outcome
            return if (failWrites) failure() else DataResult.Success(Unit)
        }
        override suspend fun deloadExercise(
            templateExerciseId: String,
            stepGrams: Long,
        ): DataResult<com.example.androidapp.domain.model.ExerciseDeload> {
            error("these tests do not write a plan")
        }

        /** Recorded as one call, since writing the ramp in front is a single write (B34). */
        val prependedSets = mutableListOf<Pair<String, List<TemplateSetEdit>>>()

        override suspend fun prependSets(
            templateExerciseId: String,
            edits: List<TemplateSetEdit>,
        ): DataResult<Unit> {
            prependedSets += templateExerciseId to edits
            return DataResult.Success(Unit)
        }

        override suspend fun addSet(
            templateExerciseId: String,
            edit: TemplateSetEdit,
        ): DataResult<String> {
            addedSets += templateExerciseId to edit
            return DataResult.Success("added")
        }

        override suspend fun updateSet(
            templateSetId: String,
            edit: TemplateSetEdit,
        ): DataResult<Unit> = DataResult.Success(Unit)

        override suspend fun applyProgression(
            templateSetId: String,
            edit: TemplateSetEdit,
            write: com.example.androidapp.domain.repository.ProgressionSetWrite,
        ): DataResult<String> = DataResult.Success("write")

        override suspend fun removeSet(templateSetId: String): DataResult<Unit> {
            if (failWrites) return failure()
            removedSets += templateSetId
            exercises.value = exercises.value.map { exercise ->
                exercise.copy(sets = exercise.sets.filterNot { it.id == templateSetId })
            }
            return DataResult.Success(Unit)
        }

        override suspend fun undoDeload(
            removedSetIds: List<String>,
            keptBefore: List<com.example.androidapp.domain.model.TemplateSet>,
        ): DataResult<Unit> = error("these tests do not undo a deload")

        override suspend fun restoreSet(templateSetId: String): DataResult<Unit> {
            if (failWrites) return failure()
            restoredSets += templateSetId
            return DataResult.Success(Unit)
        }
        val marked = mutableMapOf<String, Boolean>()

        override suspend fun setExercisePlan(
            templateExerciseId: String,
            restSeconds: Int?,
            techniqueNote: String?,
            targetRpeHalves: Int?,
            findWeight: Boolean?,
        ): DataResult<Unit> {
            savedPlans += SavedExercisePlan(templateExerciseId, restSeconds, techniqueNote, targetRpeHalves)
            if (findWeight != null) {
                val current = marked[templateExerciseId]
                    ?: exercises.value.firstOrNull { it.id == templateExerciseId }?.calibrationPending
                if (findWeight != current) {
                    marked[templateExerciseId] = findWeight
                    if (findWeight) {
                        weightless += templateExerciseId
                    } else {
                        calibrationMarks += templateExerciseId to false
                    }
                    exercises.update { list ->
                        list.map {
                            if (it.id == templateExerciseId) it.copy(calibrationPending = findWeight) else it
                        }
                    }
                }
            }
            return DataResult.Success(Unit)
        }

        override suspend fun createTemplateFromSession(
            sessionId: String,
            name: String,
        ): DataResult<String> = DataResult.Success("t1")

        override suspend fun createTemplate(name: String): DataResult<String> =
            DataResult.Success("t-new")

        override suspend fun renameTemplate(templateId: String, name: String): DataResult<Unit> {
            if (failWrites) return failure()
            renamed += templateId to name
            return DataResult.Success(Unit)
        }

        override suspend fun setSupersetGroup(
            templateExerciseIds: List<String>,
            group: Int?,
        ): DataResult<Unit> {
            supersetGroups += templateExerciseIds
            exercises.value = exercises.value.map {
                if (it.id in templateExerciseIds) it.copy(supersetGroup = group) else it
            }
            return DataResult.Success(Unit)
        }

        override suspend fun deleteTemplate(templateId: String): DataResult<Unit> {
            if (failWrites) return failure()
            deleted += templateId
            return DataResult.Success(Unit)
        }

        override suspend fun restoreTemplate(templateId: String): DataResult<Unit> {
            if (failWrites) return failure()
            return DataResult.Success(Unit)
        }

        override suspend fun setTemplateHidden(templateId: String, hidden: Boolean): DataResult<Unit> {
            if (failWrites) return failure()
            hiddenWrites += templateId to hidden
            templates.value = templates.value.map { row ->
                if (row.id == templateId) row.copy(hiddenAt = if (hidden) Instant.EPOCH else null) else row
            }
            return DataResult.Success(Unit)
        }

        override suspend fun addExercise(templateId: String, exerciseId: String): DataResult<Unit> =
            DataResult.Success(Unit)

        override suspend fun removeExercise(templateExerciseId: String): DataResult<Unit> {
            if (failWrites) return failure()
            removed += templateExerciseId
            return DataResult.Success(Unit)
        }

        override suspend fun moveExercise(templateExerciseId: String, delta: Int): DataResult<Unit> {
            if (failWrites) return failure()
            moved += templateExerciseId to delta
            return DataResult.Success(Unit)
        }

        private fun failure() = DataResult.Failure(DataError.Storage(IOException("disk full")))
    }

    @Test
    fun twoAddSetTaps_writeOneSet() = runTest(dispatcher) {
        // B461, on the one-tap button: *Add set* now writes on the tap, so two taps in one frame must not
        // append the same copy twice. The flag is taken before the coroutine starts.
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()
        val edit = TemplateSetEdit(
            role = SetType.NORMAL,
            targetWeightGrams = 100_000L,
            targetRepsMin = 5,
            targetRepsMax = 5,
        )

        viewModel.onAppendSet("te1", edit)
        viewModel.onAppendSet("te1", edit)
        advanceUntilIdle()

        assertEquals("one set, not two", 1, repository.addedSets.size)
    }

    @Test
    fun addingAPlannedSet_passesItsTargetsToTheRepository() = runTest(dispatcher) {
        // The plan editor's whole job: what the dialog collected is what is stored
        // (ROADMAP N14).
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onAddSet(
            "te1",
            TemplateSetEdit(
                role = SetType.TOP_SET,
                targetWeightGrams = 140_000L,
                targetRepsMin = 1,
                targetRepsMax = 2,
                note = "grind",
            ),
        )
        advanceUntilIdle()

        val (exerciseId, edit) = repository.addedSets.single()
        assertEquals("te1", exerciseId)
        assertEquals(SetType.TOP_SET, edit.role)
        assertEquals(140_000L, edit.targetWeightGrams)
        assertEquals(2, edit.targetRepsMax)
    }

    @Test
    fun savingARestCueAndRpe_passesAllThreeThrough() = runTest(dispatcher) {
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSaveExercisePlan(
            "te1",
            restSeconds = 180,
            techniqueNote = "Slow descent",
            targetRpeHalves = 16,
            findWeight = false,
        )
        advanceUntilIdle()

        assertEquals(
            listOf(SavedExercisePlan("te1", 180, "Slow descent", 16)),
            repository.savedPlans,
        )
    }

    @Test
    fun addingWarmUps_writesARampFromThePlansOwnWeight() = runTest(dispatcher) {
        // ROADMAP N28: the ramp comes from the heaviest weight the plan names for the exercise,
        // rather than a number typed a second time.
        val repository = FakeTemplateRepository().apply {
            exercises.value = listOf(
                exercise("te1", 0, "Back Squat").copy(
                    sets = listOf(planSet(weightGrams = 100_000L)),
                ),
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onAddWarmUpSets("te1", Weight.DEFAULT_STEP_GRAMS)
        advanceUntilIdle()

        val written = repository.prependedSets.single { it.first == "te1" }.second
        assertEquals("one write, in front of the plan (ROADMAP B34)", 1, repository.prependedSets.size)
        assertEquals("a four-step ramp", 4, written.size)
        assertEquals(
            "climbing towards the work, each one a warm-up",
            listOf(40_000L, 60_000L, 75_000L, 85_000L),
            written.map { it.targetWeightGrams },
        )
        assertTrue("all of them warm-ups", written.all { it.role == SetType.WARMUP })
    }

    @Test
    fun addingWarmUps_writesNothing_whenThereIsNoWeightToRampFrom() = runTest(dispatcher) {
        // A bodyweight exercise gets no ramp rather than a row of empty bars (ROADMAP N28, N15).
        val repository = FakeTemplateRepository().apply {
            exercises.value = listOf(
                exercise("te1", 0, "Pull-up").copy(sets = listOf(planSet(weightGrams = null))),
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onAddWarmUpSets("te1", Weight.DEFAULT_STEP_GRAMS)
        advanceUntilIdle()

        assertTrue("nothing written", repository.prependedSets.none { it.first == "te1" })
    }

    @Test
    fun addingWarmUps_writesNothing_whenTheWeightIsAssistance() = runTest(dispatcher) {
        // An assisted set stores 0 kg of added weight and 20 kg of help (N15), so there is no load
        // to ramp from. The old guard asked whether a weight was *typed*, offered the button, and
        // then wrote nothing while reporting success (B50).
        val repository = FakeTemplateRepository().apply {
            exercises.value = listOf(
                exercise("te1", 0, "Assisted Pull-up").copy(
                    sets = listOf(
                        planSet(weightGrams = 0L).copy(targetAssistanceGrams = 20_000L),
                    ),
                ),
            )
        }
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onAddWarmUpSets("te1", Weight.DEFAULT_STEP_GRAMS)
        advanceUntilIdle()

        assertTrue("nothing written", repository.prependedSets.none { it.first == "te1" })
    }

    /** One planned working set, at [weightGrams] or bodyweight. */
    private fun planSet(weightGrams: Long?) = TemplateSet(
        id = "ts1",
        templateExerciseId = "te1",
        setIndex = 0,
        targetWeightGrams = weightGrams,
        targetRepsMin = 5,
        targetRepsMax = 5,
    )

    @Test
    fun savingTheFindWeightSwitch_makesThePlanWeightless() = runTest(dispatcher) {
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSaveExercisePlan(
            "te1",
            restSeconds = null,
            techniqueNote = null,
            targetRpeHalves = null,
            findWeight = true,
        )
        advanceUntilIdle()

        assertThat(repository.weightless).containsExactly("te1")
    }

    @Test
    fun aLaterPlanSave_doesNotClearTheLoadsAgain() = runTest(dispatcher) {
        // B426: the switch is a state, not a command. The second save asks for the same weightless state
        // the first one stored, so it must not wipe a weight entered in between.
        val repository = FakeTemplateRepository()
        val viewModel = viewModelFor(repository)
        observe(viewModel)
        advanceUntilIdle()

        viewModel.onSaveExercisePlan("te1", null, null, null, findWeight = true)
        advanceUntilIdle()
        viewModel.onSaveExercisePlan("te1", 120, "Slow descent", null, findWeight = true)
        advanceUntilIdle()

        assertThat(repository.weightless).containsExactly("te1")
        assertThat(repository.savedPlans).hasSize(2)
    }
}

/** What [TemplateEditorViewModelTest]'s fake recorded for one exercise's plan write (N14, N59). */
private data class SavedExercisePlan(
    val templateExerciseId: String,
    val restSeconds: Int?,
    val techniqueNote: String?,
    val targetRpeHalves: Int?,
)
