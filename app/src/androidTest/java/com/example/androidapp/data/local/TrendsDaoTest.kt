package com.example.androidapp.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.jointSiteKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The trend aggregates (ROADMAP N13).
 *
 * Two things here are load-bearing. `AVG` must skip what was not recorded — a
 * workout that rated only joint pain must not drag the muscle-feel average down — and
 * the join to `set_entries` must not multiply rows, or the RPE average silently
 * becomes a weighted one.
 */
@RunWith(AndroidJUnit4::class)
class TrendsDaoTest {

    private lateinit var database: WorkoutDatabase
    private lateinit var dao: TrendsDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WorkoutDatabase::class.java,
        ).build()
        dao = database.trendsDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun rpe_isAveragedPerWorkout_overItsRatedSets() = runTest {
        seedWorkout(sessionId = "s1", startedAt = 1_000L, rpes = listOf(12, 16))
        seedWorkout(sessionId = "s2", startedAt = 2_000L, rpes = listOf(18))

        val rows = dao.observeRpeTrend(limit = 10).first()

        // Newest first: this is the order the LIMIT wants, not the chart's.
        assertEquals(listOf("s2", "s1"), rows.map { it.sessionId })
        assertEquals(18.0, rows[0].averageRpe)
        assertEquals(14.0, rows[1].averageRpe)
    }

    @Test
    fun setsFromSeveralExercises_averageTogether_withoutBeingCountedTwice() = runTest {
        // One workout, two exercises, three rated sets. A single statement averaging
        // the sets *and* the session exercises would multiply the rows and weight the
        // RPE by how many exercises happen to be rated — which is why the two
        // aggregates are separate queries merged in the repository.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        exercise(sessionId, "se2")
        database.workoutDao().insertSet(set("set1", "se1", rpeHalves = 8))
        database.workoutDao().insertSet(set("set2", "se1", rpeHalves = 16))
        database.workoutDao().insertSet(set("set3", "se2", rpeHalves = 20))

        val row = dao.observeRpeTrend(limit = 10).first().single()

        assertEquals("(8 + 16 + 20) halves / 3", 14.666666666666666, row.averageRpe!!, 0.0001)
    }

    @Test
    fun aWarmUpsEffort_isLeftOutOfTheAverage() = runTest {
        // ROADMAP N67: a warm-up records no effort, so an average that counted one would read a ramp
        // as work. The write boundary and the importer both drop it, but a row can still carry one —
        // restored from an older file, or written before the rule existed — so the query ignores it.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        database.workoutDao().insertSet(
            set("warm", "se1", rpeHalves = 4, setType = SetType.WARMUP),
        )
        database.workoutDao().insertSet(set("work", "se1", rpeHalves = 16))

        val row = dao.observeRpeTrend(limit = 10).first().single()

        assertEquals("only the working set counts", 16.0, row.averageRpe!!, 0.0001)
    }

    @Test
    fun aWorkoutWithNothingRated_doesNotAppear() = runTest {
        seedWorkout(sessionId = "s1", startedAt = 1_000L, rpes = emptyList())
        seedWorkout(sessionId = "s2", startedAt = 2_000L, rpes = listOf(7))

        assertEquals(listOf("s2"), dao.observeRpeTrend(limit = 10).first().map { it.sessionId })
        assertEquals(
            "a workout with no ratings is a gap, not a row of nulls",
            emptyList<String>(),
            dao.observeFeelTrend(limit = 10).first().map { it.sessionId },
        )
    }

    @Test
    fun anUnfinishedOrDeletedWorkout_isNotATrend() = runTest {
        seedWorkout(sessionId = "open", startedAt = 3_000L, rpes = listOf(7), finishedAt = null)
        seedWorkout(sessionId = "gone", startedAt = 4_000L, rpes = listOf(7), deleted = true)
        seedWorkout(sessionId = "real", startedAt = 5_000L, rpes = listOf(7))

        assertEquals(listOf("real"), dao.observeRpeTrend(limit = 10).first().map { it.sessionId })
    }

    @Test
    fun everyLevel_isTheRankBothReadsReport() = runTest {
        // ROADMAP N387: the two SQL CASEs restate `Level.rank`, and the tests above only insert the levels
        // they happen to need. A level added to the enum would read as *no rating* — a NULL rank, an AVG
        // that skips it — rather than fail, so every constant is walked here and compared back to the enum.
        Level.entries.forEachIndexed { index, level ->
            val sessionId = "session-$index"
            database.workoutDao().insertSession(session(id = sessionId, startedAt = (index + 1) * 1_000L))
            exercise(sessionId, "feel-$index", feel = level)
            joint("feel-$index", Joint.KNEE, Side.LEFT, level, position = 0)
        }

        val joints = dao.observeJointPainByExercise().first().associateBy { it.sessionExerciseId }
        val feels = dao.observeFeelTrend(limit = 10).first().associateBy { it.sessionId }

        Level.entries.forEachIndexed { index, level ->
            assertEquals(
                "the joint read for $level",
                level.rank,
                joints.getValue("feel-$index").jointRank,
            )
            assertEquals(
                "the feel read for $level",
                level.rank.toDouble(),
                feels.getValue("session-$index").averageMuscleFeel,
            )
        }
    }

    @Test
    fun theFeelAverage_skipsWhatWasNotRecorded() = runTest {
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1", feel = Level.HIGH)
        exercise(sessionId, "se2", feel = Level.VERY_HIGH)
        joint("se2", Joint.KNEE, Side.LEFT, Level.MEDIUM, position = 0)

        val row = dao.observeFeelTrend(limit = 10).first().single()

        // The mean of the two levels' ranks (N381): high is 2 and very high is 3, so 2.5 — and the
        // average is over the values that exist, not over the two exercises.
        assertEquals(2.5, row.averageMuscleFeel)
        // Only one of the two recorded pain; averaging over both would halve it.
        assertEquals(Level.MEDIUM.rank.toDouble(), row.averageJointPain)
    }

    @Test
    fun aWorkoutThatRecordedOnlyPain_hasNoFeelAverage() = runTest {
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1", feel = null)
        joint("se1", Joint.KNEE, Side.LEFT, Level.MEDIUM, position = 0)

        val row = dao.observeFeelTrend(limit = 10).first().single()

        assertNull(row.averageMuscleFeel)
        assertEquals(Level.MEDIUM.rank.toDouble(), row.averageJointPain)
    }

    @Test
    fun theJointTrend_readsTheWorstJoint_notAnAverageOfSides() = runTest {
        // ROADMAP N63: "left knee 3, right knee 8" is one bad knee, and averaging the two sides
        // would report 5.5 for a knee that hurt 8.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        joint("se1", Joint.KNEE, Side.LEFT, Level.MEDIUM, position = 0)
        joint("se1", Joint.KNEE, Side.RIGHT, Level.VERY_HIGH, position = 1)

        val row = dao.observeFeelTrend(limit = 10).first().single()

        assertEquals(Level.VERY_HIGH.rank.toDouble(), row.averageJointPain)
        assertNull(row.averageMuscleFeel)
    }

    @Test
    fun aWorkoutThatRecordedOnlyJoints_stillAppears() = runTest {
        // The exercise's own columns are both null; the picked list is the only thing it recorded,
        // so the WHERE clause has to count it or the trend silently ignores the workout.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        joint("se1", Joint.SHOULDER, Side.LEFT, Level.HIGH, position = 0)

        val row = dao.observeFeelTrend(limit = 10).first().single()

        assertEquals(Level.HIGH.rank.toDouble(), row.averageJointPain)
    }

    @Test
    fun aSoftDeletedJoint_isNotTheWorst() = runTest {
        // A replaced list's old rows are hidden, not gone: reading them would resurrect a score the
        // lifter took off (N63's replace-on-save).
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        joint("se1", Joint.KNEE, Side.LEFT, Level.VERY_HIGH, position = 0, deleted = true)
        joint("se1", Joint.KNEE, Side.RIGHT, Level.MEDIUM, position = 1)

        assertEquals(
            Level.MEDIUM.rank.toDouble(),
            dao.observeFeelTrend(limit = 10).first().single().averageJointPain,
        )
    }

    @Test
    fun theExerciseTrendRow_readsTheWorstJoint() = runTest {
        // ROADMAP N63: the exercise's worst picked joint that session (N17).
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1", feel = Level.VERY_HIGH)
        joint("se1", Joint.KNEE, Side.LEFT, Level.MEDIUM, position = 0)
        joint("se1", Joint.ANKLE, Side.RIGHT, Level.HIGH, position = 1)

        val withJoints = dao.observeExerciseTrendRows(listOf("library-se1"), limit = 10).first()

        assertEquals(Level.HIGH.rank, withJoints.first().jointPainRank)
    }

    @Test
    fun eachJointSite_isItsOwnSeries_notOneAverageOfSides() = runTest {
        // ROADMAP N130: the read that gives joint pain back the dimension the average drops. This
        // workout's one number is 6 — the worst of the three — and the lifter never said 6 about either
        // knee. This read keeps left and right apart, so each series can be read on its own.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        joint("se1", Joint.KNEE, Side.LEFT, Level.HIGH, position = 0)
        joint("se1", Joint.KNEE, Side.RIGHT, Level.LOW, position = 1)
        joint("se1", Joint.NECK, Side.CENTRE, Level.MEDIUM, position = 2)

        // Keyed the way the repository keys it, so the test and the series cannot disagree about what
        // "one site" means.
        val rows = dao.observeJointPainBySite(limit = 10).first()
            .associateBy { jointSiteKey(Joint.valueOf(it.joint), Side.valueOf(it.side)) }

        assertEquals(Level.HIGH.rank, rows[jointSiteKey(Joint.KNEE, Side.LEFT)]?.jointRank)
        assertEquals(Level.LOW.rank, rows[jointSiteKey(Joint.KNEE, Side.RIGHT)]?.jointRank)
        assertEquals(Level.MEDIUM.rank, rows[jointSiteKey(Joint.NECK, Side.CENTRE)]?.jointRank)
    }

    @Test
    fun aSitesScore_isTheWorstAcrossTheSessionsExercises() = runTest {
        // The same rule N63 applies within one exercise, one level up: a knee that ached through two
        // movements is one sore knee. Averaging them would report the second movement as milder than
        // the pain the lifter actually recorded.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        exercise(sessionId, "se2")
        joint("se1", Joint.KNEE, Side.LEFT, Level.HIGH, position = 0)
        joint("se2", Joint.KNEE, Side.LEFT, Level.MEDIUM, position = 0)

        val row = dao.observeJointPainBySite(limit = 10).first().single()

        assertEquals(Level.HIGH.rank, row.jointRank)
    }

    @Test
    fun aSitesScore_perExercise_isThatExercisesWorst_ofIt() = runTest {
        // The per-lift read keeps the exercise rows apart, because N17's series is about one lift: the
        // knee that hurt during the squat says nothing about the knee during the bench press.
        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        exercise(sessionId, "se2")
        joint("se1", Joint.KNEE, Side.LEFT, Level.HIGH, position = 0)
        joint("se2", Joint.KNEE, Side.LEFT, Level.MEDIUM, position = 0)

        val rows = dao.observeJointPainByExercise().first().associateBy { it.sessionExerciseId }

        assertEquals(Level.HIGH.rank, rows["se1"]?.jointRank)
        assertEquals(Level.MEDIUM.rank, rows["se2"]?.jointRank)
    }

    @Test
    fun aHiddenOrUnfinishedSessionsJoints_areNotASeries() = runTest {
        // The same two filters every other trend applies: a replaced list is hidden rather than gone
        // (N63), and a session nobody finished is not history.
        val open = "open"
        database.workoutDao().insertSession(session(id = open, startedAt = 3_000L, finishedAt = null))
        exercise(open, "open-se")
        joint("open-se", Joint.KNEE, Side.LEFT, Level.VERY_HIGH, position = 0)

        val sessionId = "s1"
        database.workoutDao().insertSession(session(id = sessionId, startedAt = 1_000L))
        exercise(sessionId, "se1")
        joint("se1", Joint.KNEE, Side.LEFT, Level.VERY_HIGH, position = 0, deleted = true)
        joint("se1", Joint.ANKLE, Side.RIGHT, Level.LOW, position = 1)

        val rows = dao.observeJointPainBySite(limit = 10).first()

        assertEquals(
            listOf(jointSiteKey(Joint.ANKLE, Side.RIGHT)),
            rows.map { jointSiteKey(Joint.valueOf(it.joint), Side.valueOf(it.side)) },
        )
    }

    @Test
    fun theWindow_keepsTheNewestWorkouts() = runTest {
        (1..12).forEach { index ->
            seedWorkout(sessionId = "s$index", startedAt = index * 1_000L, rpes = listOf(7))
        }

        val rows = dao.observeRpeTrend(limit = 10).first()

        assertEquals(10, rows.size)
        assertEquals("newest first, so the limit keeps the recent ones", "s12", rows.first().sessionId)
        assertEquals("s3", rows.last().sessionId)
    }

    private suspend fun seedWorkout(
        sessionId: String,
        startedAt: Long,
        rpes: List<Int>,
        finishedAt: Long? = startedAt + 1,
        deleted: Boolean = false,
    ) {
        database.workoutDao().insertSession(
            session(id = sessionId, startedAt = startedAt, finishedAt = finishedAt, deleted = deleted),
        )
        if (rpes.isEmpty()) return
        exercise(sessionId, "$sessionId-se")
        rpes.forEachIndexed { index, rpeHalves ->
            database.workoutDao().insertSet(set("$sessionId-set$index", "$sessionId-se", rpeHalves = rpeHalves))
        }
    }

    private fun session(
        id: String,
        startedAt: Long,
        finishedAt: Long? = startedAt + 1,
        deleted: Boolean = false,
    ) = WorkoutSessionEntity(
        id = id,
        startedAt = startedAt,
        finishedAt = finishedAt,
        notes = null,
        restEndsAt = null,
        readinessNote = null,
        createdAt = startedAt,
        updatedAt = startedAt,
        deletedAt = if (deleted) startedAt else null,
    )

    private suspend fun exercise(
        sessionId: String,
        id: String,
        feel: Level? = null,
    ) {
        database.exerciseDao().insertAll(
            listOf(
                ExerciseEntity(
                    id = "library-$id",
                    name = "Back Squat",
                    primaryMuscle = MuscleGroup.QUADS,
                    secondaryMuscles = emptyList(),
                    equipment = Equipment.BARBELL,
                    movementPattern = MovementPattern.SQUAT,
                    createdAt = 0L,
                    updatedAt = 0L,
                    deletedAt = null,
                ),
            ),
        )
        database.workoutDao().insertSessionExercise(
            SessionExerciseEntity(
                id = id,
                sessionId = sessionId,
                exerciseId = "library-$id",
                position = 0,
                finishedAt = null,
                muscleFeel = feel,
                createdAt = 0L,
                updatedAt = 0L,
                deletedAt = null,
            ),
        )
    }

    /** One picked joint, as a save writes it (ROADMAP N63). */
    private suspend fun joint(
        sessionExerciseId: String,
        joint: Joint,
        side: Side,
        severity: Level,
        position: Int,
        deleted: Boolean = false,
    ) {
        database.sessionExerciseJointDao().insertAll(
            listOf(
                SessionExerciseJointEntity(
                    id = "joint-$sessionExerciseId-$position",
                    sessionExerciseId = sessionExerciseId,
                    joint = joint,
                    side = side,
                    severity = severity,
                    position = position,
                    createdAt = 0L,
                    updatedAt = 0L,
                    deletedAt = if (deleted) 1L else null,
                ),
            ),
        )
    }

    /** A set for the RPE average; the exercise it hangs off is created by the caller. */
    private fun set(
        id: String,
        sessionExerciseId: String,
        rpeHalves: Int?,
        setType: SetType = SetType.NORMAL,
    ) = SetEntryEntity(
        id = id,
        sessionExerciseId = sessionExerciseId,
        setIndex = 0,
        reps = 5,
        weightGrams = 100_000L,
        setType = setType,
        rpeHalves = rpeHalves,
        note = null,
        createdAt = 1_000L,
        updatedAt = 1_000L,
        deletedAt = null,
    )
}
