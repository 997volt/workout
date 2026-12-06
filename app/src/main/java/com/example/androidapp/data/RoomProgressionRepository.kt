package com.example.androidapp.data

import androidx.room.withTransaction
import com.example.androidapp.data.local.ProgressionBaselineEntity
import com.example.androidapp.data.local.ProgressionDao
import com.example.androidapp.data.local.TemplateSetDao
import com.example.androidapp.data.local.TemplateSetEntity
import com.example.androidapp.data.local.WorkoutDatabase
import com.example.androidapp.domain.DataResult
import com.example.androidapp.domain.InvalidInputException
import com.example.androidapp.domain.NotFoundException
import com.example.androidapp.domain.TimeSource
import com.example.androidapp.domain.dataResultOf
import com.example.androidapp.domain.model.ProgramKind
import com.example.androidapp.domain.nowEpochMillis
import com.example.androidapp.domain.repository.ProgressionRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-backed [ProgressionRepository] (ROADMAP N299).
 *
 * The plan's write path is [RoomTemplateRepository.updateSet], the same validated update a manual edit
 * makes. This class is the other half: the switch, and the baseline a reset reads (N396 removed the undo
 * and the write log that only it read).
 */
@Singleton
class RoomProgressionRepository @Inject constructor(
    private val database: WorkoutDatabase,
    private val timeSource: TimeSource,
) : ProgressionRepository {

    private val progression: ProgressionDao = database.progressionDao()
    private val sets: TemplateSetDao = database.templateSetDao()
    private val programs = database.programDao()

    /**
     * The switch and its baseline are one act (ROADMAP N299).
     *
     * Enabling without a snapshot would be a program that says auto is on with nothing to reset to.
     * Disabling drops the snapshot (B477): Reset is offered only while the switch is on, so a target
     * kept for a reset nobody can take is stale state; turning it back on captures where the lifter
     * is then, which is also the point they may have edited the plan while auto was off.
     */
    override suspend fun setAutoProgression(programId: String, enabled: Boolean): DataResult<Unit> =
        dataResultOf {
            val now = timeSource.nowEpochMillis()
            database.withTransaction {
                val program = programs.findProgram(programId) ?: throw NotFoundException("program $programId")
                // A block's weeks are the creator's own (N303), so the write boundary refuses the switch
                // even when a stale route reaches it (B487).
                if (enabled && program.kind != ProgramKind.WEEKLY) throw InvalidInputException(BLOCK_AUTO)
                val updated = programs.setAutoProgression(programId, enabled, now)
                if (updated == 0) throw NotFoundException("program $programId")
                // Both directions start from an empty snapshot; only enabling fills it.
                progression.clearBaselines(programId)
                if (enabled) {
                    progression.insertBaselines(
                        programs.findProgramSets(programId).map { it.toBaseline(programId, now) },
                    )
                }
            }
        }

    override suspend fun autoProgramForTemplate(templateId: String): DataResult<String?> =
        dataResultOf { programs.findAutoProgramForTemplate(templateId) }

    override suspend fun baselineCapturedAt(programId: String): DataResult<Long?> =
        dataResultOf { progression.baselineCapturedAt(programId) }

    /**
     * Restores the baseline of every planned set the program **currently schedules**, skipping the rest.
     *
     * A baseline is a memory of the switch being turned on, not a second plan: a set the lifter has
     * since deleted is left deleted rather than resurrected by a reset. A set whose day the program no
     * longer schedules is no longer "in this program" either (B476) — the lifter may have moved it to
     * another program, and a reset that rewound it would make the confirmation's promise false.
     */
    override suspend fun resetToBaseline(programId: String): DataResult<Int> = dataResultOf {
        val baselines = progression.findBaselines(programId)
        val now = timeSource.nowEpochMillis()
        database.withTransaction {
            val scheduled = programs.findProgramSets(programId).mapTo(mutableSetOf()) { it.id }
            var restored = 0
            baselines.forEach { baseline ->
                if (baseline.templateSetId !in scheduled) return@forEach
                val set = sets.findTemplateSet(baseline.templateSetId) ?: return@forEach
                val updated = set.copy(
                    targetWeightGrams = baseline.weightGrams,
                    targetRepsCurrent = baseline.repsCurrent,
                    targetDurationSeconds = baseline.durationSeconds,
                    updatedAt = now,
                )
                if (sets.updateTemplateSet(updated) > 0) restored++
            }
            restored
        }
    }
}

/** What the switch snapshots for one planned set (ROADMAP N299). */
private fun TemplateSetEntity.toBaseline(programId: String, now: Long) = ProgressionBaselineEntity(
    programId = programId,
    templateSetId = id,
    weightGrams = targetWeightGrams,
    repsCurrent = targetRepsCurrent,
    durationSeconds = targetDurationSeconds,
    capturedAt = now,
)

/** A block never has its own targets adjusted (N303, B487). */
private const val BLOCK_AUTO = "A block does not adjust its own targets."
