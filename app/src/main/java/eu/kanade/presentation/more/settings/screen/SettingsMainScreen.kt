package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.UpIcon
import eu.kanade.presentation.more.settings.screen.about.AboutScreen
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_search
import tachiyomi.i18n.app_name
import tachiyomi.i18n.browse
import tachiyomi.i18n.label_data_storage
import tachiyomi.i18n.label_settings
import tachiyomi.i18n.pref_advanced_summary
import tachiyomi.i18n.pref_appearance_summary
import tachiyomi.i18n.pref_backup_summary
import tachiyomi.i18n.pref_browse_summary
import tachiyomi.i18n.pref_category_about
import tachiyomi.i18n.pref_category_advanced
import tachiyomi.i18n.pref_category_appearance
import tachiyomi.i18n.pref_category_downloads
import tachiyomi.i18n.pref_category_library
import tachiyomi.i18n.pref_category_reader
import tachiyomi.i18n.pref_category_security
import tachiyomi.i18n.pref_category_tracking
import tachiyomi.i18n.pref_downloads_summary
import tachiyomi.i18n.pref_library_summary
import tachiyomi.i18n.pref_reader_summary
import tachiyomi.i18n.pref_security_summary
import tachiyomi.i18n.pref_tracking_summary
import tachiyomi.presentation.core.components.groupedCardItems
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.AppGlassTopAppBar
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.components.miuix.LocalMiuixGlassEnabled
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.miuixScroll
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.glass.glassSearchBarTransition
import top.yukonga.miuix.kmp.glass.rememberGlassSearchBarAlpha
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Backup
import top.yukonga.miuix.kmp.icon.glass.BookOutline
import top.yukonga.miuix.kmp.icon.glass.Download
import top.yukonga.miuix.kmp.icon.glass.FolderOutline
import top.yukonga.miuix.kmp.icon.glass.Info
import top.yukonga.miuix.kmp.icon.glass.PrivacySecurity
import top.yukonga.miuix.kmp.icon.glass.Refresh
import top.yukonga.miuix.kmp.icon.glass.Search
import top.yukonga.miuix.kmp.icon.glass.Theme
import top.yukonga.miuix.kmp.icon.glass.Tune
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.theme.MiuixTheme
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

object SettingsMainScreen : Screen() {

    @Composable
    override fun Content() {
        Content(twoPane = false)
    }

    @Composable
    fun Content(twoPane: Boolean) {
        val navigator = LocalNavigator.currentOrThrow
        var searching by rememberSaveable { mutableStateOf(false) }
        Box(Modifier.fillMaxSize()) {
            SettingsList(twoPane, searching, onSearch = { searching = true })
            SettingsSearchOverlay(
                expanded = searching,
                onDismiss = { searching = false },
                onSelect = { route ->
                    searching = false
                    navigator.navigate(route, twoPane)
                },
            )
        }
    }

    @Composable
    private fun SettingsList(twoPane: Boolean, searching: Boolean, onSearch: () -> Unit) {
        val navigator = LocalNavigator.currentOrThrow
        val barAlpha = rememberGlassSearchBarAlpha(searching)
        val backPress = LocalBackPress.currentOrThrow
        val containerColor = MiuixTheme.colorScheme.surface
        val scrollBehavior = MiuixScrollBehavior()
        val state = rememberLazyListState()
        val groups = listOf(items.take(3), items.subList(3, 7), items.drop(7))
        val selectedScreenClass = navigator.items.firstOrNull()?.let { it::class }
        val indexSelected = if (twoPane) {
            groups.indexOfFirst { group -> group.any { it.screen::class == selectedScreenClass } }
        } else {
            -1
        }
        LaunchedEffect(indexSelected) {
            if (indexSelected >= 0) {
                val firstRow = groups.take(indexSelected).sumOf { it.size + 1 } + 1
                val selectedRow = groups[indexSelected].indexOfFirst { it.screen::class == selectedScreenClass }
                state.animateScrollToItem(firstRow + selectedRow.coerceAtLeast(0))
            }
        }

        Scaffold(
            modifier = Modifier
                .graphicsLayer { alpha = barAlpha.value }
                .then(if (searching) Modifier.clearAndSetSemantics {} else Modifier),
            topBarScrollBehavior = scrollBehavior,
            topBar = {
                AppGlassTopAppBar(
                    title = stringResource(MR.strings.label_settings),
                    contentModifier = Modifier.glassSearchBarTransition(searching, LocalMiuixGlassEnabled.current) {
                        1f
                    },
                    navigationIcon = {
                        IconButton(onClick = backPress::invoke) {
                            UpIcon()
                        }
                    },
                    actions = {
                        AppBarActions(
                            listOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_search),
                                    icon = MiuixIcons.Glass.Search,
                                    onClick = onSearch,
                                ),
                            ),
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    scrollState = state,
                )
            },
            containerColor = containerColor,
            content = { contentPadding ->
                LazyColumn(
                    state = state,
                    contentPadding = contentPadding,
                    modifier = Modifier.miuixScroll(),
                    overscrollEffect = null,
                ) {
                    groups.forEachIndexed { groupIndex, group ->
                        item(key = "settings:$groupIndex:spacing") { Spacer(Modifier.height(12.dp)) }
                        groupedCardItems(items = group, key = { it.screen.key }) { item ->
                            val selected = twoPane && item.screen::class == selectedScreenClass
                            TextPreferenceWidget(
                                modifier = Modifier
                                    .then(
                                        if (selected) {
                                            Modifier.squircleBackground(
                                                color = MiuixTheme.colorScheme.primaryContainer,
                                                cornerRadius = 16.dp,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .semantics { if (twoPane) this.selected = selected },
                                title = stringResource(item.titleRes),
                                subtitle = item.formatSubtitle(),
                                icon = item.icon,
                                iconTint = if (selected) {
                                    MiuixTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MiuixTheme.colorScheme.onSurface
                                },
                                titleColor = if (selected) {
                                    BasicComponentDefaults.titleColor(
                                        color = MiuixTheme.colorScheme.onPrimaryContainer,
                                    )
                                } else {
                                    BasicComponentDefaults.titleColor()
                                },
                                summaryColor = if (selected) {
                                    BasicComponentDefaults.summaryColor(
                                        color = MiuixTheme.colorScheme.onPrimaryContainer,
                                    )
                                } else {
                                    BasicComponentDefaults.summaryColor()
                                },
                                onPreferenceClick = { navigator.navigate(item.screen, twoPane) },
                            )
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            },
        )
    }

    private fun Navigator.navigate(screen: VoyagerScreen, twoPane: Boolean) {
        if (twoPane) replaceAll(screen) else push(screen)
    }

    private data class Item(
        val titleRes: StringResource,
        val subtitleRes: StringResource? = null,
        val formatSubtitle: @Composable () -> String? = { subtitleRes?.let { stringResource(it) } },
        val icon: ImageVector,
        val screen: VoyagerScreen,
    )

    private val items = listOf(
        Item(
            titleRes = MR.strings.pref_category_appearance,
            subtitleRes = MR.strings.pref_appearance_summary,
            icon = MiuixIcons.Glass.Theme,
            screen = SettingsAppearanceScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_library,
            subtitleRes = MR.strings.pref_library_summary,
            icon = MiuixIcons.Glass.FolderOutline,
            screen = SettingsLibraryScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_reader,
            subtitleRes = MR.strings.pref_reader_summary,
            icon = MiuixIcons.Glass.BookOutline,
            screen = SettingsReaderScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_downloads,
            subtitleRes = MR.strings.pref_downloads_summary,
            icon = MiuixIcons.Glass.Download,
            screen = SettingsDownloadScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_tracking,
            subtitleRes = MR.strings.pref_tracking_summary,
            icon = MiuixIcons.Glass.Refresh,
            screen = SettingsTrackingScreen,
        ),
        Item(
            titleRes = MR.strings.browse,
            subtitleRes = MR.strings.pref_browse_summary,
            icon = MiuixIcons.Glass.Search,
            screen = SettingsBrowseScreen,
        ),
        Item(
            titleRes = MR.strings.label_data_storage,
            subtitleRes = MR.strings.pref_backup_summary,
            icon = MiuixIcons.Glass.Backup,
            screen = SettingsDataScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_security,
            subtitleRes = MR.strings.pref_security_summary,
            icon = MiuixIcons.Glass.PrivacySecurity,
            screen = SettingsSecurityScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_advanced,
            subtitleRes = MR.strings.pref_advanced_summary,
            icon = MiuixIcons.Glass.Tune,
            screen = SettingsAdvancedScreen,
        ),
        Item(
            titleRes = MR.strings.pref_category_about,
            formatSubtitle = {
                "${stringResource(MR.strings.app_name)} ${AboutScreen.getVersionName(withBuildDate = false)}"
            },
            icon = MiuixIcons.Glass.Info,
            screen = AboutScreen,
        ),
    )
}
