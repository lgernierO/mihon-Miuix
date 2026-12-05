package eu.kanade.presentation.reader.components

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_next_chapter
import tachiyomi.i18n.action_previous_chapter
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalSlider
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ChevronBackward
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

enum class ChapterNavigatorType {
    VERTICAL_LEFT,
    VERTICAL_RIGHT,
}

@Composable
fun ChapterNavigator(
    type: ChapterNavigatorType,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    totalPages: Int,
    onPageIndexChange: (Int) -> Unit,
    onPageIndexChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeTotalPages = totalPages.coerceAtLeast(1)
    val displayedPage = currentPage.coerceIn(1, safeTotalPages)
    var dragValue by remember(safeTotalPages) {
        mutableFloatStateOf(displayedPage.toFloat())
    }
    var dragging by remember(safeTotalPages) { mutableStateOf(false) }
    val currentOnFinished by rememberUpdatedState(onPageIndexChangeFinished)
    DisposableEffect(type, safeTotalPages) {
        onDispose {
            if (dragging) {
                dragging = false
                currentOnFinished()
            }
        }
    }
    LaunchedEffect(currentPage, safeTotalPages) {
        if (!dragging) dragValue = displayedPage.toFloat()
    }

    val onValueChange: (Float) -> Unit = { value ->
        dragging = true
        val previousPage = dragValue.roundToInt()
        dragValue = value.coerceIn(1f, safeTotalPages.toFloat())
        val nextPage = dragValue.roundToInt()
        if (nextPage != previousPage) onPageIndexChange(nextPage - 1)
    }
    val onValueChangeFinished: () -> Unit = {
        dragging = false
        onPageIndexChangeFinished()
    }
    val onAccessibleValueChange: (Float) -> Boolean = { value ->
        onValueChange(value.roundToInt().toFloat())
        onValueChangeFinished()
        true
    }

    val isTabletUi = isTabletUi()
    val mainAxisPadding = if (isTabletUi) 20.dp else 12.dp
    val activePage = if (dragging) dragValue.roundToInt() else displayedPage

    VerticalChapterNavigator(
        value = dragValue,
        dragging = dragging,
        onNextChapter = onNextChapter,
        enabledNext = enabledNext,
        onPreviousChapter = onPreviousChapter,
        enabledPrevious = enabledPrevious,
        currentPage = activePage,
        totalPages = safeTotalPages,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        onAccessibleValueChange = onAccessibleValueChange,
        mainAxisPadding = mainAxisPadding,
        modifier = modifier,
    )
}

@Composable
private fun VerticalChapterNavigator(
    value: Float,
    dragging: Boolean,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    totalPages: Int,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onAccessibleValueChange: (Float) -> Boolean,
    mainAxisPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val capsuleShape = remember {
        GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50))
    }
    val hasSlider = totalPages > 1
    val containerModifier = if (hasSlider) {
        modifier
            .fillMaxHeight()
            .heightIn(min = 216.dp, max = 440.dp)
    } else {
        modifier.heightIn(min = 112.dp)
    }

    Row(
        modifier = containerModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GlassFloatingToolbar(
            modifier = if (hasSlider) Modifier.fillMaxHeight() else Modifier,
            backdrop = LocalMiuixBackdrop.current,
            shape = capsuleShape,
            outSidePadding = PaddingValues(vertical = mainAxisPadding),
            material = GlassNavigationBarDefaults.material(),
            stroke = GlassNavigationBarDefaults.stroke(),
            shadow = GlassShadows.Float,
        ) {
            Column(
                modifier = (if (hasSlider) Modifier.fillMaxHeight() else Modifier)
                    .width(46.dp)
                    .padding(horizontal = 5.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                NavigatorChapterButton(
                    enabled = enabledPrevious,
                    onClick = onPreviousChapter,
                    imageVector = MiuixIcons.Glass.ChevronBackward,
                    contentDescription = stringResource(MR.strings.action_previous_chapter),
                    iconModifier = Modifier.rotate(90f),
                )
                if (hasSlider) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        VerticalPageBadge(
                            currentPage = currentPage,
                        )
                        VerticalSlider(
                            value = value,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { setProgress(action = onAccessibleValueChange) },
                            onValueChange = onValueChange,
                            valueRange = 1f..totalPages.toFloat(),
                            steps = (totalPages - 2).coerceAtLeast(0),
                            width = 16.dp,
                            hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                            reverseDirection = true,
                            onValueChangeFinished = onValueChangeFinished,
                        )
                        VerticalTotalPageLabel(totalPages = totalPages)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(1.dp)
                            .background(
                                MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.65f),
                                capsuleShape,
                            ),
                    )
                }
                NavigatorChapterButton(
                    enabled = enabledNext,
                    onClick = onNextChapter,
                    imageVector = MiuixIcons.Glass.ChevronBackward,
                    contentDescription = stringResource(MR.strings.action_next_chapter),
                    iconModifier = Modifier.rotate(-90f),
                )
            }
        }

        CapturedAnimatedVisibility(
            visible = dragging && hasSlider,
            enter = fadeIn(GlassMotion.fadeIn()) + scaleIn(GlassMotion.scaleIn(), initialScale = 0.88f),
            exit = fadeOut(GlassMotion.fadeOut()) + scaleOut(GlassMotion.scaleOut(), targetScale = 0.9f),
        ) {
            ScrubbingPagePill(currentPage = currentPage, totalPages = totalPages)
        }
    }
}

@Composable
private fun VerticalPageBadge(
    currentPage: Int,
) {
    Text(
        text = currentPage.toString(),
        style = MiuixTheme.textStyles.footnote2.copy(
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
        ),
        color = MiuixTheme.colorScheme.onSurface,
        maxLines = 1,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun VerticalTotalPageLabel(totalPages: Int) {
    Text(
        text = totalPages.toString(),
        style = MiuixTheme.textStyles.footnote2.copy(
            fontWeight = FontWeight.Medium,
            fontFeatureSettings = "tnum",
        ),
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        maxLines = 1,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ScrubbingPagePill(
    currentPage: Int,
    totalPages: Int,
) {
    val pillShape = remember {
        GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50))
    }
    GlassFloatingToolbar(
        backdrop = LocalMiuixBackdrop.current,
        shape = pillShape,
        outSidePadding = PaddingValues(0.dp),
        material = GlassNavigationBarDefaults.material(),
        stroke = GlassNavigationBarDefaults.stroke(),
        shadow = GlassShadows.Float,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = currentPage.toString(),
                style = MiuixTheme.textStyles.body2.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MiuixTheme.colorScheme.onSurface,
            )
            Text(
                text = "/ $totalPages",
                style = MiuixTheme.textStyles.footnote1.copy(fontFeatureSettings = "tnum"),
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}

@Composable
private fun NavigatorChapterButton(
    onClick: () -> Unit,
    enabled: Boolean,
    imageVector: ImageVector,
    contentDescription: String,
    iconModifier: Modifier = Modifier,
) {
    val colors = MiuixTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        size = 34.dp,
        backgroundColor = if (enabled) {
            colors.secondaryContainer.copy(alpha = 0.62f)
        } else {
            Color.Transparent
        },
        modifier = Modifier.semantics {
            role = Role.Button
            if (!enabled) disabled()
        },
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                modifier = iconModifier.size(18.dp),
                tint = if (enabled) {
                    colors.onSurfaceContainer
                } else {
                    colors.disabledOnSecondaryVariant
                },
            )
        }
    }
}
