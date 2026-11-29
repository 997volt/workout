package com.example.androidapp.data.transfer

import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.repository.BackupProblem
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * What a file written before the levels restores as (ROADMAP N381).
 *
 * A backup is the only copy of this data, so the reader has to map the 1–10 rating a v5–v10 file carries
 * rather than refuse it. The table is the same one `MIGRATION_26_27` applies to the store — 1–2 low,
 * 3–4 medium, 5–7 high, 8–10 very high — and the store's side of it is pinned by `MigrationSchemaTest`,
 * which is what keeps the two from drifting.
 */
class RatingLevelBackupTest {

    @Test
    fun aSoreRowFromBeforeTheLevels_restoresAsItsLevel() {
        val restored = (1..10).map { score ->
            SessionSoreMuscleDto(
                id = "sore-$score",
                sessionId = "s1",
                muscle = MuscleGroup.QUADS,
                score = score,
                position = score,
                createdAt = 1L,
                updatedAt = 1L,
            ).toEntity().severity
        }

        assertThat(restored).containsExactly(
            Level.LOW,
            Level.LOW,
            Level.MEDIUM,
            Level.MEDIUM,
            Level.HIGH,
            Level.HIGH,
            Level.HIGH,
            Level.VERY_HIGH,
            Level.VERY_HIGH,
            Level.VERY_HIGH,
        ).inOrder()
    }

    @Test
    fun aJointsScore_andAFeelsScore_mapThroughTheSameTable() {
        val joint = SessionExerciseJointDto(
            id = "joint-1",
            sessionExerciseId = "se-1",
            joint = Joint.KNEE,
            side = Side.LEFT,
            score = 6,
            position = 0,
            createdAt = 1L,
            updatedAt = 1L,
        ).toEntity()

        val exercise = SessionExerciseDto(
            id = "se-1",
            sessionId = "s1",
            exerciseId = "back-squat",
            position = 0,
            muscleFeel = 9,
            createdAt = 1L,
            updatedAt = 1L,
        ).toEntity()

        assertThat(joint.severity).isEqualTo(Level.HIGH)
        assertThat(exercise.muscleFeel).isEqualTo(Level.VERY_HIGH)
    }

    @Test
    fun aCurrentFilesLevel_isWhatItSays_andAbsenceStaysAbsent() {
        val exercise = SessionExerciseDto(
            id = "se-1",
            sessionId = "s1",
            exerciseId = "back-squat",
            position = 0,
            muscleFeelLevel = Level.MEDIUM,
            createdAt = 1L,
            updatedAt = 1L,
        ).toEntity()

        assertThat(exercise.muscleFeel).isEqualTo(Level.MEDIUM)
        // A feel nobody gave is not a level: no chip chosen writes nothing and restores nothing.
        assertThat(
            SessionExerciseDto(
                id = "se-2",
                sessionId = "s1",
                exerciseId = "back-squat",
                position = 1,
                createdAt = 1L,
                updatedAt = 1L,
            ).toEntity().muscleFeel,
        ).isNull()
    }

    @Test
    fun aRatingThatStatesNeitherForm_isReported() {
        // A row with no level and no score is the one shape a hand-edited file can produce, and it is the
        // only thing about a rating left to refuse: a level is one of four by construction, and an old score
        // maps to the nearest end rather than failing (B374).
        val file = BackupFile(
            schemaVersion = BackupCodec.CURRENT_SCHEMA_VERSION,
            limitsVersion = BackupCodec.CURRENT_LIMITS_VERSION,
            exportedAt = 0L,
            exercises = emptyList(),
            sessions = emptyList(),
            sessionExercises = emptyList(),
            sets = emptyList(),
            sessionSoreMuscles = listOf(
                SessionSoreMuscleDto(
                    id = "sore-1",
                    sessionId = "s1",
                    muscle = MuscleGroup.QUADS,
                    position = 0,
                    createdAt = 1L,
                    updatedAt = 1L,
                ),
            ),
        )

        assertThat(BackupValidator.problems(file).map(BackupProblem::message))
            .contains("A soreness rating must state a level.")
    }
}
