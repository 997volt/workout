package com.example.androidapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.androidapp.domain.model.Level

/**
 * One level, stated between a −/+ pair (ROADMAP N381, N8, N62, N63).
 *
 * The 1–10 stepper's shape over the four levels: one value on screen, stepped one level at a time,
 * with the ends disabled so the scale cannot be left by holding a button down. The two **picked-site
 * lists** share it — a sore muscle's row and a painful joint's — because a picked site always states a
 * level and its row has no fifth choice to make. Muscle feel is not one of them: its absence is a real
 * answer, so it is chosen from chips instead (N381's *None*).
 *
 * The value is a word rather than a number, so the field is wider than a point on the old scale and
 * gives the label beside it less room; [textAlign] keeps the buttons from moving as "Low" becomes
 * "Very high". TalkBack would otherwise read only the word, so [valueDescription] states what it is a
 * level of ("Left knee, high").
 */
@Composable
internal fun LevelStepper(
    selected: Level,
    onSelect: (Level) -> Unit,
    tags: LevelStepperTags,
    decreaseDescription: String,
    increaseDescription: String,
    valueDescription: String,
    modifier: Modifier = Modifier,
) {
    val index = Level.entries.indexOf(selected)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { onSelect(Level.entries[index - 1]) },
            enabled = index > 0,
            modifier = Modifier.testTag(tags.decrease),
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = decreaseDescription,
            )
        }
        Text(
            text = selected.label,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(min = LEVEL_VALUE_MIN_WIDTH)
                .testTag(tags.value)
                .semantics { contentDescription = valueDescription },
        )
        IconButton(
            onClick = { onSelect(Level.entries[index + 1]) },
            enabled = index < Level.entries.lastIndex,
            modifier = Modifier.testTag(tags.increase),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = increaseDescription,
            )
        }
    }
}

/** The three controls of one [LevelStepper], named by the rating they act on. */
internal data class LevelStepperTags(
    val decrease: String,
    val value: String,
    val increase: String,
)

/** Wide enough for "Very high" at the default font scale, so the pair does not shift under the thumb. */
private val LEVEL_VALUE_MIN_WIDTH = 72.dp
