package eu.kanade.presentation.reader.appbars

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.reader.components.ChapterNavigator
import eu.kanade.presentation.reader.components.ChapterNavigatorType
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_show_manga
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults

@Composable
fun ReaderAppBars(
    visible: Boolean,
    isWebGpuViewer: Boolean,

    mangaTitle: String?,
    chapterTitle: String?,
    navigateUp: () -> Unit,
    onClickTopAppBar: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmarked: () -> Unit,
    onOpenInWebView: (() -> Unit)?,
    onOpenInBrowser: (() -> Unit)?,
    onShare: (() -> Unit)?,

    chapterNavigatorType: ChapterNavigatorType,
    verticalNavigatorHeight: Float,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    totalPages: Int,
    onPageIndexChange: (Int) -> Unit,
    onPageIndexChangeFinished: () -> Unit,

    onClickChapters: () -> Unit,
    readingMode: ReadingMode,
    onClickReadingMode: () -> Unit,
    orientation: ReaderOrientation,
    onClickOrientation: () -> Unit,
    cropEnabled: Boolean,
    onClickCropBorder: () -> Unit,
    onClickSettings: () -> Unit,
    chapterId: Long? = null,
) {
    val bandOverhang = if (isWebGpuViewer) 24.dp else GlassTopAppBarDefaults.BandOverhang
    val overhangPx = with(LocalDensity.current) { bandOverhang.roundToPx() }
    val hasCopiedBackdrop = isWebGpuViewer && LocalMiuixBackdrop.current != null
    Column(modifier = Modifier.fillMaxHeight()) {
        // A captured exit would move a still of the page along with the controls.
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(GlassMotion.barExpand()) { -it - overhangPx },
            exit = slideOutVertically(GlassMotion.barCollapse()) { -it - overhangPx },
        ) {
            ReaderTopBar(
                modifier = Modifier
                    .then(if (hasCopiedBackdrop) Modifier.featherBandTail(bandOverhang) else Modifier)
                    .clickable(
                        onClickLabel = stringResource(MR.strings.action_show_manga),
                        onClick = onClickTopAppBar,
                    ),
                bandOverhang = bandOverhang,
                mangaTitle = mangaTitle,
                chapterTitle = chapterTitle,
                navigateUp = navigateUp,
                bookmarked = bookmarked,
                onToggleBookmarked = onToggleBookmarked,
                onOpenInWebView = onOpenInWebView,
                onOpenInBrowser = onOpenInBrowser,
                onShare = onShare,
            )
        }

        val sliderOnLeft = chapterNavigatorType == ChapterNavigatorType.VERTICAL_LEFT
        CompositionLocalProvider(
            LocalLayoutDirection provides if (sliderOnLeft) LayoutDirection.Ltr else LayoutDirection.Rtl,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                CapturedAnimatedVisibility(
                    visible = visible,
                    enter = slideInHorizontally(GlassMotion.barExpand()) { if (sliderOnLeft) -it else it } +
                        fadeIn(GlassMotion.fadeIn()),
                    exit = slideOutHorizontally(GlassMotion.barCollapse()) { if (sliderOnLeft) -it else it } +
                        fadeOut(GlassMotion.fadeOut()),
                ) {
                    Row {
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier.fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            key(chapterId) {
                                ChapterNavigator(
                                    modifier = Modifier.fillMaxHeight(verticalNavigatorHeight),
                                    type = chapterNavigatorType,
                                    onNextChapter = onNextChapter,
                                    enabledNext = enabledNext,
                                    onPreviousChapter = onPreviousChapter,
                                    enabledPrevious = enabledPrevious,
                                    currentPage = currentPage,
                                    totalPages = totalPages,
                                    onPageIndexChange = onPageIndexChange,
                                    onPageIndexChangeFinished = onPageIndexChangeFinished,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        CapturedAnimatedVisibility(
            visible = visible,
            enter = slideInVertically(GlassMotion.barExpand()) { it } + fadeIn(GlassMotion.fadeIn()),
            exit = slideOutVertically(GlassMotion.barCollapse()) { it } + fadeOut(GlassMotion.fadeOut()),
        ) {
            ReaderBottomBar(
                onClickChapters = onClickChapters,
                readingMode = readingMode,
                onClickReadingMode = onClickReadingMode,
                orientation = orientation,
                onClickOrientation = onClickOrientation,
                cropEnabled = cropEnabled,
                onClickCropBorder = onClickCropBorder,
                onClickSettings = onClickSettings,
            )
        }
    }
}

/** At zero blur a WebGPU snapshot still has fewer pixels than the page. Reveal the live surface at the edge. */
private fun Modifier.featherBandTail(overhang: Dp): Modifier = graphicsLayer {
    compositingStrategy = CompositingStrategy.Offscreen
    outsets = LayerOutsets(bottom = overhang)
}.drawWithCache {
    val tail = Size(size.width, overhang.toPx())
    val start = Offset(0f, size.height)
    val mask = Brush.verticalGradient(listOf(Color.White, Color.Transparent), start.y, start.y + tail.height)
    onDrawWithContent {
        drawContent()
        drawRect(brush = mask, topLeft = start, size = tail, blendMode = BlendMode.DstIn)
    }
}
