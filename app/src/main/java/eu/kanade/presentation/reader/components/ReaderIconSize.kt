package eu.kanade.presentation.reader.components

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal fun ImageVector.readerTopBarIconSize(): Dp = when (name) {
    "Back.Glass.Regular" -> 26.dp
    "More.Glass.Regular" -> 33.dp
    else -> 28.dp
}

// The vectors have different padding; these sizes give toolbar glyphs a roughly 20 dp visible extent.
internal fun ImageVector.readerIconSize(baseSize: Dp = 24.dp): Dp {
    val toolbarSize = when (name) {
        "ReaderGlass.ChapterCatalog" -> 28
        "ReaderGlass.OrientationAuto", "Trim.Glass.Regular" -> 27
        "ReaderGlass.OrientationLandscape", "ReaderGlass.OrientationLockedLandscape",
        "ReaderGlass.ReadingModeLeftToRight", "ReaderGlass.ReadingModeRightToLeft",
        "ReaderGlass.ReadingModeVertical", "SettingsOutline.Glass.Regular", "BookOutline.Glass.Regular",
        -> 26
        "ReaderGlass.ReadingModeWebtoon", "ReaderGlass.ReadingModeContinuousVertical" -> 25
        "MyDevice.Glass.Regular" -> 23
        else -> 24
    }
    return baseSize * (toolbarSize / 24f)
}
