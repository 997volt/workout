package com.example.androidapp.domain.model

import com.example.androidapp.domain.Load
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The run a pending set belongs to, stated whole before its first rung (ROADMAP N401).
 *
 * What matters is that the ladder is the **remaining** run from the pending set down — a preview that
 * re-listed the rungs already written would be a second, wrong count — and that a run whose anchor has not
 * been lifted states no numbers at all, because the plan's own target for an anchor nobody has logged is a
 * number the app would have to withdraw.
 */
class RungPreviewTest {

    private fun set(
        index: Int,
        role: SetType = SetType.NORMAL,
        weightGrams: Long? = 100_000L,
        assistanceGrams: Long? = null,
        dropValueGrams: Long? = null,
    ) = TemplateSet(
        id = "ts$index",
        templateExerciseId = "te1",
        setIndex = index,
        role = role,
        targetWeightGrams = weightGrams,
        targetAssistanceGrams = assistanceGrams,
        dropValueGrams = dropValueGrams,
    )

    /** Three working sets, then two drops of 20 kg off the last of them. */
    private val drops = listOf(
        set(0),
        set(1),
        set(2),
        set(3, role = SetType.DROP, weightGrams = null, dropValueGrams = 20_000L),
        set(4, role = SetType.DROP, weightGrams = null),
    )

    private val anchor = Load(100_000L, 0L)

    @Test
    fun theFirstRung_statesTheWholeLadder() {
        val preview = drops.rungPreviewAt(3, anchor)!!

        assertThat(preview.role).isEqualTo(SetType.DROP)
        assertThat(preview.loads).containsExactly(Load(80_000L, 0L), Load(60_000L, 0L)).inOrder()
        assertThat(preview.anchor).isEqualTo(anchor)
    }

    @Test
    fun aLaterRung_statesWhatIsLeftOfTheLadder() {
        // The run is read from the pending set down: a preview that named the rungs already written would
        // state a count the lifter has already done.
        val preview = drops.rungPreviewAt(4, anchor)!!

        assertThat(preview.loads).containsExactly(Load(60_000L, 0L))
    }

    @Test
    fun aSetThatIsNotARung_hasNoRun() {
        assertThat(drops.rungPreviewAt(2, anchor)).isNull()
    }

    @Test
    fun withoutTheAnchorsBar_theLadderStatesNoNumber() {
        val preview = drops.rungPreviewAt(3, anchorLoad = null)!!

        assertThat(preview.loads).containsExactlyElementsIn(listOf(null, null)).inOrder()
        assertThat(preview.anchor).isNull()
    }

    @Test
    fun aClusterRepeatsTheAnchorsLoad() {
        val cluster = listOf(
            set(0),
            set(1, role = SetType.CLUSTER, weightGrams = null, dropValueGrams = 20_000L),
            set(2, role = SetType.CLUSTER, weightGrams = null),
        )

        val preview = cluster.rungPreviewAt(1, anchor)!!

        assertThat(preview.role).isEqualTo(SetType.CLUSTER)
        assertThat(preview.loads).containsExactly(anchor, anchor).inOrder()
    }

    @Test
    fun theRunAfterAnAnchor_isStatedBeforeItsFirstRung() {
        // N407: the anchor is the last moment to decide for the run, so the preview is read from the set
        // above its first rung too. Nothing has been lifted above it yet, so no load is stated (N401).
        val preview = drops.rungPreviewAfter(2)!!

        assertThat(preview.role).isEqualTo(SetType.DROP)
        assertThat(preview.loads).containsExactlyElementsIn(listOf(null, null)).inOrder()
        assertThat(preview.anchor).isNull()
    }

    @Test
    fun aSetThatAnchorsNoRun_hasNoRunAfterIt() {
        // The reading is the run's own rule: an ordinary set with no rung below it, a rung inside a run,
        // and a warm-up above a drop — which cannot anchor it (N79) — all state nothing after them.
        assertThat(drops.rungPreviewAfter(1)).isNull()
        assertThat(drops.rungPreviewAfter(3)).isNull()
        val rampThenDrop = listOf(
            set(0, role = SetType.WARMUP),
            set(1, role = SetType.DROP, weightGrams = null, dropValueGrams = 20_000L),
        )
        assertThat(rampThenDrop.rungPreviewAfter(0)).isNull()
    }
}
