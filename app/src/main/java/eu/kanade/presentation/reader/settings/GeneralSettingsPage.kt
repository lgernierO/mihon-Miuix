package eu.kanade.presentation.reader.settings

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.util.system.hasDisplayCutout
import tachiyomi.i18n.MR
import tachiyomi.i18n.automatic_background
import tachiyomi.i18n.black_background
import tachiyomi.i18n.gray_background
import tachiyomi.i18n.pref_always_show_chapter_transition
import tachiyomi.i18n.pref_category_display
import tachiyomi.i18n.pref_category_general
import tachiyomi.i18n.pref_cutout_short
import tachiyomi.i18n.pref_flash_duration
import tachiyomi.i18n.pref_flash_duration_summary
import tachiyomi.i18n.pref_flash_page
import tachiyomi.i18n.pref_flash_page_interval
import tachiyomi.i18n.pref_flash_style_black
import tachiyomi.i18n.pref_flash_style_white
import tachiyomi.i18n.pref_flash_style_white_black
import tachiyomi.i18n.pref_flash_with
import tachiyomi.i18n.pref_fullscreen
import tachiyomi.i18n.pref_keep_screen_on
import tachiyomi.i18n.pref_page_transitions
import tachiyomi.i18n.pref_pages
import tachiyomi.i18n.pref_read_with_long_tap
import tachiyomi.i18n.pref_reader_navigation
import tachiyomi.i18n.pref_reader_theme
import tachiyomi.i18n.pref_show_page_number
import tachiyomi.i18n.pref_vertical_navigator_height
import tachiyomi.i18n.pref_webtoon_vertical_navigator_on_left
import tachiyomi.i18n.white_background
import tachiyomi.presentation.core.components.CheckboxItem
import tachiyomi.presentation.core.components.SettingsChipRow
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.miuix.AppGlassMotion
import tachiyomi.presentation.core.components.miuix.FilterChip
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

private val themes = listOf(
    MR.strings.black_background to 1,
    MR.strings.gray_background to 2,
    MR.strings.white_background to 0,
    MR.strings.automatic_background to 3,
)

private val flashColors = listOf(
    MR.strings.pref_flash_style_black to ReaderPreferences.FlashColor.BLACK,
    MR.strings.pref_flash_style_white to ReaderPreferences.FlashColor.WHITE,
    MR.strings.pref_flash_style_white_black to ReaderPreferences.FlashColor.WHITE_BLACK,
)

@Composable
internal fun ColumnScope.GeneralPage(viewModel: ReaderSettingsViewModel) {
    val readerTheme by viewModel.preferences.readerTheme.collectAsState()
    val isFullscreen by viewModel.preferences.fullscreen.collectAsState()
    val flashPageState by viewModel.preferences.flashOnPageChange.collectAsState()
    val flashMillisPref = viewModel.preferences.flashDurationMillis
    val flashMillis by flashMillisPref.collectAsState()
    val flashIntervalPref = viewModel.preferences.flashPageInterval
    val flashInterval by flashIntervalPref.collectAsState()
    val flashColorPref = viewModel.preferences.flashColor
    val flashColor by flashColorPref.collectAsState()

    ReaderSettingsGroupCard(title = stringResource(MR.strings.pref_category_display)) {
        SettingsChipRow(MR.strings.pref_reader_theme) {
            themes.map { (labelRes, value) ->
                FilterChip(
                    selected = readerTheme == value,
                    onClick = { viewModel.preferences.readerTheme.set(value) },
                    label = { Text(stringResource(labelRes)) },
                )
            }
        }

        CheckboxItem(
            label = stringResource(MR.strings.pref_show_page_number),
            pref = viewModel.preferences.showPageNumber,
        )
    }

    ReaderSettingsGroupCard(title = stringResource(MR.strings.pref_reader_navigation)) {
        val verticalNavigatorHeightPref = viewModel.preferences.verticalNavigatorHeight
        val verticalNavigatorHeight by verticalNavigatorHeightPref.collectAsState()

        CheckboxItem(
            label = stringResource(MR.strings.pref_webtoon_vertical_navigator_on_left),
            pref = viewModel.preferences.verticalNavigatorOnLeft,
        )

        SliderItem(
            label = stringResource(MR.strings.pref_vertical_navigator_height),
            value = verticalNavigatorHeight.coerceIn(50, 90),
            valueRange = 50..90,
            steps = 7,
            onChange = { verticalNavigatorHeightPref.set(it) },
        )
    }

    ReaderSettingsGroupCard(title = stringResource(MR.strings.pref_category_general)) {
        CheckboxItem(
            label = stringResource(MR.strings.pref_fullscreen),
            pref = viewModel.preferences.fullscreen,
        )

        CapturedAnimatedVisibility(
            visible = LocalActivity.current?.hasDisplayCutout() == true && isFullscreen,
            enter = AppGlassMotion.expandVerticallyTransition(),
            exit = AppGlassMotion.shrinkVerticallyTransition(),
        ) {
            CheckboxItem(
                label = stringResource(MR.strings.pref_cutout_short),
                pref = viewModel.preferences.drawUnderCutout,
            )
        }

        CheckboxItem(
            label = stringResource(MR.strings.pref_keep_screen_on),
            pref = viewModel.preferences.keepScreenOn,
        )

        CheckboxItem(
            label = stringResource(MR.strings.pref_read_with_long_tap),
            pref = viewModel.preferences.readWithLongTap,
        )

        CheckboxItem(
            label = stringResource(MR.strings.pref_always_show_chapter_transition),
            pref = viewModel.preferences.alwaysShowChapterTransition,
        )

        CheckboxItem(
            label = stringResource(MR.strings.pref_page_transitions),
            pref = viewModel.preferences.pageTransitions,
        )
    }

    ReaderSettingsGroupCard(title = "E-Ink") {
        CheckboxItem(
            label = stringResource(MR.strings.pref_flash_page),
            pref = viewModel.preferences.flashOnPageChange,
        )
        CapturedAnimatedVisibility(
            visible = flashPageState,
            enter = AppGlassMotion.expandVerticallyTransition(),
            exit = AppGlassMotion.shrinkVerticallyTransition(),
        ) {
            Column {
                SliderItem(
                    value = flashMillis / ReaderPreferences.MILLI_CONVERSION,
                    valueRange = 1..15,
                    label = stringResource(MR.strings.pref_flash_duration),
                    valueString = stringResource(MR.strings.pref_flash_duration_summary, flashMillis),
                    onChange = { flashMillisPref.set(it * ReaderPreferences.MILLI_CONVERSION) },
                )
                SliderItem(
                    value = flashInterval,
                    valueRange = 1..10,
                    label = stringResource(MR.strings.pref_flash_page_interval),
                    valueString = pluralStringResource(MR.plurals.pref_pages, flashInterval, flashInterval),
                    onChange = {
                        flashIntervalPref.set(it)
                    },
                )
                SettingsChipRow(MR.strings.pref_flash_with) {
                    flashColors.map { (labelRes, value) ->
                        FilterChip(
                            selected = flashColor == value,
                            onClick = { flashColorPref.set(value) },
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
            }
        }
    }
}
