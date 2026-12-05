package eu.kanade.presentation.browse

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.components.BaseSourceItem
import eu.kanade.presentation.browse.components.BrowseActionIcon
import eu.kanade.tachiyomi.ui.browse.source.SourcesViewModel
import eu.kanade.tachiyomi.ui.browse.source.browse.BrowseSourceViewModel.Listing
import eu.kanade.tachiyomi.util.system.LocaleHelper
import tachiyomi.domain.source.model.Pin
import tachiyomi.domain.source.model.Source
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_disable
import tachiyomi.i18n.action_pin
import tachiyomi.i18n.action_unpin
import tachiyomi.i18n.latest
import tachiyomi.i18n.source_empty_screen
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.groupedCardItems
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.components.miuix.AlertDialog
import tachiyomi.presentation.core.components.miuix.IconButton
import tachiyomi.presentation.core.components.miuix.Text
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.source.local.isLocal
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Pin
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SourcesScreen(
    state: SourcesViewModel.State,
    contentPadding: PaddingValues,
    listState: LazyListState,
    onClickItem: (Source, Listing) -> Unit,
    onClickPin: (Source) -> Unit,
    onLongClickItem: (Source) -> Unit,
) {
    when {
        state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))
        state.isEmpty -> EmptyScreen(
            stringRes = MR.strings.source_empty_screen,
            modifier = Modifier.padding(contentPadding),
        )
        else -> {
            val sections = remember(state.items) { state.items.toSourceSections() }
            ScrollbarLazyColumn(
                state = listState,
                contentPadding = contentPadding + topSmallPaddingValues,
            ) {
                sections.forEachIndexed { sectionIndex, section ->
                    section.header?.let { header ->
                        item(
                            key = header.hashCode(),
                            contentType = "header",
                        ) {
                            SourceHeader(
                                modifier = Modifier.animateItem(),
                                language = header.language,
                            )
                        }
                    }
                    if (section.items.isNotEmpty()) {
                        groupedCardItems(
                            items = section.items,
                            key = { "source-${it.source.key()}" },
                            animateItem = true,
                        ) { model ->
                            SourceItem(
                                source = model.source,
                                onClickItem = onClickItem,
                                onLongClickItem = onLongClickItem,
                                onClickPin = onClickPin,
                            )
                        }
                    }
                    item(
                        key = "source-section-spacer-$sectionIndex-${section.header?.language.orEmpty()}",
                        contentType = "spacing",
                    ) {
                        Spacer(Modifier.height(SourceSectionSpacing))
                    }
                }
            }
        }
    }
}

private data class SourceSection(
    val header: SourceUiModel.Header?,
    val items: List<SourceUiModel.Item>,
)

private fun List<SourceUiModel>.toSourceSections(): List<SourceSection> = buildList {
    var currentHeader: SourceUiModel.Header? = null
    val currentItems = mutableListOf<SourceUiModel.Item>()
    fun flush() {
        if (currentHeader != null || currentItems.isNotEmpty()) {
            add(SourceSection(header = currentHeader, items = currentItems.toList()))
            currentHeader = null
            currentItems.clear()
        }
    }
    this@toSourceSections.forEach { model ->
        when (model) {
            is SourceUiModel.Header -> {
                flush()
                currentHeader = model
            }
            is SourceUiModel.Item -> currentItems.add(model)
        }
    }
    flush()
}

private val SourceSectionSpacing = 12.dp
private val SourceActionHeight = 32.dp

@Composable
private fun SourceHeader(
    language: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    SmallTitle(
        text = LocaleHelper.getSourceDisplayName(language, context),
        modifier = modifier,
    )
}

@Composable
private fun SourceItem(
    source: Source,
    onClickItem: (Source, Listing) -> Unit,
    onLongClickItem: (Source) -> Unit,
    onClickPin: (Source) -> Unit,
    modifier: Modifier = Modifier,
) {
    BaseSourceItem(
        modifier = modifier,
        source = source,
        onClickItem = { onClickItem(source, Listing.Popular) },
        onLongClickItem = { onLongClickItem(source) },
        action = {
            if (source.supportsLatest) {
                GlassDialogButton(
                    onClick = { onClickItem(source, Listing.Latest) },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).wrapContentSize(),
                    minHeight = SourceActionHeight,
                    insideMargin = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = MiuixTheme.colorScheme.primary,
                    ),
                ) {
                    Text(
                        text = stringResource(MR.strings.latest),
                        style = MiuixTheme.textStyles.footnote1,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Spacer(Modifier.width(8.dp))
            }
            SourcePinButton(
                isPinned = Pin.Pinned in source.pin,
                onClick = { onClickPin(source) },
            )
        },
    )
}

@Composable
private fun SourcePinButton(
    isPinned: Boolean,
    onClick: () -> Unit,
) {
    val icon = if (isPinned) MiuixIcons.Glass.Medium.Pin else MiuixIcons.Glass.Pin
    val tint by animateColorAsState(
        targetValue = if (isPinned) {
            MiuixTheme.colorScheme.primary
        } else {
            MiuixTheme.colorScheme.onSurfaceVariantActions
        },
        animationSpec = GlassMotion.navContent(),
        label = "sourcePinTint",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isPinned) {
            MiuixTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            Color.Transparent
        },
        animationSpec = GlassMotion.navContent(),
        label = "sourcePinContainer",
    )
    val description = if (isPinned) MR.strings.action_unpin else MR.strings.action_pin
    IconButton(
        onClick = onClick,
        size = SourceActionHeight,
        backgroundColor = containerColor,
    ) {
        BrowseActionIcon(
            imageVector = icon,
            size = 24.dp,
            tint = tint,
            contentDescription = stringResource(description),
        )
    }
}

@Composable
fun SourceOptionsDialog(
    source: Source,
    onClickPin: () -> Unit,
    onClickDisable: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        title = {
            Text(text = source.visualName)
        },
        text = {
            val dismiss = LocalDismissState.current ?: onDismiss
            Column {
                val textId = if (Pin.Pinned in source.pin) MR.strings.action_unpin else MR.strings.action_pin
                BasicComponent(
                    title = stringResource(textId),
                    onClick = {
                        onClickPin()
                        dismiss()
                    },
                    role = Role.Button,
                )
                if (!source.isLocal()) {
                    BasicComponent(
                        title = stringResource(MR.strings.action_disable),
                        onClick = {
                            onClickDisable()
                            dismiss()
                        },
                        role = Role.Button,
                    )
                }
            }
        },
        onDismissRequest = onDismiss,
        confirmButton = {},
    )
}

sealed interface SourceUiModel {
    data class Item(val source: Source) : SourceUiModel
    data class Header(val language: String) : SourceUiModel
}
