package eu.kanade.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import mihon.app.di.appGraph
import tachiyomi.presentation.core.components.miuix.LocalContainerSize
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun isTabletUi(): Boolean {
    val mode by LocalContext.current.appGraph.uiPreferences.tabletUiMode.collectAsState()
    val size = LocalContainerSize.current ?: LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) {
        mode.useWideLayout(size.width.toDp().value, size.height.toDp().value)
    }
}
