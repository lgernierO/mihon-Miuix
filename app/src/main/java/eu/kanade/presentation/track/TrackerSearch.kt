package eu.kanade.presentation.track

import android.content.ClipData
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.toLowerCase
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBarIcon
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.ToolbarSearchField
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.track.model.TrackSearch
import eu.kanade.tachiyomi.util.system.openInBrowser
import kotlinx.coroutines.launch
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_bar_up_description
import tachiyomi.i18n.action_copy_to_clipboard
import tachiyomi.i18n.action_open_in_browser
import tachiyomi.i18n.action_search_hint
import tachiyomi.i18n.action_toggle_private_on
import tachiyomi.i18n.action_track
import tachiyomi.i18n.label_started
import tachiyomi.i18n.no_results_found
import tachiyomi.i18n.score
import tachiyomi.i18n.track_status
import tachiyomi.i18n.track_type
import tachiyomi.i18n.unknown_error
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.AppGlassTopAppBar
import tachiyomi.presentation.core.components.miuix.DropdownMenuItem
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.presentation.core.util.runOnEnterKeyPressed
import tachiyomi.presentation.core.util.secondaryItemAlpha
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Back
import top.yukonga.miuix.kmp.icon.glass.Hide
import top.yukonga.miuix.kmp.icon.glass.Ok
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TrackerSearch(
    state: TextFieldState,
    onDispatchQuery: () -> Unit,
    queryResult: Result<List<TrackSearch>>?,
    selected: TrackSearch?,
    onSelectedChange: (TrackSearch) -> Unit,
    onConfirmSelection: (private: Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    supportsPrivateTracking: Boolean,
) {
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val dispatchQueryAndClearFocus: () -> Unit = {
        onDispatchQuery()
        focusManager.clearFocus()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { scrollBehavior ->
            AppGlassTopAppBar(
                title = "",
                modifier = Modifier.consumeWindowInsets(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
                defaultWindowInsetsPadding = false,
                expandable = false,
                scrollBehavior = scrollBehavior,
                scrollState = listState,
                actions = {
                    Box(Modifier.padding(start = GlassTopAppBarDefaults.HorizontalPadding, end = 8.dp)) {
                        IconButton(onClick = onDismissRequest) {
                            AppBarIcon(
                                imageVector = MiuixIcons.Glass.Back,
                                contentDescription = stringResource(MR.strings.action_bar_up_description),
                                autoMirror = true,
                            )
                        }
                    }
                    ToolbarSearchField(
                        state = state,
                        onSearch = dispatchQueryAndClearFocus,
                        label = stringResource(MR.strings.action_search_hint),
                        modifier = Modifier.weight(1f).runOnEnterKeyPressed(action = dispatchQueryAndClearFocus),
                    )
                },
            )
        },
        bottomBar = {
            CapturedAnimatedVisibility(
                visible = selected != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = slideOutVertically { it / 2 } + fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassDialogButton(
                        onClick = { onConfirmSelection(false) },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary,
                    ) {
                        Text(text = stringResource(MR.strings.action_track))
                    }
                    if (supportsPrivateTracking) {
                        GlassDialogButton(
                            onClick = { onConfirmSelection(true) },
                        ) {
                            Icon(
                                imageVector = MiuixIcons.Glass.Hide,
                                contentDescription = stringResource(MR.strings.action_toggle_private_on),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (queryResult == null) {
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        } else {
            val availableTracks = queryResult.getOrNull()
            if (availableTracks != null) {
                if (availableTracks.isEmpty()) {
                    EmptyScreen(
                        modifier = Modifier.padding(innerPadding),
                        stringRes = MR.strings.no_results_found,
                    )
                } else {
                    ScrollbarLazyColumn(
                        state = listState,
                        modifier = Modifier.selectableGroup(),
                        contentPadding = innerPadding + PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = availableTracks,
                            key = { it.remote_id },
                        ) {
                            SearchResultItem(
                                trackSearch = it,
                                selected = it == selected,
                                onClick = { onSelectedChange(it) },
                            )
                        }
                    }
                }
            } else {
                EmptyScreen(
                    modifier = Modifier.padding(innerPadding),
                    message = queryResult.exceptionOrNull()?.message
                        ?: stringResource(MR.strings.unknown_error),
                )
            }
        }
    }
}

@Composable
private fun SearchResultItem(
    trackSearch: TrackSearch,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard: Clipboard = LocalClipboard.current
    val focusManager = LocalFocusManager.current
    val locale = LocalLocale.current
    val type = trackSearch.publishing_type.toLowerCase(locale).capitalize(locale)
    val status = trackSearch.publishing_status.toLowerCase(locale).capitalize(locale)
    val description = trackSearch.summary.trim()
    var dropDownMenuExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        colors = if (selected) {
            GlassCardDefaults.colors(
                color = MiuixTheme.colorScheme.secondaryVariant,
                contentColor = MiuixTheme.colorScheme.onSecondaryVariant,
            )
        } else {
            popupCardColors()
        },
        insideMargin = PaddingValues(12.dp),
        showIndication = true,
        onLongPress = { dropDownMenuExpanded = true },
        onClick = {
            focusManager.clearFocus()
            onClick()
        },
    ) {
        Box(
            Modifier.fillMaxWidth().semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        ) {
            if (selected) {
                Icon(
                    imageVector = MiuixIcons.Glass.Ok,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopEnd),
                    tint = MiuixTheme.colorScheme.onSecondaryVariant,
                )
            }
            SearchResultItemDropDownMenu(
                expanded = dropDownMenuExpanded,
                onCollapseMenu = { dropDownMenuExpanded = false },
                onCopyName = {
                    scope.launch {
                        val clipEntry = ClipData.newPlainText(
                            trackSearch.title,
                            trackSearch.title,
                        ).toClipEntry()
                        clipboard.setClipEntry(clipEntry)
                    }
                },
                onOpenInBrowser = {
                    val url = trackSearch.tracking_url
                    if (url.isNotBlank()) {
                        context.openInBrowser(url)
                    }
                },
            )
            Column {
                Row {
                    MangaCover.Book(
                        data = trackSearch.cover_url,
                        modifier = Modifier.height(96.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trackSearch.title,
                            modifier = Modifier.padding(end = 28.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MiuixTheme.textStyles.headline1,
                        )
                        if (trackSearch.authors.isNotEmpty() || trackSearch.artists.isNotEmpty()) {
                            Text(
                                text = (trackSearch.authors + trackSearch.artists).distinct().joinToString(),
                                modifier = Modifier.secondaryItemAlpha(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MiuixTheme.textStyles.body2,
                            )
                        }
                        if (type.isNotBlank()) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.track_type),
                                text = type,
                            )
                        }
                        if (trackSearch.start_date.isNotBlank()) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.label_started),
                                text = trackSearch.start_date,
                            )
                        }
                        if (status.isNotBlank()) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.track_status),
                                text = status,
                            )
                        }
                        if (trackSearch.score != -1.0) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.score),
                                text = trackSearch.score.toString(),
                            )
                        }
                    }
                }
                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        modifier = Modifier
                            .paddingFromBaseline(top = 24.dp)
                            .secondaryItemAlpha(),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        style = MiuixTheme.textStyles.body2,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultItemDropDownMenu(
    expanded: Boolean,
    onCollapseMenu: () -> Unit,
    onCopyName: () -> Unit,
    onOpenInBrowser: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onCollapseMenu,
    ) {
        DropdownMenuItem(
            text = stringResource(MR.strings.action_copy_to_clipboard),
            onClick = {
                onCopyName()
                onCollapseMenu()
            },
        )
        DropdownMenuItem(
            text = stringResource(MR.strings.action_open_in_browser),
            onClick = {
                onOpenInBrowser()
                onCollapseMenu()
            },
        )
    }
}

@Composable
private fun SearchResultItemDetails(
    title: String,
    text: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            maxLines = 1,
            style = MiuixTheme.textStyles.headline2,
        )
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .secondaryItemAlpha(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MiuixTheme.textStyles.body1,
        )
    }
}
