package tachiyomi.presentation.core.components.miuix

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.glass.GlassMotion

/** Shared HyperOS 4 expand/collapse and visibility transitions backed by [GlassMotion]. */
object AppGlassMotion {

    fun expandVerticallyTransition(
        expandFrom: Alignment.Vertical = Alignment.Top,
    ): EnterTransition = expandVertically(
        animationSpec = GlassMotion.barExpand<IntSize>(),
        expandFrom = expandFrom,
    ) + fadeIn(animationSpec = GlassMotion.fadeIn())

    fun shrinkVerticallyTransition(
        shrinkTowards: Alignment.Vertical = Alignment.Top,
    ): ExitTransition = shrinkVertically(
        animationSpec = GlassMotion.barCollapse<IntSize>(),
        shrinkTowards = shrinkTowards,
    ) + fadeOut(animationSpec = GlassMotion.fadeOut())

    fun expandHorizontallyTransition(
        expandFrom: Alignment.Horizontal = Alignment.End,
    ): EnterTransition = expandHorizontally(
        animationSpec = GlassMotion.barExpand<IntSize>(),
        expandFrom = expandFrom,
    ) + fadeIn(animationSpec = GlassMotion.fadeIn())

    fun shrinkHorizontallyTransition(
        shrinkTowards: Alignment.Horizontal = Alignment.End,
    ): ExitTransition = shrinkHorizontally(
        animationSpec = GlassMotion.barCollapse<IntSize>(),
        shrinkTowards = shrinkTowards,
    ) + fadeOut(animationSpec = GlassMotion.fadeOut())

    fun slideUpInTransition(
        initialOffsetY: (fullHeight: Int) -> Int = { it / 2 },
    ): EnterTransition = slideInVertically(
        animationSpec = GlassMotion.popupEnter<IntOffset>(),
        initialOffsetY = initialOffsetY,
    ) + fadeIn(animationSpec = GlassMotion.fadeIn())

    fun slideDownOutTransition(
        targetOffsetY: (fullHeight: Int) -> Int = { it / 2 },
    ): ExitTransition = slideOutVertically(
        animationSpec = GlassMotion.popupExit<IntOffset>(),
        targetOffsetY = targetOffsetY,
    ) + fadeOut(animationSpec = GlassMotion.fadeOut())

    fun crossFadeTransform(): ContentTransform = fadeIn(
        animationSpec = GlassMotion.fadeIn(),
    ) togetherWith fadeOut(
        animationSpec = GlassMotion.fadeOut(),
    )
}
