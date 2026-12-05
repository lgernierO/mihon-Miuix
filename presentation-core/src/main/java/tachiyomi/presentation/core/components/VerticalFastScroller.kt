package tachiyomi.presentation.core.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ScrollBarDefaults
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun VerticalFastScroller(
    state: ScrollableState,
    modifier: Modifier = Modifier,
    thumbAllowed: () -> Boolean = { true },
    thumbColor: Color = Color.Unspecified,
    topContentPadding: Dp = 0.dp,
    bottomContentPadding: Dp = 0.dp,
    endContentPadding: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Box(modifier, propagateMinConstraints = true) {
        content()
        if (thumbAllowed() && (state.canScrollForward || state.canScrollBackward)) {
            val adapter = rememberScrollBarAdapter(state)
            BoxWithConstraints(Modifier.matchParentSize().padding(end = endContentPadding)) {
                if (maxHeight - topContentPadding - bottomContentPadding > ScrollBarDefaults.ThumbMinLength &&
                    adapter.contentSize > adapter.viewportSize
                ) {
                    VerticalScrollBar(
                        adapter = adapter,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                        trackPadding = PaddingValues(top = topContentPadding, bottom = bottomContentPadding),
                        colors = ScrollBarDefaults.scrollBarColors(thumbColor = thumbColor),
                    )
                }
            }
        }
    }
}
