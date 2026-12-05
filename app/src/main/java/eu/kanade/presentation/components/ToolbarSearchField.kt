package eu.kanade.presentation.components

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_clear_search
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.components.miuix.LocalTopBarContentScrolled
import tachiyomi.presentation.core.components.miuix.rememberSyncedTextFieldState
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Search
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The editor keeps its selection while query updates remain owned by the screen. */
@Composable
internal fun ToolbarSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val state = rememberSyncedTextFieldState(query, onQueryChange)
    ToolbarSearchField(
        state = state,
        onSearch = { onSearch(state.text.toString()) },
        label = label,
        modifier = modifier,
        requestFocusOnOpen = true,
        interactionSource = interactionSource,
    )
}

@Composable
internal fun ToolbarSearchField(
    state: TextFieldState,
    onSearch: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    requestFocusOnOpen: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val focusRequester = remember { FocusRequester() }
    val focused by interactionSource.collectIsFocusedAsState()
    Box(modifier) {
        SearchPillBackground(
            focused = focused,
            modifier = Modifier.matchParentSize(),
        )
        GlassTextField(
            state = state,
            modifier = Modifier.fillMaxWidth().heightIn(min = ToolbarSearchFieldDefaults.MinHeight)
                .focusRequester(focusRequester)
                .semantics { contentDescription = label },
            insideMargin = ToolbarSearchFieldDefaults.InsideMargin,
            cornerRadius = ToolbarSearchFieldDefaults.CornerRadius,
            colors = GlassTextFieldDefaults.textFieldColors(
                backgroundColor = Color.Transparent,
                borderColor = Color.Transparent,
                labelColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            ),
            textStyle = MiuixTheme.textStyles.body1.copy(color = MiuixTheme.colorScheme.onSurface),
            label = label,
            useLabelAsPlaceholder = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { onSearch() },
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
            leadingIcon = {
                Icon(
                    imageVector = MiuixIcons.Glass.Search,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 14.dp, end = 6.dp)
                        .size(20.dp),
                    tint = if (focused) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                    },
                )
            },
            trailingIcon = {
                CapturedAnimatedVisibility(
                    visible = state.text.isNotEmpty(),
                    enter = scaleIn(GlassMotion.scaleIn(), initialScale = 0.7f) + fadeIn(GlassMotion.fadeIn()),
                    exit = scaleOut(GlassMotion.scaleOut(), targetScale = 0.7f) + fadeOut(GlassMotion.fadeOut()),
                ) {
                    SearchClearButton(
                        modifier = Modifier.size(48.dp),
                        contentDescription = stringResource(MR.strings.action_clear_search),
                        onClick = {
                            state.clearText()
                            focusRequester.requestFocus()
                        },
                    )
                }
            },
        )
    }
    if (requestFocusOnOpen) {
        LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
    }
}

@Composable
private fun SearchPillBackground(
    focused: Boolean,
    modifier: Modifier = Modifier,
) {
    val backdrop = LocalMiuixBackdrop.current
    val shape = remember { GlassShape(ToolbarSearchFieldDefaults.CornerRadius) }
    val progress = animateFloatAsState(
        targetValue = if (backdrop != null && LocalTopBarContentScrolled.current) 1f else 0f,
        animationSpec = GlassMotion.topBarButtonFloat(),
        label = "searchPillMaterial",
    )
    val showMaterial by remember(progress) { computedStateOf { progress.value > 0.001f } }
    val borderColor = if (focused) {
        MiuixTheme.colorScheme.primary.copy(alpha = 0.45f)
    } else {
        MiuixTheme.colorScheme.outline.copy(alpha = 0.14f)
    }
    Box(
        modifier
            .clip(shape)
            .background(MiuixTheme.colorScheme.surfaceContainerHigh, shape)
            .border(width = if (focused) 1.dp else 0.75.dp, color = borderColor, shape = shape),
    ) {
        if (backdrop != null && showMaterial) {
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer {
                        alpha = progress.value
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
                    .glassShadow(shape, GlassSearchOverlayDefaults.shadow())
                    .glass(
                        backdrop = backdrop,
                        shape = shape,
                        material = GlassSearchOverlayDefaults.material(),
                        stroke = GlassSearchOverlayDefaults.stroke(),
                        shading = false,
                    ),
            )
        }
    }
}

internal object ToolbarSearchFieldDefaults {
    val MinHeight = 44.dp
    val CornerRadius = MinHeight / 2
    val InsideMargin = DpSize(10.dp, 8.dp)
}
