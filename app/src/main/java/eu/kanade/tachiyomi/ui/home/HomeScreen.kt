package eu.kanade.tachiyomi.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabNavigator
import eu.kanade.presentation.util.Screen
import eu.kanade.presentation.util.isTabletUi
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.download.DownloadQueueScreen
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_collapse_navigation
import tachiyomi.i18n.action_expand_navigation
import tachiyomi.i18n.notification_chapters_generic
import tachiyomi.i18n.update_check_notification_ext_updates
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.LocalContainerSize
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.components.miuix.LocalMiuixNavigationBarPadding
import tachiyomi.presentation.core.components.miuix.LocalTopAppBarCenterObstructionStart
import tachiyomi.presentation.core.components.miuix.LocalTopAppBarTitleAlpha
import tachiyomi.presentation.core.components.miuix.LocalTopBarStartInset
import tachiyomi.presentation.core.components.miuix.LocalWideNavigationRail
import tachiyomi.presentation.core.components.miuix.rememberPageBackdrop
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ClockOutline
import top.yukonga.miuix.kmp.icon.glass.FolderOutline
import top.yukonga.miuix.kmp.icon.glass.More
import top.yukonga.miuix.kmp.icon.glass.NotificationOutline
import top.yukonga.miuix.kmp.icon.glass.Search

object HomeScreen : Screen() {

    private val librarySearchEvent = Channel<String>()
    private val openTabEvent = Channel<Tab>()
    private val LocalCompactNavigationVisible = compositionLocalOf<MutableState<Boolean>?> { null }

    @Suppress("ConstPropertyName")
    private const val TabNavigatorKey = "HomeTabs"

    private val TABS = listOf(
        LibraryTab,
        UpdatesTab,
        HistoryTab,
        BrowseTab,
        MoreTab,
    )

    /** Persistent tab owner and rail live outside the route transition. */
    @Composable
    fun Shell(content: @Composable (instantTransition: Boolean) -> Unit) {
        val navigator = LocalNavigator.currentOrThrow
        TabNavigator(tab = LibraryTab, key = TabNavigatorKey) { tabNavigator ->
            val goToLibraryTab = { tabNavigator.current = LibraryTab }
            BackHandler(
                enabled = navigator.lastItem == HomeScreen && tabNavigator.current != LibraryTab,
                onBack = goToLibraryTab,
            )

            CompositionLocalProvider(LocalNavigator provides navigator) {
                val wide = isTabletUi()
                val size = LocalContainerSize.current ?: LocalWindowInfo.current.containerSize
                val railState = rememberGlassNavigationRailState(
                    initialExpanded = with(LocalDensity.current) { size.width.toDp() >= 1200.dp },
                )
                val sidebarBackdrop = rememberPageBackdrop(enabled = wide)
                val startInset = remember(railState, wide) {
                    {
                        if (wide) {
                            (GlassNavigationRailDefaults.Margin + GlassNavigationRailDefaults.ExpandedWidth) *
                                railState.progress
                        } else {
                            0.dp
                        }
                    }
                }
                val titleAlpha = remember(railState, wide) { { if (wide) railState.progress else 1f } }
                val obstruction = if (wide && !railState.expanded && railState.collapsedWidth > 0.dp) {
                    railState.collapsedStart
                } else {
                    Dp.Unspecified
                }
                var instantTransition by remember { mutableStateOf(false) }
                LaunchedEffect(instantTransition) {
                    if (instantTransition) {
                        delay(100)
                        instantTransition = false
                    }
                }
                val selectTab = rememberTabSelection()
                Box(Modifier.fillMaxSize()) {
                    CompositionLocalProvider(
                        LocalTopBarStartInset provides startInset,
                        LocalTopAppBarTitleAlpha provides titleAlpha,
                        LocalTopAppBarCenterObstructionStart provides obstruction,
                        LocalWideNavigationRail provides wide,
                    ) {
                        Box(
                            Modifier.fillMaxSize().then(
                                if (sidebarBackdrop !=
                                    null
                                ) {
                                    Modifier.layerBackdrop(sidebarBackdrop)
                                } else {
                                    Modifier
                                },
                            ),
                        ) {
                            content(instantTransition)
                        }
                    }
                    if (wide) {
                        GlassNavigationRail(
                            items = navigationItems(),
                            selectedIndex = if (navigator.lastItem == HomeScreen) {
                                TABS.indexOfFirst { it::class == tabNavigator.current::class }
                            } else {
                                -1
                            },
                            onSelect = { index ->
                                if (navigator.lastItem != HomeScreen) {
                                    instantTransition = true
                                    navigator.popUntilRoot()
                                    tabNavigator.current = TABS[index]
                                } else {
                                    selectTab(index)
                                }
                            },
                            backdrop = sidebarBackdrop,
                            state = railState,
                            expandContentDescription = stringResource(MR.strings.action_expand_navigation),
                            collapseContentDescription = stringResource(MR.strings.action_collapse_navigation),
                        )
                    }
                }
            }

            LaunchedEffect(Unit) {
                launch {
                    librarySearchEvent.receiveAsFlow().collectLatest {
                        goToLibraryTab()
                        LibraryTab.search(it)
                    }
                }
                launch {
                    openTabEvent.receiveAsFlow().collectLatest {
                        tabNavigator.current = when (it) {
                            is Tab.Library -> LibraryTab
                            Tab.Updates -> UpdatesTab
                            Tab.History -> HistoryTab
                            is Tab.Browse -> {
                                if (it.toExtensions) {
                                    BrowseTab.showExtension()
                                }
                                BrowseTab
                            }
                            is Tab.More -> MoreTab
                        }

                        if (it is Tab.Library && it.mangaIdToOpen != null) {
                            navigator.push(MangaScreen(it.mangaIdToOpen))
                        }
                        if (it is Tab.More && it.toDownloads) {
                            navigator.push(DownloadQueueScreen)
                        }
                    }
                }
            }
        }
    }

    @Composable
    override fun Content() {
        val wide = LocalWideNavigationRail.current
        val showCompactNavigation = remember { mutableStateOf(true) }
        // This outer shell reserves only the mobile bar; each page applies the rail inset once.
        val railInset = LocalTopBarStartInset.current
        CompositionLocalProvider(
            LocalTopBarStartInset provides NoHomeInset,
            LocalTopAppBarCenterObstructionStart provides Dp.Unspecified,
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                recordBackdrop = !wide,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!wide) HomeGlassNavigationBar(visible = showCompactNavigation.value)
                },
            ) { padding ->
                CompositionLocalProvider(
                    LocalMiuixNavigationBarPadding provides if (!wide && showCompactNavigation.value) {
                        padding.calculateBottomPadding()
                    } else {
                        0.dp
                    },
                    LocalTopBarStartInset provides railInset,
                    LocalCompactNavigationVisible provides showCompactNavigation,
                ) {
                    CurrentTab()
                }
            }
        }
    }

    private val NoHomeInset: () -> Dp = { 0.dp }

    @Composable
    private fun navigationItems(): List<GlassNavigationItem> = TABS.map { tab ->
        GlassNavigationItem(icon = tab.navigationIcon, label = tab.options.title, badge = tabBadge(tab))
    }

    @Composable
    private fun HomeGlassNavigationBar(visible: Boolean) {
        val tabNavigator = LocalTabNavigator.current
        val selectTab = rememberTabSelection()
        GlassNavigationBar(
            modifier = Modifier.padding(horizontal = 12.dp),
            items = navigationItems(),
            selectedIndex = TABS.indexOfFirst { it::class == tabNavigator.current::class }.coerceAtLeast(0),
            onSelect = { index -> if (visible) selectTab(index) },
            backdrop = LocalMiuixBackdrop.current,
            visible = visible,
        )
    }

    @Composable
    private fun rememberTabSelection(): (Int) -> Unit {
        val tabNavigator = LocalTabNavigator.current
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        return remember(tabNavigator, navigator, scope) {
            { index ->
                val tab = TABS[index]
                if (tabNavigator.current::class != tab::class) {
                    tabNavigator.current = tab
                } else {
                    scope.launch { tab.onReselect(navigator) }
                }
            }
        }
    }

    private val eu.kanade.presentation.util.Tab.navigationIcon: ImageVector
        get() = when (this) {
            LibraryTab -> MiuixIcons.Glass.FolderOutline
            UpdatesTab -> MiuixIcons.Glass.NotificationOutline
            HistoryTab -> MiuixIcons.Glass.ClockOutline
            BrowseTab -> MiuixIcons.Glass.Search
            else -> MiuixIcons.Glass.More
        }

    @Composable
    private fun tabBadge(tab: eu.kanade.presentation.util.Tab): (@Composable () -> Unit)? {
        if (tab !is UpdatesTab && tab !is BrowseTab) return null
        val context = LocalContext.current
        val count by produceState(initialValue = 0, tab) {
            val graph = context.appGraph
            when (tab) {
                is UpdatesTab -> {
                    combine(
                        graph.libraryPreferences.newShowUpdatesCount.changes(),
                        graph.libraryPreferences.newUpdatesCount.changes(),
                    ) { show, count ->
                        if (show) count else 0
                    }
                        .collectLatest { value = it }
                }

                is BrowseTab -> {
                    graph.sourcePreferences.extensionUpdatesCount.changes()
                        .collectLatest { value = it }
                }

                else -> value = 0
            }
        }
        if (count <= 0) return null
        return {
            Badge {
                val desc = when (tab) {
                    is UpdatesTab -> pluralStringResource(
                        MR.plurals.notification_chapters_generic,
                        count = count,
                        count,
                    )

                    is BrowseTab -> pluralStringResource(
                        MR.plurals.update_check_notification_ext_updates,
                        count = count,
                        count,
                    )

                    else -> null
                }
                Text(
                    text = count.toString(),
                    modifier = Modifier.semantics {
                        if (desc != null) contentDescription = desc
                    },
                )
            }
        }
    }

    suspend fun search(query: String) {
        librarySearchEvent.send(query)
    }

    suspend fun openTab(tab: Tab) {
        openTabEvent.send(tab)
    }

    @Composable
    fun CompactNavigationVisibility(visible: Boolean) {
        val navigation = LocalCompactNavigationVisible.current ?: return
        DisposableEffect(navigation, visible) {
            navigation.value = visible
            onDispose { navigation.value = true }
        }
    }

    sealed interface Tab {
        data class Library(val mangaIdToOpen: Long? = null) : Tab
        data object Updates : Tab
        data object History : Tab
        data class Browse(val toExtensions: Boolean = false) : Tab
        data class More(val toDownloads: Boolean) : Tab
    }
}
