package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import eu.kanade.presentation.more.settings.LocalPreferenceHighlighted
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Show
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
fun SwitchPreferenceWidget(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    checked: Boolean = false,
    enabled: Boolean = true,
    onCheckedChanged: (Boolean) -> Unit,
) {
    SwitchPreference(
        modifier = modifier.highlightBackground(LocalPreferenceHighlighted.current),
        title = title,
        summary = subtitle?.takeUnless { it.isBlank() },
        startAction = icon?.let {
            { PreferenceIcon(imageVector = it, enabled = enabled) }
        },
        checked = checked,
        onCheckedChange = onCheckedChanged,
        enabled = enabled,
    )
}
