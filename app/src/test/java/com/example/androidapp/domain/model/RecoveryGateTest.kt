package com.example.androidapp.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

/**
 * The recovery gate N377 settled: what a sore muscle and a painful joint do to a step and to the offer.
 *
 * The two directions are deliberately different — pain stops the prescription, soreness only stops more
 * volume — and muscle feel is not a signal at all, which the function's signature states by not taking it.
 * These cases pin the thresholds, the precedence and the one day rule.
 *
 * The thresholds are **levels** since N381, so each case names the level that crosses the line and the one
 * below it: pain holds from *medium*, soreness holds a primary muscle from *medium* and an assisting one
 * from *high*, and only *very high* pain owes the finish the deload question.
 */
class RecoveryGateTest {

    private val quads = MuscleGroup.QUADS
    private val glutes = MuscleGroup.GLUTES

    private fun verdict(
        sore: List<SoreMuscle> = emptyList(),
        joints: List<JointPain> = emptyList(),
        primary: MuscleGroup? = quads,
        secondary: List<MuscleGroup> = listOf(glutes),
    ): RecoveryVerdict = recoveryVerdict(
        primaryMuscle = primary,
        secondaryMuscles = secondary,
        soreMuscles = sore,
        joints = joints,
    )

    private fun pain(level: Level, joint: Joint = Joint.KNEE, side: Side = Side.RIGHT) =
        JointPain(joint, side, level)

    @Test
    fun nothingRecorded_isClear() {
        val result = verdict()

        assertThat(result.isClear).isTrue()
        assertThat(result.holdsStep).isFalse()
        assertThat(result.holdsAdd).isFalse()
        assertThat(result.severeJoint).isNull()
    }

    @Test
    fun jointPainAtLow_isStillClear() {
        assertThat(verdict(joints = listOf(pain(Level.LOW))).isClear).isTrue()
    }

    @Test
    fun jointPainAtMedium_holdsTheStepAndTheOffer() {
        val result = verdict(joints = listOf(pain(Level.MEDIUM)))

        assertThat(result.holdsStep).isTrue()
        assertThat(result.holdsAdd).isTrue()
        assertThat(result.severeJoint).isNull()
        val hold = result.hold
        assertThat(hold).isInstanceOf(RecoveryHold.Joint::class.java)
        assertThat((hold as RecoveryHold.Joint).pain.severity).isEqualTo(Level.MEDIUM)
    }

    @Test
    fun theWorstJointIsTheReason() {
        val result = verdict(
            joints = listOf(
                pain(Level.MEDIUM, Joint.SHOULDER, Side.LEFT),
                pain(Level.HIGH, Joint.KNEE, Side.RIGHT),
            ),
        )

        assertThat((result.hold as RecoveryHold.Joint).pain.joint).isEqualTo(Joint.KNEE)
        assertThat(result.hold?.let { (it as RecoveryHold.Joint).pain.severity })
            .isEqualTo(Level.HIGH)
    }

    @Test
    fun jointPainAtVeryHigh_isAlsoSevere() {
        val result = verdict(joints = listOf(pain(Level.HIGH), pain(Level.VERY_HIGH)))

        assertThat(result.holdsStep).isTrue()
        assertThat(result.severeJoint?.severity).isEqualTo(Level.VERY_HIGH)
        assertThat((result.hold as RecoveryHold.Joint).pain.severity).isEqualTo(Level.VERY_HIGH)
    }

    @Test
    fun jointPainAtHigh_isHeldButNotSevere() {
        // The old deload line was 7 of 10, which maps into *high*: asking the question at every high
        // would make it noise, so severity starts one level up (N381).
        val result = verdict(joints = listOf(pain(Level.HIGH)))

        assertThat(result.holdsStep).isTrue()
        assertThat(result.severeJoint).isNull()
    }

    @Test
    fun painOutranksSoreness_asTheReason() {
        val result = verdict(
            joints = listOf(pain(Level.MEDIUM)),
            sore = listOf(SoreMuscle(quads, Level.VERY_HIGH)),
        )

        assertThat(result.hold).isInstanceOf(RecoveryHold.Joint::class.java)
    }

    @Test
    fun aSorePrimaryMuscleAtLow_isClear() {
        assertThat(verdict(sore = listOf(SoreMuscle(quads, Level.LOW))).isClear).isTrue()
    }

    @Test
    fun aSorePrimaryMuscleAtMedium_holdsTheOfferOnly() {
        val result = verdict(sore = listOf(SoreMuscle(quads, Level.MEDIUM)))

        assertThat(result.holdsStep).isFalse()
        assertThat(result.holdsAdd).isTrue()
        val hold = result.hold as RecoveryHold.Sore
        assertThat(hold.primary).isTrue()
        assertThat(hold.muscle).isEqualTo(quads)
        assertThat(hold.severity).isEqualTo(Level.MEDIUM)
    }

    @Test
    fun aSoreSecondaryMuscleAtMedium_isClear() {
        assertThat(verdict(sore = listOf(SoreMuscle(glutes, Level.MEDIUM))).isClear).isTrue()
    }

    @Test
    fun aSoreSecondaryMuscleAtHigh_holdsTheOfferOnly() {
        val result = verdict(sore = listOf(SoreMuscle(glutes, Level.HIGH)))

        assertThat(result.holdsStep).isFalse()
        assertThat(result.holdsAdd).isTrue()
        val hold = result.hold as RecoveryHold.Sore
        assertThat(hold.primary).isFalse()
        assertThat(hold.muscle).isEqualTo(glutes)
    }

    @Test
    fun aSoreMuscleTheExerciseDoesNotTrain_isIgnored() {
        assertThat(
            verdict(sore = listOf(SoreMuscle(MuscleGroup.CALVES, Level.VERY_HIGH))).isClear,
        ).isTrue()
    }

    @Test
    fun aMuscleBothPrimaryAndSecondary_readsAsPrimary() {
        val result = verdict(
            primary = quads,
            secondary = listOf(quads),
            sore = listOf(SoreMuscle(quads, Level.MEDIUM)),
        )

        val hold = result.hold as RecoveryHold.Sore
        assertThat(hold.primary).isTrue()
        assertThat(result.holdsAdd).isTrue()
    }

    @Test
    fun anUnstatedPrimary_stillReadsTheSecondaryRule() {
        val result = verdict(primary = null, sore = listOf(SoreMuscle(glutes, Level.HIGH)))

        assertThat(result.holdsAdd).isTrue()
        assertThat((result.hold as RecoveryHold.Sore).primary).isFalse()
    }

    @Test
    fun theSorestPrimaryIsTheReason() {
        val result = verdict(
            primary = quads,
            secondary = listOf(quads, glutes),
            sore = listOf(SoreMuscle(glutes, Level.VERY_HIGH), SoreMuscle(quads, Level.HIGH)),
        )

        val hold = result.hold as RecoveryHold.Sore
        assertThat(hold.primary).isTrue()
        assertThat(hold.severity).isEqualTo(Level.HIGH)
    }

    @Test
    fun aRecordFromTheSameDaySpeaks() {
        val start = Instant.parse("2026-10-05T18:00:00Z")

        assertThat(sorenessSpeaksFor(Instant.parse("2026-10-05T06:00:00Z"), start, ZoneOffset.UTC))
            .isTrue()
    }

    @Test
    fun aRecordThreeDaysOldStillSpeaks_andFourDoesNot() {
        val start = Instant.parse("2026-10-05T18:00:00Z")
        val three = Instant.parse("2026-10-02T18:00:00Z")
        val four = Instant.parse("2026-10-01T18:00:00Z")

        assertThat(sorenessSpeaksFor(three, start, ZoneOffset.UTC)).isTrue()
        assertThat(sorenessSpeaksFor(four, start, ZoneOffset.UTC)).isFalse()
    }

    @Test
    fun aRecordMadeAfterTheSessionStarted_doesNotSpeakForIt() {
        val start = Instant.parse("2026-10-05T06:00:00Z")
        val later = Instant.parse("2026-10-05T18:00:00Z")

        assertThat(sorenessSpeaksFor(later, start, ZoneOffset.UTC)).isFalse()
    }

    @Test
    fun theDayIsTheSessionsOwn() {
        // 16:00 UTC on the 1st is already the 2nd in Tokyo, so a Tokyo session three local days later
        // still hears the record while a UTC reading calls it four days old.
        val tokyo = ZoneOffset.ofHours(9)
        val start = Instant.parse("2026-10-05T00:30:00Z")
        val record = Instant.parse("2026-10-01T16:00:00Z")

        assertThat(sorenessSpeaksFor(record, start, ZoneOffset.UTC)).isFalse()
        assertThat(sorenessSpeaksFor(record, start, tokyo)).isTrue()
    }
}
