package com.example.androidapp.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.domain.model.Equipment
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MovementPattern
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.RowKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for the session DAO (ROADMAP P1.2, P1.8).
 *
 * The idempotency test is the important one: two open sessions would make "the
 * active session" ambiguous in every screen that asks.
 */
@RunWith(AndroidJUnit4::class)
class WorkoutDaoTest {

    private lateinit var database: WorkoutDatabase
    private lateinit var dao: WorkoutDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WorkoutDatabase::class.java,
        ).build()
        dao = database.workoutDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun findOrCreate_isIdempotent_returningTheSameOpenSession() = runTest {
        val first = dao.findOrCreateActiveSession(id = "session-a", now = 1_000L)
        val second = dao.findOrCreateActiveSession(id = "session-b", now = 2_000L)

        assertEquals("session-a", first.session.id)
        assertEquals("a second call must not open a second workout", "session-a", second.session.id)
        // Counted with a raw query rather than a DAO method only this test called.
        assertEquals(1, sessionRows())
        // N4's prompt fires from this flag, so it has to be exact: only the call
        // that actually inserted the row reports a new session.
        assertEquals(true, first.created)
        assertEquals(false, second.created)
    }

    /** Sessions in the table, including soft-deleted ones. */
    private fun sessionRows(): Int =
        database.openHelper.readableDatabase
            .query("SELECT COUNT(*) FROM workout_sessions")
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            }

    /** The active session, for the tests that only need a row to work with. */
    private suspend fun WorkoutDao.startSession(id: String = "s", now: Long = 1_000L) =
        findOrCreateActiveSession(id, now).session

    @Test
    fun finishingASession_clearsTheActiveSession() = runTest {
        val session = dao.startSession()
        assertNotNull(dao.findActiveSession())

        val updated = dao.markFinished(id = session.id, at = 2_000L)

        assertEquals(1, updated)
        assertNull("a finished session is no longer active", dao.findActiveSession())
        assertNull(dao.observeActiveSession().first())
    }

    @Test
    fun updateReadinessNote_setsAndClearsTheNote() = runTest {
        val session = dao.startSession()

        assertEquals(
            1,
            dao.updateReadinessNote(id = session.id, note = "Shoulders sore", at = 2_000L),
        )
        assertEquals(
            "Shoulders sore",
            dao.findSession(session.id)?.readinessNote,
        )

        // A null note is how the header clears the field.
        assertEquals(1, dao.updateReadinessNote(id = session.id, note = null, at = 3_000L))
        assertNull(dao.findSession(session.id)?.readinessNote)
    }

    @Test
    fun updateReadinessNote_reportsZeroRowsForAnUnknownSession() = runTest {
        assertEquals(0, dao.updateReadinessNote(id = "nope", note = "x", at = 1L))
    }

    @Test
    fun markFinished_reportsZeroRowsForAnUnknownSession() = runTest {
        // This is what lets the repository answer DataError.NotFound instead of
        // pretending the write succeeded.
        assertEquals(0, dao.markFinished(id = "nope", at = 1L))
    }

    @Test
    fun softDeletedSession_isNotTheActiveSession() = runTest {
        val session = dao.startSession()

        assertEquals(1, dao.softDeleteSession(id = session.id, at = 2_000L))

        assertNull(dao.findActiveSession())
    }

    @Test
    fun sessionExercises_comeBackInPositionOrder_notInsertionOrder() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        insertExercise(session.id, "deadlift", position = 2)
        insertExercise(session.id, "barbell-row", position = 1)

        val ordered = dao.observeSessionExerciseDetails(session.id).first()

        assertEquals(listOf("back-squat", "barbell-row", "deadlift"), ordered.map { it.exerciseId })
    }

    @Test
    fun maxPosition_isMinusOneOnAnEmptySession() = runTest {
        // Callers add 1 to get the next slot, so an empty session must yield -1
        // rather than 0.
        val session = dao.startSession()

        assertEquals(-1, dao.maxPosition(session.id))

        insertExercise(session.id, "back-squat", position = 0)
        assertEquals(0, dao.maxPosition(session.id))
    }

    @Test
    fun removingASessionExercise_hidesItFromTheQuery() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)

        val row = dao.observeSessionExerciseDetails(session.id).first().single()
        assertEquals(1, dao.softDeleteSessionExercise(id = row.id, at = 5L))

        assertEquals(emptyList<SessionExerciseDetail>(), dao.observeSessionExerciseDetails(session.id).first())
    }

    @Test
    fun countLoggableSessionExercise_requiresALiveExerciseInAnOpenSession() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        val rowId = dao.observeSessionExerciseDetails(session.id).first().single().id

        assertEquals(1, dao.countLoggableSessionExercise(rowId))

        // A finished session must not accept more sets: a stale screen could
        // otherwise file history the user can never reach.
        dao.markFinished(id = session.id, at = 2_000L)

        assertEquals(0, dao.countLoggableSessionExercise(rowId))
    }

    @Test
    fun countLoggableSessionExercise_excludesARemovedExercise() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        val rowId = dao.observeSessionExerciseDetails(session.id).first().single().id

        dao.softDeleteSessionExercise(id = rowId, at = 2_000L)

        assertEquals(0, dao.countLoggableSessionExercise(rowId))
    }

    @Test
    fun countLoggableSessionExercise_excludesADoneExercise() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        val rowId = dao.observeSessionExerciseDetails(session.id).first().single().id

        assertEquals(1, dao.setSessionExerciseFinished(id = rowId, finishedAt = 5_000L, at = 5_000L))

        // N7 enforced at the boundary: "Done" exists so no set can be added by
        // accident, and a queued tap is exactly that accident.
        assertEquals(0, dao.countLoggableSessionExercise(rowId))

        // Reopening puts it straight back.
        assertEquals(1, dao.setSessionExerciseFinished(id = rowId, finishedAt = null, at = 6_000L))
        assertEquals(1, dao.countLoggableSessionExercise(rowId))
    }

    @Test
    fun theFinishedState_comesBackOnTheJoin() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        val rowId = dao.observeSessionExerciseDetails(session.id).first().single().id

        dao.setSessionExerciseFinished(id = rowId, finishedAt = 5_000L, at = 5_000L)

        assertEquals(
            5_000L,
            dao.observeSessionExerciseDetails(session.id).first().single().finishedAt,
        )
    }

    @Test
    fun setSessionExerciseFinished_reportsZeroRowsForAnUnknownExercise() = runTest {
        assertEquals(0, dao.setSessionExerciseFinished(id = "nope", finishedAt = 1L, at = 1L))
    }

    @Test
    fun findSessionIdForSessionExercise_findsTheOwner_andIgnoresARemovedOne() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        val rowId = dao.observeSessionExerciseDetails(session.id).first().single().id

        assertEquals(session.id, dao.findSessionIdForSessionExercise(rowId))

        dao.softDeleteSessionExercise(id = rowId, at = 2_000L)
        assertNull(dao.findSessionIdForSessionExercise(rowId))
    }

    @Test
    fun setSessionExerciseRating_writesAndClearsTheMuscleFeel() = runTest {
        val session = dao.startSession()
        insertExercise(session.id, "back-squat", position = 0)
        val rowId = dao.observeSessionExerciseDetails(session.id).first().single().id

        assertEquals(
            1,
            dao.setSessionExerciseRating(id = rowId, muscleFeel = Level.VERY_HIGH, at = 5_000L),
        )
        val rated = dao.observeSessionExerciseDetails(session.id).first().single()
        assertEquals(Level.VERY_HIGH, rated.muscleFeel)

        // Null clears, because from the detail's editor the field is the state.
        assertEquals(
            1,
            dao.setSessionExerciseRating(id = rowId, muscleFeel = null, at = 6_000L),
        )
        assertNull(dao.observeSessionExerciseDetails(session.id).first().single().muscleFeel)
    }

    @Test
    fun setSessionExerciseRating_reportsZeroRowsForAnUnknownExercise() = runTest {
        assertEquals(
            0,
            dao.setSessionExerciseRating(id = "nope", muscleFeel = Level.HIGH, at = 1L),
        )
    }

    @Test
    fun anExerciseStatingNothing_comesBackAsNothing_ratherThanThrowing() = runTest {
        // ROADMAP B103: both columns have been nullable since N103 made *unstated* a real value, and a
        // custom exercise is written with a name and nothing else. The projection handed the NULL to a
        // non-null field, so this read threw before it returned anything.
        val session = dao.startSession()
        insertExercise(session.id, "my-lift", position = 0, primaryMuscle = null, equipment = null)

        val row = dao.observeSessionExerciseDetails(session.id).first().single()

        assertNull(row.primaryMuscle)
        assertNull(row.equipment)
    }

    @Test
    fun aMovementFiledUnderACategory_readsWhatTheCategoryStates() = runTest {
        // The join resolves one level up (ROADMAP B103, N103): the movement states no muscle, and the
        // category it is filed under is that fact's one home. **Equipment is never inherited** — a family
        // spans equipment (N95) — so it stays unstated here rather than borrowing the category's.
        val session = dao.startSession()
        insertLibraryRow(
            id = "chest-family",
            primaryMuscle = MuscleGroup.CHEST,
            equipment = null,
            rowKind = RowKind.CATEGORY,
        )
        insertExercise(
            session.id,
            "my-press",
            position = 0,
            primaryMuscle = null,
            equipment = null,
            parentId = "chest-family",
        )

        val row = dao.observeSessionExerciseDetails(session.id).first().single()

        assertEquals(MuscleGroup.CHEST, row.primaryMuscle)
        assertNull(row.equipment)
    }

    /**
     * The library row a session exercise points at.
     *
     * Every field a caller does not name is stated, because the ordinary case is a seeded movement; a
     * test that means *unstated* passes null on purpose (ROADMAP B103).
     */
    private suspend fun insertLibraryRow(
        id: String,
        primaryMuscle: MuscleGroup? = MuscleGroup.HAMSTRINGS,
        equipment: Equipment? = Equipment.BARBELL,
        parentId: String? = null,
        rowKind: RowKind = RowKind.MOVEMENT,
    ) {
        database.exerciseDao().insertAll(
            listOf(
                ExerciseEntity(
                    id = id,
                    name = id,
                    primaryMuscle = primaryMuscle,
                    secondaryMuscles = emptyList(),
                    equipment = equipment,
                    movementPattern = MovementPattern.HINGE,
                    parentId = parentId,
                    rowKind = rowKind,
                    createdAt = 0L,
                    updatedAt = 0L,
                    deletedAt = null,
                ),
            ),
        )
    }

    private suspend fun insertExercise(
        sessionId: String,
        exerciseId: String,
        position: Int,
        primaryMuscle: MuscleGroup? = MuscleGroup.HAMSTRINGS,
        equipment: Equipment? = Equipment.BARBELL,
        parentId: String? = null,
    ) {
        // Seed the library row first: session_exercises has a foreign key to it.
        insertLibraryRow(exerciseId, primaryMuscle, equipment, parentId)
        dao.insertSessionExercise(
            SessionExerciseEntity(
                id = "$sessionId-$exerciseId",
                sessionId = sessionId,
                exerciseId = exerciseId,
                position = position,
                createdAt = 0L,
                updatedAt = 0L,
                deletedAt = null,
            ),
        )
    }
}
