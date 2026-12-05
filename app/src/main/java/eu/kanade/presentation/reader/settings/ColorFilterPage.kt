package eu.kanade.presentation.reader.settings

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.alpha
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences.Companion.ColorFilterMode
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import tachiyomi.core.common.preference.getAndSet
import tachiyomi.i18n.MR
import tachiyomi.i18n.color_filter_a_value
import tachiyomi.i18n.color_filter_b_value
import tachiyomi.i18n.color_filter_g_value
import tachiyomi.i18n.color_filter_r_value
import tachiyomi.i18n.pref_category_display
import tachiyomi.i18n.pref_color_filter_mode
import tachiyomi.i18n.pref_custom_brightness
import tachiyomi.i18n.pref_custom_color_filter
import tachiyomi.i18n.pref_grayscale
import tachiyomi.i18n.pref_inverted_colors
import tachiyomi.presentation.core.components.CheckboxItem
import tachiyomi.presentation.core.components.SettingsChipRow
import tachiyomi.presentation.core.components.SettingsItemsPaddings
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.miuix.AppGlassMotion
import tachiyomi.presentation.core.components.miuix.FilterChip
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale

@Composable
internal fun ColumnScope.ColorFilterPage(viewModel: ReaderSettingsViewModel) {
    val customBrightness by viewModel.preferences.customBrightness.collectAsState()
    ReaderSettingsGroupCard(title = stringResource(MR.strings.pref_custom_brightness)) {
        CheckboxItem(
            label = stringResource(MR.strings.pref_custom_brightness),
            pref = viewModel.preferences.customBrightness,
        )

        CapturedAnimatedVisibility(
            visible = customBrightness,
            enter = AppGlassMotion.expandVerticallyTransition(),
            exit = AppGlassMotion.shrinkVerticallyTransition(),
        ) {
            val customBrightnessValue by viewModel.preferences.customBrightnessValue.collectAsState()
            SliderItem(
                value = customBrightnessValue,
                valueRange = -75..100,
                steps = 0,
                label = stringResource(MR.strings.pref_custom_brightness),
                onChange = { viewModel.preferences.customBrightnessValue.set(it) },
            )
        }
    }

    val colorFilter by viewModel.preferences.colorFilter.collectAsState()
    ReaderSettingsGroupCard(title = stringResource(MR.strings.pref_custom_color_filter)) {
        CheckboxItem(
            label = stringResource(MR.strings.pref_custom_color_filter),
            pref = viewModel.preferences.colorFilter,
        )
        CapturedAnimatedVisibility(
            visible = colorFilter,
            enter = AppGlassMotion.expandVerticallyTransition(),
            exit = AppGlassMotion.shrinkVerticallyTransition(),
        ) {
            Column {
                val colorFilterValue by viewModel.preferences.colorFilterValue.collectAsState()
                ColorFilterPreviewStrip(colorValue = colorFilterValue)

                SliderItem(
                    value = colorFilterValue.red,
                    valueRange = 0..255,
                    steps = 0,
                    label = stringResource(MR.strings.color_filter_r_value),
                    onChange = { newRValue ->
                        viewModel.preferences.colorFilterValue.getAndSet {
                            getColorValue(it, newRValue, RED_MASK, 16)
                        }
                    },
                )
                SliderItem(
                    value = colorFilterValue.green,
                    valueRange = 0..255,
                    steps = 0,
                    label = stringResource(MR.strings.color_filter_g_value),
                    onChange = { newGValue ->
                        viewModel.preferences.colorFilterValue.getAndSet {
                            getColorValue(it, newGValue, GREEN_MASK, 8)
                        }
                    },
                )
                SliderItem(
                    value = colorFilterValue.blue,
                    valueRange = 0..255,
                    steps = 0,
                    label = stringResource(MR.strings.color_filter_b_value),
                    onChange = { newBValue ->
                        viewModel.preferences.colorFilterValue.getAndSet {
                            getColorValue(it, newBValue, BLUE_MASK, 0)
                        }
                    },
                )
                SliderItem(
                    value = colorFilterValue.alpha,
                    valueRange = 0..255,
                    steps = 0,
                    label = stringResource(MR.strings.color_filter_a_value),
                    onChange = { newAValue ->
                        viewModel.preferences.colorFilterValue.getAndSet {
                            getColorValue(it, newAValue, ALPHA_MASK, 24)
                        }
                    },
                )

                val colorFilterMode by viewModel.preferences.colorFilterMode.collectAsState()
                SettingsChipRow(MR.strings.pref_color_filter_mode) {
                    ColorFilterMode.mapIndexed { index, it ->
                        FilterChip(
                            selected = colorFilterMode == index,
                            onClick = { viewModel.preferences.colorFilterMode.set(index) },
                            label = { Text(stringResource(it.first)) },
                        )
                    }
                }
            }
        }
    }

    ReaderSettingsGroupCard(title = stringResource(MR.strings.pref_category_display)) {
        CheckboxItem(
            label = stringResource(MR.strings.pref_grayscale),
            pref = viewModel.preferences.grayscale,
        )
        CheckboxItem(
            label = stringResource(MR.strings.pref_inverted_colors),
            pref = viewModel.preferences.invertedColors,
        )
    }
}

@Composable
private fun ColorFilterPreviewStrip(colorValue: Int) {
    val containerShape = remember { GlassShape(14.dp) }
    val swatchShape = remember { GlassShape(10.dp) }
    val hexText = remember(colorValue) {
        String.format(Locale.US, "#%08X", colorValue)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsItemsPaddings.Horizontal, vertical = 6.dp)
            .clip(containerShape)
            .background(MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(swatchShape)
                .background(Color.White)
                .background(Color(colorValue))
                .border(0.75.dp, MiuixTheme.colorScheme.dividerLine, swatchShape),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(swatchShape)
                .background(Color.Black.copy(alpha = 0.14f))
                .background(Color(colorValue))
                .border(0.5.dp, MiuixTheme.colorScheme.dividerLine, swatchShape),
        )
        Text(
            text = hexText,
            style = MiuixTheme.textStyles.footnote1.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            ),
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}

private fun getColorValue(currentColor: Int, color: Int, mask: Long, bitShift: Int): Int {
    return (color shl bitShift) or (currentColor and mask.inv().toInt())
}

private const val ALPHA_MASK: Long = 0xFF000000
private const val RED_MASK: Long = 0x00FF0000
private const val GREEN_MASK: Long = 0x0000FF00
private const val BLUE_MASK: Long = 0x000000FF
