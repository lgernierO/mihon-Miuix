package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.material3.LocalContentColor as MaterialLocalContentColor
import androidx.compose.material3.LocalTextStyle as MaterialLocalTextStyle

@Composable
fun AlertDialogContent(
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
) {
    AlertDialogContent(
        modifier = modifier,
        icon = icon,
        title = title,
        content = {
            Column {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
                    MaterialLocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
                    MaterialLocalTextStyle provides MiuixTheme.textStyles.body1,
                ) {
                    Box(
                        Modifier
                            .weight(weight = 1f, fill = false)
                            .padding(horizontal = DialogPadding)
                            .padding(TextPadding)
                            .align(Alignment.Start),
                    ) {
                        text()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = DialogPadding,
                            end = DialogPadding,
                            bottom = DialogPadding,
                        ),
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.primary,
                        MaterialLocalContentColor provides MiuixTheme.colorScheme.primary,
                        MaterialLocalTextStyle provides MiuixTheme.textStyles.button,
                        content = buttons,
                    )
                }
            }
        },
    )
}

@Composable
fun AlertDialogContent(
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .sizeIn(minWidth = MinWidth, maxWidth = DialogDefaults.MaxWidth),
    ) {
        if (icon != null || title != null) {
            Column(
                modifier = Modifier
                    .padding(
                        start = DialogPadding,
                        top = DialogPadding,
                        end = DialogPadding,
                    )
                    .fillMaxWidth(),
            ) {
                icon?.let {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.primary,
                        MaterialLocalContentColor provides MiuixTheme.colorScheme.primary,
                    ) {
                        Box(
                            Modifier
                                .padding(IconPadding)
                                .align(Alignment.CenterHorizontally),
                        ) {
                            icon()
                        }
                    }
                }
                title?.let {
                    val titleStyle: TextStyle = MiuixTheme.textStyles.title4.copy(
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                        MaterialLocalContentColor provides MiuixTheme.colorScheme.onBackground,
                        MaterialLocalTextStyle provides titleStyle,
                    ) {
                        Box(
                            Modifier
                                .padding(TitlePadding)
                                .semantics { heading() }
                                .align(Alignment.CenterHorizontally),
                        ) {
                            title()
                        }
                    }
                }
            }
        }
        content?.invoke(this)
    }
}

// Paddings for each of the dialog's parts.
private val DialogPadding = 24.dp
private val IconPadding = PaddingValues(bottom = 16.dp)
private val TitlePadding = PaddingValues(bottom = 16.dp)
private val TextPadding = PaddingValues(bottom = 24.dp)

private val MinWidth = 280.dp
