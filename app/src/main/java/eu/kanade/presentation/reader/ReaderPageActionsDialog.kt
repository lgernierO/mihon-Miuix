package eu.kanade.presentation.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_cancel
import tachiyomi.i18n.action_copy_to_clipboard
import tachiyomi.i18n.action_ok
import tachiyomi.i18n.action_save
import tachiyomi.i18n.action_share
import tachiyomi.i18n.confirm_set_image_as_cover
import tachiyomi.i18n.pref_reader_actions
import tachiyomi.i18n.set_as_cover
import tachiyomi.presentation.core.components.miuix.AppGlassMotion
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Copy
import top.yukonga.miuix.kmp.icon.glass.ImageOutline
import top.yukonga.miuix.kmp.icon.glass.Save
import top.yukonga.miuix.kmp.icon.glass.Share
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
fun ReaderPageActionsDialog(
    onDismissRequest: () -> Unit,
    onSetAsCover: () -> Unit,
    onShare: (Boolean) -> Unit,
    onSave: () -> Unit,
) {
    var showSetCoverDialog by remember { mutableStateOf(false) }

    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
        title = stringResource(if (showSetCoverDialog) MR.strings.set_as_cover else MR.strings.pref_reader_actions),
    ) {
        val dismiss = LocalDismissState.current ?: onDismissRequest
        AnimatedContent(
            targetState = showSetCoverDialog,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            transitionSpec = { AppGlassMotion.crossFadeTransform() },
            label = "reader_page_actions_sheet",
        ) { confirmingCover ->
            if (confirmingCover) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassCard(
                        colors = popupCardColors(),
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                    ) {
                        Text(
                            text = stringResource(MR.strings.confirm_set_image_as_cover),
                            style = MiuixTheme.textStyles.body1,
                            color = MiuixTheme.colorScheme.onSurfaceSecondary,
                        )
                    }
                    CoverConfirmationActions(
                        onConfirm = {
                            onSetAsCover()
                            showSetCoverDialog = false
                        },
                        onCancel = { showSetCoverDialog = false },
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PageActionTile(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            title = stringResource(MR.strings.action_save),
                            icon = MiuixIcons.Glass.Save,
                            onClick = {
                                onSave()
                                dismiss()
                            },
                        )
                        PageActionTile(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            title = stringResource(MR.strings.action_share),
                            icon = MiuixIcons.Glass.Share,
                            onClick = {
                                onShare(false)
                                dismiss()
                            },
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PageActionTile(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            title = stringResource(MR.strings.action_copy_to_clipboard),
                            icon = MiuixIcons.Glass.Copy,
                            onClick = {
                                onShare(true)
                                dismiss()
                            },
                        )
                        PageActionTile(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            title = stringResource(MR.strings.set_as_cover),
                            icon = MiuixIcons.Glass.ImageOutline,
                            onClick = { showSetCoverDialog = true },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconShape = remember { GlassShape(14.dp) }
    GlassCard(
        modifier = modifier.semantics { role = Role.Button },
        colors = popupCardColors(),
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(iconShape)
                    .background(MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MiuixTheme.colorScheme.onSecondaryContainer,
                )
            }
            Text(
                text = title,
                style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Medium),
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CoverConfirmationActions(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassDialogButton(
            onClick = onCancel,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            minHeight = 48.dp,
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = stringResource(MR.strings.action_cancel),
                style = MiuixTheme.textStyles.body2,
                textAlign = TextAlign.Center,
            )
        }
        GlassDialogButton(
            onClick = onConfirm,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            minHeight = 48.dp,
            role = GlassDialogButtonRole.Primary,
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = stringResource(MR.strings.action_ok),
                style = MiuixTheme.textStyles.body2,
                textAlign = TextAlign.Center,
            )
        }
    }
}
