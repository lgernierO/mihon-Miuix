package tachiyomi.presentation.core.components.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator

@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.primary,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    progress: (() -> Float)? = null,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    val colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = color)
    if (progress == null) {
        MiuixCircularProgressIndicator(modifier = modifier, colors = colors, strokeWidth = strokeWidth, size = size)
    } else {
        MiuixCircularProgressIndicator(
            progress = progress,
            modifier = modifier,
            colors = colors,
            strokeWidth = strokeWidth,
            size = size,
        )
    }
}

@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
) {
    if (progress == null) {
        MiuixLinearProgressIndicator(modifier = modifier)
    } else {
        MiuixLinearProgressIndicator(progress = progress, modifier = modifier)
    }
}
