package tachiyomi.presentation.core.components.miuix

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.CardColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.CardColors as MiuixCardColors

@Composable
fun popupCardColors(): MiuixCardColors =
    if (LocalMiuixPopupBackdrop.current == null) {
        GlassCardDefaults.colors(color = MiuixTheme.colorScheme.secondaryContainer)
    } else {
        GlassCardDefaults.colors()
    }

@Composable
@Suppress("UNUSED_PARAMETER")
fun ElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassCard(modifier = modifier, colors = popupCardColors(), content = content)
}

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassCard(
        modifier = modifier,
        colors = if (colors == null) {
            popupCardColors()
        } else {
            GlassCardDefaults.colors(color = colors.containerColor, contentColor = colors.contentColor)
        },
        content = content,
    )
}
