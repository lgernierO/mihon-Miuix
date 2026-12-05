package tachiyomi.presentation.core.components.miuix

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButtonColors
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import androidx.compose.material3.LocalTextStyle as MaterialLocalTextStyle
import top.yukonga.miuix.kmp.basic.ButtonColors as MiuixButtonColors

/**
 * Small contextual actions retain Miuix's 40dp visual button and reserve the 48dp platform touch
 * target around it. The outer slot has no drawing or click handler; the native Button owns both.
 */
@Composable
fun CompactButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: MiuixButtonColors = GlassDialogButtonDefaults.buttonColors(),
    buttonModifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier.heightIn(min = CompactButtonDefaults.TouchTargetHeight),
        contentAlignment = Alignment.Center,
    ) {
        GlassDialogButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = when (colors) {
                ButtonDefaults.buttonColors() -> GlassDialogButtonDefaults.buttonColors()
                ButtonDefaults.buttonColorsPrimary() -> GlassDialogButtonDefaults.buttonColors(
                    GlassDialogButtonRole.Primary,
                )
                else -> colors
            },
            minHeight = ButtonDefaults.MinHeight,
            insideMargin = CompactButtonDefaults.InsideMargin,
        ) {
            ButtonContent(style = MiuixTheme.textStyles.body2, content = content)
        }
    }
}

object CompactButtonDefaults {
    val TouchTargetHeight = 48.dp
    val IconSize = 18.dp
    val InsideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
}

/**
 * Keeps existing slot-based labels while letting Miuix own the button's shape and interaction.
 * Material color values are accepted only at this migration boundary.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    elevation: ButtonElevation? = null,
    shape: Shape? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = GlassDialogButtonDefaults.InsideMargin,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = GlassDialogButtonRole.Primary,
        colors = colors.glassButtonColors(GlassDialogButtonRole.Primary),
        insideMargin = contentPadding,
        interactionSource = interactionSource,
    ) {
        ButtonContent(content = content)
    }
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = GlassDialogButtonDefaults.InsideMargin,
    content: @Composable RowScope.() -> Unit,
) {
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = if (LocalDialogButtonPrimary.current) GlassDialogButtonRole.Primary else GlassDialogButtonRole.Normal,
        insideMargin = contentPadding,
    ) {
        ButtonContent(content = content)
    }
}

@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = GlassDialogButtonDefaults.CornerRadius,
    minWidth: Dp = GlassDialogButtonDefaults.MinWidth,
    minHeight: Dp = GlassDialogButtonDefaults.MinHeight,
    colors: TextButtonColors = ButtonDefaults.textButtonColors(),
    insideMargin: PaddingValues = GlassDialogButtonDefaults.InsideMargin,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val role = if (LocalDialogButtonPrimary.current || colors.color == MiuixTheme.colorScheme.primary) {
        GlassDialogButtonRole.Primary
    } else {
        GlassDialogButtonRole.Normal
    }
    val standardColors =
        colors == ButtonDefaults.textButtonColors() || colors == ButtonDefaults.textButtonColorsPrimary()
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = cornerRadius,
        minWidth = minWidth,
        minHeight = minHeight,
        role = role,
        colors = if (standardColors) {
            GlassDialogButtonDefaults.buttonColors(role)
        } else {
            MiuixButtonColors(colors.color, colors.disabledColor, colors.textColor, colors.disabledTextColor)
        },
        insideMargin = insideMargin,
        interactionSource = interactionSource,
    ) {
        top.yukonga.miuix.kmp.basic.Text(text = text, style = textStyle ?: MiuixTheme.textStyles.button)
    }
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        ButtonContent(content = content)
    }
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val role = if (colors?.containerColor == MiuixTheme.colorScheme.errorContainer) {
        GlassDialogButtonRole.Destructive
    } else {
        GlassDialogButtonRole.Normal
    }
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        colors = colors.glassButtonColors(role),
    ) {
        ButtonContent(content = content)
    }
}

@Composable
private fun ButtonColors?.glassButtonColors(role: GlassDialogButtonRole): MiuixButtonColors =
    if (this == null || role == GlassDialogButtonRole.Destructive) {
        GlassDialogButtonDefaults.buttonColors(role)
    } else {
        MiuixButtonColors(containerColor, disabledContainerColor, contentColor, disabledContentColor)
    }

@Composable
internal fun RowScope.ButtonContent(
    style: TextStyle = MiuixTheme.textStyles.button,
    content: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(
        MaterialLocalContentColor provides LocalContentColor.current,
        MaterialLocalTextStyle provides style,
    ) {
        content()
    }
}

@Composable
fun SmallExtendedFloatingActionButton(
    text: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    contentDescription: String = text,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val size = GlassFloatingActionButtonDefaults.Size
    GlassFloatingToolbar(
        modifier = modifier.glassPress(interactionSource),
        backdrop = LocalMiuixBackdrop.current,
        cornerRadius = size / 2,
        outSidePadding = PaddingValues(0.dp),
        material = GlassFloatingActionButtonDefaults.material(),
        stroke = GlassFloatingActionButtonDefaults.stroke(),
        fill = GlassFloatingActionButtonDefaults.fill(),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MiuixTheme.colorScheme.onPrimary,
            MaterialLocalContentColor provides MiuixTheme.colorScheme.onPrimary,
            MaterialLocalTextStyle provides MiuixTheme.textStyles.button,
        ) {
            Row(
                modifier = Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics { this.contentDescription = contentDescription }
                    .defaultMinSize(minWidth = size, minHeight = size)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon()
                CapturedAnimatedVisibility(
                    visible = expanded,
                    enter = AppGlassMotion.expandHorizontallyTransition(),
                    exit = AppGlassMotion.shrinkHorizontallyTransition(),
                ) {
                    Text(
                        text = text,
                        modifier = Modifier.padding(start = 12.dp).clearAndSetSemantics {},
                        style = MiuixTheme.textStyles.button,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun Modifier.animateFloatingActionButton(
    visible: Boolean,
    alignment: Alignment = Alignment.BottomEnd,
): Modifier {
    val progress = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) GlassMotion.scaleIn() else GlassMotion.scaleOut(),
        label = "glassFabVisibility",
    )
    return graphicsLayer {
        val value = progress.value
        scaleX = value
        scaleY = value
        alpha = value.coerceIn(0f, 1f)
        transformOrigin = when (alignment) {
            Alignment.BottomEnd -> TransformOrigin(1f, 1f)
            Alignment.BottomStart -> TransformOrigin(0f, 1f)
            else -> TransformOrigin.Center
        }
    }
}
