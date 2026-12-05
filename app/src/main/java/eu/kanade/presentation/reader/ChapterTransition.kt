package eu.kanade.presentation.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.reader.model.ChapterTransition
import eu.kanade.tachiyomi.ui.reader.model.ReaderChapter
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.chapter.service.calculateChapterGap
import tachiyomi.i18n.MR
import tachiyomi.i18n.label_downloaded
import tachiyomi.i18n.missing_chapters_warning
import tachiyomi.i18n.transition_current
import tachiyomi.i18n.transition_finished
import tachiyomi.i18n.transition_next
import tachiyomi.i18n.transition_no_next
import tachiyomi.i18n.transition_no_previous
import tachiyomi.i18n.transition_previous
import tachiyomi.presentation.core.components.miuix.Surface
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Error
import top.yukonga.miuix.kmp.icon.glass.Info
import top.yukonga.miuix.kmp.icon.glass.Ok
import top.yukonga.miuix.kmp.icon.glass.PageDown
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ChapterTransition(
    transition: ChapterTransition,
    currChapterDownloaded: Boolean,
    goingToChapterDownloaded: Boolean,
) {
    val currChapter = transition.from.chapter
    val goingToChapter = transition.to?.chapter

    when (transition) {
        is ChapterTransition.Prev -> {
            TransitionText(
                topLabel = stringResource(MR.strings.transition_previous),
                topChapter = goingToChapter,
                topChapterDownloaded = goingToChapterDownloaded,
                bottomLabel = stringResource(MR.strings.transition_current),
                bottomChapter = currChapter,
                bottomChapterDownloaded = currChapterDownloaded,
                fallbackLabel = stringResource(MR.strings.transition_no_previous),
                chapterGap = calculateChapterGap(currChapter, goingToChapter),
                topEmphasized = true,
            )
        }
        is ChapterTransition.Next -> {
            TransitionText(
                topLabel = stringResource(MR.strings.transition_finished),
                topChapter = currChapter,
                topChapterDownloaded = currChapterDownloaded,
                bottomLabel = stringResource(MR.strings.transition_next),
                bottomChapter = goingToChapter,
                bottomChapterDownloaded = goingToChapterDownloaded,
                fallbackLabel = stringResource(MR.strings.transition_no_next),
                chapterGap = calculateChapterGap(goingToChapter, currChapter),
                topEmphasized = false,
            )
        }
    }
}

@Composable
private fun TransitionText(
    topLabel: String,
    topChapter: Chapter?,
    topChapterDownloaded: Boolean,
    bottomLabel: String,
    bottomChapter: Chapter?,
    bottomChapterDownloaded: Boolean,
    fallbackLabel: String,
    chapterGap: Int,
    topEmphasized: Boolean,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (topChapter != null) {
            ChapterTransitionCard(
                header = topLabel,
                name = topChapter.name,
                scanlator = topChapter.scanlator,
                downloaded = topChapterDownloaded,
                emphasized = topEmphasized,
            )
        } else {
            NoChapterNotification(text = fallbackLabel)
        }

        if (topChapter != null && bottomChapter != null) {
            TransitionConnector(chapterGap = chapterGap)
        }

        if (bottomChapter != null) {
            ChapterTransitionCard(
                header = bottomLabel,
                name = bottomChapter.name,
                scanlator = bottomChapter.scanlator,
                downloaded = bottomChapterDownloaded,
                emphasized = !topEmphasized,
            )
        } else {
            NoChapterNotification(text = fallbackLabel)
        }
    }
}

@Composable
private fun TransitionConnector(
    chapterGap: Int,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val badgeShape = remember { GlassShape(100.dp) }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(badgeShape)
                .background(MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MiuixIcons.Glass.PageDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MiuixTheme.colorScheme.onSecondaryContainer,
            )
        }

        if (chapterGap > 0) {
            ChapterGapWarning(gapCount = chapterGap)
        }
    }
}

@Composable
private fun ChapterTransitionCard(
    header: String,
    name: String,
    scanlator: String?,
    downloaded: Boolean,
    emphasized: Boolean,
) {
    GlassCard(
        colors = popupCardColors(),
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = header,
                    style = MiuixTheme.textStyles.footnote1.copy(fontWeight = FontWeight.SemiBold),
                    color = if (emphasized) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                    },
                )
                if (downloaded) {
                    DownloadedBadge()
                }
            }

            Text(
                text = name,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                style = if (emphasized) MiuixTheme.textStyles.title4 else MiuixTheme.textStyles.headline1,
                color = MiuixTheme.colorScheme.onSurface,
            )

            scanlator?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

@Composable
private fun DownloadedBadge() {
    val badgeShape = remember { GlassShape(100.dp) }
    Row(
        modifier = Modifier
            .clip(badgeShape)
            .background(MiuixTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MiuixIcons.Glass.Ok,
            contentDescription = stringResource(MR.strings.label_downloaded),
            modifier = Modifier.size(13.dp),
            tint = MiuixTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = stringResource(MR.strings.label_downloaded),
            style = MiuixTheme.textStyles.footnote2.copy(fontWeight = FontWeight.Medium),
            color = MiuixTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun NoChapterNotification(
    text: String,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        colors = popupCardColors(),
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MiuixIcons.Glass.Info,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
                contentDescription = null,
            )

            Text(
                text = text,
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ChapterGapWarning(
    gapCount: Int,
    modifier: Modifier = Modifier,
) {
    val pillShape = remember { GlassShape(14.dp) }
    Row(
        modifier = modifier
            .clip(pillShape)
            .background(MiuixTheme.colorScheme.error.copy(alpha = 0.14f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MiuixIcons.Glass.Error,
            tint = MiuixTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
            contentDescription = null,
        )

        Text(
            text = pluralStringResource(MR.plurals.missing_chapters_warning, count = gapCount, gapCount),
            style = MiuixTheme.textStyles.footnote1.copy(fontWeight = FontWeight.Medium),
            color = MiuixTheme.colorScheme.error,
        )
    }
}
