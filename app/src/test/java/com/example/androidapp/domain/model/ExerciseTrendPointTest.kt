package com.example.androidapp.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

/**
 * The per-exercise series maths (ROADMAP N17).
 *
 * All of it lives here rather than in SQL, because "the heaviest working set" and "a
 * one-rep-max estimate" are decisions, not aggregations — and the two that matter most
 * are the ones a chart would get quietly wrong: a warm-up becoming the heaviest set, and
 * an assisted set being plotted as a load.
 */
class ExerciseTrendPointTest {

    @Test
    fun aWarmUp_isNotTheHeaviestSet() {
        // The reason N14's roles had to exist before this screen could: 60 kg for eight
        // as a warm-up must not read as the session's top set.
        val points = rows(
            row(weight = 60_000L, reps = 8, type = SetType.WARMUP),
            row(weight = 100_000L, reps = 5, type = SetType.NORMAL),
        ).toExerciseTrendPoints()

        assertEquals(100_000L, points.single().heaviestSetGrams)
        assertEquals("a warm-up is not volume either", 500_000L, points.single().volumeGrams)
        assertEquals(5, points.single().totalReps)
    }

    @Test
    fun aDropSet_countsAsAWorkingSet() {
        // Drop and failure sets are work: only the warm-up is excluded.
        val points = rows(
            row(weight = 100_000L, reps = 5),
            row(weight = 60_000L, reps = 12, type = SetType.DROP),
            row(weight = 80_000L, reps = 3, type = SetType.FAILURE),
        ).toExerciseTrendPoints()

        assertEquals(100_000L, points.single().heaviestSetGrams)
        assertEquals(20, points.single().totalReps)
        assertEquals(500_000L + 720_000L + 240_000L, points.single().volumeGrams)
    }

    @Test
    fun aFailedAttempt_isNotWork_andDoesNotBecomeTheHeaviestSet() {
        // N329: a 140 kg attempt with no rep is a fact in the history, not the day's top set or its 1RM.
        val points = rows(
            row(weight = 137_500L, reps = 1),
            row(weight = 140_000L, reps = 0, type = SetType.FAILED_ATTEMPT),
        ).toExerciseTrendPoints()

        assertEquals(137_500L, points.single().heaviestSetGrams)
        assertEquals(137_500L, points.single().estimatedOneRepMaxGrams)
        assertEquals(137_500L, points.single().volumeGrams)
        assertEquals(1, points.single().totalReps)
    }

    @Test
    fun aClusterSet_countsAsAWorkingSetToo() {
        // B69: N79 added the second rung role and the exclusion is `!= WARMUP`, so a cluster counts —
        // but only the drop was asserted, which would leave a change to role-by-role filtering green.
        val points = rows(
            row(weight = 100_000L, reps = 5),
            row(weight = 100_000L, reps = 4, type = SetType.CLUSTER),
        ).toExerciseTrendPoints()

        assertEquals(9, points.single().totalReps)
        assertEquals(500_000L + 400_000L, points.single().volumeGrams)
    }

    @Test
    fun aPartialSet_countsAsAWorkingSetToo() {
        // The partials after a working set are extra reps at its load, so volume and reps count them;
        // the progression rule is the one that does not (N79, N237).
        val points = rows(
            row(weight = 100_000L, reps = 5),
            row(weight = 100_000L, reps = 3, type = SetType.PARTIAL),
        ).toExerciseTrendPoints()

        assertEquals(8, points.single().totalReps)
        assertEquals(800_000L, points.single().volumeGrams)
    }

    @Test
    fun aBodyweightSet_isTheLoadItWasPerformedAt() {
        // B256: the trend's volume, heaviest set and estimate all read `loadGrams` now (N219). None of them
        // was ever exercised with a bodyweight row, so a regression to the added weight alone was invisible.
        val points = rows(
            row(weight = 20_000L, reps = 5, bodyweight = 75_000L),
            row(weight = 0L, reps = 8, bodyweight = 75_000L),
        ).toExerciseTrendPoints()

        assertEquals("95 kg × 5 is the heaviest", 95_000L, points.single().heaviestSetGrams)
        assertEquals(5 * 95_000L + 8 * 75_000L, points.single().volumeGrams)
        assertEquals(13, points.single().totalReps)
    }

    @Test
    fun anAssistedBodyweightSet_floorsItsLoadAtZero() {
        // A band taking more than the lifter weighs is still a set: the trend must not plot a negative.
        val points = rows(
            row(weight = 0L, reps = 8, bodyweight = 20_000L, assistance = 50_000L),
        ).toExerciseTrendPoints()

        assertEquals(0L, points.single().volumeGrams)
        assertNull(points.single().heaviestSetGrams)
    }

    @Test
    fun aLoadBelowTheRoundingStep_estimatesAtLeastItself() {
        // B291: the rounding could take a sub-step load to zero, and the chart drew an estimate of 0 kg for
        // a set that was actually lifted.
        assertThat(estimatedOneRepMax(100L, 3)).isEqualTo(100L)
    }

    @Test
    fun epley_estimatesFromTheHeaviestSet() {
        // 100 kg for 5: 100 × (1 + 5/30) = 116.67 kg, rounded to the nearest half.
        val points = rows(row(weight = 100_000L, reps = 5)).toExerciseTrendPoints()

        assertEquals(116_500L, points.single().estimatedOneRepMaxGrams)
    }

    @Test
    fun aSingleRep_isItsOwnMaximum() {
        assertEquals(140_000L, estimatedOneRepMax(140_000L, reps = 1))
    }

    @Test
    fun anEstimateFromTooManyReps_isNull_ratherThanConfident() {
        // Epley extrapolates a max from a set that was nowhere near one; past twelve
        // reps that is a guess, and the chart shows a gap instead of a number.
        assertNull(estimatedOneRepMax(100_000L, reps = 13))
        assertNull(estimatedOneRepMax(100_000L, reps = 0))
        assertNull(estimatedOneRepMax(0L, reps = 5))
    }

    @Test
    fun assistance_isTheLeastHelpOfTheSession_notTheMost() {
        // On an assisted machine the hardest set is the one with the least help, and
        // that is the number progress moves (N17's direction decision).
        val points = rows(
            row(weight = 0L, reps = 8, assistance = 20_000L),
            row(weight = 0L, reps = 6, assistance = 12_500L),
        ).toExerciseTrendPoints()

        assertEquals(12_500L, points.single().leastAssistanceGrams)
    }

    @Test
    fun anAssistedSet_addsNoLoadAndNoVolume() {
        // Assistance is not negative tonnage (N15), and a set the machine lifted is not
        // a set *you* loaded — so it does not become the heaviest set either.
        val points = rows(
            row(weight = 0L, reps = 8, assistance = 20_000L),
            row(weight = 0L, reps = 6, assistance = 12_500L),
        ).toExerciseTrendPoints()

        assertEquals(0L, points.single().volumeGrams)
        assertEquals(14, points.single().totalReps)
        assertNull(
            "0 kg is bodyweight or assistance, not a load to plot",
            points.single().heaviestSetGrams,
        )
        assertNull(points.single().estimatedOneRepMaxGrams)
    }

    @Test
    fun theRatingAverages_arePerSession_andRpeComesBackInPoints() {
        // 19 and 16 halves are 9.5 and 8.0, so the session's average is 8.75 — not 8.75
        // halves, and not 17.5. The ratings read as their level's rank (N381): very high is 3,
        // medium is 1.
        val points = rows(
            row(weight = 100_000L, reps = 5, rpeHalves = 19),
            row(weight = 100_000L, reps = 5, rpeHalves = 16),
            muscleFeel = Level.VERY_HIGH,
            jointPain = Level.MEDIUM,
        ).toExerciseTrendPoints()

        assertEquals(8.75, points.single().averageRpe!!, 0.0001)
        assertEquals(3.0, points.single().averageMuscleFeel!!, 0.0001)
        assertEquals(1.0, points.single().averageJointPain!!, 0.0001)
    }

    @Test
    fun theJointPainPoint_isTheWorstJointTheQueryReported() {
        // ROADMAP N63: the SQL resolves one exercise's live joint rows to the **worst** of them and
        // keeps the `jointPainRank` alias, so the series is that level's rank (N381) — a left knee very
        // high beside a right knee low is very high, not the mean of the two. The SQL itself is covered
        // by `TrendsDaoTest` on a device.
        val points = rows(
            row(weight = 100_000L, reps = 5),
            jointPain = Level.VERY_HIGH,
        ).toExerciseTrendPoints()

        assertEquals(3.0, points.single().averageJointPain!!, 0.0001)
    }

    @Test
    fun aFamilysRatings_areAveragedOncePerExercise_notOncePerSet() {
        // ROADMAP N97, B97: a head feeds two movements of one family into one session, and each states its
        // own rating while the DAO repeats it on that movement's every set row. The family's value is the two
        // exercises' average — very high (3) and medium (1) is 2 — not the first row's 3, and not weighted by
        // set count, which would have made it 2.33.
        val points = rows(
            row(
                exercise = "bench",
                weight = 100_000L,
                reps = 5,
                muscleFeel = Level.VERY_HIGH,
                jointPain = Level.LOW,
            ),
            row(
                exercise = "bench",
                weight = 100_000L,
                reps = 5,
                muscleFeel = Level.VERY_HIGH,
                jointPain = Level.LOW,
            ),
            row(
                exercise = "speed",
                weight = 60_000L,
                reps = 5,
                muscleFeel = Level.MEDIUM,
                jointPain = Level.HIGH,
            ),
        ).toExerciseTrendPoints()

        assertEquals(2.0, points.single().averageMuscleFeel!!, 0.0001)
        assertEquals(1.0, points.single().averageJointPain!!, 0.0001)
    }

    @Test
    fun anUnratedExercisesRating_doesNotHideTheOneTheFamilyStated() {
        // The same bug's other half: `first()` answered null when the row that happened to sort first had no
        // rating, even though another movement of the family had recorded one.
        val points = rows(
            row(exercise = "speed", weight = 60_000L, reps = 5),
            row(
                exercise = "bench",
                weight = 100_000L,
                reps = 5,
                muscleFeel = Level.VERY_HIGH,
                jointPain = Level.LOW,
            ),
        ).toExerciseTrendPoints()

        assertEquals(3.0, points.single().averageMuscleFeel!!, 0.0001)
        assertEquals(0.0, points.single().averageJointPain!!, 0.0001)
    }

    @Test
    fun sessions_comeBackOldestFirst() {
        // The chart draws left to right, so the order is part of the contract.
        val points = rows(
            row(session = "new", startedAt = 2_000L, weight = 100_000L, reps = 5),
            row(session = "old", startedAt = 1_000L, weight = 90_000L, reps = 5),
        ).toExerciseTrendPoints()

        assertEquals(
            listOf(Instant.ofEpochMilli(1_000L), Instant.ofEpochMilli(2_000L)),
            points.map { it.startedAt },
        )
    }

    @Test
    fun aSessionThatLoggedNoSet_isAPointWithNothingToDraw_forTheLoadSeries() {
        // The exercise was recorded but no set was logged: it still contributes its
        // ratings, and the load series has a gap rather than a zero.
        val points = listOf(
            ExerciseTrendRow(
                sessionId = "s1",
                sessionExerciseId = "se-1",
                startedAt = Instant.ofEpochMilli(1_000L),
                muscleFeelRank = Level.HIGH.rank,
                jointPainRank = null,
                weightGrams = null,
                reps = null,
                rpeHalves = null,
                setType = null,
                assistanceGrams = null,
            ),
        ).toExerciseTrendPoints()

        val point = points.single()
        assertNull(point.heaviestSetGrams)
        assertEquals(0L, point.volumeGrams)
        assertEquals(2.0, point.averageMuscleFeel!!, 0.0001)
    }

    @Test
    fun onlyAssistance_saysLowerIsBetter() {
        assertEquals(false, ExerciseTrendMetric.ASSISTANCE.higherIsBetter)
        assertEquals(true, ExerciseTrendMetric.HEAVIEST_SET.higherIsBetter)
        assertEquals(true, ExerciseTrendMetric.VOLUME.higherIsBetter)
    }

    @Test
    fun aSitesScore_isThatSessionsWorst_whenAFamilyFeedsSeveralExercisesIn() {
        // ROADMAP N130, and the head case (N97): a family logs two exercises in one session, and the same
        // knee is rated in both. The site's reading is the worse of the two — the sore knee — rather than
        // an average that would report it as milder than either rating, or whichever row happened to
        // arrive first.
        val points = rows(
            row(exercise = "bench", weight = 100_000L, reps = 5),
            row(exercise = "incline", weight = 80_000L, reps = 5),
        ).toExerciseTrendPoints(
            jointPainBySite = mapOf(
                "bench" to mapOf(jointSiteKey(Joint.KNEE, Side.LEFT) to Level.HIGH.rank.toDouble()),
                "incline" to mapOf(jointSiteKey(Joint.KNEE, Side.LEFT) to Level.MEDIUM.rank.toDouble()),
            ),
        )

        assertEquals(2.0, points.single().jointPainAt(Joint.KNEE, Side.LEFT)!!, 0.0001)
    }

    @Test
    fun aSiteNobodyNamed_isNull_ratherThanTheOverallWorst() {
        // The distinction this whole id turns on: the session reported a right knee and nothing else, so
        // the left knee has no reading. Falling back to the overall worst — or to zero — would draw a
        // series for a joint nobody said anything about.
        val points = rows(
            row(weight = 100_000L, reps = 5),
            jointPain = Level.VERY_HIGH,
        ).toExerciseTrendPoints(
            jointPainBySite = mapOf(
                "exercise-1" to mapOf(
                    jointSiteKey(Joint.KNEE, Side.RIGHT) to Level.VERY_HIGH.rank.toDouble(),
                ),
            ),
        )

        assertEquals(3.0, points.single().jointPainAt(Joint.KNEE, Side.RIGHT)!!, 0.0001)
        assertNull("the left knee was never mentioned", points.single().jointPainAt(Joint.KNEE, Side.LEFT))
        assertEquals("and the overall figure is untouched", 3.0, points.single().averageJointPain!!, 0.0001)
    }

    private fun rows(
        vararg sets: SetRow,
        muscleFeel: Level? = null,
        jointPain: Level? = null,
    ): List<ExerciseTrendRow> = sets.map {
        ExerciseTrendRow(
            sessionId = it.session,
            sessionExerciseId = it.exercise,
            startedAt = Instant.ofEpochMilli(it.startedAt),
            muscleFeelRank = (it.muscleFeel ?: muscleFeel)?.rank,
            jointPainRank = (it.jointPain ?: jointPain)?.rank,
            weightGrams = it.weight,
            reps = it.reps,
            rpeHalves = it.rpeHalves,
            setType = it.type,
            assistanceGrams = it.assistance,
            bodyweightGrams = it.bodyweight,
        )
    }

    private fun row(
        session: String = "s1",
        startedAt: Long = 1_000L,
        weight: Long? = 100_000L,
        reps: Int? = 5,
        rpeHalves: Int? = null,
        type: SetType = SetType.NORMAL,
        assistance: Long? = null,
        /** The logged exercise this set belongs to (B97): one identity per exercise per session. */
        exercise: String = "exercise-1",
        muscleFeel: Level? = null,
        jointPain: Level? = null,
        bodyweight: Long? = null,
    ) = SetRow(
        session,
        startedAt,
        weight,
        reps,
        rpeHalves,
        type,
        assistance,
        exercise,
        muscleFeel,
        jointPain,
        bodyweight,
    )

    private data class SetRow(
        val session: String,
        val startedAt: Long,
        val weight: Long?,
        val reps: Int?,
        val rpeHalves: Int?,
        val type: SetType,
        val assistance: Long?,
        val exercise: String,
        val muscleFeel: Level?,
        val jointPain: Level?,
        val bodyweight: Long?,
    )
}
