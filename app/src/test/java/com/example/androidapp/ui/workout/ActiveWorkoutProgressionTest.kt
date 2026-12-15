package com.example.androidapp.ui.workout

import com.example.androidapp.domain.Load
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.SessionExercise
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * What the next set's suggestion carries about the plan (ROADMAP N401).
 *
 * The run a pending **rung** belongs to is a fact the header states; N407's place and next-place lines
 * read the plan's places instead, so this pins only the run the suggestion still carries.
 */
class ActiveWorkoutProgressionTest {

    private fun plannedSet(
        index: Int,
        role: SetType = SetType.NORMAL,
        weightGrams: Long? = 100_000L,
        dropValueGrams: Long? = null,
    ) = TemplateSet(
        id = "ts$index",
        templateExerciseId = "te1",
        setIndex = index,
        role = role,
        targetWeightGrams = weightGrams,
        targetRepsMax = 5,
        dropValueGrams = dropValueGrams,
    )

    private fun exercise() = SessionExercise(
        id = "se1",
        sessionId = "s1",
        exerciseId = "back-squat",
        position = 0,
        exerciseName = "Back Squat",
        primaryMuscle = null,
        equipment = null,
    )

    /** Three working sets, the last one dropping twice by 20 kg. */
    private fun plan() = PlanContext(
        plannedEntry = TemplateExercise(
            id = "te1",
            templateId = "t1",
            exerciseId = "back-squat",
            position = 0,
            exerciseName = "Back Squat",
            primaryMuscle = null,
            equipment = null,
            sets = listOf(
                plannedSet(0),
                plannedSet(1),
                plannedSet(2),
                plannedSet(3, role = SetType.DROP, weightGrams = null, dropValueGrams = 20_000L),
                plannedSet(4, role = SetType.DROP, weightGrams = null),
            ),
        ),
    )

    private fun logged(count: Int) = (0 until count).map { index ->
        SetRow(id = "s$index", number = index + 1, reps = 5, weightGrams = 100_000L)
    }

    @Test
    fun onceTheAnchorIsLogged_theRunIsTheNextSetsOwn() {
        // N401: the run is stated whole while its first rung is pending, with the ladder derived from the
        // bar that was actually lifted.
        val suggestion = exercise().suggestionFor(loggedSets = logged(3), previous = null, plan = plan())

        assertThat(suggestion.run?.role).isEqualTo(SetType.DROP)
        assertThat(suggestion.run?.loads)
            .containsExactly(Load(80_000L, 0L), Load(60_000L, 0L)).inOrder()
        assertThat(suggestion.run?.anchor).isEqualTo(Load(100_000L, 0L))
    }

    @Test
    fun theSnapshot_wiresTheNextPlaceFromThePlan() {
        // N407: the header's Next line reads the row the snapshot built; the screen tests inject that row
        // directly, so this pins the translation that fills it from the plan.
        val state = Snapshot(
            session = null,
            exercises = listOf(exercise()),
            sets = emptyList(),
            previous = emptyMap(),
            planned = listOf(plan().plannedEntry!!),
            unit = WeightUnit.KILOGRAMS,
        ).toUiState(error = null, undo = null, pendingFinishedExerciseId = null)

        val next = state.exercises.single().nextPlace
        assertThat(next?.place).isEqualTo(2)
        assertThat(next?.role).isEqualTo(SetType.NORMAL)
        assertThat(next?.target?.weightGrams).isEqualTo(100_000L)
    }
}
