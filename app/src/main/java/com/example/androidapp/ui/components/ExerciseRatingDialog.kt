package com.example.androidapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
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
 * Both halves are four levels (N381), the same words the readiness note's sore list uses, and both are
 * stepped with the −/+ control the old 1–10 form used. Muscle feel is one level about the whole exercise
 * (N8), and the joint half is a picked list — a joint and, for the paired ones, which side, each with its
 * own level (N63).
 *
 * **Muscle feel opens on a level, and can be cleared.** The old stepper opened on 7, a set worked hard
 * without being taken to failure, so this one opens on [DEFAULT_MUSCLE_FEEL] — *high*, the level 7 became
 * (N381) — and *Save* without touching it records that, the old behaviour. *Clear* states the absence the
 * old form could not, and *Add muscle feel* opens the level again, so a lifter can record joints alone.
 * A joint picked for the first time starts at [DEFAULT_PICK_LEVEL], the least it can claim.
 */
@Composable
fun ExerciseRatingDialog(
    initialMuscleFeel: Level?,
    initialJoints: List<JointPain>,
    onDismiss: () -> Unit,
    onSave: (muscleFeel: Level?, joints: List<JointPain>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var muscleFeel by rememberSaveable {
        // A rating that records joints but no feel is a joints-only answer (N381 allowed it), so opening
        // it must not invent a level nobody gave. A fresh rating still opens on the old default.
        mutableStateOf<Level?>(
            initialMuscleFeel ?: DEFAULT_MUSCLE_FEEL.takeIf { initialJoints.isEmpty() },
        )
    }
    // `rememberSaveable` for the same reason the stepper is: a rotation mid-edit must not throw away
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

/** The muscle-feel stepper and the joint list under it, split out so the dialog reads as a dialog. */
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
                decrease = { site -> stringResource(R.string.rating_joint_decrease, site) },
                increase = { site -> stringResource(R.string.rating_joint_increase, site) },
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
 * Muscle feel as a −/+ stepper, with the absence *Clear* leaves (ROADMAP N8, N381).
 *
 * The ends carry their meaning underneath (N12): the level is chosen here, so "low = barely worked,
 * very high = fully worked" is what keeps a *high* this month comparable to a *high* next month. The
 * value states a level, opening on [DEFAULT_MUSCLE_FEEL] when nothing was recorded, and the buttons
 * stop at the ends rather than wrapping. **The feel is optional**: *Clear* takes the level away and
 * stores no feel, the way the chip that was on used to, and *Add muscle feel* opens it again on the
 * default. What is on screen is what *Save* writes.
 */
@Composable
private fun MuscleFeelRow(
    feel: Level?,
    onFeelChange: (Level?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.rating_muscle_label),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            if (feel != null) {
                AppTextButton(
                    onClick = { onFeelChange(null) },
                    modifier = Modifier.testTag(TestTags.RATING_MUSCLE_CLEAR),
                ) {
                    Text(stringResource(R.string.rating_muscle_clear))
                }
            }
        }
        if (feel == null) {
            AppTextButton(
                onClick = { onFeelChange(DEFAULT_MUSCLE_FEEL) },
                modifier = Modifier.testTag(TestTags.RATING_MUSCLE_ADD),
            ) {
                Text(stringResource(R.string.rating_muscle_add))
            }
        } else {
            LevelStepper(
                selected = feel,
                onSelect = { level -> onFeelChange(level) },
                tags = LevelStepperTags(
                    decrease = TestTags.RATING_MUSCLE_DECREASE,
                    value = TestTags.RATING_MUSCLE_FIELD,
                    increase = TestTags.RATING_MUSCLE_INCREASE,
                ),
                decreaseDescription = stringResource(R.string.rating_muscle_decrease),
                increaseDescription = stringResource(R.string.rating_muscle_increase),
                valueDescription = stringResource(R.string.rating_muscle_level, feel.sentenceLabel),
            )
        }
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

/**
 * The muscle feel a rating starts on when nothing was recorded (ROADMAP N8, N381).
 *
 * The old 1–10 stepper opened on 7 — a set worked hard without being taken to failure — and 7 maps to
 * *high*, so a level always has a value to show and *Save* without touching the stepper records it.
 */
internal val DEFAULT_MUSCLE_FEEL = Level.HIGH
