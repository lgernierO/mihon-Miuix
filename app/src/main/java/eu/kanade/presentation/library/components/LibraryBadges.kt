package eu.kanade.presentation.library.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import tachiyomi.presentation.core.components.Badge
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.FolderOutline
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun DownloadsBadge(count: Int) {
    if (count > 0) {
        Badge(
            text = "$count",
            color = MiuixTheme.colorScheme.tertiaryContainer,
            textColor = MiuixTheme.colorScheme.onTertiaryContainer,
        )
    }
}

@Composable
internal fun UnreadBadge(count: Long) {
    if (count > 0) {
        Badge(text = "$count")
    }
}

@Composable
internal fun LanguageBadge(
    isLocal: Boolean,
    sourceLanguage: String,
) {
    if (isLocal) {
        Badge(
            imageVector = MiuixIcons.Glass.FolderOutline,
            color = MiuixTheme.colorScheme.tertiaryContainer,
            iconColor = MiuixTheme.colorScheme.onTertiaryContainer,
        )
    } else if (sourceLanguage.isNotEmpty()) {
        Badge(
            text = sourceLanguage.uppercase(),
            color = MiuixTheme.colorScheme.tertiaryContainer,
            textColor = MiuixTheme.colorScheme.onTertiaryContainer,
        )
    }
}
