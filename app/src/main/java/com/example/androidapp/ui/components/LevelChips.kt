package com.example.androidapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.androidapp.domain.model.Level

/**
 * The four levels as one choice (ROADMAP N381).
 *
 * A row of chips rather than a stepper. A level is a word the lifter already has, so picking one is a
 * single tap where stepping to it took up to nine, and all four are visible at once — a stepper showed
 * only the number it sat on and left the lifter to remember what 7 meant.
 *
 * The chips wrap because four words do not fit a phone dialog's width at every font scale, and a chip
 * whose label is ellipsized states nothing. [selected] may be null: a rating nobody gave is not a level,
 * and choosing the chip already on is how the caller hears "clear it" — the callback receives null.
 *
 * TalkBack would otherwise read "Low", then "Medium" with no idea what they are low *of*, so every chip
 * carries the statement it makes ("Quads, high") from [describe].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LevelChips(
    selected: Level?,
    onChoose: (Level?) -> Unit,
    testTag: (Level) -> String,
    describe: @Composable (Level) -> String,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Level.entries.forEach { level ->
            val description = describe(level)
            AppFilterChip(
                selected = selected == level,
                onClick = { onChoose(if (selected == level) null else level) },
                label = level.label,
                modifier = Modifier.semantics { contentDescription = description },
                testTag = testTag(level),
            )
        }
    }
}
