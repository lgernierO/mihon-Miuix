package eu.kanade.presentation.theme.colorscheme

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color

internal class MonetColorScheme(context: Context) : BaseColorScheme() {
    override val lightScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicLightColorScheme(context)
    } else {
        TachiyomiColorScheme.lightScheme
    }
    override val darkScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        TachiyomiColorScheme.darkScheme
    }
}

internal fun wallpaperSeedBeforeMonet(context: Context): Color? {
    if (Build.VERSION.SDK_INT !in Build.VERSION_CODES.O_MR1 until Build.VERSION_CODES.S) return null
    return WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        ?.primaryColor?.toArgb()?.let { Color(it) }
}
