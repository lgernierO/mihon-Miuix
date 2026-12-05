package tachiyomi.presentation.core.components.miuix

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.IconButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor

/** Independent platform dialogs host their menus in their own Scaffold. */
val LocalMiuixPopupInRoot = compositionLocalOf { true }

/**
 * Full-page menu host kept alive through the library's public exit motion. The first mounted frame
 * is closed so the glass component can animate from its anchor; the host is removed only after all
 * transform and ordinary-popup tracks have settled, releasing its input layer without a timer.
 */
@Composable
internal fun GlassMenuHost(
    show: Boolean,
    content: @Composable (Boolean) -> Unit,
) {
    val mounted = remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (show) mounted.value = true
    }
    if (!mounted.value) return

    val renderInRootScaffold = LocalMiuixPopupInRoot.current
    val backdrop = LocalMiuixPopupBackdrop.current
    PopupLayout(
        visible = mounted,
        enterTransition = EnterTransition.None,
        exitTransition = ExitTransition.None,
        enableWindowDim = false,
        enableBackHandler = false,
        renderInRootScaffold = renderInRootScaffold,
    ) {
        var ready by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            withFrameNanos { }
            ready = true
        }
        val visible = show && ready
        val transition = updateTransition(visible, label = "glassMenuHost")
        val bounds = transition.animateFloat(
            transitionSpec = { GlassMotion.transformBounds(targetState) },
            label = "glassMenuHostBounds",
        ) { if (it) 1f else 0f }
        val center = transition.animateFloat(
            transitionSpec = { GlassMotion.transformCenter(targetState) },
            label = "glassMenuHostCenter",
        ) { if (it) 1f else 0f }
        val icon = transition.animateFloat(
            transitionSpec = { GlassMotion.transformIconMaterial(targetState) },
            label = "glassMenuHostIcon",
        ) { if (it) 1f else 0f }
        val material = transition.animateFloat(
            transitionSpec = { GlassMotion.transformContentMaterial(targetState) },
            label = "glassMenuHostMaterial",
        ) { if (it) 1f else 0f }
        val popup = transition.animateFloat(
            transitionSpec = { GlassMotion.popupMorph() },
            label = "glassMenuHostPopup",
        ) { if (it) 1f else 0f }
        val fade = transition.animateFloat(
            transitionSpec = { GlassMotion.popupMorphFade(targetState) },
            label = "glassMenuHostFade",
        ) { if (it) 1f else 0f }
        val blur = transition.animateFloat(
            transitionSpec = { GlassMotion.popupMorphBlur() },
            label = "glassMenuHostBlur",
        ) { if (it) 1f else 0f }
        val secondary = transition.animateFloat(
            transitionSpec = { GlassMotion.secondaryPopup(targetState) },
            label = "glassMenuHostSecondary",
        ) { if (it) 1f else 0f }

        LaunchedEffect(show, ready, transition) {
            if (!show) {
                snapshotFlow {
                    !transition.isRunning && !transition.currentState && !transition.targetState &&
                        bounds.value == 0f && center.value == 0f && icon.value == 0f && material.value == 0f &&
                        popup.value == 0f && fade.value == 0f && blur.value == 0f && secondary.value == 0f
                }.first { it }
                mounted.value = false
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            CompositionLocalProvider(
                LocalMiuixBackdrop provides null,
                LocalMiuixPopupBackdrop provides backdrop,
                LocalMiuixPopupInRoot provides renderInRootScaffold,
                LocalMiuixGlassHeader provides false,
            ) {
                content(visible)
            }
        }
    }
}

@Composable
fun AppGlassIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    size: Dp = IconButtonVisualSize,
    content: @Composable () -> Unit,
) {
    AppGlassIconDropdownMenu(
        entries = remember(entry) { listOf(entry) },
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        backgroundColor = backgroundColor,
        minHeight = minHeight,
        minWidth = minWidth,
        size = size,
        content = content,
    )
}

/** The public glass menu retains grouped entries, selected rows and cascading children. */
@Composable
fun AppGlassIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    size: Dp = IconButtonVisualSize,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val currentContent by rememberUpdatedState(content)
    val hapticFeedback = LocalHapticFeedback.current
    val actualEnabled = enabled && entries.any { it.items.isNotEmpty() }
    val contentColor = if (actualEnabled) LocalContentColor.current else MiuixTheme.colorScheme.disabledOnSurface
    val radius = size / 2
    val sizing = GlassPopupSizing(maxHeight = maxHeight ?: GlassPopupDefaults.MaxHeight)
    val setExpanded: (Boolean) -> Unit = remember {
        { next ->
            if (expanded != next) {
                expanded = next
                currentOnExpandedChange?.invoke(next)
            }
        }
    }
    LaunchedEffect(actualEnabled) {
        if (!actualEnabled) setExpanded(false)
    }

    // Legacy minWidth/minHeight describe the hit area, not the glass material or popup anchor.
    Box(
        modifier = modifier.sizeIn(
            minWidth = maxOf(minWidth, IconButtonTouchTargetSize),
            minHeight = maxOf(minHeight, IconButtonTouchTargetSize),
        ),
        contentAlignment = Alignment.Center,
    ) {
        GlassActionIcon(
            onClick = {
                setExpanded(!expanded)
                if (expanded) hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
            },
            modifier = Modifier.glassPopupAnchor(anchor, cornerRadius = radius),
            backgroundColor = backgroundColor,
            contentColor = contentColor,
            size = size,
            enabled = actualEnabled,
            holdDownState = expanded,
        ) {
            Box(modifier = Modifier.glassPopupAnchorContent(anchor)) {
                currentContent()
            }
        }
    }

    GlassMenuHost(show = expanded) { visible ->
        Box(modifier = Modifier.fillMaxSize()) {
            GlassIconDropdownMenu(
                show = visible,
                onDismissRequest = { setExpanded(false) },
                anchor = anchor,
                anchorContent = {
                    Box(Modifier.clearAndSetSemantics {}) {
                        CompositionLocalProvider(
                            LocalContentColor provides contentColor,
                            MaterialLocalContentColor provides contentColor,
                        ) { currentContent() }
                    }
                },
                entries = entries,
                backdrop = LocalMiuixPopupBackdrop.current,
                sizing = sizing,
                collapseOnSelection = collapseOnSelection,
            )
        }
    }
}

@Composable
fun AppGlassSurfaceDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 24.dp,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    content: @Composable (anchorContentModifier: Modifier) -> Unit,
) {
    val entries = remember(entry) { listOf(entry) }
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val currentContent by rememberUpdatedState(content)
    val hapticFeedback = LocalHapticFeedback.current
    val actualEnabled = enabled && entry.items.isNotEmpty()
    val contentColor = if (actualEnabled) LocalContentColor.current else MiuixTheme.colorScheme.disabledOnSurface
    val sizing = GlassPopupSizing(maxHeight = maxHeight ?: GlassPopupDefaults.MaxHeight)

    LaunchedEffect(actualEnabled) {
        if (!actualEnabled) expanded = false
    }

    GlassCard(
        modifier = modifier
            .glassPopupAnchor(anchor, cornerRadius = cornerRadius)
            .buttonStateSemantics(actualEnabled),
        cornerRadius = cornerRadius,
        colors = GlassCardDefaults.colors(
            color = Color.Transparent,
            contentColor = contentColor,
        ),
        onClick = if (actualEnabled) {
            {
                expanded = !expanded
                if (expanded) hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
            }
        } else {
            null
        },
        pressFeedbackType = if (actualEnabled) PressFeedbackType.Sink else PressFeedbackType.None,
        showIndication = true,
        holdDownState = actualEnabled && expanded,
    ) {
        currentContent(Modifier.glassPopupAnchorContent(anchor))
    }

    GlassMenuHost(show = expanded) { visible ->
        Box(modifier = Modifier.fillMaxSize()) {
            GlassIconDropdownMenu(
                show = visible,
                onDismissRequest = { expanded = false },
                anchor = anchor,
                anchorContent = {
                    Box(Modifier.clearAndSetSemantics {}) {
                        CompositionLocalProvider(
                            LocalContentColor provides contentColor,
                            MaterialLocalContentColor provides contentColor,
                        ) { currentContent(Modifier) }
                    }
                },
                entries = entries,
                backdrop = LocalMiuixPopupBackdrop.current,
                sizing = sizing,
                collapseOnSelection = collapseOnSelection,
            )
        }
    }
}

/** Items-based preference adapter; selection and host lifetime remain framework owned. */
@Composable
fun AppGlassDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: (@Composable () -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    val renderInRootScaffold = LocalMiuixPopupInRoot.current
    GlassDropdownPreference(
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = LocalMiuixPopupBackdrop.current,
        modifier = modifier,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = GlassPopupSizing(maxHeight = maxHeight ?: GlassPopupDefaults.MaxHeight),
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        onExpandedChange = onExpandedChange,
        onSelectedIndexChange = { onSelectedIndexChange?.invoke(it) },
    )
}
