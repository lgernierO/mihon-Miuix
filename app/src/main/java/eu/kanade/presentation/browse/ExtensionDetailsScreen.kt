package eu.kanade.presentation.browse

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.DisplayMetrics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.extension.interactor.ExtensionSourceItem
import eu.kanade.presentation.browse.components.ExtensionIcon
import eu.kanade.presentation.browse.components.ExtensionPill
import eu.kanade.presentation.browse.components.label
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.WarningBanner
import eu.kanade.tachiyomi.extension.model.Extension
import eu.kanade.tachiyomi.source.ConfigurableSource
import eu.kanade.tachiyomi.ui.browse.extension.details.ExtensionDetailsViewModel
import eu.kanade.tachiyomi.util.system.LocaleHelper
import eu.kanade.tachiyomi.util.system.copyToClipboard
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_disable_all
import tachiyomi.i18n.action_enable_all
import tachiyomi.i18n.action_ok
import tachiyomi.i18n.ext_app_info
import tachiyomi.i18n.ext_info_language
import tachiyomi.i18n.ext_info_version
import tachiyomi.i18n.ext_info_warning
import tachiyomi.i18n.ext_installer_private
import tachiyomi.i18n.ext_uninstall
import tachiyomi.i18n.label_extension_info
import tachiyomi.i18n.label_settings
import tachiyomi.i18n.label_sources
import tachiyomi.i18n.obsolete_extension_message
import tachiyomi.i18n.pref_clear_cookies
import tachiyomi.i18n.pref_incognito_mode
import tachiyomi.i18n.pref_incognito_mode_extension_summary
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.groupedCardItems
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.Button
import tachiyomi.presentation.core.components.miuix.CompactActionIcon
import tachiyomi.presentation.core.components.miuix.CompactIconButton
import tachiyomi.presentation.core.components.miuix.OutlinedButton
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.components.miuix.TextButton
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Glasses
import top.yukonga.miuix.kmp.icon.glass.SettingsOutline
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ExtensionDetailsScreen(
    navigateUp: () -> Unit,
    state: ExtensionDetailsViewModel.State.Success,
    onClickSourcePreferences: (sourceId: Long) -> Unit,
    onClickEnableAll: () -> Unit,
    onClickDisableAll: () -> Unit,
    onClickClearCookies: () -> Unit,
    onClickUninstall: () -> Unit,
    onClickSource: (sourceId: Long) -> Unit,
    onClickIncognito: (Boolean) -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.label_extension_info),
                navigateUp = navigateUp,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_enable_all),
                                onClick = onClickEnableAll,
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_disable_all),
                                onClick = onClickDisableAll,
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.pref_clear_cookies),
                                onClick = onClickClearCookies,
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        ExtensionDetails(
            contentPadding = paddingValues,
            extension = state.extension,
            onClickStore = state.extension.store
                ?.contact
                ?.website
                ?.takeIf { it.isNotBlank() }
                ?.let { website -> { uriHandler.openUri(website) } },
            sources = state.sources,
            incognitoMode = state.isIncognito,
            onClickSourcePreferences = onClickSourcePreferences,
            onClickUninstall = onClickUninstall,
            onClickSource = onClickSource,
            onClickIncognito = onClickIncognito,
        )
    }
}

@Composable
private fun ExtensionDetails(
    contentPadding: PaddingValues,
    extension: Extension.Loaded,
    onClickStore: (() -> Unit)?,
    sources: List<ExtensionSourceItem>,
    incognitoMode: Boolean,
    onClickSourcePreferences: (sourceId: Long) -> Unit,
    onClickUninstall: () -> Unit,
    onClickSource: (sourceId: Long) -> Unit,
    onClickIncognito: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    var showContentWarning by remember { mutableStateOf(false) }
    val contentWarning = extension.contentWarning.label

    ScrollbarLazyColumn(
        contentPadding = contentPadding,
    ) {
        if (extension.isObsolete) {
            item {
                WarningBanner(MR.strings.obsolete_extension_message)
            }
        }

        item {
            DetailsHeader(
                extension = extension,
                extIncognitoMode = incognitoMode,
                onClickUninstall = onClickUninstall,
                onClickAppInfo = {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", extension.pkgName, null)
                        context.startActivity(this)
                    }
                    Unit
                }.takeIf { extension.isShared },
                onClickStore = onClickStore,
                onClickContentWarning = {
                    showContentWarning = true
                },
                onExtIncognitoChange = onClickIncognito,
            )
        }

        if (sources.isNotEmpty()) {
            item(key = "extension-sources-header", contentType = "header") {
                SmallTitle(text = stringResource(MR.strings.label_sources))
            }
            groupedCardItems(
                items = sources,
                key = { it.source.id },
                animateItem = true,
            ) { source ->
                SourceSwitchPreference(
                    source = source,
                    onClickSourcePreferences = onClickSourcePreferences,
                    onClickSource = onClickSource,
                )
            }
            item(key = "extension-sources-footer", contentType = "spacing") {
                Spacer(Modifier.height(ExtensionDetailsSectionSpacing))
            }
        }
    }
    if (showContentWarning && contentWarning != null) {
        ContentWarningDialog(
            label = contentWarning.title,
            description = contentWarning.description,
            onClickConfirm = {
                showContentWarning = false
            },
        )
    }
}

@Composable
private fun DetailsHeader(
    extension: Extension.Installed,
    extIncognitoMode: Boolean,
    onClickStore: (() -> Unit)?,
    onClickContentWarning: () -> Unit,
    onClickUninstall: () -> Unit,
    onClickAppInfo: (() -> Unit)?,
    onExtIncognitoChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val contentWarning = extension.contentWarning.label
    val cardColors = popupCardColors()

    Column {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MiuixTheme.padding.medium)
                .padding(
                    top = MiuixTheme.padding.medium,
                    bottom = MiuixTheme.padding.small,
                )
                .clickable {
                    val extDebugInfo = buildString {
                        append(
                            """
                            Extension name: ${extension.name} (lang: ${extension.lang}; package: ${extension.pkgName})
                            Extension version: ${extension.versionName} (lib: ${extension.libVersion}; version code: ${extension.versionCode})
                            Content warning: ${extension.contentWarning}
                            """.trimIndent(),
                        )

                        if (extension is Extension.Loaded) {
                            append("\n\n")
                            appendLine(
                                """
                                Update available: ${extension.hasUpdate}
                                Orphaned: ${extension.isObsolete}
                                Shared: ${extension.isShared}
                                """.trimIndent(),
                            )
                            val store = extension.store
                            if (store != null) {
                                append("Repository: ${store.indexUrl}")
                            }
                        }
                    }
                    context.copyToClipboard("Extension Debug information", extDebugInfo)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ExtensionIcon(
                modifier = Modifier
                    .size(112.dp),
                extension = extension,
                density = DisplayMetrics.DENSITY_XXXHIGH,
            )

            Text(
                text = extension.name,
                style = MiuixTheme.textStyles.title3,
                textAlign = TextAlign.Center,
            )

            Text(
                text = extension.pkgName,
                textAlign = TextAlign.Center,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )

            extension.store?.let { store ->
                Text(
                    text = store.name,
                    modifier = Modifier
                        .clip(GlassShape(8.dp))
                        .clickable(enabled = onClickStore != null) { onClickStore?.invoke() }
                        .padding(
                            horizontal = MiuixTheme.padding.extraSmall,
                            vertical = MiuixTheme.padding.extraSmall / 2,
                        ),
                    textAlign = TextAlign.Center,
                    style = MiuixTheme.textStyles.button,
                    color = MiuixTheme.colorScheme.primary,
                )
            }

            if ((extension as? Extension.Loaded)?.isShared == false) {
                ExtensionPill(
                    text = stringResource(MR.strings.ext_installer_private),
                    modifier = Modifier.padding(top = MiuixTheme.padding.small),
                )
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ExtensionDetailsCardHorizontalMargin)
                .padding(top = MiuixTheme.padding.small),
            cornerRadius = ExtensionDetailsCardCornerRadius,
            colors = cardColors,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MiuixTheme.padding.medium),
                verticalArrangement = Arrangement.spacedBy(MiuixTheme.padding.medium),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfoText(
                        modifier = Modifier.weight(1f),
                        primaryText = extension.versionName,
                        secondaryText = stringResource(MR.strings.ext_info_version),
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    InfoText(
                        modifier = Modifier.weight(1f),
                        primaryText = LocaleHelper.getSourceDisplayName(extension.lang, context),
                        secondaryText = stringResource(MR.strings.ext_info_language),
                    )

                    if (contentWarning != null) {
                        Spacer(modifier = Modifier.width(16.dp))

                        InfoText(
                            modifier = Modifier.weight(1f),
                            primaryText = stringResource(contentWarning.title),
                            primaryTextColor = contentWarning.color,
                            secondaryText = stringResource(MR.strings.ext_info_warning),
                            onClick = onClickContentWarning,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onClickUninstall,
                    ) {
                        Text(stringResource(MR.strings.ext_uninstall))
                    }

                    if (onClickAppInfo != null) {
                        Button(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = onClickAppInfo,
                        ) {
                            Text(stringResource(MR.strings.ext_app_info))
                        }
                    }
                }
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ExtensionDetailsCardHorizontalMargin)
                .padding(top = ExtensionDetailsSectionSpacing, bottom = ExtensionDetailsSectionSpacing),
            cornerRadius = ExtensionDetailsCardCornerRadius,
            colors = cardColors,
        ) {
            SwitchPreference(
                title = stringResource(MR.strings.pref_incognito_mode),
                summary = stringResource(MR.strings.pref_incognito_mode_extension_summary),
                checked = extIncognitoMode,
                onCheckedChange = onExtIncognitoChange,
                startAction = {
                    Icon(
                        imageVector = MiuixIcons.Glass.Glasses,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

private val ExtensionDetailsCardHorizontalMargin = 12.dp
private val ExtensionDetailsCardCornerRadius = 20.dp
private val ExtensionDetailsSectionSpacing = 12.dp

@Composable
private fun InfoText(
    primaryText: String,
    secondaryText: String,
    modifier: Modifier = Modifier,
    primaryTextColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(interactionSource = null, indication = null, onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier.then(clickableModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = primaryText,
            textAlign = TextAlign.Center,
            style = MiuixTheme.textStyles.subtitle,
            color = primaryTextColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = secondaryText + if (onClick != null) " ⓘ" else "",
            textAlign = TextAlign.Center,
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        )
    }
}

@Composable
private fun SourceSwitchPreference(
    source: ExtensionSourceItem,
    onClickSourcePreferences: (sourceId: Long) -> Unit,
    onClickSource: (sourceId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    SwitchPreference(
        modifier = modifier,
        title = if (source.labelAsName) {
            source.source.toString()
        } else {
            LocaleHelper.getSourceDisplayName(source.source.lang, context)
        },
        checked = source.enabled,
        onCheckedChange = { onClickSource(source.source.id) },
        endActions = {
            if (source.source is ConfigurableSource) {
                CompactIconButton(onClick = { onClickSourcePreferences(source.source.id) }) {
                    CompactActionIcon(
                        imageVector = MiuixIcons.Glass.SettingsOutline,
                        contentDescription = stringResource(MR.strings.label_settings),
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        },
    )
}

@Composable
private fun ContentWarningDialog(
    label: StringResource,
    description: StringResource,
    onClickConfirm: () -> Unit,
) {
    AlertDialog(
        title = {
            Text(
                text = stringResource(label),
                style = MiuixTheme.textStyles.headline2,
            )
        },
        text = {
            Text(text = stringResource(description))
        },
        confirmButton = {
            val dismiss = LocalDismissState.current ?: onClickConfirm
            TextButton(onClick = dismiss) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        onDismissRequest = onClickConfirm,
    )
}
