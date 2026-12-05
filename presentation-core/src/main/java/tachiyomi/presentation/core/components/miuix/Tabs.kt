package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.glass

val AppTabRowHeight = 42.dp

@Composable
fun TabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    followPager: Boolean = false,
) {
    if (tabs.isEmpty()) return
    val selected = selectedTabIndex.coerceIn(tabs.indices)
    val backdrop = LocalMiuixBackdrop.current
    val floatingBackdrop = backdrop.takeIf { LocalTopBarContentScrolled.current }
    val surfaceAlpha = if (floatingBackdrop != null) 1f else 0f
    BoxWithConstraints(
        modifier.fillMaxWidth().semantics { collectionInfo = CollectionInfo(1, tabs.size) },
    ) {
        if (GlassTabRowDefaults.MinTabWidth * tabs.size <= maxWidth) {
            GlassSegmentedTabRow(
                tabs = tabs,
                selectedIndex = selected,
                onSelect = onTabSelected,
                backdrop = backdrop ?: rememberLayerBackdrop(),
                surfaceAlpha = surfaceAlpha,
                height = AppTabRowHeight,
            )
        } else if (followPager) {
            TabRowWithContour(
                tabs = tabs,
                selectedTabIndex = selected,
                onTabSelected = onTabSelected,
                modifier = if (floatingBackdrop != null) {
                    Modifier.glass(
                        backdrop = floatingBackdrop,
                        shape = GlassSegmentedTabRowDefaults.shape(AppTabRowHeight),
                        material = GlassSegmentedTabRowDefaults.material(),
                        stroke = GlassSegmentedTabRowDefaults.stroke(),
                    )
                } else {
                    Modifier
                },
                colors = TabRowDefaults.tabRowColors(
                    backgroundColor = if (floatingBackdrop != null) {
                        Color.Transparent
                    } else {
                        GlassSegmentedTabRowDefaults.restingTrackColor()
                    },
                    selectedBackgroundColor = GlassSegmentedTabRowDefaults.indicatorColor(),
                ),
                minWidth = GlassTabRowDefaults.MinTabWidth,
                height = AppTabRowHeight,
                cornerRadius = AppTabRowHeight / 2,
            )
        } else {
            GlassScrollableTabRow(
                tabs = tabs,
                selectedIndex = selected,
                onSelect = onTabSelected,
                backdrop = backdrop,
                surfaceAlpha = surfaceAlpha,
                height = AppTabRowHeight,
            )
        }
    }
}
