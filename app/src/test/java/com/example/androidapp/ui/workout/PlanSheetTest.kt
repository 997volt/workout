package com.example.androidapp.ui.workout

import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.TemplateExercise
import com.example.androidapp.domain.model.TemplateSet
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The places the read-only sheet states (ROADMAP N402).
 *
 * Built from the same `plannedTargetFor` the fields read, so what matters here is that the sheet starts at
 * the place still to be written rather than at the top of the plan, and that a rung's number comes from its
 * own anchor's bar — the plan's target for that anchor where nothing has been lifted yet, the lifted bar
 * once there is one (N407).
 */
class PlanSheetTest {

    private fun plannedSet(
        index: Int,
        role: SetType = SetType.NORMAL,
        weightGrams: Long? = 80_000L,
        assistanceGrams: Long? = null,
        reps: Int? = 8,
        dropValueGrams: Long? = null,
    ) = TemplateSet(
        id = "ts$index",
        templateExerciseId = "te1",
        setIndex = index,
        role = role,
        targetRepsMin = reps,
        targetRepsMax = reps,
        targetWeightGrams = weightGrams,
        targetAssistanceGrams = assistanceGrams,
        dropValueGrams = dropValueGrams,
    )

    /** Three working sets, the last one dropping twice by 10 kg. */
    private val plan = TemplateExercise(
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
            plannedSet(3, role = SetType.DROP, weightGrams = null, dropValueGrams = 10_000L),
            plannedSet(4, role = SetType.DROP, weightGrams = null),
        ),
    )

    private fun logged(index: Int, weightGrams: Long = 80_000L) = SetRow(
        id = "set$index",
        number = index + 1,
        reps = 8,
        weightGrams = weightGrams,
    )

    @Test
    fun theSheet_startsAtThePlaceStillToBeWritten() {
        val rows = planSheetRows(planned = plan, loggedSets = listOf(logged(0), logged(1)), nextIndex = 2)

        assertThat(rows.map { it.place }).containsExactly(3, 4, 5).inOrder()
        assertThat(rows.first().target.reps).isEqualTo(8)
        assertThat(rows.first().target.weightGrams).isEqualTo(80_000L)
    }

    @Test
    fun aRung_takesItsNumberFromItsOwnAnchorsBar() {
        // N79: a drop comes off the bar in front of you, not off the plan's number for the anchor.
        val rows = planSheetRows(
            planned = plan,
            loggedSets = listOf(logged(0), logged(1), logged(2, 90_000L)),
            nextIndex = 3,
        )

        assertThat(rows.map { it.target.weightGrams }).containsExactly(80_000L, 70_000L).inOrder()
    }

    @Test
    fun aRungWhoseAnchorIsNotLifted_statesThePlansNumber() {
        // N407: the sheet states the plan's own number for a rung before its anchor is lifted — the plan
        // editor shows the same number, and the lifted bar replaces it the moment it exists (the test above).
        val rows = planSheetRows(planned = plan, loggedSets = listOf(logged(0), logged(1)), nextIndex = 2)

        assertThat(rows[1].role).isEqualTo(SetType.DROP)
        assertThat(rows[1].target.weightGrams).isEqualTo(70_000L)
        assertThat(rows[2].target.weightGrams).isEqualTo(60_000L)
    }

    @Test
    fun aRungAboveAnAnchorThePlanGivesNoLoad_statesTheShape() {
        // N79: an anchor the plan gives no load has no number for the rung to take a value off, so the row
        // names what it comes off rather than printing a zero nobody planned.
        val noLoad = TemplateExercise(
            id = "te1",
            templateId = "t1",
            exerciseId = "back-squat",
            position = 0,
            exerciseName = "Back Squat",
            primaryMuscle = null,
            equipment = null,
            sets = listOf(
                plannedSet(0, weightGrams = null),
                plannedSet(1, role = SetType.DROP, weightGrams = null, dropValueGrams = 10_000L),
            ),
        )

        val rows = planSheetRows(planned = noLoad, loggedSets = emptyList(), nextIndex = 0)

        assertThat(rows[1].target.weightGrams).isNull()
    }

    @Test
    fun aPlanWithNothingLeft_statesNoPlaces() {
        val all = (0..4).map { logged(it) }

        assertThat(planSheetRows(planned = plan, loggedSets = all, nextIndex = 5)).isEmpty()
    }

    @Test
    fun aMovementThePlanDoesNotName_hasNoSheet() {
        assertThat(planSheetRows(planned = null, loggedSets = listOf(logged(0)), nextIndex = 0)).isEmpty()
    }

    @Test
    fun aWarmUp_takesNoPlace_andTheWorkKeepsTheNoticeNumber() {
        // N112, N400: the sheet's numbers are the working sets' places, not the rows' positions, so a ramp
        // does not shift them — the first working set is 1, the same number the line above the fields states.
        val ramped = TemplateExercise(
            id = "te1",
            templateId = "t1",
            exerciseId = "back-squat",
            position = 0,
            exerciseName = "Back Squat",
            primaryMuscle = null,
            equipment = null,
            sets = listOf(
                plannedSet(0, role = SetType.WARMUP, weightGrams = 40_000L),
                plannedSet(1),
                plannedSet(2),
            ),
        )

        val rows = planSheetRows(planned = ramped, loggedSets = emptyList(), nextIndex = 0)

        assertThat(rows.map { it.place }).containsExactlyElementsIn(listOf<Int?>(null, 1, 2)).inOrder()
        assertThat(rows.map { it.position }).containsExactly(1, 2, 3).inOrder()
    }

    @Test
    fun aSheetOpenedMidPlan_namesThePlaceTheLineWould() {
        // The numbers are counted from the top of the plan, not from the sheet's first row: a sheet opened on
        // the third set says "3", not "1".
        val rows = planSheetRows(planned = plan, loggedSets = listOf(logged(0), logged(1)), nextIndex = 2)

        assertThat(rows.map { it.place }).containsExactly(3, 4, 5).inOrder()
    }

    @Test
    fun aClusterOverAnAssistedAnchor_keepsTheWholeLoad() {
        // B153, N15: a cluster repeats its anchor exactly, and the whole load can be the machine's help — the
        // sheet's target carries both halves, so the row can state "-20 kg" rather than a 0 kg beside it.
        val assisted = TemplateExercise(
            id = "te1",
            templateId = "t1",
            exerciseId = "assisted-pull-up",
            position = 0,
            exerciseName = "Assisted Pull-up",
            primaryMuscle = null,
            equipment = null,
            sets = listOf(
                plannedSet(0, weightGrams = 0L, assistanceGrams = 20_000L),
                plannedSet(1, role = SetType.CLUSTER, weightGrams = null),
            ),
        )
        val performed = listOf(
            SetRow(id = "s0", number = 1, reps = 8, weightGrams = 0, assistanceGrams = 20_000),
        )

        val rows = planSheetRows(planned = assisted, loggedSets = performed, nextIndex = 1)

        assertThat(rows.single().target.weightGrams).isEqualTo(0L)
        assertThat(rows.single().target.assistanceGrams).isEqualTo(20_000L)
    }
}
