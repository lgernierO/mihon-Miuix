package eu.kanade.presentation.manga.components

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.downloadDropdownEntry
import eu.kanade.presentation.manga.DownloadAction
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_bookmark
import tachiyomi.i18n.action_delete
import tachiyomi.i18n.action_download
import tachiyomi.i18n.action_mark_as_read
import tachiyomi.i18n.action_mark_as_unread
import tachiyomi.i18n.action_mark_previous_as_read
import tachiyomi.i18n.action_move_category
import tachiyomi.i18n.action_remove_bookmark
import tachiyomi.i18n.label_more
import tachiyomi.i18n.migrate
import tachiyomi.presentation.core.components.miuix.AppGlassSurfaceDropdownMenu
import tachiyomi.presentation.core.components.miuix.LocalMiuixBackdrop
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.AddBookmark
import top.yukonga.miuix.kmp.icon.glass.BookmarkOutline
import top.yukonga.miuix.kmp.icon.glass.Delete
import top.yukonga.miuix.kmp.icon.glass.Download
import top.yukonga.miuix.kmp.icon.glass.FolderOutline
import top.yukonga.miuix.kmp.icon.glass.MarkAllAsRead
import top.yukonga.miuix.kmp.icon.glass.MarkAsRead
import top.yukonga.miuix.kmp.icon.glass.MarkAsUnread
import top.yukonga.miuix.kmp.icon.glass.More
import top.yukonga.miuix.kmp.icon.glass.Replace
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
fun MangaBottomActionMenu(
    visible: Boolean,
    modifier: Modifier = Modifier,
    onBookmarkClicked: (() -> Unit)? = null,
    onRemoveBookmarkClicked: (() -> Unit)? = null,
    onMarkAsReadClicked: (() -> Unit)? = null,
    onMarkAsUnreadClicked: (() -> Unit)? = null,
    onMarkPreviousAsReadClicked: (() -> Unit)? = null,
    onDownloadClicked: (() -> Unit)? = null,
    onDeleteClicked: (() -> Unit)? = null,
) {
    val actions = buildList {
        if (onBookmarkClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_bookmark),
                    icon = MiuixIcons.Glass.AddBookmark,
                    onClick = onBookmarkClicked,
                ),
            )
        }
        if (onRemoveBookmarkClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_remove_bookmark),
                    icon = MiuixIcons.Glass.BookmarkOutline,
                    onClick = onRemoveBookmarkClicked,
                ),
            )
        }
        if (onMarkAsReadClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_mark_as_read),
                    icon = MiuixIcons.Glass.MarkAllAsRead,
                    onClick = onMarkAsReadClicked,
                ),
            )
        }
        if (onMarkAsUnreadClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_mark_as_unread),
                    icon = MiuixIcons.Glass.MarkAsUnread,
                    onClick = onMarkAsUnreadClicked,
                ),
            )
        }
        if (onMarkPreviousAsReadClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_mark_previous_as_read),
                    icon = MiuixIcons.Glass.MarkAsRead,
                    onClick = onMarkPreviousAsReadClicked,
                ),
            )
        }
        if (onDownloadClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_download),
                    icon = MiuixIcons.Glass.Download,
                    onClick = onDownloadClicked,
                ),
            )
        }
        if (onDeleteClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_delete),
                    icon = MiuixIcons.Glass.Delete,
                    onClick = onDeleteClicked,
                    destructive = true,
                ),
            )
        }
    }
    SelectionActionToolbar(visible = visible, actions = actions, modifier = modifier)
}

@Composable
fun LibraryBottomActionMenu(
    visible: Boolean,
    onChangeCategoryClicked: () -> Unit,
    onMarkAsReadClicked: () -> Unit,
    onMarkAsUnreadClicked: () -> Unit,
    onDownloadClicked: ((DownloadAction) -> Unit)?,
    onDeleteClicked: () -> Unit,
    onMigrateClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = buildList {
        add(
            BottomAction(
                title = stringResource(MR.strings.action_move_category),
                icon = MiuixIcons.Glass.FolderOutline,
                onClick = onChangeCategoryClicked,
            ),
        )
        add(
            BottomAction(
                title = stringResource(MR.strings.action_mark_as_read),
                icon = MiuixIcons.Glass.MarkAllAsRead,
                onClick = onMarkAsReadClicked,
            ),
        )
        add(
            BottomAction(
                title = stringResource(MR.strings.action_mark_as_unread),
                icon = MiuixIcons.Glass.MarkAsUnread,
                onClick = onMarkAsUnreadClicked,
            ),
        )
        if (onDownloadClicked != null) {
            add(
                BottomAction(
                    title = stringResource(MR.strings.action_download),
                    icon = MiuixIcons.Glass.Download,
                    children = downloadDropdownEntry(onDownloadClicked).items,
                ),
            )
        }
        add(
            BottomAction(
                title = stringResource(MR.strings.migrate),
                icon = MiuixIcons.Glass.Replace,
                onClick = onMigrateClicked,
            ),
        )
        add(
            BottomAction(
                title = stringResource(MR.strings.action_delete),
                icon = MiuixIcons.Glass.Delete,
                onClick = onDeleteClicked,
                destructive = true,
            ),
        )
    }
    SelectionActionToolbar(visible = visible, actions = actions, modifier = modifier)
}

private data class BottomAction(
    val title: String,
    val icon: ImageVector,
    val onClick: (() -> Unit)? = null,
    val children: List<DropdownItem>? = null,
    val destructive: Boolean = false,
)

@Composable
private fun SelectionActionToolbar(
    visible: Boolean,
    actions: List<BottomAction>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val navigationBarBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val captionBarBottom = with(density) { WindowInsets.captionBar.getBottom(this).toDp() }
    val systemBottom = maxOf(navigationBarBottom, captionBarBottom).coerceAtLeast(0.dp)
    val floatingBottomPadding = when {
        systemBottom <= 16.dp -> 20.dp
        systemBottom >= 28.dp -> systemBottom
        else -> 12.dp + systemBottom
    }
    val cutout = WindowInsets.displayCutout
    val navBars = WindowInsets.navigationBars
    val horizontalInsets = remember(cutout, navBars) {
        cutout.union(navBars).only(WindowInsetsSides.Horizontal)
    }
    val capsuleShape = remember {
        GlassShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50))
    }

    CapturedAnimatedVisibility(
        visible = visible && actions.isNotEmpty(),
        modifier = modifier,
        enter = scaleIn(
            animationSpec = GlassMotion.navShowHide(),
            initialScale = GlassMotion.NAV_HIDE_SCALE,
        ) + fadeIn(animationSpec = GlassMotion.fadeIn()),
        exit = scaleOut(
            animationSpec = GlassMotion.navShowHide(),
            targetScale = GlassMotion.NAV_HIDE_SCALE,
        ) + fadeOut(animationSpec = GlassMotion.fadeOut()),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(horizontalInsets)
                .padding(horizontal = 12.dp)
                .padding(bottom = floatingBottomPadding),
            contentAlignment = Alignment.Center,
        ) {
            val effectiveWidth = maxWidth.coerceAtMost(380.dp)
            val actionLimit = ((effectiveWidth - 16.dp) / 56.dp).toInt().coerceIn(1, 6)
            val directActions = if (actions.size > actionLimit) actions.take(actionLimit - 1) else actions
            val overflowActions = actions.drop(directActions.size)
            GlassFloatingToolbar(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth(),
                backdrop = LocalMiuixBackdrop.current,
                shape = capsuleShape,
                outSidePadding = PaddingValues(0.dp),
                material = GlassNavigationBarDefaults.material(),
                stroke = GlassNavigationBarDefaults.stroke(),
                shadow = GlassShadows.Float,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(GlassNavigationBarDefaults.Height)
                        .padding(
                            horizontal = GlassNavigationBarDefaults.ContentPaddingHorizontal,
                            vertical = 4.dp,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    directActions.forEach { action ->
                        key(action.title) {
                            SelectionActionButton(
                                action = action,
                                enabled = visible,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                    if (overflowActions.isNotEmpty()) {
                        key("overflow") {
                            SelectionActionButton(
                                action = BottomAction(
                                    title = stringResource(MR.strings.label_more),
                                    icon = MiuixIcons.Glass.More,
                                    children = overflowActions.map { action ->
                                        DropdownItem(
                                            text = action.title,
                                            onClick = action.onClick,
                                            children = action.children,
                                            icon = { iconModifier ->
                                                Icon(
                                                    imageVector = action.icon,
                                                    contentDescription = null,
                                                    modifier = iconModifier.size(22.dp),
                                                    tint = if (action.destructive) {
                                                        MiuixTheme.colorScheme.error
                                                    } else {
                                                        MiuixTheme.colorScheme.onSurfaceContainer
                                                    },
                                                )
                                            },
                                        )
                                    },
                                ),
                                enabled = visible,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionActionButton(
    action: BottomAction,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (action.destructive) {
        MiuixTheme.colorScheme.error
    } else {
        MiuixTheme.colorScheme.onBackground
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        TooltipBox(text = action.title, positioning = TooltipAnchorPosition.Above, enabled = enabled) {
            val actionContent: @Composable () -> Unit = {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        modifier = Modifier.size(24.dp),
                        tint = contentColor,
                    )
                }
            }
            if (action.children != null) {
                AppGlassSurfaceDropdownMenu(
                    entry = DropdownEntry(items = action.children),
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    enabled = enabled,
                    cornerRadius = 24.dp,
                ) { anchorModifier ->
                    Box(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(modifier = anchorModifier) {
                            actionContent()
                        }
                    }
                }
            } else {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .semantics { role = Role.Button },
                    onClick = action.onClick.takeIf { enabled },
                    cornerRadius = 24.dp,
                    colors = GlassCardDefaults.colors(
                        color = Color.Transparent,
                        contentColor = contentColor,
                    ),
                    pressFeedbackType = if (enabled) PressFeedbackType.Sink else PressFeedbackType.None,
                    showIndication = true,
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        actionContent()
                    }
                }
            }
        }
    }
}
