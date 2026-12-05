package eu.kanade.presentation.browse

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.components.SourceIcon
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.more.settings.widget.SwitchPreferenceWidget
import eu.kanade.tachiyomi.ui.browse.source.SourcesFilterViewModel
import eu.kanade.tachiyomi.util.system.LocaleHelper
import tachiyomi.domain.source.model.Source
import tachiyomi.i18n.MR
import tachiyomi.i18n.label_sources
import tachiyomi.i18n.source_filter_empty_screen
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.groupedCardItems
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.util.plus
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference

@Composable
fun SourcesFilterScreen(
    navigateUp: () -> Unit,
    state: SourcesFilterViewModel.State.Success,
    onClickLanguage: (String) -> Unit,
    onClickSource: (Source) -> Unit,
) {
    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.label_sources),
                navigateUp = navigateUp,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        if (state.isEmpty) {
            EmptyScreen(
                stringRes = MR.strings.source_filter_empty_screen,
                modifier = Modifier.padding(contentPadding),
            )
            return@Scaffold
        }
        SourcesFilterContent(
            contentPadding = contentPadding,
            state = state,
            onClickLanguage = onClickLanguage,
            onClickSource = onClickSource,
        )
    }
}

@Composable
private fun SourcesFilterContent(
    contentPadding: PaddingValues,
    state: SourcesFilterViewModel.State.Success,
    onClickLanguage: (String) -> Unit,
    onClickSource: (Source) -> Unit,
) {
    FastScrollLazyColumn(
        contentPadding = contentPadding + topSmallPaddingValues,
    ) {
        state.items.forEach { (language, sources) ->
            val enabled = language in state.enabledLanguages
            val rows = buildList {
                add(SourcesFilterRow.Language(language = language, enabled = enabled))
                if (enabled) {
                    sources.forEach { source ->
                        add(SourcesFilterRow.Item(source = source))
                    }
                }
            }
            groupedCardItems(
                items = rows,
                key = { row ->
                    when (row) {
                        is SourcesFilterRow.Language -> "source-filter-lang-${row.language}"
                        is SourcesFilterRow.Item -> "source-filter-${row.source.key()}"
                    }
                },
            ) { row ->
                when (row) {
                    is SourcesFilterRow.Language -> {
                        SourcesFilterHeader(
                            language = row.language,
                            enabled = row.enabled,
                            onClickItem = onClickLanguage,
                        )
                    }
                    is SourcesFilterRow.Item -> {
                        SourcesFilterItem(
                            source = row.source,
                            enabled = "${row.source.id}" !in state.disabledSources,
                            onClickItem = onClickSource,
                        )
                    }
                }
            }
            item(key = "source-filter-spacer-$language", contentType = "spacing") {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private sealed interface SourcesFilterRow {
    data class Language(val language: String, val enabled: Boolean) : SourcesFilterRow
    data class Item(val source: Source) : SourcesFilterRow
}

@Composable
private fun SourcesFilterHeader(
    language: String,
    enabled: Boolean,
    onClickItem: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    SwitchPreferenceWidget(
        modifier = modifier,
        title = LocaleHelper.getSourceDisplayName(language, LocalContext.current),
        checked = enabled,
        onCheckedChanged = { onClickItem(language) },
    )
}

@Composable
private fun SourcesFilterItem(
    source: Source,
    enabled: Boolean,
    onClickItem: (Source) -> Unit,
    modifier: Modifier = Modifier,
) {
    CheckboxPreference(
        modifier = modifier,
        title = source.name,
        checked = enabled,
        onCheckedChange = { onClickItem(source) },
        checkboxLocation = CheckboxLocation.End,
        startAction = { SourceIcon(source = source, modifier = Modifier.size(40.dp)) },
    )
}
