package eu.kanade.presentation.updates

import androidx.compose.runtime.Composable
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_cancel
import tachiyomi.i18n.action_ok
import tachiyomi.i18n.confirm_delete_chapters
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.components.miuix.TextButton
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.theme.LocalDismissState

@Composable
fun UpdatesDeleteConfirmationDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        text = {
            Text(text = stringResource(MR.strings.confirm_delete_chapters))
        },
        onDismissRequest = onDismissRequest,
        confirmButton = {
            val dismiss = LocalDismissState.current ?: onDismissRequest
            TextButton(onClick = {
                onConfirm()
                dismiss()
            }) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            val dismiss = LocalDismissState.current ?: onDismissRequest
            TextButton(onClick = dismiss) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    )
}
