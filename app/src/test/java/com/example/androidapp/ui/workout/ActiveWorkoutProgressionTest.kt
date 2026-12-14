package com.example.androidapp.ui.workout

import com.example.androidapp.domain.Load
import com.example.androidapp.domain.model.SessionExercise
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * What the next set's suggestion carries about the plan (ROADMAP N401, N407).
 *
 * N401 made the run the pending set belongs to a fact the header can state; N407 adds the run whose
 * **anchor** the pending set is, so a drop or cluster is known before the set it must follow.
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
    fun theRunAfterTheAnchor_isStatedWhileTheAnchorIsPending() {
        // N407: the pending set is the third working set, the last one before the run. The run is not the
        // set's own (N401 leaves that null), it is what comes next — and no load is stated yet, because
        // nothing has been lifted above it.
        val suggestion = exercise().suggestionFor(loggedSets = logged(2), previous = null, plan = plan())

        assertThat(suggestion.run).isNull()
        assertThat(suggestion.runAfter?.role).isEqualTo(SetType.DROP)
        assertThat(suggestion.runAfter?.loads).containsExactlyElementsIn(listOf(null, null)).inOrder()
        assertThat(suggestion.runAfter?.anchor).isNull()
    }

    @Test
    fun onceTheAnchorIsLogged_theRunIsTheNextSetsOwn() {
        // N401, N407: after the anchor the run belongs to the pending set itself, with the ladder derived
        // from the bar that was actually lifted — and nothing is stated "after" it any more.
        val suggestion = exercise().suggestionFor(loggedSets = logged(3), previous = null, plan = plan())

        assertThat(suggestion.run?.role).isEqualTo(SetType.DROP)
        assertThat(suggestion.run?.loads)
            .containsExactly(Load(80_000L, 0L), Load(60_000L, 0L)).inOrder()
        assertThat(suggestion.run?.anchor).isEqualTo(Load(100_000L, 0L))
        assertThat(suggestion.runAfter).isNull()
    }
}
