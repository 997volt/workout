package com.example.androidapp.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.domain.model.Exercise
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.ui.components.AppFilterChip
import com.example.androidapp.ui.components.TestTags

/**
 * The secondary muscles this movement states, or *not stated* to read its family's (ROADMAP N403).
 *
 * A multi-select chip field rather than the dropdown the single values use, because a secondary list is
 * the one place a *set* is the value (N110). **Empty means inherit**: the leading chip states the list the
 * movement would read — the nearest row above that names one, and which row that is — so *not stated* is
 * visible as an answer rather than as an empty field. The primary muscle is not offered: one set of the
 * same movement cannot count itself twice in the balance read (N122).
 *
 * Follows [ProgressionModeField]'s shape because the screen's function is at the length this project
 * allows, and the chips are a group a screen reader can read as one control set.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecondaryMusclesField(
    /** The movement's own list, empty for *not stated* (N403). */
    selected: Set<MuscleGroup>,
    /** The draft's primary muscle, which is not offered as a secondary of the same set (N122, N403). */
    primary: MuscleGroup?,
    /**
     * Every row above the movement, nearest first (ROADMAP N103).
     *
     * The nearest that names a list is what *not stated* reads, and naming that row is what makes the
     * inherit chip an answer rather than an empty field.
     */
    ancestors: List<Exercise>,
    onSelect: (Set<MuscleGroup>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val inherited = ancestors.firstOrNull { it.secondaryMuscles.isNotEmpty() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.Muscle.SECONDARY_FIELD),
    ) {
        Text(
            text = stringResource(R.string.exercise_detail_secondary),
            style = MaterialTheme.typography.bodyMedium,
        )
        FlowRow(
            modifier = Modifier
                .selectableGroup()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppFilterChip(
                selected = selected.isEmpty(),
                onClick = { onSelect(emptySet()) },
                label = inheritLabel(inherited?.secondaryMuscles.orEmpty(), inherited?.name),
                testTag = TestTags.Muscle.SECONDARY_INHERIT,
            )
            // Every muscle the taxonomy has, except the one the primary field already names (N403): the
            // list is the enum itself, so a group added later is offered without a second list here.
            MuscleGroup.entries.filter { it != primary }.forEach { muscle ->
                AppFilterChip(
                    selected = muscle in selected,
                    onClick = {
                        // One chip toggles one muscle: taking a pick back is the same tap, the rule the
                        // progression chips follow (N235).
                        onSelect(if (muscle in selected) selected - muscle else selected + muscle)
                    },
                    label = muscle.label,
                    testTag = TestTags.Muscle.secondaryOption(muscle.name),
                )
            }
        }
    }
}

/**
 * What the inherit chip says: the list that would be read, and where it comes from.
 *
 * Plain *Not stated* when nothing above names a list, because "reads nothing from nowhere" is not a
 * sentence a lifter can act on — the field is then the only way to state one.
 */
@Composable
private fun inheritLabel(inherited: List<MuscleGroup>, inheritedFrom: String?): String =
    if (inherited.isEmpty() || inheritedFrom == null) {
        stringResource(R.string.exercise_secondary_not_stated)
    } else {
        stringResource(
            R.string.exercise_secondary_not_stated_inherits,
            inherited.joinToString(", ") { it.label },
            inheritedFrom,
        )
    }
