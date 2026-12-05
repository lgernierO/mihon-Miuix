package eu.kanade.presentation.reader

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.relativeDateText
import eu.kanade.presentation.manga.components.DotSeparatorText
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.tachiyomi.data.download.model.Download
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_filter_bookmarked
import tachiyomi.i18n.chapter_progress
import tachiyomi.i18n.display_mode_chapter
import tachiyomi.i18n.ext_downloading
import tachiyomi.i18n.ext_pending
import tachiyomi.i18n.manga_download
import tachiyomi.i18n.no_chapters_error
import tachiyomi.i18n.reader_chapters_all_hidden
import tachiyomi.i18n.reader_chapters_count
import tachiyomi.i18n.reader_chapters_directory
import tachiyomi.i18n.reader_chapters_hidden_badge
import tachiyomi.i18n.reader_chapters_hide
import tachiyomi.i18n.reader_chapters_locate_current
import tachiyomi.i18n.reader_chapters_manage_hidden
import tachiyomi.i18n.reader_chapters_show_hidden
import tachiyomi.i18n.reader_chapters_sort_ascending
import tachiyomi.i18n.reader_chapters_sort_descending
import tachiyomi.i18n.reader_chapters_unhide
import tachiyomi.i18n.reader_chapters_unhide_all
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.SECONDARY_ALPHA
import tachiyomi.presentation.core.components.miuix.AppGlassMotion
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.BookmarkFill
import top.yukonga.miuix.kmp.icon.glass.Download
import top.yukonga.miuix.kmp.icon.glass.Hide
import top.yukonga.miuix.kmp.icon.glass.Location
import top.yukonga.miuix.kmp.icon.glass.Show
import top.yukonga.miuix.kmp.icon.glass.Sort
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ReaderChapterListDialog(
    onDismissRequest: () -> Unit,
    manga: Manga?,
    chapters: List<Chapter>,
    currentChapterId: Long?,
    downloadedChapterIds: Set<Long>,
    chapterDownloadStates: Map<Long, Download.State>,
    sortDescending: Boolean,
    hiddenChapterIds: Set<Long>,
    onToggleSort: () -> Unit,
    onSelectChapter: (Long) -> Unit,
    onDownloadChapter: (Chapter) -> Unit,
    onToggleHideChapter: (Long) -> Unit,
    onUnhideAllChapters: () -> Unit,
) {
    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
        title = stringResource(MR.strings.reader_chapters_directory),
    ) {
        val dismiss = LocalDismissState.current ?: onDismissRequest
        ReaderChapterListContent(
            manga = manga,
            chapters = chapters,
            currentChapterId = currentChapterId,
            downloadedChapterIds = downloadedChapterIds,
            chapterDownloadStates = chapterDownloadStates,
            sortDescending = sortDescending,
            hiddenChapterIds = hiddenChapterIds,
            onToggleSort = onToggleSort,
            onSelectChapter = { chapterId ->
                dismiss()
                onSelectChapter(chapterId)
            },
            onDownloadChapter = onDownloadChapter,
            onToggleHideChapter = onToggleHideChapter,
            onUnhideAllChapters = onUnhideAllChapters,
        )
    }
}

@Composable
private fun ReaderChapterListContent(
    manga: Manga?,
    chapters: List<Chapter>,
    currentChapterId: Long?,
    downloadedChapterIds: Set<Long>,
    chapterDownloadStates: Map<Long, Download.State>,
    sortDescending: Boolean,
    hiddenChapterIds: Set<Long>,
    onToggleSort: () -> Unit,
    onSelectChapter: (Long) -> Unit,
    onDownloadChapter: (Chapter) -> Unit,
    onToggleHideChapter: (Long) -> Unit,
    onUnhideAllChapters: () -> Unit,
) {
    var manageHiddenMode by rememberSaveable { mutableStateOf(false) }
    var showHiddenChapters by rememberSaveable { mutableStateOf(false) }

    val existingHiddenCount = remember(chapters, hiddenChapterIds) {
        if (hiddenChapterIds.isEmpty()) 0 else chapters.count { it.id in hiddenChapterIds }
    }
    val includeHidden = manageHiddenMode || showHiddenChapters
    val displayedChapters = remember(chapters, hiddenChapterIds, includeHidden) {
        if (includeHidden || hiddenChapterIds.isEmpty()) {
            chapters
        } else {
            chapters.filterNot { it.id in hiddenChapterIds }
        }
    }

    val listState = rememberLazyListState()
    var hasScrolledToCurrent by rememberSaveable { mutableStateOf(false) }
    val currentIndexInDisplayed = remember(displayedChapters, currentChapterId) {
        if (currentChapterId == null) -1 else displayedChapters.indexOfFirst { it.id == currentChapterId }
    }
    val currentExistsInAll = remember(chapters, currentChapterId) {
        currentChapterId != null && chapters.any { it.id == currentChapterId }
    }
    var pendingLocateCurrent by remember { mutableStateOf(false) }

    LaunchedEffect(displayedChapters, currentChapterId, pendingLocateCurrent) {
        if (!hasScrolledToCurrent && currentChapterId != null && displayedChapters.isNotEmpty()) {
            val currentIndex = displayedChapters.indexOfFirst { it.id == currentChapterId }
            if (currentIndex >= 0) {
                listState.scrollToItem((currentIndex - 2).coerceAtLeast(0))
                hasScrolledToCurrent = true
            }
        }
        if (pendingLocateCurrent) {
            val targetIndex = displayedChapters.indexOfFirst { it.id == currentChapterId }
            if (targetIndex >= 0) {
                listState.animateScrollToItem((targetIndex - 2).coerceAtLeast(0))
            }
            pendingLocateCurrent = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(MR.strings.reader_chapters_count, displayedChapters.size),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                if (currentExistsInAll) {
                    DirectoryIconPill(
                        contentDescription = stringResource(MR.strings.reader_chapters_locate_current),
                        icon = MiuixIcons.Glass.Location,
                        onClick = {
                            if (currentIndexInDisplayed < 0) showHiddenChapters = true
                            pendingLocateCurrent = true
                        },
                    )
                }

                DirectoryActionPill(
                    label = stringResource(
                        if (sortDescending) {
                            MR.strings.reader_chapters_sort_descending
                        } else {
                            MR.strings.reader_chapters_sort_ascending
                        },
                    ),
                    icon = MiuixIcons.Glass.Sort,
                    selected = sortDescending,
                    onClick = onToggleSort,
                )

                DirectoryActionPill(
                    label = stringResource(MR.strings.reader_chapters_manage_hidden),
                    icon = if (manageHiddenMode) MiuixIcons.Glass.Show else MiuixIcons.Glass.Hide,
                    selected = manageHiddenMode,
                    onClick = { manageHiddenMode = !manageHiddenMode },
                )
            }

            CapturedAnimatedVisibility(
                visible = existingHiddenCount > 0,
                enter = AppGlassMotion.expandVerticallyTransition(),
                exit = AppGlassMotion.shrinkVerticallyTransition(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!manageHiddenMode) {
                        DirectoryActionPill(
                            label = stringResource(MR.strings.reader_chapters_show_hidden, existingHiddenCount),
                            icon = if (showHiddenChapters) MiuixIcons.Glass.Show else MiuixIcons.Glass.Hide,
                            selected = showHiddenChapters,
                            onClick = { showHiddenChapters = !showHiddenChapters },
                        )
                    } else {
                        Text(
                            text = stringResource(MR.strings.reader_chapters_show_hidden, existingHiddenCount),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    DirectoryTextAction(
                        label = stringResource(MR.strings.reader_chapters_unhide_all),
                        onClick = {
                            onUnhideAllChapters()
                            showHiddenChapters = false
                        },
                    )
                }
            }
        }

        if (displayedChapters.isEmpty()) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                cornerRadius = 20.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (chapters.isEmpty()) {
                                MR.strings.no_chapters_error
                            } else {
                                MR.strings.reader_chapters_all_hidden
                            },
                        ),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    if (existingHiddenCount > 0) {
                        DirectoryActionPill(
                            label = stringResource(MR.strings.reader_chapters_unhide_all),
                            icon = MiuixIcons.Glass.Show,
                            selected = true,
                            onClick = {
                                onUnhideAllChapters()
                                showHiddenChapters = false
                            },
                        )
                    }
                }
            }
        } else {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
                cornerRadius = GlassCardDefaults.CornerRadius,
                colors = popupCardColors(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    itemsIndexed(
                        items = displayedChapters,
                        key = { _, item -> item.id },
                    ) { index, chapter ->
                        val isCurrent = chapter.id == currentChapterId
                        val isHidden = chapter.id in hiddenChapterIds
                        val isDownloaded = chapter.id in downloadedChapterIds
                        val isLast = index == displayedChapters.lastIndex
                        val displayTitle = if (manga?.displayMode == Manga.CHAPTER_DISPLAY_NUMBER) {
                            stringResource(
                                MR.strings.display_mode_chapter,
                                formatChapterNumber(chapter.chapterNumber),
                            )
                        } else {
                            chapter.name
                        }
                        val dateText = chapter.dateUpload?.let { relativeDateText(it) }
                        val progressText = chapter.lastPageRead
                            .takeIf { !chapter.read && it > 0 }
                            ?.let { stringResource(MR.strings.chapter_progress, it + 1) }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                        ) {
                            ReaderChapterListRow(
                                title = displayTitle,
                                date = dateText,
                                readProgress = progressText,
                                scanlator = chapter.scanlator,
                                read = chapter.read,
                                bookmarked = chapter.bookmark,
                                isCurrent = isCurrent,
                                isDownloaded = isDownloaded,
                                downloadState = chapterDownloadStates[chapter.id],
                                isHidden = isHidden,
                                showHideButton = manageHiddenMode || isHidden,
                                onClick = {
                                    if (manageHiddenMode) {
                                        onToggleHideChapter(chapter.id)
                                    } else {
                                        onSelectChapter(chapter.id)
                                    }
                                },
                                onLongClick = { onToggleHideChapter(chapter.id) },
                                onDownloadClick = { onDownloadChapter(chapter) },
                                onToggleHide = { onToggleHideChapter(chapter.id) },
                            )
                            if (!isLast) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    thickness = 0.5.dp,
                                    color = MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.55f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderChapterListRow(
    title: String,
    date: String?,
    readProgress: String?,
    scanlator: String?,
    read: Boolean,
    bookmarked: Boolean,
    isCurrent: Boolean,
    isDownloaded: Boolean,
    downloadState: Download.State?,
    isHidden: Boolean,
    showHideButton: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onToggleHide: () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val currentTint = if (isDark) {
        colors.primary.copy(alpha = 0.16f)
    } else {
        colors.primary.copy(alpha = 0.09f)
    }
    val rowBackground by animateColorAsState(
        targetValue = if (isCurrent) currentTint else Color.Transparent,
        animationSpec = GlassMotion.navContent(),
        label = "reader_chapter_row_bg",
    )
    val titleColor = when {
        isCurrent -> colors.primary
        isHidden -> colors.onSurface.copy(alpha = DISABLED_ALPHA)
        read -> colors.onSurfaceVariantSummary.copy(alpha = if (isDark) 0.65f else 0.72f)
        else -> colors.onSurface
    }
    val subtitleColor = when {
        isCurrent -> colors.primary.copy(alpha = 0.78f)
        isHidden || read -> colors.onSurfaceVariantSummary.copy(alpha = 0.55f)
        else -> colors.onSurface.copy(alpha = SECONDARY_ALPHA)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackground)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(start = 16.dp, top = 11.dp, end = 12.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(width = 3.dp, height = 14.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                }
                if (bookmarked) {
                    Icon(
                        imageVector = MiuixIcons.Glass.BookmarkFill,
                        contentDescription = stringResource(MR.strings.action_filter_bookmarked),
                        modifier = Modifier.size(14.dp),
                        tint = colors.primary,
                    )
                }
                Text(
                    text = title,
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isHidden) {
                    DirectoryStatusBadge(
                        text = stringResource(MR.strings.reader_chapters_hidden_badge),
                        containerColor = colors.secondaryContainer.copy(alpha = 0.7f),
                        contentColor = colors.onSurfaceVariantSummary,
                    )
                }
            }

            if (date != null || readProgress != null || !scanlator.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (date != null) {
                        Text(
                            text = date,
                            style = MiuixTheme.textStyles.footnote1,
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (readProgress != null || !scanlator.isNullOrBlank()) {
                            DotSeparatorText()
                        }
                    }
                    if (readProgress != null) {
                        Text(
                            text = readProgress,
                            style = MiuixTheme.textStyles.footnote1,
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!scanlator.isNullOrBlank()) {
                            DotSeparatorText()
                        }
                    }
                    if (!scanlator.isNullOrBlank()) {
                        Text(
                            text = scanlator,
                            style = MiuixTheme.textStyles.footnote1,
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (!isDownloaded && !showHideButton) {
            val busy = downloadState == Download.State.QUEUE || downloadState == Download.State.DOWNLOADING
            val downloadLabel = stringResource(
                when (downloadState) {
                    Download.State.QUEUE -> MR.strings.ext_pending
                    Download.State.DOWNLOADING -> MR.strings.ext_downloading
                    else -> MR.strings.manga_download
                },
            )
            TooltipBox(text = downloadLabel) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = !busy,
                            role = Role.Button,
                            onClick = onDownloadClick,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            size = 18.dp,
                            strokeWidth = 1.5.dp,
                            modifier = Modifier.semantics { contentDescription = downloadLabel },
                        )
                    } else {
                        Icon(
                            imageVector = MiuixIcons.Glass.Download,
                            contentDescription = downloadLabel,
                            modifier = Modifier.size(20.dp),
                            tint = colors.onSurfaceVariantActions.copy(alpha = if (read || isHidden) 0.55f else 0.85f),
                        )
                    }
                }
            }
        }

        if (showHideButton) {
            val actionLabel = stringResource(
                if (isHidden) MR.strings.reader_chapters_unhide else MR.strings.reader_chapters_hide,
            )
            TooltipBox(text = actionLabel) {
                IconButton(
                    onClick = onToggleHide,
                    size = 34.dp,
                    backgroundColor = if (isHidden) {
                        colors.primary.copy(alpha = if (isDark) 0.22f else 0.12f)
                    } else {
                        colors.secondaryContainer.copy(alpha = 0.55f)
                    },
                ) {
                    Icon(
                        imageVector = if (isHidden) MiuixIcons.Glass.Show else MiuixIcons.Glass.Hide,
                        contentDescription = actionLabel,
                        modifier = Modifier.size(18.dp),
                        tint = if (isHidden) colors.primary else colors.onSurfaceVariantActions,
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectoryActionPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MiuixTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val activeContainer = if (isDark) {
        colors.primary.copy(alpha = 0.22f)
    } else {
        colors.primary.copy(alpha = 0.13f)
    }
    val restingContainer = colors.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.75f)
    val containerColor by animateColorAsState(
        targetValue = if (selected) activeContainer else restingContainer,
        animationSpec = GlassMotion.navContent(),
        label = "directory_pill_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onSurface,
        animationSpec = GlassMotion.navContent(),
        label = "directory_pill_content",
    )

    Row(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(containerColor)
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(if (icon == MiuixIcons.Glass.Sort) 18.dp else 15.dp),
            tint = contentColor,
        )
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DirectoryIconPill(
    contentDescription: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MiuixTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val containerColor = colors.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.75f)

    TooltipBox(text = contentDescription) {
        Box(
            modifier = modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(containerColor)
                .clickable(
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(16.dp),
                tint = colors.onSurface,
            )
        }
    }
}

@Composable
private fun DirectoryTextAction(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = MiuixTheme.textStyles.footnote1,
        fontWeight = FontWeight.Medium,
        color = MiuixTheme.colorScheme.primary,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
private fun DirectoryStatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.footnote2,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}
