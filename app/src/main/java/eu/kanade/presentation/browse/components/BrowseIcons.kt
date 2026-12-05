package eu.kanade.presentation.browse.components

import android.util.DisplayMetrics
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.presentation.util.rememberResourceBitmapPainter
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.coil.InstalledExtensionIcon
import eu.kanade.tachiyomi.data.coil.InstalledSourceIcon
import eu.kanade.tachiyomi.extension.model.Extension
import tachiyomi.domain.source.model.Source
import tachiyomi.source.local.isLocal
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Error
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val defaultModifier = Modifier
    .height(40.dp)
    .aspectRatio(1f)

private val SourceIconPadding = 4.dp
private val SourceIconCornerRadius = 10.dp

internal fun ImageVector.browseTopBarIconSize(): Dp = when (name) {
    "Filter.Glass.Regular" -> 29.dp
    "More.Glass.Regular" -> 32.dp
    "Close.Glass.Regular" -> 33.dp
    else -> 28.dp
}

internal fun ImageVector.extensionActionIconSize(): Dp = when (name) {
    "Download.Glass.Regular", "SecurityStatus.Glass.Regular" -> 25.dp
    "Refresh.Glass.Regular" -> 27.dp
    "Close.Glass.Regular" -> 32.dp
    else -> 26.dp
}

/** Each page section supplies its measured size; glyph padding differs across RC02 icons. */
@Composable
internal fun BrowseActionIcon(
    imageVector: ImageVector,
    contentDescription: String,
    size: Dp,
    tint: Color = LocalContentColor.current,
) {
    Icon(imageVector, contentDescription, modifier = Modifier.size(size), tint = tint)
}

@Composable
fun SourceIcon(
    source: Source,
    modifier: Modifier = Modifier,
) {
    when {
        source.isStub -> {
            Image(
                imageVector = MiuixIcons.Glass.Error,
                contentDescription = null,
                colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.error),
                modifier = modifier.then(defaultModifier),
            )
        }
        source.isLocal() -> {
            Image(
                painter = painterResource(R.mipmap.ic_local_source),
                contentDescription = null,
                modifier = modifier
                    .then(defaultModifier)
                    .padding(SourceIconPadding)
                    .squircleClip(SourceIconCornerRadius),
            )
        }
        else -> {
            val defaultIcon = painterResource(R.mipmap.ic_default_source)
            AsyncImage(
                model = InstalledSourceIcon(source.id),
                contentDescription = null,
                placeholder = defaultIcon,
                error = defaultIcon,
                modifier = modifier
                    .then(defaultModifier)
                    .padding(SourceIconPadding)
                    .squircleClip(SourceIconCornerRadius),
            )
        }
    }
}

@Composable
fun ExtensionIcon(
    extension: Extension,
    modifier: Modifier = Modifier,
    density: Int = DisplayMetrics.DENSITY_DEFAULT,
) {
    when (extension) {
        is Extension.Available -> {
            AsyncImage(
                model = extension.iconUrl,
                contentDescription = null,
                placeholder = ColorPainter(Color(0x1F888888)),
                error = rememberResourceBitmapPainter(id = R.drawable.cover_error),
                modifier = modifier
                    .clip(GlassShape(4.dp)),
            )
        }
        is Extension.Loaded -> {
            val defaultIcon = painterResource(R.mipmap.ic_default_source)
            AsyncImage(
                model = InstalledExtensionIcon(extension.pkgName, extension.versionCode, density),
                contentDescription = null,
                placeholder = defaultIcon,
                error = defaultIcon,
                modifier = modifier,
            )
        }
        is Extension.NotLoaded -> Image(
            imageVector = MiuixIcons.Glass.Error,
            contentDescription = null,
            colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.error),
            modifier = modifier.then(defaultModifier),
        )
    }
}
