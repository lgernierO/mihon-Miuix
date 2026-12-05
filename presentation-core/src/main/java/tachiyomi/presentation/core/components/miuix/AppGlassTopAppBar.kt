package tachiyomi.presentation.core.components.miuix

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Shared with tabs in bottomContent; the native bar owns the material animation. */
val LocalTopBarContentScrolled = compositionLocalOf { false }

@Composable
fun AppGlassTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    subtitle: String = "",
    color: Color = MiuixTheme.colorScheme.surface,
    expandable: Boolean = true,
    isContentScrolled: Boolean? = null,
    scrollBehavior: ScrollBehavior? = null,
    scrollState: ScrollableState? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titleAlpha: () -> Float = { 1f },
    backgroundAlpha: () -> Float = { 1f },
    bandOverhang: Dp = GlassTopAppBarDefaults.BandOverhang,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
) {
    val canExpand = expandable && !LocalWideNavigationRail.current
    if (canExpand && scrollState != null && scrollBehavior != null) {
        SyncRestoredScrollPosition(scrollState, scrollBehavior)
    }
    val contentScrolled by remember(scrollBehavior, scrollState, isContentScrolled) {
        computedStateOf {
            (
                isContentScrolled ?: scrollState?.canScrollBackward
                    ?: scrollBehavior?.state?.let { it.contentOffset < -1f } ?: true
                ) ||
                (scrollBehavior?.state?.overscrollOffset ?: 0f) < -1f
        }
    }
    val railTitleAlpha = LocalTopAppBarTitleAlpha.current
    val bandBrush = remember(color) { GlassTopAppBarDefaults.bandBrush(color) }
    val backdrop = LocalMiuixBackdrop.current
    CompositionLocalProvider(LocalTopBarContentScrolled provides contentScrolled) {
        GlassTopAppBar(
            title = title,
            isContentScrolled = contentScrolled,
            modifier = modifier,
            contentModifier = Modifier.navigationRailContentPadding().then(contentModifier),
            expandable = canExpand,
            subtitle = subtitle,
            backdrop = backdrop,
            progressiveBlur = backdrop != null,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            titleBlurRadius = if (LocalMiuixGlassEnabled.current) GlassTopAppBarDefaults.TitleBlurRadius else 0.dp,
            bandBrush = bandBrush,
            bandOverhang = bandOverhang,
            scrollBehavior = scrollBehavior,
            titleAlpha = { titleAlpha() * railTitleAlpha() },
            backgroundAlpha = backgroundAlpha,
            centerObstructionStart = LocalTopAppBarCenterObstructionStart.current,
            navigationIcon = {
                CompositionLocalProvider(LocalMiuixGlassHeader provides true, content = navigationIcon)
            },
            actions = {
                CompositionLocalProvider(LocalMiuixGlassHeader provides true) { actions() }
            },
            bottomContent = bottomContent,
        )
    }
}

@Composable
private fun SyncRestoredScrollPosition(scrollState: ScrollableState, behavior: ScrollBehavior) {
    LaunchedEffect(scrollState, behavior) {
        val bar = behavior.state
        var previouslyOverlapping = false
        snapshotFlow {
            if (scrollState.isScrollInProgress) null else scrollState.canScrollBackward to bar.heightOffsetLimit
        }.collectLatest { position ->
            val (overlapping, limit) = position ?: return@collectLatest
            if (limit >= 0f || limit == -Float.MAX_VALUE) return@collectLatest
            val target = when {
                overlapping -> limit
                previouslyOverlapping || bar.contentOffset < -1f || !scrollState.canScrollForward -> 0f
                else -> return@collectLatest
            }
            previouslyOverlapping = overlapping
            if (!overlapping) bar.contentOffset = 0f
            if (bar.heightOffset != target) {
                val spec = behavior.snapAnimationSpec
                if (spec == null) {
                    bar.heightOffset = target
                } else {
                    animate(bar.heightOffset, target, animationSpec = spec) { value, _ -> bar.heightOffset = value }
                }
            }
        }
    }
}
