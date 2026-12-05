package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.CheckboxDefaults
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiuixCheckbox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        onClick = onCheckedChange?.let { callback -> { callback(!checked) } },
        modifier = if (onCheckedChange == null) modifier else modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        enabled = enabled,
    )
}

@Composable
fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiuixCheckbox(
        state = state,
        onClick = onClick,
        modifier = if (onClick == null) modifier else modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        colors = CheckboxDefaults.checkboxColors(),
        enabled = enabled,
    )
}

/** Compact circular surface; keep the Android hit area independent of the visible diameter. */
internal val IconButtonVisualSize = GlassTopAppBarDefaults.ButtonSize
internal val IconButtonTouchTargetSize = 48.dp
val CompactIconButtonSize = 36.dp
val LocalMiuixGlassHeader = compositionLocalOf { false }

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    contentModifier: Modifier = Modifier,
    backgroundColor: Color = Color.Unspecified,
    size: Dp = IconButtonVisualSize,
    content: @Composable () -> Unit,
) {
    GlassActionIcon(
        onClick = onClick,
        modifier = modifier
            .sizeIn(minWidth = IconButtonTouchTargetSize, minHeight = IconButtonTouchTargetSize)
            .wrapContentSize(Alignment.Center),
        enabled = enabled,
        onLongClick = onLongClick,
        backgroundColor = backgroundColor,
        size = size,
    ) {
        Box(modifier = contentModifier, contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
internal fun GlassActionIcon(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    contentColor: Color = if (enabled) LocalContentColor.current else MiuixTheme.colorScheme.disabledOnSurface,
    size: Dp = IconButtonVisualSize,
    holdDownState: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        MaterialLocalContentColor provides contentColor,
    ) {
        if (LocalMiuixGlassHeader.current && onLongClick == null && enabled && !backgroundColor.isSpecified) {
            GlassIconButton(
                onClick = onClick,
                modifier = modifier.buttonStateSemantics(true),
                size = size,
                content = content,
            )
        } else {
            GlassCard(
                modifier = modifier.buttonStateSemantics(enabled),
                cornerRadius = size / 2,
                colors = GlassCardDefaults.colors(
                    color = backgroundColor.takeOrElse { Color.Transparent },
                    contentColor = contentColor,
                ),
                onClick = onClick.takeIf { enabled },
                onLongPress = onLongClick.takeIf { enabled },
                pressFeedbackType = if (enabled) PressFeedbackType.Sink else PressFeedbackType.None,
                showIndication = true,
                holdDownState = enabled && holdDownState,
            ) {
                Box(Modifier.size(size), contentAlignment = Alignment.Center) { content() }
            }
        }
    }
}

@Composable
fun CompactIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    contentModifier: Modifier = Modifier,
    backgroundColor: Color = Color.Unspecified,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        onLongClick = onLongClick,
        contentModifier = contentModifier,
        backgroundColor = backgroundColor,
        size = CompactIconButtonSize,
        content = content,
    )
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors? = null,
    shape: Shape? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val background = if (colors == null) {
        if (enabled) MiuixTheme.colorScheme.secondaryVariant else MiuixTheme.colorScheme.disabledSecondaryVariant
    } else {
        if (enabled) colors.containerColor else colors.disabledContainerColor
    }
    val foreground = if (colors == null) {
        if (enabled) MiuixTheme.colorScheme.onSecondaryVariant else MiuixTheme.colorScheme.disabledOnSecondaryVariant
    } else {
        if (enabled) colors.contentColor else colors.disabledContentColor
    }
    GlassActionIcon(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        backgroundColor = background.takeIf { it != Color.Unspecified } ?: Color.Transparent,
        contentColor = foreground,
        size = IconButtonTouchTargetSize,
        content = content,
    )
}

internal fun Modifier.buttonStateSemantics(enabled: Boolean): Modifier = semantics {
    role = Role.Button
    if (!enabled) disabled()
}
