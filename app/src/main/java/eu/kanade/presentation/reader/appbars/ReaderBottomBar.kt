package eu.kanade.presentation.reader.appbars

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.reader.components.ReaderGlassIcons
import eu.kanade.presentation.reader.components.readerIconSize
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_settings
import tachiyomi.i18n.pref_crop_borders
import tachiyomi.i18n.reader_chapters_directory
import tachiyomi.i18n.rotation_type
import tachiyomi.i18n.viewer
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.SettingsOutline
import top.yukonga.miuix.kmp.icon.glass.Trim
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ReaderBottomBar(
    onClickChapters: () -> Unit,
    readingMode: ReadingMode,
    onClickReadingMode: () -> Unit,
    orientation: ReaderOrientation,
    onClickOrientation: () -> Unit,
    cropEnabled: Boolean,
    onClickCropBorder: () -> Unit,
    onClickSettings: () -> Unit,
    modifier: Modifier = Modifier,
    chapterNavigator: (@Composable () -> Unit)? = null,
) {
    val backdrop = LocalMiuixBackdrop.current
    val capsuleShape = remember {
        GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50))
    }
    val density = LocalDensity.current
    val navBarBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val bottomMargin = when {
        navBarBottom <= 16.dp -> 20.dp
        navBarBottom >= 28.dp -> navBarBottom
        else -> 12.dp + navBarBottom
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp)
            .padding(bottom = bottomMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (chapterNavigator != null) {
            chapterNavigator()
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 336.dp),
            horizontalArrangement = Arrangement.spacedBy(GlassNavigationBarDefaults.ActionSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassFloatingToolbar(
                modifier = Modifier.weight(1f),
                backdrop = backdrop,
                shape = capsuleShape,
                outSidePadding = PaddingValues(0.dp),
                material = GlassNavigationBarDefaults.material(),
                stroke = GlassNavigationBarDefaults.stroke(),
                shadow = GlassShadows.Float,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(GlassNavigationBarDefaults.Height)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ReaderBarAction(
                        modifier = Modifier.weight(1f),
                        icon = ReaderGlassIcons.ChapterCatalog,
                        title = stringResource(MR.strings.reader_chapters_directory),
                        onClick = onClickChapters,
                    )
                    ReaderBarAction(
                        modifier = Modifier.weight(1f),
                        icon = readingMode.icon,
                        title = stringResource(MR.strings.viewer),
                        onClick = onClickReadingMode,
                    )
                    ReaderBarAction(
                        modifier = Modifier.weight(1f),
                        icon = orientation.icon,
                        title = stringResource(MR.strings.rotation_type),
                        onClick = onClickOrientation,
                        iconRotation = orientation.iconRotation,
                    )
                    ReaderBarAction(
                        modifier = Modifier.weight(1f),
                        icon = MiuixIcons.Glass.Trim,
                        title = stringResource(MR.strings.pref_crop_borders),
                        onClick = onClickCropBorder,
                        selected = cropEnabled,
                    )
                }
            }

            TooltipBox(text = stringResource(MR.strings.action_settings)) {
                GlassIconButton(
                    onClick = onClickSettings,
                    inheritTopBarMaterial = false,
                    backdrop = backdrop,
                    size = GlassNavigationBarDefaults.Height,
                    shape = capsuleShape,
                    material = GlassNavigationBarDefaults.material(),
                    stroke = GlassNavigationBarDefaults.stroke(),
                    shadow = GlassShadows.Float,
                    modifier = Modifier.semantics {
                        role = Role.Button
                    },
                ) {
                    Icon(
                        imageVector = MiuixIcons.Glass.SettingsOutline,
                        contentDescription = stringResource(MR.strings.action_settings),
                        modifier = Modifier.size(MiuixIcons.Glass.SettingsOutline.readerIconSize()),
                        tint = MiuixTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderBarAction(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    iconRotation: Float = 0f,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val colors = MiuixTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val selectedPillColor = if (isDark) {
        colors.primary.copy(alpha = 0.22f)
    } else {
        colors.primary.copy(alpha = 0.13f)
    }
    val pressedPillColor = GlassNavigationBarDefaults.indicatorPressedColor()
    val containerColor by animateColorAsState(
        targetValue = when {
            isPressed -> pressedPillColor
            selected -> selectedPillColor
            else -> Color.Transparent
        },
        animationSpec = GlassMotion.navContent(),
        label = "reader_bar_action_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onBackground,
        animationSpec = GlassMotion.navContent(),
        label = "reader_bar_action_content",
    )

    Box(modifier) {
        TooltipBox(text = title) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(GlassNavigationBarDefaults.Height - 8.dp)
                    .clip(CircleShape)
                    .background(containerColor)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics {
                        this.selected = selected
                    }
                    .graphicsLayer {
                        alpha = if (isPressed) GlassNavigationBarDefaults.PressedAlpha else 1f
                    }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier
                        .size(icon.readerIconSize())
                        .rotate(iconRotation),
                    tint = contentColor,
                )
            }
        }
    }
}
