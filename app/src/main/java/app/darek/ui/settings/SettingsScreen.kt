package app.darek.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.darek.R
import app.darek.data.ThemeMode
import app.darek.listen.Persona
import app.darek.theme.Spacing
import app.darek.ui.appViewModelExtras
import app.darek.ui.common.DetailScaffold
import app.darek.ui.common.LinkRow
import app.darek.ui.common.LinkTarget
import app.darek.ui.common.SectionHeader
import app.darek.ui.common.SwitchRow
import app.darek.ui.common.WarningBanner
import app.darek.ui.common.startActivitySafely
import app.darek.ui.support.AboutSection
import app.darek.ui.support.LanguageReportRow
import app.darek.work.hasAutostartSettings
import app.darek.work.isIgnoringBatteryOptimisations
import app.darek.work.openAutostartSettings
import app.darek.work.openBatteryOptimisationSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenLicences: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenFuchy: () -> Unit,
    onOpenGrants: () -> Unit,
    onOpenPage: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModel.Factory, extras = appViewModelExtras()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    DetailScaffold(
        title = stringResource(R.string.settings_title),
        onBack = onBack,
        modifier = modifier,
    ) { contentModifier ->
        Column(modifier = contentModifier.verticalScroll(rememberScrollState())) {
            if (state.callingCommandEnabled) CallBanner(state.persona)
            SectionHeader(stringResource(R.string.settings_persona))
            Row(modifier = Modifier.padding(horizontal = Spacing.base)) {
                for (persona in Persona.entries) {
                    FilterChip(
                        selected = state.persona == persona,
                        onClick = { viewModel.setPersona(persona) },
                        label = { Text(stringResource(persona.labelRes())) },
                        modifier = Modifier.padding(end = Spacing.tight),
                    )
                }
            }
            Text(
                stringResource(R.string.settings_persona_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.base),
            )

            SectionHeader(stringResource(R.string.settings_fuchy))
            LinkRow(
                title = stringResource(R.string.settings_fuchy_open),
                subtitle = stringResource(R.string.settings_fuchy_hint),
                target = LinkTarget.Inside,
                onClick = onOpenFuchy,
            )
            LinkRow(
                title = stringResource(R.string.page_title),
                subtitle = stringResource(R.string.page_hint),
                target = LinkTarget.Inside,
                onClick = onOpenPage,
            )
            LinkRow(
                title = stringResource(R.string.grants_title),
                subtitle = stringResource(R.string.settings_grants_hint),
                target = LinkTarget.Inside,
                onClick = onOpenGrants,
            )
            SwitchRow(
                title = stringResource(R.string.settings_auto_update),
                subtitle = stringResource(R.string.settings_auto_update_hint),
                checked = state.autoUpdate,
                onChange = viewModel::setAutoUpdate,
            )
            SwitchRow(
                title = stringResource(R.string.settings_show_profanity),
                subtitle = stringResource(R.string.settings_show_profanity_hint),
                checked = state.showProfanity,
                onChange = viewModel::setShowProfanity,
            )

            SectionHeader(stringResource(R.string.settings_appearance))

            Row(modifier = Modifier.padding(horizontal = Spacing.base)) {
                for (mode in ThemeMode.entries) {
                    FilterChip(
                        selected = state.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(stringResource(mode.labelRes())) },
                        modifier = Modifier.padding(end = Spacing.tight),
                    )
                }
            }

            SwitchRow(
                title = stringResource(R.string.settings_material_you),
                subtitle = stringResource(R.string.settings_material_you_hint),
                checked = state.materialYou,
                onChange = viewModel::setMaterialYou,
            )

            SectionHeader(stringResource(R.string.settings_language))
            LanguageRow()
            LanguageReportRow()

            BackgroundRows()

            SectionHeader(stringResource(R.string.settings_data))
            RestoreDefaultsRow(onRestore = viewModel::restoreDefaults)

            AboutSection(onOpenSupport, onOpenLicences)

            // The developer-only section. In a release build this composable is a no-op that
            // renders nothing — see `src/release/…/DebugSettings.kt`. It is a source-set seam
            // rather than an `if (BuildConfig.DEBUG)` because with `isMinifyEnabled = false` a
            // statically-false branch is still compiled into the AAB, and its strings are still
            // inside the translation gate. A hide is not a strip.
            DebugSettings()
        }
    }
}

/**
 * Autostart on Xiaomi, permanently and with no claim about its state, since it cannot be read back;
 * the battery exemption on Xiaomi too, elsewhere only while it reads as missing (PLAN.md rule 4).
 */
@Composable
private fun BackgroundRows() {
    val context = LocalContext.current
    val xiaomi = remember { context.hasAutostartSettings() }
    var batteryMissing by remember { mutableStateOf(!context.isIgnoringBatteryOptimisations()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { batteryMissing = !context.isIgnoringBatteryOptimisations() }
    if (!xiaomi && !batteryMissing) return
    SectionHeader(stringResource(R.string.settings_background))
    if (xiaomi) {
        LinkRow(
            title = stringResource(R.string.setup_autostart),
            subtitle = stringResource(R.string.settings_autostart_hint),
            target = LinkTarget.Outside,
            onClick = { context.openAutostartSettings() },
        )
    }
    LinkRow(
        title = stringResource(R.string.setup_battery),
        subtitle = stringResource(R.string.settings_battery_hint),
        target = LinkTarget.Outside,
        onClick = { context.openBatteryOptimisationSettings() },
    )
}

/**
 * While a Command that calls is on and `CALL_PHONE` is missing, re-read on every resume. Once Android
 * stops showing the dialog, *Allow* opens the app's settings instead (phase-3.md section 2).
 */
@Composable
private fun CallBanner(persona: Persona) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var missing by remember { mutableStateOf(!context.canCall()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { missing = !context.canCall() }
    var rationaleBefore by remember { mutableStateOf(false) }
    val ask =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            missing = !granted
            val rationaleAfter =
                activity?.let { it.shouldShowRequestPermissionRationale(Manifest.permission.CALL_PHONE) } == true
            // No dialog was shown at all: Android already refuses for good.
            if (!granted && !rationaleBefore && !rationaleAfter) context.openAppSettings()
        }
    if (!missing) return
    WarningBanner(
        title = stringResource(persona.callDeniedRes()),
        body = null,
        actionLabel = stringResource(R.string.call_allow),
        onAct = {
            rationaleBefore =
                activity?.let { it.shouldShowRequestPermissionRationale(Manifest.permission.CALL_PHONE) } == true
            ask.launch(Manifest.permission.CALL_PHONE)
        },
    )
}

private fun Context.canCall(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    startActivitySafely(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
    )
}

// Two resources per line: Polish declines the name and its verbs agree with it (ADR-0016).
private fun Persona.callDeniedRes(): Int =
    when (this) {
        Persona.DAREK -> R.string.call_denied
        Persona.DARIA -> R.string.call_denied_daria
    }

@Composable
private fun LanguageRow() {
    // Read on every composition rather than held in state: `setAppLanguage` recreates the Activity,
    // so this composable is rebuilt from scratch and the fresh read is always correct.
    val current = currentAppLanguage()
    Row(modifier = Modifier.padding(horizontal = Spacing.base)) {
        FilterChip(
            selected = current == null,
            onClick = { setAppLanguage(null) },
            label = { Text(stringResource(R.string.settings_language_system)) },
            modifier = Modifier.padding(end = Spacing.tight),
        )
        for (language in AppLanguage.entries) {
            FilterChip(
                selected = current == language,
                onClick = { setAppLanguage(language) },
                label = { Text(stringResource(language.labelRes)) },
                modifier = Modifier.padding(end = Spacing.tight),
            )
        }
    }
}

/**
 * *Restore to default*, behind a confirmation because nothing brings the old values back. What it
 * resets and what it keeps is `AppPreferences.Keys.SETTINGS` and `KEPT`.
 */
@Composable
private fun RestoreDefaultsRow(onRestore: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }

    LinkRow(
        title = stringResource(R.string.settings_restore),
        subtitle = stringResource(R.string.settings_restore_hint),
        target = LinkTarget.Here,
        onClick = { confirming = true },
    )

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.settings_restore_confirm_title)) },
            text = { Text(stringResource(R.string.settings_restore_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onRestore()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.settings_restore_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

private fun Persona.labelRes(): Int =
    when (this) {
        Persona.DAREK -> R.string.persona_darek
        Persona.DARIA -> R.string.persona_daria
    }

private fun ThemeMode.labelRes(): Int =
    when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }
