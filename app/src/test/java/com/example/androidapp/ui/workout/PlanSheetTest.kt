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
 * own anchor's bar — or is absent where that anchor has not been lifted, because a projection would be a
 * claim to withdraw later. The header's *Next* line (N407) states that place with the plan's own number
 * instead, and is the one thin difference tested here.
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
    fun aRungWhoseAnchorIsNotLifted_statesNoWeight() {
        // The sheet may be opened before the anchor exists; the plan's target for it is a projection, and a
        // number the app would have to withdraw is worse than the shape.
        val rows = planSheetRows(planned = plan, loggedSets = listOf(logged(0), logged(1)), nextIndex = 2)

        assertThat(rows[1].role).isEqualTo(SetType.DROP)
        assertThat(rows[1].target.weightGrams).isNull()
        assertThat(rows[2].target.weightGrams).isNull()
    }

    @Test
    fun theNextRow_statesThePlansNumberBeforeTheAnchorIsLifted() {
        // N407: the header's Next line names the plan's next set, so a rung whose anchor is not lifted yet
        // states the plan's target for it — the number the plan editor prints — where the sheet says the
        // shape (the test above).
        val row = planNextRow(planned = plan, loggedSets = listOf(logged(0), logged(1)), nextIndex = 2)

        assertThat(row?.place).isEqualTo(4)
        assertThat(row?.role).isEqualTo(SetType.DROP)
        assertThat(row?.target?.weightGrams).isEqualTo(70_000L)
        assertThat(row?.target?.reps).isNull()
    }

    @Test
    fun theNextRowsLoad_comesFromTheLiftedBarWhenThereIsOne() {
        // N79: the bar in front of the lifter beats the plan's number the moment it exists. The first drop
        // is pending, so the next row is the second drop off the same lifted anchor (90 kg, 10 kg a rung).
        val row = planNextRow(
            planned = plan,
            loggedSets = listOf(logged(0), logged(1), logged(2, 90_000L)),
            nextIndex = 3,
        )

        assertThat(row?.role).isEqualTo(SetType.DROP)
        assertThat(row?.target?.weightGrams).isEqualTo(70_000L)
    }

    @Test
    fun theNextRow_namesTheShape_whereThePlanGivesItsAnchorNoLoad() {
        // N79: an anchor the plan gives no load has no number for the rung to take a value off — the line
        // names the role alone rather than printing a zero nobody planned.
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

        val row = planNextRow(planned = noLoad, loggedSets = emptyList(), nextIndex = 0)

        assertThat(row?.role).isEqualTo(SetType.DROP)
        assertThat(row?.target?.weightGrams).isNull()
    }

    @Test
    fun theLastPlace_hasNoNextRow() {
        val all = (0..4).map { logged(it) }

        assertThat(planNextRow(planned = plan, loggedSets = all, nextIndex = 5)).isNull()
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
