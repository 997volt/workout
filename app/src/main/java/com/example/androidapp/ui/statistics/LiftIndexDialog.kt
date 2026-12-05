package com.example.androidapp.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.androidapp.R
import com.example.androidapp.domain.headsOthers
import com.example.androidapp.ui.components.AppRow
import com.example.androidapp.ui.components.AppTextButton
import com.example.androidapp.ui.components.SectionHeader
import com.example.androidapp.ui.components.TestTags

/**
 * Which lift an Exercise metric is about (ROADMAP N35, N394).
 *
 * Only shown when the metric needs one, and only the library's names: the same list the library screen
 * offers, because a second way to name a lift would be a second thing to keep in step.
 *
 * The control is unchanged; what it opens is the index ([LiftIndex]) rather than a menu of the whole
 * library. [acceptsHead] is the chosen metric's own answer (ROADMAP N97, B98), and it is what the family
 * label is gated on: a movement is always the one lift it is, while a **category** reads as a family only
 * where the metric reads one. The offered rows are already filtered by the ViewModel; this only draws them.
 */
@Composable
internal fun LiftPicker(
    index: LiftIndex,
    acceptsHead: Boolean,
    onSelectExercise: (String) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val selected = index.current?.exercise

    Column {
        AppTextButton(
            onClick = { open = true },
            modifier = Modifier.testTag(TestTags.Statistics.LIFT),
        ) {
            // A category reads as a family rather than as another lift (ROADMAP N97, N110): choosing it is
            // choosing every movement filed under it, and a name alone would promise one lift's numbers.
            val chosenFamily = acceptsHead && selected?.headsOthers == true
            Text(
                text = when {
                    selected == null -> stringResource(R.string.statistics_choose_lift)
                    chosenFamily -> stringResource(R.string.statistics_lift_family, selected.name)
                    else -> selected.name
                },
            )
        }

        if (open) {
            LiftIndexDialog(
                index = index,
                acceptsHead = acceptsHead,
                onSelect = { id ->
                    open = false
                    onSelectExercise(id)
                },
                onDismiss = { open = false },
            )
        }
    }
}

/**
 * The library as a searchable index, given the window (ROADMAP N394).
 *
 * A dialog rather than a route, the same choice the expanded figure makes (N201): choosing a lift is a
 * moment inside the series, and leaving the screen for it would lose the range and metric just chosen. It
 * takes the full height because the list is the library — a platform-width menu against a chart is what
 * the per-lift list had outgrown.
 *
 * The current lift is pinned, then the movements with history newest trained first, then the rest behind
 * *All movements*. **A query searches all of them whatever the disclosure shows**, and the search and the
 * disclosure survive a rotation with the dialog (B349).
 */
@Composable
internal fun LiftIndexDialog(
    index: LiftIndex,
    acceptsHead: Boolean,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var allShown by rememberSaveable { mutableStateOf(false) }
    val searching = query.isNotBlank()
    val matches = index.matching(query)
    val title = stringResource(R.string.statistics_lift_title)

    Dialog(
        onDismissRequest = onDismiss,
        // The default width would wrap a library's names mid-word; the index is the screen's list for a
        // moment, so it gets the window for one rather than a menu's column.
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag(TestTags.Statistics.LIFT_PICKER)
                // Named as a pane, not only as a heading inside it (N206): a window with a search field and
                // a close button but no name is one a screen reader calls "dialog" and nothing else.
                .semantics { paneTitle = title },
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                LiftIndexHeader(title = title, onDismiss = onDismiss)
                LiftSearchField(query = query, onQueryChange = { query = it })
                LiftIndexBody(
                    index = index,
                    matches = matches,
                    searching = searching,
                    acceptsHead = acceptsHead,
                    allShown = allShown,
                    onToggleAll = { allShown = !allShown },
                    onSelect = onSelect,
                    // The list is what the window is for, so it takes the room the header and the search do
                    // not (the weight is a ColumnScope modifier, which is why it arrives from here).
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * The dialog's name and the way out, above the search so neither is scrolled away (N206).
 *
 * A pane title names the window and this Text names it for a sighted reader; a dialog with a search field
 * and a close button but no name is one a screen reader calls "dialog" and nothing else.
 */
@Composable
private fun LiftIndexHeader(title: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag(TestTags.Statistics.LIFT_TITLE),
        )
        AppTextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag(TestTags.Statistics.LIFT_CLOSE),
        ) {
            Text(stringResource(R.string.action_close))
        }
    }
}

/** The filter over every name and family in the library (N394). */
@Composable
private fun LiftSearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        label = { Text(stringResource(R.string.statistics_lift_search)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag(TestTags.Statistics.LIFT_SEARCH),
    )
}

/**
 * What the dialog lists: the search's hits, or the index's three groups (N394).
 *
 * The search's rows say **which family they came from**, the rule the metric menu set for its groups
 * (N198, B210): a hit found by a category's name would otherwise be a lift with no visible reason to be
 * there. While browsing, a family is not repeated under every row — the trained list is read for its order,
 * not for its categories.
 */
@Composable
private fun LiftIndexBody(
    index: LiftIndex,
    matches: List<LiftOption>,
    searching: Boolean,
    acceptsHead: Boolean,
    allShown: Boolean,
    onToggleAll: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.Statistics.LIFT_LIST),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (searching) {
            if (matches.isEmpty()) {
                item(key = "no-matches") {
                    Text(
                        text = stringResource(R.string.statistics_lift_no_matches),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .testTag(TestTags.Statistics.LIFT_NO_MATCHES),
                    )
                }
            } else {
                items(matches, key = { it.exercise.id }) { option ->
                    LiftOptionRow(option, acceptsHead, showFamily = true, onSelect = onSelect)
                }
            }
        } else {
            index.current?.let { current ->
                item(key = "current-heading") {
                    SectionHeader(stringResource(R.string.statistics_lift_current))
                }
                item(key = "current") {
                    LiftOptionRow(current, acceptsHead, showFamily = false, onSelect = onSelect)
                }
            }
            if (index.trained.isNotEmpty()) {
                item(key = "trained-heading") {
                    SectionHeader(stringResource(R.string.statistics_lift_trained))
                }
                items(index.trained, key = { it.exercise.id }) { option ->
                    LiftOptionRow(option, acceptsHead, showFamily = false, onSelect = onSelect)
                }
            }
            // Nothing above the rest — no current lift, no history — means nothing is being disclosed: the
            // alphabetical library is the picker, and a control that only opens it would be a picker that
            // opens on one row. This is also the state a failed recency read falls back to (N394).
            val disclosesRest = index.current != null || index.trained.isNotEmpty()
            if (index.rest.isNotEmpty() && disclosesRest) {
                item(key = "all") {
                    AllMovementsToggle(expanded = allShown, onToggle = onToggleAll)
                }
            }
            if (index.rest.isNotEmpty() && (allShown || !disclosesRest)) {
                items(index.rest, key = { it.exercise.id }) { option ->
                    LiftOptionRow(option, acceptsHead, showFamily = false, onSelect = onSelect)
                }
            }
        }
    }
}

/**
 * One lift, named, with why it is a family when it heads one (ROADMAP N97, N394).
 *
 * [showFamily] is the search's answer: a hit is shown with the category that matched it, so a query that
 * found a lift through its family does not look like a mistake. A head says *All in this family* instead,
 * because that is what choosing it draws.
 */
@Composable
private fun LiftOptionRow(
    option: LiftOption,
    acceptsHead: Boolean,
    showFamily: Boolean,
    onSelect: (String) -> Unit,
) {
    val headsFamily = acceptsHead && option.exercise.headsOthers
    val supporting = when {
        headsFamily -> stringResource(R.string.statistics_lift_all_in_family)
        showFamily -> option.family
        else -> null
    }
    AppRow(
        headline = option.exercise.name,
        supporting = supporting,
        onClick = { onSelect(option.exercise.id) },
        // A row's name says what the lift is, not what the tap does (B21).
        onClickLabel = stringResource(R.string.statistics_lift_choose, option.exercise.name),
        testTag = TestTags.Statistics.lift(option.exercise.id),
    )
}

/**
 * The disclosure the untrained rest waits behind (N394).
 *
 * It states whether it is open for a screen reader the same way the readings' disclosure does (N221): the
 * label says what the rows are, and a state the reader cannot see is announced rather than left to the
 * arrow, which is only a picture.
 */
@Composable
private fun AllMovementsToggle(expanded: Boolean, onToggle: () -> Unit) {
    val collapsedState = stringResource(R.string.statistics_readings_collapsed)
    val expandedState = stringResource(R.string.statistics_readings_expanded)
    AppTextButton(
        onClick = onToggle,
        modifier = Modifier
            .testTag(TestTags.Statistics.LIFT_ALL)
            .semantics { stateDescription = if (expanded) expandedState else collapsedState },
    ) {
        Text(stringResource(R.string.statistics_lift_all))
        Icon(
            imageVector = if (expanded) {
                Icons.Filled.KeyboardArrowUp
            } else {
                Icons.Filled.KeyboardArrowDown
            },
            // The label beside it already says what this is; a description would make TalkBack repeat it.
            contentDescription = null,
        )
    }
}
