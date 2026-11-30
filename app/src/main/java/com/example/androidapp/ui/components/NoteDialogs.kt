package com.example.androidapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.androidapp.R

/**
 * A skippable note: a title, an optional line of explanation, a text box, and an optional secondary
 * button that says *Cancel* on an edit. The workout comment has no secondary button at all (N391): one
 * *Save* is the whole action, and an empty Save finishes without a comment.
 *
 * Extracted at its second caller (ROADMAP F8): the readiness note (N4) and the
 * workout comment (N11) are the same dialog with different words, and the second one
 * is what the rule waits for. The strings and the test tags come from the caller, so
 * each keeps its own vocabulary and its own tags.
 *
 * [content] is an optional block rendered **below** the text box (ROADMAP N62): the readiness
 * dialog's sore-muscle list is its first caller, and it belongs under the free-text line rather than
 * beside it. The shared dialog owns neither that block's state nor its wording, and a caller that
 * passes nothing gets exactly the dialog it had before.
 *
 * The field is `rememberSaveable`, so a rotation mid-sentence does not throw the note
 * away — and both callers treat dismissal as "skip", never as a write. [dismissTag] and
 * [dismissLabel] are both null when the dialog has only its confirm action (N391).
 */
@Composable
fun NoteDialog(
    title: String,
    body: String?,
    initialNote: String,
    label: String,
    fieldTag: String,
    saveTag: String,
    dismissTag: String?,
    dismissLabel: String?,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null,
) {
    var note by rememberSaveable { mutableStateOf(initialNote) }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                body?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth().testTag(fieldTag),
                    label = { Text(label) },
                    minLines = 2,
                )
                content?.invoke()
            }
        },
        confirmButton = {
            AppTextButton(
                modifier = Modifier.testTag(saveTag),
                onClick = { onSave(note.trim().ifEmpty { null }) },
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            val tag = dismissTag
            val text = dismissLabel
            if (tag != null && text != null) {
                AppTextButton(modifier = Modifier.testTag(tag), onClick = onDismiss) {
                    Text(text)
                }
            }
        },
    )
}

/**
 * The session's readiness (ROADMAP N4): the edit reached from the workout header.
 *
 * **The header row is the only way in** since N140 retired the prompt a new workout used to open with, so the
 * dialog's own dismiss is the whole of closing it.
 *
 * **The note is all it is.** The sore-muscle list sat beside it until N113, when soreness moved to the
 * day's own record in the measurements screen: it is a fact about the body's recovery rather than about
 * the workout, and on a session it could only exist on a day that was trained — the rest day, when it is
 * the thing worth writing down, had nowhere to put it. A session that recorded one before the move keeps
 * it, and history still reads it.
 */
@Composable
fun ReadinessNoteDialog(
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    NoteDialog(
        title = stringResource(R.string.readiness_edit_title),
        // Nothing prompts this dialog any more (N140), so it never carries the prompt's own body text.
        body = null,
        initialNote = initialNote,
        label = stringResource(R.string.readiness_label),
        fieldTag = TestTags.READINESS_NOTE,
        saveTag = TestTags.READINESS_SAVE,
        dismissTag = TestTags.READINESS_DISMISS,
        dismissLabel = stringResource(R.string.action_cancel),
        onDismiss = onDismiss,
        onSave = onSave,
        modifier = modifier,
    )
}

/**
 * The workout's own comment, asked for once when it is finished (ROADMAP N11).
 *
 * **One action, *Save* (N391).** The comment is optional, but *Skip* beside *Save* was two buttons for
 * one finish: an empty Save writes no note and finishes exactly as Skip did, and the dialog's dismiss
 * (outside tap/back) is still there for the lifter who does not want to touch the field. The readiness
 * edit keeps its *Cancel* — the absence of a secondary action is this prompt's, not the shared dialog's.
 */
@Composable
fun WorkoutNoteDialog(
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    NoteDialog(
        title = stringResource(R.string.workout_note_title),
        body = stringResource(R.string.workout_note_body),
        initialNote = "",
        label = stringResource(R.string.workout_note_label),
        fieldTag = TestTags.WORKOUT_NOTE,
        saveTag = TestTags.WORKOUT_NOTE_SAVE,
        dismissTag = null,
        dismissLabel = null,
        onDismiss = onDismiss,
        onSave = onSave,
        modifier = modifier,
    )
}
