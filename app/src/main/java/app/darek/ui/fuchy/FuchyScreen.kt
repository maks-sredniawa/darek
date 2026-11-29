package app.darek.ui.fuchy

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.darek.R
import app.darek.fuchy.Fucha
import app.darek.fuchy.WrittenReply
import app.darek.listen.Command
import app.darek.listen.Persona
import app.darek.speak.PolishPhonemes
import app.darek.theme.Spacing
import app.darek.ui.appViewModelExtras
import app.darek.ui.common.CheckSwitch
import app.darek.ui.common.DetailScaffold
import app.darek.ui.common.LinkRow
import app.darek.ui.common.LinkTarget
import app.darek.ui.common.SectionHeader
import app.darek.ui.support.SupportConfig
import kotlinx.coroutines.launch

/** Darek's own fucha, then the installed ones, then the way to add one (phase-F.md, checkpoint C). */
@Composable
fun FuchyScreen(
    onBack: () -> Unit,
    onInstall: (Uri) -> Unit,
    onPickCity: (fuchaId: String, switchOn: Boolean) -> Unit,
    onOpenPage: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FuchyViewModel = viewModel(factory = FuchyViewModel.Factory, extras = appViewModelExtras()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val context = LocalContext.current
    val noMailApp = stringResource(R.string.support_no_mail_app_write_to, SupportConfig.SUPPORT_ADDRESS)
    val report: (Fucha) -> Unit = { fucha ->
        if (!context.reportFucha(fucha)) scope.launch { snackbars.showSnackbar(noMailApp) }
    }
    // Refused, the Number stays: the dial then fails out loud and in the notification, and Settings warns.
    val askToCall = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(viewModel) {
        viewModel.events.collect {
            when (it) {
                is FuchyEvent.SwitchedOff ->
                    snackbars.showSnackbar(resources.getString(R.string.fuchy_switched_off, it.off.name, it.by.name))
                is FuchyEvent.Blocked ->
                    snackbars.showSnackbar(
                        resources.getString(
                            R.string.fuchy_blocked,
                            it.fucha.name,
                            resources.getString(it.permission.labelRes()),
                        ),
                    )
                is FuchyEvent.PickCity -> onPickCity(it.fucha.id, true)
                FuchyEvent.AskToCall ->
                    if (!context.canCall()) askToCall.launch(Manifest.permission.CALL_PHONE)
            }
        }
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(onInstall) }

    DetailScaffold(
        title = stringResource(R.string.fuchy_title),
        onBack = onBack,
        modifier = modifier,
        snackbars = snackbars,
    ) { contentModifier ->
        Column(modifier = contentModifier.verticalScroll(rememberScrollState())) {
            if (!state.loaded) return@Column
            state.own?.let {
                SectionHeader(stringResource(R.string.fuchy_own))
                FuchaRowView(
                    it,
                    onSwitch = viewModel::switch,
                    onRemove = null,
                    onPickCity = onPickCity,
                    onReport = report,
                    onSetNumber = viewModel::askNumber,
                    replies = state.replyEditing(viewModel),
                )
            }
            SectionHeader(stringResource(R.string.fuchy_installed))
            if (state.installed.isEmpty()) {
                Text(
                    stringResource(R.string.fuchy_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Spacing.base),
                )
            }
            state.installed.forEach {
                FuchaRowView(
                    it,
                    onSwitch = viewModel::switch,
                    onRemove = viewModel::askRemove,
                    onPickCity = onPickCity,
                    onReport = report,
                    onSetNumber = viewModel::askNumber,
                    replies = state.replyEditing(viewModel),
                )
            }
            SectionHeader(stringResource(R.string.fuchy_add))
            LinkRow(
                title = stringResource(R.string.page_title),
                subtitle = stringResource(R.string.page_hint),
                target = LinkTarget.Inside,
                onClick = onOpenPage,
            )
            LinkRow(
                title = stringResource(R.string.fuchy_from_file),
                subtitle = stringResource(R.string.fuchy_from_file_hint),
                target = LinkTarget.Outside,
                // A messenger or file manager hands over a generic type, so every file is offered (ADR-0015).
                onClick = { pick.launch(arrayOf("*/*")) },
            )
        }
    }

    state.override?.let { override ->
        val names =
            (listOfNotNull(state.own) + state.installed).associate {
                it.installed.fucha.id to
                    it.installed.fucha.name
            }
        AlertDialog(
            onDismissRequest = viewModel::dismissOverride,
            title = { Text(stringResource(R.string.fuchy_override_title, override.fucha.name)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.tight)) {
                    override.warnings.forEach { Text(clashText(it) { id -> names[id] ?: id }) }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::override) { Text(stringResource(R.string.fuchy_override_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissOverride) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }

    state.grantAsk?.let { ask ->
        val permissions = ask.permissions.map { stringResource(it.labelRes()) }.joinToString(", ")
        AlertDialog(
            onDismissRequest = viewModel::dismissGrant,
            title = { Text(stringResource(R.string.grant_title, ask.fucha.name, permissions)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.tight)) {
                    if (ask.fucha.addresses.isNotEmpty()) {
                        Text(stringResource(R.string.grant_addresses))
                        ask.fucha.addresses.forEach {
                            Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                        }
                    }
                    if (ask.fucha.sends.isNotEmpty()) {
                        Text(
                            stringResource(
                                R.string.grant_sends,
                                ask.fucha.sends
                                    .map { stringResource(it.labelRes()) }
                                    .joinToString(", "),
                            ),
                        )
                    }
                    Text(stringResource(R.string.grant_where_to_change))
                }
            },
            confirmButton = { TextButton(onClick = viewModel::grant) { Text(stringResource(R.string.grant_allow)) } },
            dismissButton = {
                TextButton(onClick = viewModel::dismissGrant) { Text(stringResource(R.string.grant_deny)) }
            },
        )
    }

    state.numberAsk?.let { ask ->
        NumberSheet(
            ask,
            persona = state.persona,
            onType = viewModel::typeNumber,
            onSave = viewModel::saveNumbers,
            onDismiss = viewModel::dismissNumbers,
        )
    }

    state.removing?.let { fucha ->
        AlertDialog(
            onDismissRequest = viewModel::dismissRemove,
            title = { Text(stringResource(R.string.fuchy_remove_title, fucha.name)) },
            text = { Text(stringResource(R.string.fuchy_remove_body)) },
            confirmButton = {
                TextButton(
                    onClick = viewModel::remove,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.fuchy_remove_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissRemove) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

/** The whole text and the switch are one toggleable, so TalkBack reads the reason a fucha is off with its switch. */
@Composable
private fun FuchaRowView(
    row: FuchaRow,
    onSwitch: (Fucha, Boolean) -> Unit,
    onRemove: ((Fucha) -> Unit)?,
    onPickCity: (fuchaId: String, switchOn: Boolean) -> Unit,
    onReport: (Fucha) -> Unit,
    onSetNumber: (Calling) -> Unit,
    replies: ReplyEditing,
) {
    val fucha = row.installed.fucha
    FuchaSwitchRow(row, onSwitch, onRemove)
    row.calling.forEach { CallingRow(it, onSetNumber) }
    row.replying.forEach { ReplyEditor(it, replies) }
    row.installed.state?.city?.takeIf { fucha.needsCity }?.let { city ->
        LinkRow(
            title = stringResource(R.string.fuchy_city),
            subtitle = city.label(),
            target = LinkTarget.Inside,
            onClick = { onPickCity(fucha.id, false) },
            modifier = Modifier.padding(start = Spacing.base),
        )
    }
    val hint = stringResource(R.string.report_fucha_hint)
    val named = stringResource(R.string.report_fucha_named, fucha.name)
    LinkRow(
        title = stringResource(R.string.report_fucha),
        subtitle = hint,
        target = LinkTarget.Outside,
        onClick = { onReport(fucha) },
        modifier = Modifier.padding(start = Spacing.base).semantics { contentDescription = "$named. $hint" },
    )
}

@Composable
private fun FuchaSwitchRow(
    row: FuchaRow,
    onSwitch: (Fucha, Boolean) -> Unit,
    onRemove: ((Fucha) -> Unit)?,
) {
    val fucha = row.installed.fucha
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.base, end = Spacing.tight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .toggleable(value = row.installed.on, role = Role.Switch, onValueChange = { onSwitch(fucha, it) })
                    .padding(vertical = Spacing.snug),
            horizontalArrangement = Arrangement.spacedBy(Spacing.base),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
                Text(fucha.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.fuchy_author, fucha.author),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Approval(fucha.approved)
                row.offBecause?.let {
                    Text(
                        offText(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            CheckSwitch(checked = row.installed.on)
        }
        if (onRemove != null) {
            IconButton(onClick = { onRemove(fucha) }) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.fuchy_remove, fucha.name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Spacer(Modifier.size(LocalMinimumInteractiveComponentSize.current))
        }
    }
}

@Composable
private fun offText(because: OffBecause): String =
    when (because) {
        is OffBecause.Holds -> stringResource(R.string.fuchy_off_holds, because.other.name)
        is OffBecause.SoundsLike -> stringResource(R.string.fuchy_off_sounds_like, because.other.name)
        OffBecause.NearName -> stringResource(R.string.fuchy_off_name)
        is OffBecause.NotGranted ->
            stringResource(
                R.string.fuchy_off_not_granted,
                stringResource(because.permission.labelRes()),
            )
        is OffBecause.Never -> stringResource(R.string.fuchy_off_never, stringResource(because.permission.labelRes()))
    }

@Composable
internal fun CallingRow(
    calling: Calling,
    onSetNumber: (Calling) -> Unit,
) {
    val phrase = calling.command.phrase
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.block, end = Spacing.tight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.base),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
            Text(withPhrase(R.string.install_command, phrase), style = MaterialTheme.typography.bodyLarge)
            Text(
                calling.number ?: stringResource(R.string.number_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val set = { onSetNumber(calling) }
        if (calling.number == null) {
            val named = withPhrase(R.string.number_set_named, phrase)
            TextButton(onClick = set, modifier = Modifier.named(named, set)) {
                Text(stringResource(R.string.number_set))
            }
        } else {
            val named = withPhrase(R.string.number_edit_named, phrase)
            IconButton(onClick = set, modifier = Modifier.named(named, set)) {
                Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private class ReplyEditing(
    val persona: Persona,
    val typed: Map<Command, String>,
    val playing: Command?,
    val onType: (Replying, String) -> Unit,
    val onPlay: (Replying) -> Unit,
    val onRestore: (Replying) -> Unit,
)

private fun FuchyUiState.replyEditing(viewModel: FuchyViewModel) =
    ReplyEditing(persona, typedReplies, playing, viewModel::typeReply, viewModel::playReply, viewModel::restoreReply)

/**
 * Looks and reads as disabled while not [active], but stays enabled: Compose drops focus from a button
 * that turns disabled, and Restore and Play turn inactive the moment they are pressed.
 */
@Composable
private fun KeepsFocusButton(
    name: AnnotatedString,
    onClick: () -> Unit,
    active: Boolean,
    content: @Composable RowScope.() -> Unit,
) {
    val act = { if (active) onClick() }
    val colors = ButtonDefaults.textButtonColors()
    TextButton(
        onClick = act,
        colors = if (active) colors else colors.copy(contentColor = colors.disabledContentColor),
        modifier = Modifier.named(name, act, active),
        content = content,
    )
}

@Composable
private fun ReplyEditor(
    replying: Replying,
    editing: ReplyEditing,
) {
    val phrase = replying.command.phrase
    val shown = replying.shown(editing.typed[replying.command], editing.persona)
    val skipped = remember(shown) { PolishPhonemes.unvoiced(shown) }
    val label = withPhrase(R.string.reply_label_named, phrase)
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.block, end = Spacing.base, top = Spacing.tight),
        verticalArrangement = Arrangement.spacedBy(Spacing.hair),
    ) {
        Text(withPhrase(R.string.install_command, phrase), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(editing.persona.replyHintRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = shown,
            onValueChange = { editing.onType(replying, it) },
            label = {
                Text(stringResource(R.string.reply_label), modifier = Modifier.clearAndSetSemantics { text = label })
            },
            supportingText = {
                Column {
                    Text(pluralStringResource(R.plurals.reply_limit, WrittenReply.MAX, WrittenReply.MAX))
                    if (skipped.isNotEmpty()) {
                        Text(
                            stringResource(editing.persona.replySkipsRes(), skipped.joinToString(" ")),
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(Spacing.tight)) {
            val restorable = shown != replying.own(editing.persona)
            KeepsFocusButton(
                name = withPhrase(R.string.reply_restore_named, phrase),
                onClick = { editing.onRestore(replying) },
                active = restorable,
            ) {
                Text(stringResource(R.string.reply_restore))
            }
            KeepsFocusButton(
                name = withPhrase(R.string.reply_play_named, phrase),
                onClick = { editing.onPlay(replying) },
                active = editing.playing == null && shown.isNotBlank(),
            ) {
                Text(stringResource(R.string.reply_play))
            }
        }
    }
}

/** *Save* stays enabled: a refused Number shows its error only once it is tapped (phase-3.md section 2). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NumberSheet(
    ask: NumberAsk,
    persona: Persona,
    onType: (Command, String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.base)
                    .padding(bottom = Spacing.base),
            verticalArrangement = Arrangement.spacedBy(Spacing.snug),
        ) {
            ask.fields.forEach { field -> NumberFieldView(field, persona, onType) }
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(Spacing.tight),
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.number_not_now)) }
                Button(onClick = onSave) { Text(stringResource(R.string.number_save)) }
            }
        }
    }
}

@Composable
private fun NumberFieldView(
    field: NumberField,
    persona: Persona,
    onType: (Command, String) -> Unit,
) {
    val title = withPhrase(R.string.number_for, field.command.phrase)
    val error = stringResource(R.string.number_error)
    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
    OutlinedTextField(
        value = field.typed,
        onValueChange = { onType(field.command, it) },
        label = {
            Text(stringResource(R.string.number_label), modifier = Modifier.clearAndSetSemantics { text = title })
        },
        supportingText = {
            Text(
                if (field.refused) error else stringResource(persona.numberHelperRes()),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        isError = field.refused,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth().semantics { if (field.refused) error(error) },
    )
}

/** A button named by [name] rather than its visible text; clearing its semantics drops its click, so it is set again. */
private fun Modifier.named(
    name: AnnotatedString,
    onClick: () -> Unit,
    enabled: Boolean = true,
): Modifier =
    clearAndSetSemantics {
        text = name
        role = Role.Button
        if (!enabled) disabled()
        onClick {
            if (enabled) onClick()
            enabled
        }
    }

internal fun Context.canCall(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED

// Two resources per line where the Persona is named: Polish verbs agree with her (ADR-0016).
private fun Persona.numberHelperRes(): Int =
    when (this) {
        Persona.DAREK -> R.string.number_helper
        Persona.DARIA -> R.string.number_helper_daria
    }

private fun Persona.replyHintRes(): Int =
    when (this) {
        Persona.DAREK -> R.string.reply_hint
        Persona.DARIA -> R.string.reply_hint_daria
    }

private fun Persona.replySkipsRes(): Int =
    when (this) {
        Persona.DAREK -> R.string.reply_skips
        Persona.DARIA -> R.string.reply_skips_daria
    }
