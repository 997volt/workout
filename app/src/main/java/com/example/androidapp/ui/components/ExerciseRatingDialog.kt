package com.example.androidapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.model.JOINT_SITES
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.jointSiteKey
import com.example.androidapp.domain.model.jointSiteLabel
import com.example.androidapp.domain.model.label
import com.example.androidapp.domain.model.sentenceLabel

/**
 * How an exercise felt — muscle feel and joint pain (ROADMAP N8, N63).
 *
 * One dialog, opened where the lifter reaches for it: the exercise's own rating row on the workout
 * screen, and the same row on the workout detail. *Done* does not open it, which is why there is no
 * prompt wording left to vary — the title and the secondary button read the same wherever it is
 * reached from.
 *
 * Both halves are four levels (N381), the same words the readiness note's sore list uses. Muscle feel is
 * one level about the whole exercise (N8), and the joint half is a picked list — a joint and, for the
 * paired ones, which side, each with its own level (N63).
 *
 * **Neither half starts with a value.** The steppers this replaced always showed a number, so *Save*
 * without touching anything recorded one; a level has a state for "not recorded", and it is no chip
 * chosen. Saving that writes nothing, which is what a rating nobody gave is (the same absence a sore
 * list leaves). Choosing the chip already on clears it, which is how a recorded feel is taken back.
 */
@Composable
fun ExerciseRatingDialog(
    initialMuscleFeel: Level?,
    initialJoints: List<JointPain>,
    onDismiss: () -> Unit,
    onSave: (muscleFeel: Level?, joints: List<JointPain>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var muscleFeel by rememberSaveable { mutableStateOf(initialMuscleFeel) }
    // `rememberSaveable` for the same reason the chips are: a rotation mid-edit must not throw away
    // the joints already picked.
    var joints by rememberSaveable(stateSaver = JointsSaver) { mutableStateOf(initialJoints) }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.rating_edit_title))
        },
        text = {
            RatingFields(
                muscleFeel = muscleFeel,
                onMuscleChange = { muscleFeel = it },
                joints = joints,
                onAddJoint = { site ->
                    joints = joints + JointPain(site.joint, site.side, DEFAULT_PICK_LEVEL)
                },
                onJointLevel = { key, level ->
                    joints = joints.map {
                        if (jointSiteKey(it.joint, it.side) == key) it.copy(severity = level) else it
                    }
                },
                onRemoveJoint = { key ->
                    joints = joints.filterNot { jointSiteKey(it.joint, it.side) == key }
                },
            )
        },
        confirmButton = {
            AppTextButton(
                modifier = Modifier.testTag(TestTags.RATING_SAVE),
                onClick = { onSave(muscleFeel, joints) },
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            AppTextButton(
                modifier = Modifier.testTag(TestTags.RATING_DISMISS),
                onClick = onDismiss,
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

/** The muscle-feel chips and the joint list under them, split out so the dialog reads as a dialog. */
@Composable
private fun RatingFields(
    muscleFeel: Level?,
    onMuscleChange: (Level?) -> Unit,
    joints: List<JointPain>,
    onAddJoint: (JointSite) -> Unit,
    onJointLevel: (String, Level) -> Unit,
    onRemoveJoint: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MuscleFeelRow(feel = muscleFeel, onFeelChange = onMuscleChange)
        // N9's location box became N63's picked list: every joint a lift may name, left and right
        // apart, each with its own level. The shared editor (N62's second caller) owns the
        // interaction, so a level and a removal behave the same here as on the readiness note.
        ScoredPicksEditor(
            picked = joints.map {
                ScoredPick(jointSiteKey(it.joint, it.side), it.label, it.severity)
            },
            options = JOINT_SITES.map { (joint, side) ->
                ScoredPick(jointSiteKey(joint, side), jointSiteLabel(joint, side), DEFAULT_PICK_LEVEL)
            },
            tags = ScoredPickTags(RATING_JOINT_TAG_PREFIX),
            strings = ScoredPickStrings(
                title = stringResource(R.string.rating_joint_list_title),
                add = stringResource(R.string.rating_joint_add),
                level = { site, level -> stringResource(R.string.rating_joint_level, site, level) },
                remove = { site -> stringResource(R.string.rating_joint_remove, site) },
            ),
            onAdd = { key -> onAddJoint(JointSite.byKey(key)) },
            onLevel = onJointLevel,
            onRemove = onRemoveJoint,
        )
    }
}

/**
 * Muscle feel as four chips (ROADMAP N8, N381).
 *
 * The ends carry their meaning underneath (N12): the level is chosen here, so "low = barely worked,
 * very high = fully worked" is what keeps a *high* this month comparable to a *high* next month. No
 * chip is chosen when nothing was recorded, and choosing the chosen one clears it again.
 */
@Composable
private fun MuscleFeelRow(
    feel: Level?,
    onFeelChange: (Level?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.rating_muscle_label),
            style = MaterialTheme.typography.bodyMedium,
        )
        LevelChips(
            selected = feel,
            onChoose = onFeelChange,
            testTag = { level -> TestTags.ratingMuscleLevel(level) },
            describe = { level -> stringResource(R.string.rating_muscle_level, level.sentenceLabel) },
        )
        Text(
            text = stringResource(R.string.rating_muscle_anchors),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One joint a rating may name, with the identity its test tag and callbacks use (ROADMAP N63). */
private data class JointSite(val joint: Joint, val side: Side) {
    companion object {
        /** Resolves a [jointSiteKey] back to its pair; the picker only ever offers keys built above. */
        fun byKey(key: String): JointSite {
            val (joint, side) = JOINT_SITES.first { jointSiteKey(it.first, it.second) == key }
            return JointSite(joint, side)
        }
    }
}

/**
 * Saves the picked list as `JOINT:SIDE:LEVEL` strings — the shape saved instance state can hold.
 *
 * A name that no longer resolves and a level that is not a constant are both dropped rather than
 * guessed at: this is a restoration, and inventing a joint or a severity would write something nobody
 * picked.
 */
private val JointsSaver = listSaver<List<JointPain>, String>(
    save = { joints -> joints.map { "${it.joint.name}:${it.side.name}:${it.severity.name}" } },
    restore = { saved ->
        saved.mapNotNull { entry ->
            val parts = entry.split(":")
            val joint = Joint.entries.firstOrNull { it.name == parts.getOrNull(0) }
            val side = Side.entries.firstOrNull { it.name == parts.getOrNull(1) }
            val severity = Level.entries.firstOrNull { it.name == parts.getOrNull(2) }
            if (joint == null || side == null || severity == null) {
                null
            } else {
                JointPain(joint, side, severity)
            }
        }
    },
)
