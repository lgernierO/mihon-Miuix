package tachiyomi.presentation.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator

/** Miuix owns both determinate progress and the indeterminate animation. */
@Composable
fun CombinedCircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val value = progress().coerceIn(0f, 1f)
    val animatedProgress = animateFloatAsState(targetValue = value, label = "progress")
    if (value > 0f) {
        CircularProgressIndicator(modifier = modifier, progress = { animatedProgress.value })
    } else {
        CircularProgressIndicator(modifier = modifier)
    }
}
