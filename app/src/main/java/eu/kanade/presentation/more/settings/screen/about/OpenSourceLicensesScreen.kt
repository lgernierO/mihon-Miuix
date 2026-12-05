package eu.kanade.presentation.more.settings.screen.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.util.author
import com.mikepenz.aboutlibraries.ui.compose.util.strippedLicenseContent
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.util.system.openInBrowser
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_close
import tachiyomi.i18n.license_source_code
import tachiyomi.i18n.license_sponsor
import tachiyomi.i18n.licenses
import tachiyomi.i18n.website
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.groupedCardItems
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.AppGlassBottomSheet
import tachiyomi.presentation.core.components.miuix.popupCardColors
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Close
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

class OpenSourceLicensesScreen : Screen() {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val libraries by produceLibraries(R.raw.aboutlibraries)
        var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
        var showDetails by rememberSaveable { mutableStateOf(false) }
        val selected = remember(libraries, selectedId) {
            selectedId?.let { id -> libraries?.libraries?.find { it.detailKey == id } }
        }
        Scaffold(
            topBar = { scrollBehavior ->
                AppBar(
                    title = stringResource(MR.strings.licenses),
                    navigateUp = navigator::pop,
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { contentPadding ->
            val entries = libraries?.libraries
            if (entries == null) {
                LoadingScreen(Modifier.padding(contentPadding))
            } else {
                ScrollbarLazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding + PaddingValues(vertical = 12.dp),
                ) {
                    groupedCardItems(entries, key = { it.detailKey }) { library ->
                        ArrowPreference(
                            title = library.name,
                            summary = listOfNotNull(
                                library.artifactVersion,
                                library.author.takeIf { it.isNotBlank() },
                                library.licenses.joinToString { it.spdxId ?: it.name }.takeIf { it.isNotBlank() },
                            ).joinToString(" · ").ifBlank { null },
                            onClick = {
                                selectedId = library.detailKey
                                showDetails = true
                            },
                        )
                    }
                }
            }
        }
        AppGlassBottomSheet(
            show = showDetails && selected != null,
            title = selected?.name,
            progressiveBlur = true,
            onDismissRequest = { showDetails = false },
            onDismissFinished = { if (!showDetails) selectedId = null },
            endAction = {
                GlassIconButton(onClick = { showDetails = false }) {
                    Icon(MiuixIcons.Glass.Close, contentDescription = stringResource(MR.strings.action_close))
                }
            },
        ) { innerPadding ->
            selected?.let { library ->
                key(library.detailKey) { LibraryDetails(library, innerPadding) }
            }
        }
    }
}

private val Library.detailKey: String get() = "$artifactId:${tag.orEmpty()}"

@Composable
private fun LibraryDetails(library: Library, padding: PaddingValues) {
    ScrollbarLazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = padding + PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val meta = listOfNotNull(library.author.takeIf { it.isNotBlank() }, library.artifactVersion)
        if (meta.isNotEmpty()) {
            item { Text(text = meta.joinToString(" · "), style = MiuixTheme.textStyles.subtitle) }
        }
        library.description?.takeIf { it.isNotBlank() }?.let {
            item { Text(text = it, style = MiuixTheme.textStyles.body1) }
        }
        if (!library.website.isNullOrBlank() || !library.scm?.url.isNullOrBlank() || library.funding.isNotEmpty()) {
            item {
                GlassCard(Modifier.fillMaxWidth(), colors = popupCardColors()) {
                    LicenseLink(stringResource(MR.strings.license_source_code), library.scm?.url)
                    LicenseLink(stringResource(MR.strings.website), library.website)
                    library.funding.forEach { LicenseLink(stringResource(MR.strings.license_sponsor), it.url) }
                }
            }
        }
        items(library.licenses.toList(), key = { it.hash }) { license ->
            val licenseText = remember(license) { license.strippedLicenseContent }
            GlassCard(modifier = Modifier.fillMaxWidth(), colors = popupCardColors()) {
                if (!license.url.isNullOrBlank()) {
                    LicenseLink(license.name, license.url)
                } else {
                    Text(
                        text = license.name,
                        modifier = Modifier.padding(16.dp),
                        style = MiuixTheme.textStyles.headline1,
                    )
                }
                if (!licenseText.isNullOrBlank()) {
                    SelectionContainer {
                        Text(
                            text = licenseText,
                            modifier = Modifier.padding(16.dp),
                            style = MiuixTheme.textStyles.body2,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LicenseLink(title: String, url: String?) {
    if (url.isNullOrBlank()) return
    val context = LocalContext.current
    if (url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)) {
        ArrowPreference(title = title, summary = url, onClick = { context.openInBrowser(url) })
    } else {
        BasicComponent(title = title, summary = url)
    }
}
