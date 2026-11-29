package com.example.androidapp.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.data.local.ExerciseEntity
import com.example.androidapp.data.local.SessionExerciseEntity
import com.example.androidapp.data.local.SessionExerciseJointEntity
import com.example.androidapp.data.local.SessionPlanSetEntity
import com.example.androidapp.data.local.SetEntryEntity
import com.example.androidapp.data.local.WorkoutDatabase
import com.example.androidapp.data.local.WorkoutSessionEntity
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.SetType
import com.example.androidapp.domain.model.Side
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

/**
 * The trends repository against a real database (ROADMAP B10).
 *
 * This is the only place RPE halves are divided back into the points a chart shows, and
 * nothing referenced it: the DAO test asserts the average *in halves* and the ViewModel
 * test is handed values that are already converted, so a wrong divisor would have
 * mislabelled every RPE chart in silence.
 */
@RunWith(AndroidJUnit4::class)
class RoomTrendsRepositoryTest {

    private lateinit var database: WorkoutDatabase
    private lateinit var repository: RoomTrendsRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WorkoutDatabase::class.java,
        ).build()
        repository = RoomTrendsRepository(database)
        runTest { database.exerciseDao().insertAll(listOf(exercise())) }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun thePrescription_isReadBySessionExercise() = runTest {
        // B471: the rule reads the plan the session started under, so the read has to come back
        // keyed by the session exercise and in the plan's own order.
        seedSession("s1", startedAt = 1_000L, rpeHalves = listOf(16))
        database.sessionPlanSetDao().insertAll(
            listOf(
                SessionPlanSetEntity(
                    sessionExerciseId = "s1-se",
                    setIndex = 0,
                    role = SetType.NORMAL,
                    targetWeightGrams = 100_000L,
                    targetAssistanceGrams = null,
                    targetRepsMin = 5,
                    targetRepsMax = 10,
                    targetRepsCurrent = 7,
                    targetDurationSeconds = null,
                    targetRpeHalves = 16,
                ),
            ),
        )

        val plans = (repository.prescriptions(listOf("s1-se")) as DataResult.Success).data

        val plan = plans.getValue("s1-se").single()
        assertEquals(100_000L, plan.targetWeightGrams)
        assertEquals(7, plan.targetRepsCurrent)
        assertEquals(10, plan.targetRepsMax)
        assertEquals(16, plan.targetRpeHalves)
    }

    @Test
    fun templateSessions_carryTheZoneAndJoints_theRecoveryGateReads() = runTest {
        // N377: the plan card's gate needs the facts the *Done* gate reads — the joints and the zone the
        // session's day belongs to. The joints are a child table the set query cannot join, so this pins
        // that the repository still attaches them; muscle feel is deliberately not read, because it gates
        // nothing.
        seedSession(
            id = "s1",
            startedAt = 1_000L,
            rpeHalves = listOf(16),
            jointPain = Level.HIGH,
            templateId = "t1",
            zoneOffsetMinutes = 120,
        )

        val sessions = (repository.templateSessions("t1", limit = 10) as DataResult.Success).data

        val session = sessions.single()
        assertEquals("the session's own zone", 120, session.zoneOffsetMinutes)
        val performed = session.performed.single()
        assertEquals("the joint", Joint.KNEE, performed.joints.single().joint)
        assertEquals("and its level", Level.HIGH, performed.joints.single().severity)
    }

    @Test
    fun theAverages_areInPoints_notHalves() = runTest {
        // 9.5 and 8.0 as recorded, which is 19 and 16 halves. The chart must read 9.5
        // and 8.0 — half of that is a wrong divisor, and double it is the stored count.
        seedSession(id = "s1", startedAt = 1_000L, rpeHalves = listOf(19, 16))

        val point = (repository.observeTrends(limit = 10).first() as DataResult.Success)
            .data
            .single()

        assertEquals("19 and 16 halves average to 17.5, which is 8.75 points", 8.75, point.averageRpe!!, 0.0001)
    }

    @Test
    fun aWholeRpe_averagesToItsPointValue() = runTest {
        seedSession(id = "s1", startedAt = 1_000L, rpeHalves = listOf(18, 18))

        val point = (repository.observeTrends(limit = 10).first() as DataResult.Success)
            .data
            .single()

        assertEquals(9.0, point.averageRpe!!, 0.0001)
    }

    @Test
    fun theRatings_areNotHalved() = runTest {
        // Muscle feel and joint pain are a different scale (N8): their reading is the level's rank
        // (N381), so neither is halved like the stored RPE.
        seedSession(
            id = "s1",
            startedAt = 1_000L,
            rpeHalves = listOf(16),
            muscleFeel = Level.VERY_HIGH,
            jointPain = Level.MEDIUM,
        )

        val point = (repository.observeTrends(limit = 10).first() as DataResult.Success)
            .data
            .single()

        assertEquals(Level.VERY_HIGH.rank.toDouble(), point.averageMuscleFeel!!, 0.0001)
        assertEquals(Level.MEDIUM.rank.toDouble(), point.averageJointPain!!, 0.0001)
    }

    @Test
    fun aWorkoutRatedForOneSignalOnly_stillAppears() = runTest {
        // The union-merge: RPE and the ratings arrive from two queries, and a session
        // that has one but not the other is a point on the chart, not a gap.
        seedSession(id = "s1", startedAt = 1_000L, rpeHalves = emptyList(), muscleFeel = Level.VERY_HIGH)

        val points = (repository.observeTrends(limit = 10).first() as DataResult.Success).data

        assertEquals(1, points.size)
        assertEquals(null, points.single().averageRpe)
        assertEquals(Level.VERY_HIGH.rank.toDouble(), points.single().averageMuscleFeel!!, 0.0001)
    }

    @Test
    fun nothingRated_isNoPoints_ratherThanAFailure() = runTest {
        seedSession(id = "s1", startedAt = 1_000L, rpeHalves = emptyList())

        val result = repository.observeTrends(limit = 10).first()

        assertTrue(result is DataResult.Success)
        assertEquals(emptyList<Any>(), (result as DataResult.Success).data)
    }

    /** A session with one exercise and one set per RPE value. */
    private suspend fun seedSession(
        id: String,
        startedAt: Long,
        rpeHalves: List<Int>,
        muscleFeel: Level? = null,
        jointPain: Level? = null,
        finished: Boolean = true,
        sets: List<PlannedSet>? = null,
        templateId: String? = null,
        zoneOffsetMinutes: Int? = null,
    ) {
        database.workoutDao().insertSession(
            WorkoutSessionEntity(
                id = id,
                startedAt = startedAt,
                finishedAt = if (finished) startedAt + 1 else null,
                notes = null,
                restEndsAt = null,
                readinessNote = null,
                zoneOffsetMinutes = zoneOffsetMinutes,
                createdAt = startedAt,
                updatedAt = startedAt,
                deletedAt = null,
                templateId = templateId,
            ),
        )
        database.workoutDao().insertSessionExercise(
            SessionExerciseEntity(
                id = "$id-se",
                sessionId = id,
                exerciseId = "back-squat",
                position = 0,
                muscleFeel = muscleFeel,
                createdAt = startedAt,
                updatedAt = startedAt,
                deletedAt = null,
            ),
        )
        if (jointPain != null) {
            database.sessionExerciseJointDao().insertAll(listOf(joint("$id-se", jointPain, startedAt)))
        }
        val planned = sets ?: rpeHalves.map { PlannedSet(weightGrams = 100_000L, reps = 5) }
        planned.forEachIndexed { index, set ->
            database.workoutDao().insertSet(
                SetEntryEntity(
                    id = "$id-set$index",
                    sessionExerciseId = "$id-se",
                    setIndex = index,
                    reps = set.reps,
                    weightGrams = set.weightGrams,
                    assistanceGrams = set.assistanceGrams,
                    setType = set.setType,
                    // The rating stays on the set even when the test supplies its own.
                    rpeHalves = rpeHalves.getOrNull(index),
                    createdAt = startedAt,
                    updatedAt = startedAt,
                    deletedAt = null,
                ),
            )
        }
    }

    /**
     * A second exercise of the family in an existing session (ROADMAP N97, B97), with its own rating.
     *
     * The family's rows carry one rating each and the query repeats each on its own sets, which is the shape
     * the point's arithmetic has to see.
     */
    private suspend fun seedFamilyExercise(
        sessionId: String,
        exerciseId: String,
        startedAt: Long,
        muscleFeel: Level? = null,
        jointPain: Level? = null,
    ) {
        val sessionExerciseId = "$sessionId-$exerciseId"
        database.workoutDao().insertSessionExercise(
            SessionExerciseEntity(
                id = sessionExerciseId,
                sessionId = sessionId,
                exerciseId = exerciseId,
                position = 1,
                muscleFeel = muscleFeel,
                createdAt = startedAt,
                updatedAt = startedAt,
                deletedAt = null,
            ),
        )
        if (jointPain != null) {
            database.sessionExerciseJointDao()
                .insertAll(listOf(joint(sessionExerciseId, jointPain, startedAt)))
        }
    }

    /** One picked joint, as a rating writes it (ROADMAP N63); the trend reads the worst one. */
    private fun joint(sessionExerciseId: String, severity: Level, at: Long) = SessionExerciseJointEntity(
        id = "$sessionExerciseId-joint",
        sessionExerciseId = sessionExerciseId,
        joint = Joint.KNEE,
        side = Side.LEFT,
        severity = severity,
        position = 0,
        createdAt = at,
        updatedAt = at,
        deletedAt = null,
    )

    private fun exercise() = ExerciseEntity(
        id = "back-squat",
        name = "Back Squat",
        primaryMuscle = MuscleGroup.QUADS,
        secondaryMuscles = emptyList(),
        equipment = Equipment.BARBELL,
        movementPattern = MovementPattern.SQUAT,
        createdAt = 0L,
        updatedAt = 0L,
        deletedAt = null,
    )

    @Test
    fun oneExercisesSeries_excludesWarmUps_andEstimatesFromTheHeaviestWorkingSet() = runTest {
        // ROADMAP N17 against real SQL: the warm-up must not become the heaviest set,
        // which is the whole reason N14's roles had to exist first.
        seedSession(
            id = "s1",
            startedAt = 1_000L,
            rpeHalves = listOf(16),
            sets = listOf(
                PlannedSet(weightGrams = 60_000L, reps = 8, setType = SetType.WARMUP),
                PlannedSet(weightGrams = 100_000L, reps = 5, setType = SetType.NORMAL),
            ),
        )

        val point = (repository.observeExerciseTrends(listOf("back-squat")).first() as DataResult.Success)
            .data
            .single()

        assertEquals(100_000L, point.heaviestSetGrams)
        assertEquals(500_000L, point.volumeGrams)
        assertEquals(5, point.totalReps)
        assertEquals(116_500L, point.estimatedOneRepMaxGrams)
    }

    @Test
    fun anAssistedSet_isNotALoad_butIsRepsAndVolume() = runTest {
        // N15 and N17 agreeing: the help is not a load, and it is not negative tonnage.
        seedSession(
            id = "s1",
            startedAt = 1_000L,
            rpeHalves = listOf(19),
            sets = listOf(PlannedSet(weightGrams = 0L, reps = 8, assistanceGrams = 20_000L)),
        )

        val point = (repository.observeExerciseTrends(listOf("back-squat")).first() as DataResult.Success)
            .data
            .single()

        assertNull("0 kg is not a load to plot", point.heaviestSetGrams)
        assertEquals(20_000L, point.leastAssistanceGrams)
        assertEquals(8, point.totalReps)
        assertEquals(0L, point.volumeGrams)
    }

    @Test
    fun theWindow_countsSessions_notSets() = runTest {
        // `LIMIT` on a join would cut a workout in half and drop the sets that did not
        // fit — which is why the subquery takes the sessions.
        seedSession(
            id = "s1",
            startedAt = 1_000L,
            rpeHalves = emptyList(),
            sets = List(8) { PlannedSet(weightGrams = 100_000L, reps = 5) },
        )

        val points = (
            repository.observeExerciseTrends(listOf("back-squat"), limit = 1).first() as
                DataResult.Success
            ).data

        assertEquals(1, points.size)
        assertEquals("all eight sets belong to the one session", 4_000_000L, points.single().volumeGrams)
    }

    @Test
    fun aFamilysWindow_countsSessions_evenWhenOneLoggedTwoOfItsExercises() = runTest {
        // ROADMAP B100: the window is `limit` *sessions*, so one workout that logged two movements of the
        // family must not spend two of them. With the `LIMIT` over session-exercise rows it did — the newest
        // session filled the whole window and the one before it fell off.
        database.exerciseDao().insertAll(listOf(exercise().copy(id = "bench-press", name = "Bench Press")))
        seedSession(id = "old", startedAt = 1_000L, rpeHalves = emptyList())
        seedSession(id = "middle", startedAt = 2_000L, rpeHalves = emptyList())
        seedSession(id = "new", startedAt = 3_000L, rpeHalves = emptyList())
        seedFamilyExercise(sessionId = "new", exerciseId = "bench-press", startedAt = 3_000L)

        val points = (
            repository.observeExerciseTrends(listOf("back-squat", "bench-press"), limit = 2).first()
                as DataResult.Success
            ).data

        assertEquals(
            "two sessions, not two rows of one",
            listOf(Instant.ofEpochMilli(2_000L), Instant.ofEpochMilli(3_000L)),
            points.map { it.startedAt },
        )
    }

    @Test
    fun aFamilysRatings_averageTheExercises_ratherThanTakingTheFirstRow() = runTest {
        // ROADMAP B97 through real SQL: the DAO repeats each exercise's own rating on its rows, and the two
        // movements of one family make **one** point — so that point's rating is their average (very high 3
        // and medium 1 is 2), not whichever row the query happened to return first.
        database.exerciseDao().insertAll(listOf(exercise().copy(id = "bench-press", name = "Bench Press")))
        seedSession(
            id = "s1",
            startedAt = 1_000L,
            rpeHalves = emptyList(),
            muscleFeel = Level.VERY_HIGH,
            jointPain = Level.LOW,
        )
        seedFamilyExercise(
            sessionId = "s1",
            exerciseId = "bench-press",
            startedAt = 1_000L,
            muscleFeel = Level.MEDIUM,
            jointPain = Level.HIGH,
        )

        val point = (
            repository.observeExerciseTrends(listOf("back-squat", "bench-press")).first()
                as DataResult.Success
            ).data.single()

        assertEquals(2.0, point.averageMuscleFeel!!, 0.0001)
        assertEquals(1.0, point.averageJointPain!!, 0.0001)
    }

    @Test
    fun onlyFinishedSessions_appear_oldestFirst() = runTest {
        seedSession(id = "old", startedAt = 1_000L, rpeHalves = emptyList(), finished = true)
        seedSession(id = "new", startedAt = 3_000L, rpeHalves = emptyList(), finished = true)
        seedSession(id = "open", startedAt = 2_000L, rpeHalves = emptyList(), finished = false)

        val points = (repository.observeExerciseTrends(listOf("back-squat")).first() as DataResult.Success)
            .data

        assertEquals(
            "an unfinished workout is not history",
            listOf(Instant.ofEpochMilli(1_000L), Instant.ofEpochMilli(3_000L)),
            points.map { it.startedAt },
        )
    }

    @Test
    fun anotherExercisesWorkouts_areNotInThisSeries() = runTest {
        seedSession(id = "s1", startedAt = 1_000L, rpeHalves = emptyList())
        // The foreign key is real: an exercise has to exist before a session can log it.
        database.exerciseDao().insertAll(listOf(exercise().copy(id = "bench-press", name = "Bench Press")))
        database.workoutDao().insertSessionExercise(
            SessionExerciseEntity(
                id = "s1-other",
                sessionId = "s1",
                exerciseId = "bench-press",
                position = 1,
                createdAt = 1_000L,
                updatedAt = 1_000L,
                deletedAt = null,
            ),
        )

        val points = (repository.observeExerciseTrends(listOf("bench-press")).first() as DataResult.Success)
            .data

        assertEquals(1, points.size)
        assertNull("that exercise logged no set", points.single().heaviestSetGrams)
    }

    /** One set as the seeding helper needs it. */
    private data class PlannedSet(
        val weightGrams: Long,
        val reps: Int,
        val setType: SetType = SetType.NORMAL,
        val assistanceGrams: Long = 0L,
    )
}
