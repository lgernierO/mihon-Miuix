package tachiyomi.presentation.core.components.miuix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.util.LocalMiuixScrollBehavior
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults

/** Marks content hosted on a dialog or sheet surface. */
val LocalGlassDialog = compositionLocalOf { false }

/**
 * Application dialog integration. The current window's Scaffold
 * hosts the glass surface outside its recorded scene, retaining nullable dismissal and caller-owned
 * visibility, margins and completion callbacks.
 */
@Composable
fun AppGlassDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    summary: String? = null,
    summaryColor: Color = DialogDefaults.summaryColor(),
    backgroundColor: Color = GlassDialogDefaults.containerColor(),
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalMiuixPopupBackdrop.current
    val renderInRootScaffold = LocalMiuixPopupInRoot.current
    GlassDialog(
        show = show,
        modifier = modifier,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        containerColor = backgroundColor,
        enableWindowDim = enableWindowDim,
        onDismissRequest = { onDismissRequest?.invoke() },
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        dimColor = GlassDialogDefaults.ScrimColor,
        backdrop = backdrop,
    ) {
        GlassPopupContent(backdrop, renderInRootScaffold) {
            BackHandler(enabled = show && onDismissRequest == null) {}
            content()
        }
    }
}

@Composable
fun AppGlassBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    backgroundColor: Color = GlassBottomSheetDefaults.containerColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = GlassBottomSheetDefaults.InsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    progressiveBlur: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = LocalMiuixPopupBackdrop.current
    val renderInRootScaffold = LocalMiuixPopupInRoot.current
    GlassBottomSheet(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction?.let { action ->
            { GlassPopupContent(backdrop, renderInRootScaffold, isHeader = true, content = action) }
        },
        endAction = endAction?.let { action ->
            { GlassPopupContent(backdrop, renderInRootScaffold, isHeader = true, content = action) }
        },
        headerBottomContent = headerBottomContent,
        containerColor = backgroundColor,
        enableWindowDim = enableWindowDim,
        cornerRadius = cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = { onDismissRequest?.invoke() },
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        dragHandleColor = dragHandleColor,
        allowDismiss = allowDismiss && onDismissRequest != null,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = GlassBottomSheetDefaults.ScrimColor,
        backdrop = backdrop,
        progressiveBlur = progressiveBlur && backdrop != null,
    ) { innerPadding ->
        GlassPopupContent(backdrop, renderInRootScaffold) {
            BackHandler(enabled = show && (!allowDismiss || onDismissRequest == null)) {}
            content(innerPadding)
        }
    }
}

@Composable
private fun GlassPopupContent(
    backdrop: Backdrop?,
    renderInRootScaffold: Boolean,
    isHeader: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMiuixBackdrop provides null,
        LocalMiuixPopupBackdrop provides backdrop,
        LocalMiuixPopupInRoot provides renderInRootScaffold,
        LocalMiuixGlassHeader provides isHeader,
        LocalMiuixScrollBehavior provides null,
        LocalMiuixNavigationBarPadding provides 0.dp,
        LocalTopBarStartInset provides { 0.dp },
        LocalTopAppBarTitleAlpha provides { 1f },
        LocalTopAppBarCenterObstructionStart provides Dp.Unspecified,
        LocalGlassDialog provides true,
        content = content,
    )
}
