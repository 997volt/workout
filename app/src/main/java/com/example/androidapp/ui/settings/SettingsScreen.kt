package com.example.androidapp.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidapp.R
import com.example.androidapp.domain.RestTimer
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.BackupSchedule
import com.example.androidapp.domain.model.BackupSettings
import com.example.androidapp.domain.model.ProgressionMode
import com.example.androidapp.ui.components.AppCard
import com.example.androidapp.ui.components.AppFilterChip
import com.example.androidapp.ui.components.AppRow
import com.example.androidapp.ui.components.AppTextButton
import com.example.androidapp.ui.components.ClearEverythingDialog
import com.example.androidapp.ui.components.IconTile
import com.example.androidapp.ui.components.MessageSnackbar
import com.example.androidapp.ui.components.SectionHeader
import com.example.androidapp.ui.components.TabRootTopBar
import com.example.androidapp.ui.components.TestTags
import com.example.androidapp.ui.components.dataErrorMessage
import com.example.androidapp.ui.components.label
import com.example.androidapp.ui.theme.TileAccent
import com.example.androidapp.ui.transfer.DataTransferViewModel
import com.example.androidapp.ui.transfer.rememberDataTransferActions
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Five chips fit a phone's width; a sixth runs off it. */
private const val CHOICES_PER_ROW = 5

/**
 * The app's settings (ROADMAP N21), and the app's data (N43).
 *
 * One setting was the reason the screen existed: the default rest was a hardcoded 90 seconds that
 * nothing could change. The rest sound and keep-screen-on followed (N27), and export, import and
 * delete-everything moved here from the home overflow (N43) — they act on the whole database, which
 * is what this screen is about.
 */
@Composable
fun SettingsRoute(
    onOpenDiagnostics: () -> Unit,
    /**
     * A successful clear has emptied the store. The shell rebuilds the tabs' stacks so none can restore a
     * deleted program or session, and shows the confirmation on the new screen (B502). The outcome is
     * acknowledged before this runs, so the replacement composition cannot replay it.
     */
    onResetNavigation: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    transferViewModel: DataTransferViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingImport by transferViewModel.pendingImport.collectAsStateWithLifecycle()
    val passwordDraft by transferViewModel.passwordDraft.collectAsStateWithLifecycle()
    val encryptedImportError by transferViewModel.encryptedImportError.collectAsStateWithLifecycle()
    val decrypting by transferViewModel.decrypting.collectAsStateWithLifecycle()

    // The data actions report into a snackbar and a held failure, the shape the home screen used
    // before they moved (F7, F8). The clear runs in the ViewModel (B456), so its one-shot outcome is
    // observed here rather than awaited by a composition scope a rotation would cancel.
    // Saveable so a rotation after the clear (or another transfer) has answered still shows the
    // sentence (B456/N323): a String survives a Bundle; the DataError that produced it does not.
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val clearing by transferViewModel.clearing.collectAsStateWithLifecycle()
    val clearOutcome by transferViewModel.clearOutcome.collectAsStateWithLifecycle()
    val transferActions = rememberDataTransferActions(transferViewModel) { message = it }
    SettingsTransferDialogs(
        pendingImport = pendingImport,
        passwordDraft = passwordDraft,
        encryptedImportError = encryptedImportError,
        decrypting = decrypting,
        onConfirmImport = transferViewModel::confirmImport,
        onCancelImport = transferViewModel::cancelImport,
        onPasswordChange = transferViewModel::onPasswordChanged,
        onConfirmationChange = transferViewModel::onConfirmationChanged,
        onConfirmPassword = { transferViewModel.onConfirmPassword(transferActions.exportEncrypted) },
        onDismissPassword = transferViewModel::onDismissPassword,
    )
    val notFoundText = stringResource(R.string.workout_error_not_found)
    val storageText = stringResource(R.string.workout_error_storage)
    ClearOutcomeEffect(
        outcome = clearOutcome,
        onClear = { transferViewModel.onClearOutcomeShown().also { onResetNavigation() } },
        onFail = { message = dataErrorMessage(it, notFound = notFoundText, storage = storageText) },
        onAcknowledge = transferViewModel::onClearOutcomeShown,
    )
    val chooseBackupFolder = rememberBackupFolderPicker(
        currentFolder = state.backup.folder,
        onChoose = viewModel::onChooseBackupFolder,
    )

    SettingsScreen(
        state = state,
        onSetDefaultRest = viewModel::onSetDefaultRest,
        onSetRestCue = viewModel::onSetRestCue,
        onSetKeepScreenOn = viewModel::onSetKeepScreenOn,
        onSetRestTimer = viewModel::onSetRestTimer,
        onSetProgressionMode = viewModel::onSetProgressionMode,
        onSetWeightUnit = viewModel::onSetWeightUnit,
        onSetDeloadSuggestion = viewModel::onSetDeloadSuggestion,
        onEnableBackup = viewModel::onEnableBackup,
        onSetBackupSchedule = viewModel::onSetBackupSchedule,
        onChooseBackupFolder = chooseBackupFolder,
        onBackupNow = viewModel::onBackupNow,
        onExportData = transferActions.export,
        onEncryptExport = transferViewModel::onRequestExportPassword,
        onImportData = transferActions.import,
        onOpenDiagnostics = onOpenDiagnostics,
        onClearData = transferViewModel::startClear, clearing = clearing,
        message = message,
        onDismissMessage = { message = null },
        onDismissError = viewModel::onErrorShown,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSetDefaultRest: (Int) -> Unit,
    onSetRestCue: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetRestTimer: (Boolean) -> Unit,
    onSetProgressionMode: (ProgressionMode) -> Unit,
    onSetWeightUnit: (WeightUnit) -> Unit,
    onSetDeloadSuggestion: (Int) -> Unit,
    onEnableBackup: (Boolean) -> Unit,
    onSetBackupSchedule: (BackupSchedule) -> Unit,
    onChooseBackupFolder: () -> Unit,
    onExportData: () -> Unit,
    onEncryptExport: () -> Unit,
    onImportData: () -> Unit,
    onClearData: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier,
    /** A clear is running; the data row is disabled until it answers (B456). */
    clearing: Boolean = false,
    message: String? = null,
    onBackupNow: () -> Unit = {},
    onDismissError: () -> Unit = {},
) {
    var confirmingClear by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    // A write failure is a snackbar, not the last child of the long scroll (B354): at the bottom it could be
    // off-screen and unannounced. Dismissing it acknowledges it, which clears the ViewModel's error.
    MessageSnackbar(
        message = message ?: state.error?.let { dataErrorMessage(it) },
        hostState = snackbarHostState,
        onDismiss = {
            onDismissMessage()
            onDismissError()
        },
    )

    ClearConfirmation(
        visible = confirmingClear && !clearing,
        onExport = onExportData,
        onConfirm = {
            confirmingClear = false
            onClearData()
        },
        onDismiss = { confirmingClear = false },
    )

    Scaffold(
        modifier = modifier.fillMaxSize().testTag(TestTags.SETTINGS_SCREEN),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TabRootTopBar(title = stringResource(R.string.settings_title))
        },
    ) { innerPadding ->
        SettingsBody(
            state = state,
            onSetDefaultRest = onSetDefaultRest,
            onSetRestCue = onSetRestCue,
            onSetKeepScreenOn = onSetKeepScreenOn,
            onSetRestTimer = onSetRestTimer,
            onSetProgressionMode = onSetProgressionMode,
            onSetWeightUnit = onSetWeightUnit,
            onSetDeloadSuggestion = onSetDeloadSuggestion,
            onEnableBackup = onEnableBackup,
            onSetBackupSchedule = onSetBackupSchedule,
            onChooseBackupFolder = onChooseBackupFolder,
            onBackupNow = onBackupNow,
            onExportData = onExportData,
            onEncryptExport = onEncryptExport,
            onImportData = onImportData,
            onClearData = { confirmingClear = true },
            onOpenDiagnostics = onOpenDiagnostics,
            clearing = clearing,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * The scrollable settings content, split out so the screen stays a scaffold (ROADMAP N43).
 *
 * The Data section is last, so the rest choices stay where the screen's first user left them and
 * the irreversible action sits at the bottom.
 */
@Composable
private fun SettingsBody(
    state: SettingsUiState,
    onSetDefaultRest: (Int) -> Unit,
    onSetRestCue: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetRestTimer: (Boolean) -> Unit,
    onSetProgressionMode: (ProgressionMode) -> Unit,
    onSetWeightUnit: (WeightUnit) -> Unit,
    onSetDeloadSuggestion: (Int) -> Unit,
    onEnableBackup: (Boolean) -> Unit,
    onSetBackupSchedule: (BackupSchedule) -> Unit,
    onChooseBackupFolder: () -> Unit,
    onBackupNow: () -> Unit,
    onExportData: () -> Unit,
    onEncryptExport: () -> Unit,
    onImportData: () -> Unit,
    onClearData: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
    clearing: Boolean = false,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // The unit comes first: it is the one preference that changes what every other screen
        // says, rather than how this one behaves (ROADMAP N64).
        WeightUnitSection(
            state = state,
            onSetWeightUnit = onSetWeightUnit,
        )
        RestDefaultSection(
            state = state,
            onSetDefaultRest = onSetDefaultRest,
        )
        WorkoutSwitches(
            state = state,
            onSetRestCue = onSetRestCue,
            onSetKeepScreenOn = onSetKeepScreenOn,
            onSetRestTimer = onSetRestTimer,
            onSetProgressionMode = onSetProgressionMode,
        )
        DeloadSuggestionSection(
            state = state,
            onSetDeloadSuggestion = onSetDeloadSuggestion,
        )
        // Backup sits with the data it copies, above the one action that can cost the user something: the
        // export below is still the hand-made copy, and this is the one that happens on its own (ROADMAP N218).
        BackupSection(
            state = state,
            onEnableBackup = onEnableBackup,
            onSetSchedule = onSetBackupSchedule,
            onChooseFolder = onChooseBackupFolder,
            onBackupNow = onBackupNow,
        )
        // Support sits above Data so the one irreversible action keeps the screen's last slot (N43).
        SupportSection(onOpenDiagnostics = onOpenDiagnostics)
        DataSection(
            onExport = onExportData,
            onEncryptExport = onEncryptExport,
            onImport = onImportData,
            onClear = onClearData,
            clearing = clearing,
        )
    }
}

/**
 * The typed confirmation behind the clear, split out so the screen stays a scaffold (N43).
 *
 * Split rather than inlined because the screen around it is at the length this project allows, and
 * because "is it open" is one boolean and one dialog wherever it is shown.
 */
@Composable
private fun ClearConfirmation(
    visible: Boolean,
    onExport: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    ClearEverythingDialog(
        onExport = onExport,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

/**
 * The way to the records a local-only app keeps instead of a crash reporter (ROADMAP N244).
 */
@Composable
private fun SupportSection(
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionHeader(text = stringResource(R.string.settings_support_title))
        AppCard {
            AppRow(
                headline = stringResource(R.string.settings_diagnostics),
                supporting = stringResource(R.string.settings_diagnostics_hint),
                leading = { IconTile(icon = Icons.Filled.Info, accent = TileAccent.Sky) },
                onClick = onOpenDiagnostics,
                onClickLabel = stringResource(R.string.settings_diagnostics_open),
                testTag = TestTags.SETTINGS_DIAGNOSTICS,
            )
        }
    }
}

/**
 * The app's data: export, import and the one irreversible action (ROADMAP N43).
 *
 * Delete-everything is last and coloured, because it is still the one entry that can cost the user
 * something; the typed confirmation behind it is the guard, and the export inside that dialog is
 * the only thing platform backup being off leaves to survive it.
 */
@Composable
private fun DataSection(
    onExport: () -> Unit,
    onEncryptExport: () -> Unit,
    onImport: () -> Unit,
    onClear: () -> Unit,
    clearing: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionHeader(text = stringResource(R.string.settings_data_title))
        AppCard {
            AppRow(
                headline = stringResource(R.string.transfer_export),
                supporting = stringResource(R.string.settings_data_export_hint),
                leading = { IconTile(icon = Icons.Filled.Upload, accent = TileAccent.Sky) },
                onClick = onExport,
                onClickLabel = stringResource(R.string.transfer_export),
                testTag = TestTags.DATA_EXPORT,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            AppRow(
                headline = stringResource(R.string.settings_data_export_encrypted),
                supporting = stringResource(R.string.settings_data_export_encrypted_hint),
                leading = { IconTile(icon = Icons.Filled.Lock, accent = TileAccent.Indigo) },
                onClick = onEncryptExport,
                onClickLabel = stringResource(R.string.settings_data_export_encrypted),
                testTag = TestTags.DATA_EXPORT_ENCRYPTED,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            AppRow(
                headline = stringResource(R.string.transfer_import),
                supporting = stringResource(R.string.settings_data_import_hint),
                leading = { IconTile(icon = Icons.Filled.Download, accent = TileAccent.Indigo) },
                onClick = onImport,
                onClickLabel = stringResource(R.string.transfer_import),
                testTag = TestTags.DATA_IMPORT,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            AppRow(
                headline = stringResource(R.string.clear_menu),
                supporting = stringResource(R.string.settings_data_clear_hint),
                leading = { IconTile(icon = Icons.Filled.Delete, accent = TileAccent.Coral) },
                onClick = onClear.takeUnless { clearing },
                onClickLabel = stringResource(R.string.clear_menu),
                testTag = TestTags.SETTINGS_CLEAR_DATA,
                headlineColor = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * The backup that writes itself (ROADMAP N218).
 *
 * The switch gates the whole card: off hides the period, the folder and the date, because none of them mean
 * anything until something is going to write. On with no folder is a state the row **says** rather than one
 * the launcher quietly fails to reach, which is the difference between a setting that is off and a backup that
 * appears to be on and is not.
 */
@Composable
private fun BackupSection(
    state: SettingsUiState,
    onEnableBackup: (Boolean) -> Unit,
    onSetSchedule: (BackupSchedule) -> Unit,
    onChooseFolder: () -> Unit,
    onBackupNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionHeader(text = stringResource(R.string.settings_backup_title))
        AppCard {
            SettingSwitch(
                label = stringResource(R.string.settings_backup_enable),
                hint = stringResource(R.string.settings_backup_enable_hint),
                checked = state.backup.enabled,
                onCheckedChange = onEnableBackup,
                testTag = TestTags.SETTINGS_BACKUP_SWITCH,
            )
            if (state.backup.enabled) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BackupPeriodChoice(schedule = state.backup.schedule, onSelect = onSetSchedule)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                AppRow(
                    headline = stringResource(R.string.settings_backup_folder),
                    supporting = state.backup.folder?.label?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.settings_backup_folder_none),
                    leading = { IconTile(icon = Icons.Filled.Folder, accent = TileAccent.Indigo) },
                    onClick = onChooseFolder,
                    onClickLabel = stringResource(R.string.settings_backup_folder_pick),
                    testTag = TestTags.SETTINGS_BACKUP_FOLDER,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BackupStatus(
                    backup = state.backup,
                    onBackupNow = onBackupNow,
                    busy = state.backupRunning,
                )
            }
        }
    }
}

/** The period, as chips: three named periods rather than a number of days (ROADMAP N218). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackupPeriodChoice(
    schedule: BackupSchedule,
    onSelect: (BackupSchedule) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = stringResource(R.string.settings_backup_schedule), style = MaterialTheme.typography.bodyLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            BackupSchedule.entries.forEach { option ->
                AppFilterChip(
                    selected = option == schedule,
                    onClick = { onSelect(option) },
                    label = stringResource(backupScheduleLabel(option)),
                    testTag = TestTags.settingsBackupSchedule(option.name),
                )
            }
        }
    }
}

@Composable
private fun BackupNowButton(onClick: () -> Unit, busy: Boolean, modifier: Modifier = Modifier) {
    AppTextButton(
        onClick = onClick,
        enabled = !busy,
        modifier = modifier.testTag(TestTags.SETTINGS_BACKUP_NOW),
    ) {
        Text(
            stringResource(
                if (busy) R.string.settings_backup_now_running else R.string.settings_backup_now,
            ),
        )
    }
}

/**
 * When a copy last landed, or why the last attempt did not (ROADMAP N218).
 *
 * A failure keeps the last success on screen beside it: "the last backup failed" alone leaves someone unable
 * to tell whether they lost a week or a minute, and the date is the answer to that question.
 */
@Composable
private fun BackupStatus(
    backup: BackupSettings,
    onBackupNow: () -> Unit,
    busy: Boolean,
    modifier: Modifier = Modifier,
) {
    val lastSuccess = backup.lastSuccessAt?.let { instant ->
        remember(instant) {
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withZone(ZoneId.systemDefault())
                .format(instant)
        }
    }
    Column(modifier = modifier.padding(16.dp).testTag(TestTags.SETTINGS_BACKUP_LAST)) {
        when {
            backup.failed -> {
                Text(
                    text = stringResource(R.string.settings_backup_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                lastSuccess?.let { date ->
                    Text(
                        text = stringResource(R.string.settings_backup_last_success, date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            lastSuccess != null -> Text(
                text = stringResource(R.string.settings_backup_last, lastSuccess),
                style = MaterialTheme.typography.bodyMedium,
            )

            else -> Text(
                text = stringResource(R.string.settings_backup_never),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(
                if (backup.folder == null) R.string.settings_backup_no_folder else R.string.settings_backup_kept,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (backup.folder != null) {
            BackupNowButton(onClick = onBackupNow, busy = busy, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

private fun backupScheduleLabel(schedule: BackupSchedule): Int = when (schedule) {
    BackupSchedule.DAILY -> R.string.settings_backup_daily
    BackupSchedule.WEEKLY -> R.string.settings_backup_weekly
    BackupSchedule.MONTHLY -> R.string.settings_backup_monthly
}

/** One row of rest choices, each one tap. */
@Composable
private fun RestChoiceRow(
    choices: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Wrapping rather than a Row (N366): five `m:ss` chips fit a phone's width at the default font, but
    // at a large one the last values were clipped instead of moving to a second line.
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { seconds ->
            AppFilterChip(
                selected = seconds == selected,
                onClick = { onSelect(seconds) },
                label = RestTimer.format(seconds),
                testTag = TestTags.settingRest(seconds),
            )
        }
    }
}

/**
 * The three answers to "what does *Done* do with the step a plan earned" (P3.17).
 *
 * A switch could say ask or not ask; it could not say *answer it for me*, which is the middle a lifter
 * wants. The chips are a choice rather than a toggle, and each is addressed by its mode name.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingProgressionMode(
    label: String,
    hint: String,
    mode: ProgressionMode,
    onSetMode: (ProgressionMode) -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
        )
        // Wrapping rather than a Row: "Apply at Done" is a long label, and a Row clips it at a large font
        // instead of moving it to a second line (N169).
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProgressionMode.entries.forEach { option ->
                FilterChip(
                    selected = option == mode,
                    onClick = { onSetMode(option) },
                    label = { Text(stringResource(progressionModeLabel(option))) },
                    modifier = Modifier.testTag(TestTags.settingsProgressionMode(option.name)),
                )
            }
        }
    }
}

private fun progressionModeLabel(mode: ProgressionMode): Int = when (mode) {
    ProgressionMode.SUGGEST -> R.string.settings_progression_suggest
    ProgressionMode.APPLY_AT_DONE -> R.string.settings_progression_apply
    ProgressionMode.OFF -> R.string.settings_progression_off
}

/** A labelled switch, with the sentence that says what turning it on does. */
@Composable
private fun SettingSwitch(
    label: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                // The label is a sibling, so without this TalkBack says "On, switch" (B353).
                modifier = Modifier
                    .testTag(testTag)
                    .semantics { contentDescription = label },
            )
        }
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The switches that change how a workout behaves (ROADMAP N27, N44, N66). */
@Composable
private fun WorkoutSwitches(
    state: SettingsUiState,
    onSetRestCue: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetRestTimer: (Boolean) -> Unit,
    onSetProgressionMode: (ProgressionMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        // Progression leads the card: it is the one setting here that decides whether the app edits a plan,
        // and the rest are about the timer the workout screen runs on.
        SettingProgressionMode(
            label = stringResource(R.string.settings_progression),
            hint = stringResource(R.string.settings_progression_hint),
            mode = state.progressionMode,
            onSetMode = onSetProgressionMode,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingSwitch(
            label = stringResource(R.string.settings_rest_timer),
            hint = stringResource(R.string.settings_rest_timer_hint),
            checked = state.restTimerEnabled,
            onCheckedChange = onSetRestTimer,
            testTag = TestTags.SETTINGS_REST_TIMER,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingSwitch(
            label = stringResource(R.string.settings_rest_cue),
            hint = stringResource(R.string.settings_rest_cue_hint),
            checked = state.restCueEnabled,
            onCheckedChange = onSetRestCue,
            testTag = TestTags.SETTINGS_REST_CUE,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingSwitch(
            label = stringResource(R.string.settings_keep_screen_on),
            hint = stringResource(R.string.settings_keep_screen_on_hint),
            checked = state.keepScreenOn,
            onCheckedChange = onSetKeepScreenOn,
            testTag = TestTags.SETTINGS_KEEP_SCREEN_ON,
        )
    }
}

/**
 * The unit every weight is shown and typed in (ROADMAP N64).
 *
 * Two chips rather than a switch: a switch has an on and an off, and these are two names for the same
 * setting. An exercise may override it for itself, which is said here rather than left to be found.
 */
@Composable
private fun WeightUnitSection(
    state: SettingsUiState,
    onSetWeightUnit: (WeightUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.settings_weight_unit),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.settings_weight_unit_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WeightUnit.entries.forEach { unit ->
                AppFilterChip(
                    selected = unit == state.weightUnit,
                    onClick = { onSetWeightUnit(unit) },
                    label = unit.label(),
                    testTag = unit.chipTag(),
                )
            }
        }
    }
}

/** The tag the chip for one unit answers to (ROADMAP N64). */
private fun WeightUnit.chipTag(): String = when (this) {
    WeightUnit.KILOGRAMS -> TestTags.SETTINGS_WEIGHT_UNIT_KG
    WeightUnit.POUNDS -> TestTags.SETTINGS_WEIGHT_UNIT_LB
}

/** The default rest: what is in force, what it means, and the choices (ROADMAP N21). */
@Composable
private fun RestDefaultSection(
    state: SettingsUiState,
    onSetDefaultRest: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.settings_rest_title),
            style = MaterialTheme.typography.titleMedium,
        )
        // The current value is the loudest thing in the card: it is the answer to the question
        // the section's title asks, and the chips below are only how you change it.
        Text(
            text = stringResource(
                R.string.settings_rest_current,
                RestTimer.format(state.defaultRestSeconds),
            ),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 4.dp)
                .testTag(TestTags.SETTINGS_REST_CURRENT),
        )
        Text(
            text = stringResource(R.string.settings_rest_explainer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.choices.chunked(CHOICES_PER_ROW).forEach { row ->
                RestChoiceRow(
                    choices = row,
                    selected = state.defaultRestSeconds,
                    onSelect = onSetDefaultRest,
                )
            }
        }
    }
}
