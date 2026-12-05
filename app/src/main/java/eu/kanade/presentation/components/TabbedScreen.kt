package eu.kanade.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.SnackbarHost
import tachiyomi.presentation.core.components.miuix.TabRow
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.LocalMiuixScrollBehavior
import tachiyomi.presentation.core.util.rememberPagerTabSelection
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.pagerGestureOverride

@Composable
fun TabbedScreen(
    titleRes: StringResource,
    tabs: List<TabContent>,
    state: PagerState = rememberPagerState { tabs.size },
    searchQuery: String? = null,
    onChangeSearchQuery: (String?) -> Unit = {},
) {
    if (tabs.isEmpty()) return
    val selection = rememberPagerTabSelection(state, tabs.map { it.titleRes })
    val snackbarHostState = remember { SnackbarHostState() }
    val flingBehavior = PagerDefaults.flingBehavior(state, snapAnimationSpec = PagerNavigationSpringSpec)
    val scrollOwners = tabs.map { tab ->
        key(tab.titleRes) {
            val barState = rememberTopAppBarState(initialHeightOffsetLimit = 0f)
            rememberLazyListState() to MiuixScrollBehavior(state = barState)
        }
    }
    val activePage = state.currentPage.coerceIn(tabs.indices)
    val (activeList, activeBar) = scrollOwners[activePage]

    Scaffold(
        topBarScrollBehavior = activeBar,
        topBar = {
            val tab = tabs[activePage]
            val searchEnabled = tab.searchEnabled

            SearchToolbar(
                title = stringResource(titleRes),
                searchEnabled = searchEnabled,
                searchQuery = if (searchEnabled) searchQuery else null,
                onChangeSearchQuery = onChangeSearchQuery,
                actions = { AppBarActions(tab.actions) },
                scrollBehavior = it,
                scrollState = activeList,
                bottomContent = {
                    Column {
                        TabRow(
                            tabs = tabs.map { tab ->
                                val title = stringResource(tab.titleRes)
                                tab.badgeNumber?.let { "$title ($it)" } ?: title
                            },
                            selectedTabIndex = selection.selectedIndex,
                            onTabSelected = selection::select,
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 10.dp),
                            followPager = true,
                        )
                        tab.headerContent()
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        HorizontalPager(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = contentPadding.calculateStartPadding(LocalLayoutDirection.current),
                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current),
                )
                .pagerGestureOverride(
                    pagerState = state,
                    flingBehavior = flingBehavior,
                    mode = PagerInterceptionMode.CrossAxis,
                    onTriggered = selection::cancel,
                ),
            state = state,
            flingBehavior = flingBehavior,
            verticalAlignment = Alignment.Top,
            userScrollEnabled = false,
            pageNestedScrollConnection = PagerGestureNestedScrollConnection,
            overscrollEffect = null,
        ) { page ->
            val (listState, scrollBehavior) = scrollOwners[page]
            CompositionLocalProvider(LocalMiuixScrollBehavior provides scrollBehavior) {
                tabs[page].content(
                    PaddingValues(
                        top = contentPadding.calculateTopPadding(),
                        bottom = contentPadding.calculateBottomPadding(),
                    ),
                    snackbarHostState,
                    listState,
                )
            }
        }
    }
}

data class TabContent(
    val titleRes: StringResource,
    val badgeNumber: Int? = null,
    val searchEnabled: Boolean = false,
    val actions: List<AppBar.AppBarAction> = listOf(),
    val headerContent: @Composable () -> Unit = {},
    val content: @Composable (
        contentPadding: PaddingValues,
        snackbarHostState: SnackbarHostState,
        listState: LazyListState,
    ) -> Unit,
)
