package com.example.androidapp.domain.model

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * What today's soreness and an exercise's own rating do to its next step (ROADMAP N377).
 *
 * The gate is **per exercise and per session**, from the lifter's own records: the day's sore-muscle list
 * and the joint-pain rating on the session exercise. It does not measure recovery — nothing this app records
 * does (N22) — it honours a fact the lifter stated, for the one lift it names, and only for the decision it
 * can answer.
 *
 * **Joint pain holds the step and the offer.** A joint at [JOINT_PAIN_HOLD_LEVEL] or worse stops the auto
 * progression step (reps, load or a hold's seconds) and the earned-set offer; a joint at
 * [JOINT_PAIN_SEVERE_LEVEL] also asks the finish for the deload/replace decision. Pain is the one signal
 * that can stop a prescription, because a heavier bar on a painful joint is the direction the plan should
 * not take.
 *
 * **Soreness holds only the offer.** A sore primary muscle at [PRIMARY_SORE_HOLD_LEVEL] or worse, or a sore
 * secondary muscle at [SECONDARY_SORE_HOLD_LEVEL] or worse, withholds the extra-set suggestion and never the
 * step: the set already earned its step by meeting the plan, and soreness is what argues against more volume.
 * A sore muscle the lift does not train is not its business, and a record older than [SORE_STALE_DAYS] is not
 * today's.
 *
 * **The levels replaced four cut points on a 1–10 scale (N381).** A lifter could not say whether a knee was a
 * 3 or a 4, so the old boundary was the code's rather than theirs; a word is a line the lifter can hold. Pain
 * holds from *medium* — the level the old 4 sat in — and owes the finish its deload question at *very high*,
 * not the *high* the old 7 sat in: asking every *high* would make the question noise. Soreness keeps the
 * asymmetry the numbers drew — the muscle the lift trains argues against more volume sooner than one it only
 * assists — and keeping it is why the primary boundary sits a level below the old numbers. A 5 and a 6 both
 * mapped into *high*, so a faithful map would have given both muscles one line and lost the asymmetry the
 * numbers had; primary at *medium* and secondary at *high* are the two lines that keep it. Each boundary is
 * a named constant rather than arithmetic on a level, so a later re-tune is one edit.
 *
 * **Muscle feel is not an input at all.** The rating is *how thoroughly the muscle was worked* (low = barely,
 * very high = fully), not how recovered it is, so it cannot say whether another set is safe or a step is
 * earned. It stays recorded and charted.
 *
 * Precedence is pain, then a sore primary, then a sore secondary: the line the finish states, and the one
 * the plan card reads, are the same first reason.
 */
sealed interface RecoveryHold {

    /** True when this hold stops the auto target step, not only the earned-set offer. */
    val holdsStep: Boolean

    /** Joint pain on the exercise, which stops both the step and the offer. */
    data class Joint(val pain: JointPain) : RecoveryHold {
        override val holdsStep: Boolean get() = true
    }

    /**
     * A sore muscle the exercise trains, which stops only the offer.
     *
     * [primary] is the muscle the movement is filed under rather than one it assists, which is why the two
     * have different thresholds.
     */
    data class Sore(val muscle: MuscleGroup, val severity: Level, val primary: Boolean) : RecoveryHold {
        override val holdsStep: Boolean get() = false
    }
}

/** The gate's answer for one exercise and one session, and the reason it would state. */
data class RecoveryVerdict(
    /** The first hold in precedence order, or null when nothing holds. */
    val hold: RecoveryHold? = null,
    /** The worst joint at or above [JOINT_PAIN_SEVERE_LEVEL], which owes the finish a decision. */
    val severeJoint: JointPain? = null,
) {
    /** True when the auto target step must not be written. */
    val holdsStep: Boolean get() = hold?.holdsStep == true

    /** True when the earned-set offer must not be made. */
    val holdsAdd: Boolean get() = hold != null

    /** True when nothing holds — the state that writes and offers exactly as before. */
    val isClear: Boolean get() = hold == null
}

/** The first joint level that holds a step and an offer (N377, N381). */
val JOINT_PAIN_HOLD_LEVEL: Level = Level.MEDIUM

/**
 * The joint level that also owes the finish a deload/replace decision (N377, N381).
 *
 * *Very high* rather than *high*: the old cut was 7 of 10, which maps into high, and asking a lifter to
 * deload on every "high" would make the question noise. The card's own words say what happened.
 */
val JOINT_PAIN_SEVERE_LEVEL: Level = Level.VERY_HIGH

/** The first level on a **primary** muscle that holds the offer (N377, N381). */
val PRIMARY_SORE_HOLD_LEVEL: Level = Level.MEDIUM

/** The first level on a **secondary** muscle that holds the offer (N377, N381). */
val SECONDARY_SORE_HOLD_LEVEL: Level = Level.HIGH

/** How old a daily soreness record may be and still speak for a session (N377). */
const val SORE_STALE_DAYS = 3L

/**
 * The gate's verdict for one exercise and one session (ROADMAP N377).
 *
 * [soreMuscles] is the day's record as it stands at the session's start — the caller has already applied
 * [sorenessSpeaksFor] and mapped it through [primaryMuscle] and [secondaryMuscles].
 *
 * The joints are the exercise's own rating, so no joint is mapped to a movement: the lifter put the level on
 * this lift, and the gate reads it there.
 */
fun recoveryVerdict(
    primaryMuscle: MuscleGroup?,
    secondaryMuscles: List<MuscleGroup>,
    soreMuscles: List<SoreMuscle>,
    joints: List<JointPain>,
): RecoveryVerdict {
    val worstJoint = joints
        .filter { it.severity.isAtLeast(JOINT_PAIN_HOLD_LEVEL) }
        .maxByOrNull { it.severity.rank }
    val sorePrimary = primaryMuscle?.let { primary ->
        soreMuscles
            .filter { it.muscle == primary && it.severity.isAtLeast(PRIMARY_SORE_HOLD_LEVEL) }
            .maxByOrNull { it.severity.rank }
    }
    val soreSecondary = soreMuscles
        .filter { it.muscle in secondaryMuscles && it.muscle != primaryMuscle }
        .filter { it.severity.isAtLeast(SECONDARY_SORE_HOLD_LEVEL) }
        .maxByOrNull { it.severity.rank }
    return when {
        worstJoint != null -> RecoveryVerdict(
            hold = RecoveryHold.Joint(worstJoint),
            severeJoint = worstJoint.takeIf { it.severity.isAtLeast(JOINT_PAIN_SEVERE_LEVEL) },
        )

        sorePrimary != null && primaryMuscle != null ->
            RecoveryVerdict(hold = RecoveryHold.Sore(primaryMuscle, sorePrimary.severity, primary = true))

        soreSecondary != null ->
            RecoveryVerdict(
                hold = RecoveryHold.Sore(soreSecondary.muscle, soreSecondary.severity, false),
            )

        else -> RecoveryVerdict()
    }
}

/**
 * True when a daily record can still speak for a session starting at [sessionStart] (N377).
 *
 * Soreness is a fact about a day, not a stored recovery score: a record made after the session began is not
 * the readiness it was trained under, and one more than [SORE_STALE_DAYS] earlier is last week's. The callers
 * only see the day, so the rule is a day distance in the session's own zone — the same local-day rule the
 * measurements use (N25, N32).
 */
fun sorenessSpeaksFor(
    recordAt: Instant,
    sessionStart: Instant,
    zone: ZoneId,
): Boolean {
    if (recordAt.isAfter(sessionStart)) return false
    val days = ChronoUnit.DAYS.between(recordAt.localDay(zone), sessionStart.localDay(zone))
    return days in 0..SORE_STALE_DAYS
}
