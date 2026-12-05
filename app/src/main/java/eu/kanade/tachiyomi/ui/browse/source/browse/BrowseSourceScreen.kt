package eu.kanade.tachiyomi.ui.browse.source.browse

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.presentation.browse.BrowseSourceContent
import eu.kanade.presentation.browse.MissingSourceScreen
import eu.kanade.presentation.browse.components.BrowseSourceToolbar
import eu.kanade.presentation.browse.components.RemoveMangaDialog
import eu.kanade.presentation.category.components.ChangeCategoryDialog
import eu.kanade.presentation.manga.DuplicateMangaDialog
import eu.kanade.presentation.util.AssistContentScreen
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.ui.browse.extension.details.SourcePreferencesScreen
import eu.kanade.tachiyomi.ui.browse.source.browse.BrowseSourceViewModel.Listing
import eu.kanade.tachiyomi.ui.category.CategoryScreen
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.webview.WebViewActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import mihon.feature.migration.dialog.MigrateMangaDialog
import mihon.presentation.core.util.collectAsLazyPagingItems
import tachiyomi.core.common.Constants
import tachiyomi.domain.source.model.StubSource
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_filter
import tachiyomi.i18n.latest
import tachiyomi.i18n.popular
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.AppTabRowHeight
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.components.miuix.LocalTopBarContentScrolled
import tachiyomi.presentation.core.components.miuix.SnackbarHost
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.source.local.LocalSource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Filter
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication

data class BrowseSourceScreen(
    val sourceId: Long,
    private val listingQuery: String?,
) : Screen(), AssistContentScreen {

    private var assistUrl: String? = null

    override fun onProvideAssistUrl() = assistUrl

    @Composable
    override fun Content() {
        val viewModel =
            assistedMetroViewModel<BrowseSourceViewModel, BrowseSourceViewModel.Factory> {
                create(sourceId = sourceId, listingQuery = listingQuery)
            }
        val state by viewModel.state.collectAsState()

        val navigator = LocalNavigator.currentOrThrow
        val navigateUp: () -> Unit = {
            when {
                !state.isUserQuery && state.toolbarQuery != null -> viewModel.setToolbarQuery(null)
                else -> navigator.pop()
            }
        }

        val source = state.source
        if (source == null) {
            LoadingScreen()
            return
        }

        if (source is StubSource) {
            MissingSourceScreen(
                source = source,
                navigateUp = navigateUp,
            )
            return
        }

        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val uriHandler = LocalUriHandler.current
        val snackbarHostState = remember { SnackbarHostState() }

        val onHelpClick = { uriHandler.openUri(LocalSource.HELP_URL) }
        val onWebViewClick = f@{
            val httpSource = source as? HttpSource ?: return@f
            context.startActivity(
                WebViewActivity.newIntent(context, httpSource.getHomeUrl(), httpSource.id, httpSource.name),
            )
        }

        LaunchedEffect(source) {
            assistUrl = (source as? HttpSource)?.getHomeUrl()
        }

        Scaffold(
            topBar = { scrollBehavior ->
                BrowseSourceToolbar(
                    searchQuery = state.toolbarQuery,
                    onSearchQueryChange = viewModel::setToolbarQuery,
                    source = source,
                    displayMode = viewModel.displayMode,
                    onDisplayModeChange = { viewModel.displayMode = it },
                    navigateUp = navigateUp,
                    onWebViewClick = onWebViewClick,
                    onHelpClick = onHelpClick,
                    onSettingsClick = { navigator.push(SourcePreferencesScreen(sourceId)) },
                    onSearch = viewModel::search,
                    scrollBehavior = scrollBehavior,
                ) {
                    if (source.supportsLatest || state.filters.isNotEmpty()) {
                        BrowseSourceHeaderControls(
                            supportsLatest = source.supportsLatest,
                            hasFilters = state.filters.isNotEmpty(),
                            listing = state.listing,
                            onSelectPopular = {
                                viewModel.resetFilters()
                                viewModel.setListing(Listing.Popular)
                            },
                            onSelectLatest = {
                                viewModel.resetFilters()
                                viewModel.setListing(Listing.Latest)
                            },
                            onOpenFilter = viewModel::openFilterSheet,
                        )
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { paddingValues ->
            BrowseSourceContent(
                source = source,
                mangaList = viewModel.mangaPagerFlowFlow.collectAsLazyPagingItems(),
                columns = viewModel.getColumnsPreference(LocalConfiguration.current.orientation),
                displayMode = viewModel.displayMode,
                snackbarHostState = snackbarHostState,
                contentPadding = paddingValues,
                onWebViewClick = onWebViewClick,
                onHelpClick = { uriHandler.openUri(Constants.URL_HELP) },
                onLocalSourceHelpClick = onHelpClick,
                onMangaClick = { navigator.push((MangaScreen(it.id, true))) },
                onMangaLongClick = { manga ->
                    scope.launch(Dispatchers.IO) {
                        val duplicates = viewModel.getDuplicateLibraryManga(manga)
                        when {
                            manga.favorite -> viewModel.setDialog(BrowseSourceViewModel.Dialog.RemoveManga(manga))
                            duplicates.isNotEmpty() -> viewModel.setDialog(
                                BrowseSourceViewModel.Dialog.AddDuplicateManga(manga, duplicates),
                            )
                            else -> viewModel.addFavorite(manga)
                        }
                    }
                },
            )
        }

        val onDismissRequest = { viewModel.setDialog(null) }
        when (val dialog = state.dialog) {
            is BrowseSourceViewModel.Dialog.Filter -> {
                SourceFilterDialog(
                    onDismissRequest = onDismissRequest,
                    filters = state.filters,
                    onReset = viewModel::resetFilters,
                    onFilter = { viewModel.search(filters = state.filters) },
                    onUpdate = viewModel::setFilters,
                )
            }
            is BrowseSourceViewModel.Dialog.AddDuplicateManga -> {
                DuplicateMangaDialog(
                    duplicates = dialog.duplicates,
                    onDismissRequest = onDismissRequest,
                    onConfirm = { viewModel.addFavorite(dialog.manga) },
                    onOpenManga = { navigator.push(MangaScreen(it.id)) },
                    onMigrate = { viewModel.setDialog(BrowseSourceViewModel.Dialog.Migrate(dialog.manga, it)) },
                )
            }

            is BrowseSourceViewModel.Dialog.Migrate -> {
                MigrateMangaDialog(
                    current = dialog.current,
                    target = dialog.target,
                    // Initiated from the context of [dialog.target] so we show [dialog.current].
                    onClickTitle = { navigator.push(MangaScreen(dialog.current.id)) },
                    onDismissRequest = onDismissRequest,
                )
            }
            is BrowseSourceViewModel.Dialog.RemoveManga -> {
                RemoveMangaDialog(
                    onDismissRequest = onDismissRequest,
                    onConfirm = {
                        viewModel.changeMangaFavorite(dialog.manga)
                    },
                    mangaToRemove = dialog.manga,
                )
            }
            is BrowseSourceViewModel.Dialog.ChangeMangaCategory -> {
                ChangeCategoryDialog(
                    initialSelection = dialog.initialSelection,
                    onDismissRequest = onDismissRequest,
                    onEditCategories = { navigator.push(CategoryScreen()) },
                    onConfirm = { include, _ ->
                        viewModel.changeMangaFavorite(dialog.manga)
                        viewModel.moveMangaToCategories(dialog.manga, include)
                    },
                )
            }
            else -> {}
        }

        LaunchedEffect(Unit) {
            queryEvent.receiveAsFlow()
                .collectLatest {
                    when (it) {
                        is SearchType.Genre -> viewModel.searchGenre(it.txt)
                        is SearchType.Text -> viewModel.search(it.txt)
                    }
                }
        }
    }

    suspend fun search(query: String) = queryEvent.send(SearchType.Text(query))
    suspend fun searchGenre(name: String) = queryEvent.send(SearchType.Genre(name))

    companion object {
        private val queryEvent = Channel<SearchType>()
    }

    sealed class SearchType(val txt: String) {
        class Text(txt: String) : SearchType(txt)
        class Genre(txt: String) : SearchType(txt)
    }
}

@Composable
private fun BrowseSourceHeaderControls(
    supportsLatest: Boolean,
    hasFilters: Boolean,
    listing: Listing,
    onSelectPopular: () -> Unit,
    onSelectLatest: () -> Unit,
    onOpenFilter: () -> Unit,
) {
    val backdrop = LocalMiuixBackdrop.current
    val isScrolled = LocalTopBarContentScrolled.current
    val isSearchListing = listing is Listing.Search

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GlassTopAppBarDefaults.HorizontalPadding)
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (supportsLatest) {
            val popularLabel = stringResource(MR.strings.popular)
            val latestLabel = stringResource(MR.strings.latest)
            val tabs = remember(popularLabel, latestLabel) { listOf(popularLabel, latestLabel) }
            val defaultIndicatorColor = GlassSegmentedTabRowDefaults.indicatorColor()
            val defaultSelectedContentColor = if (MiuixTheme.isDynamicColor) {
                MiuixTheme.colorScheme.primary
            } else {
                MiuixTheme.colorScheme.onSurface
            }
            GlassSegmentedTabRow(
                tabs = tabs,
                selectedIndex = if (listing == Listing.Latest) 1 else 0,
                onSelect = { index ->
                    if (index == 1) onSelectLatest() else onSelectPopular()
                },
                backdrop = backdrop ?: rememberLayerBackdrop(),
                surfaceAlpha = if (backdrop != null && isScrolled) 1f else 0f,
                height = BrowseHeaderControlHeight,
                indicatorColor = if (isSearchListing) {
                    Color.Transparent
                } else {
                    defaultIndicatorColor
                },
                selectedContentColor = if (isSearchListing) {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                } else {
                    defaultSelectedContentColor
                },
                contentColor = if (isSearchListing) {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                } else {
                    MiuixTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f),
            )
        } else if (hasFilters) {
            BrowseSourceGlassPill(
                label = stringResource(MR.strings.popular),
                selected = listing == Listing.Popular,
                onClick = onSelectPopular,
                modifier = Modifier.weight(1f),
            )
        }

        if (hasFilters) {
            BrowseSourceGlassPill(
                label = stringResource(MR.strings.action_filter),
                selected = isSearchListing,
                icon = MiuixIcons.Glass.Filter,
                onClick = onOpenFilter,
            )
        }
    }
}

@Composable
private fun BrowseSourceGlassPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val backdrop = LocalMiuixBackdrop.current?.takeIf { isRuntimeShaderSupported() }
    val isScrolled = LocalTopBarContentScrolled.current
    val shape = remember { GlassShape(BrowseHeaderControlHeight / 2, smoothing = 0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val tabColors = GlassTabRowDefaults.primaryColors()
    val material = GlassTabRowDefaults.material()
    val stroke = GlassTabRowDefaults.stroke()
    val materialRamp = animateFloatAsState(
        targetValue = if (backdrop != null && isScrolled && !selected) 1f else 0f,
        animationSpec = GlassMotion.topBarButtonFloat(),
        label = "browsePillGlassRamp",
    )
    val showGlass by remember(backdrop, materialRamp) {
        computedStateOf { backdrop != null && materialRamp.value > 0.001f }
    }
    val fillColor by animateColorAsState(
        targetValue = if (selected) {
            MiuixTheme.colorScheme.primary
        } else {
            tabColors.restingContainerColor
        },
        animationSpec = GlassMotion.navContent(),
        label = "browsePillFill",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MiuixTheme.colorScheme.onPrimary
        } else {
            MiuixTheme.colorScheme.onSurface
        },
        animationSpec = GlassMotion.navContent(),
        label = "browsePillContent",
    )
    val indication = remember(tabColors.pressedOverlayColor) {
        MiuixIndication(
            color = tabColors.pressedOverlayColor.copy(alpha = 1f),
            pressAlpha = tabColors.pressedOverlayColor.alpha,
        )
    }

    Box(
        modifier = modifier
            .height(BrowseHeaderControlHeight)
            .glassPress(interactionSource = interactionSource)
            .glassShadow(
                shape = shape,
                shadow = GlassShadows.Float,
                alpha = if (backdrop != null) materialRamp.value else 0f,
            )
            .clip(shape)
            .drawBehind { drawRect(fillColor) },
        contentAlignment = Alignment.Center,
    ) {
        if (backdrop != null && showGlass) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = materialRamp.value }
                    .glass(
                        backdrop = backdrop,
                        shape = shape,
                        material = material,
                        stroke = stroke,
                        enabled = showGlass,
                        shading = false,
                    ),
            )
        }
        Row(
            modifier = Modifier
                .height(BrowseHeaderControlHeight)
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                color = contentColor,
                style = if (selected) {
                    MiuixTheme.textStyles.subtitle
                } else {
                    MiuixTheme.textStyles.body2
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val BrowseHeaderControlHeight = AppTabRowHeight
