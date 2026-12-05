package eu.kanade.presentation.more.settings.widget

import androidx.compose.runtime.Composable
import tachiyomi.i18n.MR
import tachiyomi.i18n.download_ahead_info
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Info

@Composable
internal fun InfoWidget(text: String) {
    BasicComponent(
        summary = text,
        startAction = {
            PreferenceIcon(imageVector = MiuixIcons.Glass.Info)
        },
    )
}
