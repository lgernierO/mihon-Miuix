package eu.kanade.presentation.util

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import cafe.adriel.voyager.core.annotation.InternalVoyagerApi
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.core.stack.StackEvent
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.ScreenTransitionContent
import top.yukonga.miuix.kmp.anim.folmeSpring

/**
 * For invoking back press to the parent activity
 */
val LocalBackPress: ProvidableCompositionLocal<(() -> Unit)?> = staticCompositionLocalOf { null }

interface Tab : cafe.adriel.voyager.navigator.tab.Tab {
    suspend fun onReselect(navigator: Navigator) {}
}

abstract class Screen : Screen {

    override val key: ScreenKey = uniqueScreenKey
}

interface AssistContentScreen {
    fun onProvideAssistUrl(): String?
}

@Composable
fun DefaultNavigatorScreenTransition(
    navigator: Navigator,
    instant: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    ScreenTransition(
        navigator = navigator,
        transition = {
            if (instant) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                miuixPageTransition(
                    forward = navigator.lastEvent != StackEvent.Pop,
                    layoutDirection = layoutDirection,
                    depth = navigator.items.size,
                )
            }
        },
        modifier = modifier,
    )
}

private val pageSlide = folmeSpring<IntOffset>(damping = 0.95f, response = 0.4f)
private val pageFade = folmeSpring<Float>(damping = 0.95f, response = 0.4f)

internal fun miuixPageTransition(forward: Boolean, layoutDirection: LayoutDirection, depth: Int): ContentTransform {
    val trailing = if (layoutDirection == LayoutDirection.Ltr) 1 else -1
    val enter = if (forward) {
        slideInHorizontally(pageSlide) { trailing * it }
    } else {
        slideInHorizontally(pageSlide) { -trailing * it / 4 } + fadeIn(pageFade, initialAlpha = 0.9f)
    }
    val exit = if (forward) {
        slideOutHorizontally(pageSlide) { -trailing * it / 4 } + fadeOut(pageFade, targetAlpha = 0.9f)
    } else {
        slideOutHorizontally(pageSlide) { trailing * it }
    }
    return (enter togetherWith exit).apply { targetContentZIndex = depth.toFloat() }
}

@Composable
@OptIn(InternalVoyagerApi::class)
fun ScreenTransition(
    navigator: Navigator,
    transition: AnimatedContentTransitionScope<Screen>.() -> ContentTransform,
    modifier: Modifier = Modifier,
    content: ScreenTransitionContent = { it.Content() },
) {
    BackHandler(enabled = navigator.canPop, onBack = navigator::pop)
    AnimatedContent(
        targetState = navigator.lastItem,
        transitionSpec = transition,
        contentKey = { screen -> screen.key },
        modifier = modifier,
        label = "transition",
    ) { screen ->
        // Nested settings/sheet navigators share Voyager's state holder. Scope the slot to its
        // navigator so an outgoing host cannot register the same screen key as its successor.
        navigator.saveableState("transition:${navigator.key}", screen) {
            content(screen)
        }
    }
}
