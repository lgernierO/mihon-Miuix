package eu.kanade.presentation.browse.components

import androidx.compose.runtime.Composable
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_cancel
import tachiyomi.i18n.action_remove
import tachiyomi.i18n.are_you_sure
import tachiyomi.i18n.remove_manga
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.components.miuix.TextButton
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.theme.LocalDismissState

@Composable
fun RemoveMangaDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    mangaToRemove: Manga,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        dismissButton = {
            val dismiss = LocalDismissState.current ?: onDismissRequest
            TextButton(onClick = dismiss) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        confirmButton = {
            val dismiss = LocalDismissState.current ?: onDismissRequest
            TextButton(
                onClick = {
                    onConfirm()
                    dismiss()
                },
            ) {
                Text(text = stringResource(MR.strings.action_remove))
            }
        },
        title = {
            Text(text = stringResource(MR.strings.are_you_sure))
        },
        text = {
            Text(text = stringResource(MR.strings.remove_manga, mangaToRemove.title))
        },
    )
}
