package eu.kanade.presentation.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.components.miuix.Surface
import tachiyomi.presentation.core.components.miuix.Text
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ReaderPageIndicator(
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier,
) {
    if (currentPage <= 0 || totalPages <= 0) return

    val pillShape = remember { GlassShape(100.dp) }

    Row(
        modifier = modifier
            .padding(bottom = 10.dp)
            .clip(pillShape)
            .background(Color.Black.copy(alpha = 0.56f))
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = pillShape,
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = currentPage.toString(),
            style = MiuixTheme.textStyles.footnote1.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                letterSpacing = 0.2.sp,
            ),
            color = Color.White,
        )
        Text(
            text = "/ $totalPages",
            style = MiuixTheme.textStyles.footnote1.copy(
                fontWeight = FontWeight.Normal,
                fontFeatureSettings = "tnum",
                letterSpacing = 0.2.sp,
            ),
            color = Color.White.copy(alpha = 0.72f),
        )
    }
}
