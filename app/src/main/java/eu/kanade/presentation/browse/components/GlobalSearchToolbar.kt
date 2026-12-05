package eu.kanade.presentation.browse.components

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.SourceFilter
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_global_search
import tachiyomi.i18n.all
import tachiyomi.i18n.has_results
import tachiyomi.i18n.pinned_sources
import tachiyomi.presentation.core.components.miuix.AppGlassMotion
import tachiyomi.presentation.core.components.miuix.AppTabRowHeight
import tachiyomi.presentation.core.components.miuix.LinearProgressIndicator
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.components.miuix.LocalTopBarContentScrolled
import tachiyomi.presentation.core.components.miuix.TabRow
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Filter
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.ScrollBehavior as TopAppBarScrollBehavior

@Composable
fun GlobalSearchToolbar(
    searchQuery: String?,
    progress: Int,
    total: Int,
    navigateUp: () -> Unit,
    onChangeSearchQuery: (String?) -> Unit,
    onSearch: (String) -> Unit,
    hideSourceFilter: Boolean,
    sourceFilter: SourceFilter,
    onChangeSearchFilter: (SourceFilter) -> Unit,
    onlyShowHasResults: Boolean,
    onToggleResults: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val cutout = WindowInsets.displayCutout
    val navBars = WindowInsets.navigationBars
    val horizontalInsets = remember(cutout, navBars) {
        cutout.union(navBars).only(WindowInsetsSides.Horizontal)
    }
    val pinnedLabel = stringResource(MR.strings.pinned_sources)
    val allLabel = stringResource(MR.strings.all)
    val filterTabs = remember(pinnedLabel, allLabel) { listOf(pinnedLabel, allLabel) }

    SearchToolbar(
        title = stringResource(MR.strings.action_global_search),
        searchQuery = searchQuery,
        onChangeSearchQuery = onChangeSearchQuery,
        onSearch = onSearch,
        onClickCloseSearch = navigateUp,
        navigateUp = navigateUp,
        scrollBehavior = scrollBehavior,
        bottomContent = {
            val scrolled = LocalTopBarContentScrolled.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(horizontalInsets)
                    .padding(horizontal = GlassTopAppBarDefaults.HorizontalPadding)
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!hideSourceFilter) {
                        TabRow(
                            tabs = filterTabs,
                            selectedTabIndex = if (sourceFilter == SourceFilter.PinnedOnly) 0 else 1,
                            onTabSelected = { index ->
                                onChangeSearchFilter(
                                    if (index == 0) SourceFilter.PinnedOnly else SourceFilter.All,
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    GlassFilterTogglePill(
                        text = stringResource(MR.strings.has_results),
                        icon = MiuixIcons.Glass.Filter,
                        selected = onlyShowHasResults,
                        scrolled = scrolled,
                        onClick = onToggleResults,
                    )
                }
                CapturedAnimatedVisibility(
                    visible = progress in 1..<total,
                    enter = AppGlassMotion.expandVerticallyTransition(),
                    exit = AppGlassMotion.shrinkVerticallyTransition(),
                ) {
                    LinearProgressIndicator(
                        progress = { progress / total.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
    )
}

@Composable
private fun GlassFilterTogglePill(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    scrolled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backdrop = LocalMiuixBackdrop.current
    val shape = remember { GlassShape(AppTabRowHeight / 2, smoothing = 0f) }
    val tabColors = GlassTabRowDefaults.primaryColors()
    val glassProgress by animateFloatAsState(
        targetValue = if (!selected && backdrop != null && scrolled) 1f else 0f,
        animationSpec = GlassMotion.topBarButtonFloat(),
        label = "globalSearchFilterGlass",
    )
    val showGlass by remember(backdrop) { computedStateOf { backdrop != null && glassProgress > 0.001f } }
    val containerColor by animateColorAsState(
        targetValue = if (selected) tabColors.selectedContainerColor else tabColors.restingContainerColor,
        animationSpec = GlassMotion.navContent(),
        label = "globalSearchFilterContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) tabColors.selectedContentColor else MiuixTheme.colorScheme.onSurface,
        animationSpec = GlassMotion.navContent(),
        label = "globalSearchFilterContent",
    )

    Box(
        modifier = modifier
            .height(AppTabRowHeight)
            .then(
                if (selected || showGlass) {
                    Modifier.glassShadow(shape, GlassShadows.Float)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(containerColor, shape)
            .semantics {
                role = Role.Checkbox
                this.selected = selected
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (backdrop != null && showGlass) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = glassProgress
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
                    .glass(
                        backdrop = backdrop,
                        shape = shape,
                        material = GlassTabRowDefaults.material(),
                        stroke = GlassTabRowDefaults.stroke(),
                        shading = false,
                    ),
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = contentColor,
            )
            Text(
                text = text,
                color = contentColor,
                style = MiuixTheme.textStyles.body2.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
