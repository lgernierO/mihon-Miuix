package eu.kanade.presentation.components

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.download_notifier_cache_renewal
import tachiyomi.presentation.core.components.miuix.CircularProgressIndicator
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.theme.MiuixTheme

val IndexingBannerBackgroundColor
    @Composable get() = MiuixTheme.colorScheme.primaryContainer

@Composable
fun WarningBanner(
    textRes: StringResource,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(textRes),
        modifier = modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.errorContainer)
            .padding(16.dp),
        color = MiuixTheme.colorScheme.onErrorContainer,
        style = MiuixTheme.textStyles.body2,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun AppStateBanners(
    indexing: Boolean,
    modifier: Modifier = Modifier,
) {
    CapturedAnimatedVisibility(
        visible = indexing,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        IndexingDownloadBanner(
            modifier = modifier.windowInsetsPadding(WindowInsets.statusBars),
        )
    }
}

@Composable
private fun IndexingDownloadBanner(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    Row(
        modifier = Modifier
            .background(color = IndexingBannerBackgroundColor)
            .fillMaxWidth()
            .padding(8.dp)
            .then(modifier),
        horizontalArrangement = Arrangement.Center,
    ) {
        var textHeight by remember { mutableStateOf(16.dp) }
        CircularProgressIndicator(
            modifier = Modifier.requiredSize(textHeight),
            color = MiuixTheme.colorScheme.onPrimaryContainer,
            strokeWidth = textHeight / 8,
            size = textHeight,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(MR.strings.download_notifier_cache_renewal),
            color = MiuixTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
            style = MiuixTheme.textStyles.footnote1,
            onTextLayout = {
                with(density) {
                    textHeight = it.size.height.toDp().coerceAtLeast(1.dp)
                }
            },
        )
    }
}
