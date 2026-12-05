package mihon.feature.migration.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import eu.kanade.core.util.fastFilterNot
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.presentation.components.AdaptiveSheet
import mihon.domain.migration.models.MigrationFlag
import mihon.feature.common.utils.getLabel
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.getAndSet
import tachiyomi.core.common.preference.toggle
import tachiyomi.i18n.MR
import tachiyomi.i18n.label_migration
import tachiyomi.i18n.migrationConfigScreen_additionalSearchQueryLabel
import tachiyomi.i18n.migrationConfigScreen_additionalSearchQuerySupportingText
import tachiyomi.i18n.migrationConfigScreen_continueButtonText
import tachiyomi.i18n.migrationConfigScreen_dataToMigrateHeader
import tachiyomi.i18n.migrationConfigScreen_deepSearchModeSubtitle
import tachiyomi.i18n.migrationConfigScreen_deepSearchModeTitle
import tachiyomi.i18n.migrationConfigScreen_enhancedOptionsWarning
import tachiyomi.i18n.migrationConfigScreen_hideUnmatchedTitle
import tachiyomi.i18n.migrationConfigScreen_hideWithoutUpdatesSubtitle
import tachiyomi.i18n.migrationConfigScreen_hideWithoutUpdatesTitle
import tachiyomi.i18n.migrationConfigScreen_prioritizeByChaptersSubtitle
import tachiyomi.i18n.migrationConfigScreen_prioritizeByChaptersTitle
import tachiyomi.i18n.migrationConfigScreen_removeDownloadsTitle
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.miuixVerticalScroll
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MigrationConfigScreenSheet(
    preferences: SourcePreferences,
    onDismissRequest: () -> Unit,
    onStartMigration: (extraSearchQuery: String?) -> Unit,
) {
    val queryState = rememberTextFieldState()
    val extraSearchQuery = queryState.text.toString()
    val migrationFlags by preferences.migrationFlags.collectAsState()
    AdaptiveSheet(
        title = stringResource(MR.strings.label_migration),
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .miuixVerticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(MR.strings.migrationConfigScreen_dataToMigrateHeader),
                    style = MiuixTheme.textStyles.subtitle,
                    modifier = Modifier.fillMaxWidth(),
                )
                GlassCard(modifier = Modifier.fillMaxWidth(), colors = popupCardColors()) {
                    MigrationFlag.entries
                        .fastFilterNot { it == MigrationFlag.REMOVE_DOWNLOAD }
                        .fastForEach { flag ->
                            val selected = flag in migrationFlags
                            CheckboxPreference(
                                checked = selected,
                                onCheckedChange = {
                                    preferences.migrationFlags.getAndSet { currentFlags ->
                                        if (flag in currentFlags) {
                                            currentFlags - flag
                                        } else {
                                            currentFlags + flag
                                        }
                                    }
                                },
                                title = stringResource(flag.getLabel()),
                            )
                        }
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), colors = popupCardColors()) {
                    val removeDownloads = MigrationFlag.REMOVE_DOWNLOAD in migrationFlags
                    MigrationSheetSwitchItem(
                        title = stringResource(MR.strings.migrationConfigScreen_removeDownloadsTitle),
                        subtitle = null,
                        checked = removeDownloads,
                        onClick = {
                            preferences.migrationFlags.getAndSet {
                                if (removeDownloads) {
                                    it - MigrationFlag.REMOVE_DOWNLOAD
                                } else {
                                    it + MigrationFlag.REMOVE_DOWNLOAD
                                }
                            }
                        },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassTextField(
                        state = queryState,
                        label = stringResource(MR.strings.migrationConfigScreen_additionalSearchQueryLabel),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = stringResource(MR.strings.migrationConfigScreen_additionalSearchQuerySupportingText),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                    )
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), colors = popupCardColors()) {
                    MigrationSheetSwitchItem(
                        title = stringResource(MR.strings.migrationConfigScreen_hideUnmatchedTitle),
                        subtitle = null,
                        preference = preferences.migrationHideUnmatched,
                    )
                    MigrationSheetSwitchItem(
                        title = stringResource(MR.strings.migrationConfigScreen_hideWithoutUpdatesTitle),
                        subtitle = stringResource(MR.strings.migrationConfigScreen_hideWithoutUpdatesSubtitle),
                        preference = preferences.migrationHideWithoutUpdates,
                    )
                }
                Text(
                    text = stringResource(MR.strings.migrationConfigScreen_enhancedOptionsWarning),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.error,
                )
                GlassCard(modifier = Modifier.fillMaxWidth(), colors = popupCardColors()) {
                    MigrationSheetSwitchItem(
                        title = stringResource(MR.strings.migrationConfigScreen_deepSearchModeTitle),
                        subtitle = stringResource(MR.strings.migrationConfigScreen_deepSearchModeSubtitle),
                        preference = preferences.migrationDeepSearchMode,
                    )
                    MigrationSheetSwitchItem(
                        title = stringResource(MR.strings.migrationConfigScreen_prioritizeByChaptersTitle),
                        subtitle = stringResource(MR.strings.migrationConfigScreen_prioritizeByChaptersSubtitle),
                        preference = preferences.migrationPrioritizeByChapters,
                    )
                }
            }
            GlassDialogButton(
                onClick = {
                    val cleanedExtraSearchQuery = extraSearchQuery.trim().ifBlank { null }
                    onStartMigration(cleanedExtraSearchQuery)
                },
                role = GlassDialogButtonRole.Primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp,
                    ),
            ) {
                Text(text = stringResource(MR.strings.migrationConfigScreen_continueButtonText))
            }
        }
    }
}

@Composable
private fun MigrationSheetSwitchItem(
    title: String,
    subtitle: String?,
    preference: Preference<Boolean>,
) {
    MigrationSheetSwitchItem(
        title = title,
        subtitle = subtitle,
        checked = preference.collectAsState().value,
        onClick = { preference.toggle() },
    )
}

@Composable
private fun MigrationSheetSwitchItem(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onClick: () -> Unit,
) {
    SwitchPreference(
        title = title,
        summary = subtitle,
        checked = checked,
        onCheckedChange = { onClick() },
    )
}
