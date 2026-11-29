package com.example.androidapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.model.JointPain
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.label
import com.example.androidapp.domain.model.sentenceLabel

/**
 * How an exercise felt, and the editor behind it (ROADMAP N8, N10, N63).
 *
 * Extracted at its second caller: the workout detail had this row, and N10 gives the
 * *active* workout the same one, because a rating that can only be given at the
 * moment an exercise is marked done is a rating given from memory. The Done prompt
 * stays as the last chance rather than the only one.
 *
 * [joints] is the picked list a rating writes (N63) — one level per picked joint, left and right
 * apart.
 *
 * [onRate] is called with the values the dialog collects; a caller that also
 * needs to finish the exercise (the Done prompt) keeps its own dialog for that, since
 * "save these" and "save these and close the exercise" are different acts. **Null means the rating is
 * being read rather than changed** (ROADMAP N84): History draws a past workout's ratings before *Edit* is
 * chosen, and the summary stays on the screen while the tap goes — a control that cannot write is worse
 * than no control (N67), and hiding the reading of a rating would take back what N8 and N50 bought.
 *
 * **A read-only section with nothing recorded draws nothing at all** (N101): no title, no *Tap to rate*.
 * N84 protects showing a rating that exists; a title with nothing under it is a label for nothing, and
 * advertising the absence of one is not what that rule bought. Every editable caller keeps the prompt,
 * because there the prompt is the way to write.
 */
@Composable
fun ExerciseRatingSection(
    muscleFeel: Level?,
    joints: List<JointPain>,
    onRate: ((muscleFeel: Level?, joints: List<JointPain>) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    // A rotation must not close the dialog the joints are saved in (B283).
    var editing by rememberSaveable { mutableStateOf(false) }
    val editLabel = stringResource(R.string.rating_edit_title)
    val rating = ratingSummary(muscleFeel, joints)
    // Read-only, with nothing recorded: draw nothing at all (N101). A title with nothing under it is a label
    // for nothing, and the absence of a rating is not something to advertise — N84's rule is that a rating
    // which *exists* stays readable before *Edit* is chosen, never that a missing one must be announced.
    if (rating == null && onRate == null) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.EXERCISE_RATING_ROW)
            // A read-only rating keeps its label and loses the tap, so a screen reader is not told about
            // an edit that cannot happen (the rule a done exercise's own sets follow, N7).
            .let { row ->
                if (onRate == null) row else row.clickable(onClickLabel = editLabel) { editing = true }
            }
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.rating_row_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = rating ?: stringResource(R.string.rating_row_add),
            style = MaterialTheme.typography.bodyMedium,
            color = if (rating != null) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }

    val rate = onRate
    if (editing && rate != null) {
        ExerciseRatingDialog(
            initialMuscleFeel = muscleFeel,
            initialJoints = joints,
            onDismiss = { editing = false },
            onSave = { feel, picked ->
                editing = false
                rate(feel, picked)
            },
        )
    }
}

/**
 * `Muscle feel 8 · Left knee 6/10 · Neck 3/10`, or null when nothing was recorded.
 *
 * The picked joints ride with the summary rather than being lines of their own: each is an aside to
 * the rating, and "left knee" means nothing on its own.
 */
@Composable
private fun ratingSummary(
    muscleFeel: Level?,
    joints: List<JointPain>,
): String? {
    val parts = buildList {
        muscleFeel?.let { add(stringResource(R.string.rating_muscle_value, it.sentenceLabel)) }
        joints.forEach {
            add(stringResource(R.string.rating_joint_site, it.label, it.severity.sentenceLabel))
        }
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}
