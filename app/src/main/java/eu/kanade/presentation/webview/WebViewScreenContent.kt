package eu.kanade.presentation.webview

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.os.Message
import android.view.ViewGroup
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.view.doOnDetach
import cafe.adriel.voyager.core.stack.mutableStateStackOf
import com.kevinnzou.web.AccompanistWebChromeClient
import com.kevinnzou.web.AccompanistWebViewClient
import com.kevinnzou.web.LoadingState
import com.kevinnzou.web.WebContent
import com.kevinnzou.web.WebView
import com.kevinnzou.web.WebViewNavigator
import com.kevinnzou.web.WebViewState
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.WarningBanner
import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.util.system.getHtml
import eu.kanade.tachiyomi.util.system.setDefaultSettings
import eu.kanade.tachiyomi.util.system.setUserAgent
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.launch
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.i18n.action_open_in_browser
import tachiyomi.i18n.action_share
import tachiyomi.i18n.action_webview_back
import tachiyomi.i18n.action_webview_close_tab
import tachiyomi.i18n.action_webview_forward
import tachiyomi.i18n.action_webview_refresh
import tachiyomi.i18n.information_cloudflare_help
import tachiyomi.i18n.information_webview_crashed
import tachiyomi.i18n.pref_clear_cookies
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.miuix.LinearProgressIndicator
import tachiyomi.presentation.core.i18n.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Back
import top.yukonga.miuix.kmp.icon.glass.Close
import top.yukonga.miuix.kmp.icon.glass.Forward
import top.yukonga.miuix.kmp.material.GlassShape

private class WebViewWindow(
    webContent: WebContent,
    val navigator: WebViewNavigator,
    private var popupMessage: Message? = null,
) {
    val state = WebViewState(webContent)
    var currentUrl by mutableStateOf((webContent as? WebContent.Url)?.url.orEmpty())
    var showCloudflareHelp by mutableStateOf(false)
    var webView: WebView? = null
        private set

    fun attach(context: Context): WebView {
        webView?.let {
            (it.parent as? ViewGroup)?.removeView(it)
            return it
        }
        return WebView(context).also { view ->
            webView = view
            popupMessage?.let { message ->
                (message.obj as WebView.WebViewTransport).webView = view
                message.sendToTarget()
                popupMessage = null
            }
        }
    }

    fun destroy() {
        val view = webView ?: return
        webView = null
        (view.parent as? ViewGroup)?.removeView(view)
        view.doOnDetach { view.destroy() }
    }
}

@Composable
fun WebViewScreenContent(
    onNavigateUp: () -> Unit,
    initialTitle: String?,
    url: String,
    defaultUserAgentProvider: () -> String,
    onShare: (String) -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onClearCookies: (String) -> Unit,
    headers: Map<String, String> = emptyMap(),
    onUrlChange: (String) -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()

    val windowStack = remember {
        mutableStateStackOf(
            WebViewWindow(
                WebContent.Url(url = url, additionalHttpHeaders = headers),
                WebViewNavigator(coroutineScope),
            ),
        )
    }

    val currentWindow = windowStack.lastItemOrNull!!
    val navigator = currentWindow.navigator

    val uriHandler = LocalUriHandler.current
    val currentUrl = currentWindow.currentUrl
    var isActive by remember { mutableStateOf(true) }

    LaunchedEffect(currentUrl) {
        if (currentUrl.isNotEmpty()) onUrlChange(currentUrl)
    }
    DisposableEffect(windowStack) {
        onDispose {
            isActive = false
            windowStack.items.forEach { it.destroy() }
        }
    }

    val headersHost = remember { url.toUri().host }

    val webClient = remember(currentWindow) {
        object : AccompanistWebViewClient() {
            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                if (!isActive || currentWindow.webView !== view) return
                super.onPageStarted(view, url, favicon)
                url?.let { currentWindow.currentUrl = it }
                currentWindow.showCloudflareHelp = false
            }

            override fun onPageFinished(view: WebView, url: String?) {
                if (!isActive || currentWindow.webView !== view) return
                super.onPageFinished(view, url)
                coroutineScope.launch {
                    if (!isActive || currentWindow.webView !== view) return@launch
                    val html = view.getHtml()
                    if (isActive && currentWindow.webView === view && currentWindow.currentUrl == url) {
                        currentWindow.showCloudflareHelp = "window._cf_chl_opt" in html || "Ray ID is" in html
                    }
                }
            }

            override fun doUpdateVisitedHistory(
                view: WebView,
                url: String?,
                isReload: Boolean,
            ) {
                if (!isActive || currentWindow.webView !== view) return
                super.doUpdateVisitedHistory(view, url, isReload)
                url?.let { currentWindow.currentUrl = it }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
            ): Boolean {
                val url = request?.url?.toString() ?: return false

                // Ignore intents urls
                if (url.startsWith("intent://")) return true

                // Only send source headers to the source itself
                if (request.url.host != headersHost) return false

                // Only open valid web urls
                if (url.startsWith("http") || url.startsWith("https")) {
                    if (url != view?.url) {
                        view?.loadUrl(url, headers)
                        return true
                    }
                }

                return false
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                if (currentWindow.webView !== view) return true
                currentWindow.destroy()
                if (!isActive) return true
                isActive = false
                logcat(LogPriority.ERROR) {
                    "WebView renderer gone: crashed=${detail.didCrash()}, " +
                        "priority=${detail.rendererPriorityAtExit()}"
                }
                view.context.toast(MR.strings.information_webview_crashed, Toast.LENGTH_LONG)
                onNavigateUp()
                return true
            }
        }
    }

    val webChromeClient = remember(currentWindow) {
        object : AccompanistWebChromeClient() {
            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message,
            ): Boolean {
                // if it wasn't initiated by a user gesture, we should ignore it like a normal browser would
                if (isUserGesture && isActive && windowStack.lastItemOrNull === currentWindow) {
                    windowStack.push(
                        WebViewWindow(WebContent.NavigatorOnly, WebViewNavigator(coroutineScope), resultMsg),
                    )
                    return true
                }
                return false
            }

            override fun onCloseWindow(window: WebView) {
                if (isActive && windowStack.size > 1 && windowStack.lastItemOrNull?.webView === window) {
                    windowStack.pop()
                }
            }

            override fun onJsAlert(view: WebView, url: String?, message: String?, result: JsResult): Boolean {
                if (!isActive) {
                    result.confirm()
                    return true
                }
                return super.onJsAlert(view, url, message, result)
            }

            override fun onJsConfirm(view: WebView, url: String?, message: String?, result: JsResult): Boolean {
                if (!isActive) {
                    result.cancel()
                    return true
                }
                return super.onJsConfirm(view, url, message, result)
            }

            override fun onJsPrompt(
                view: WebView,
                url: String?,
                message: String?,
                defaultValue: String?,
                result: JsPromptResult,
            ): Boolean {
                if (!isActive) {
                    result.cancel()
                    return true
                }
                return super.onJsPrompt(view, url, message, defaultValue, result)
            }
        }
    }

    val popState = remember<() -> Unit> {
        {
            if (windowStack.size == 1) {
                onNavigateUp()
            } else {
                windowStack.pop()
            }
        }
    }

    BackHandler(windowStack.size > 1, popState)

    Scaffold(
        recordBackdrop = false,
        topBar = {
            AppBar(
                title = currentWindow.state.pageTitle ?: initialTitle,
                subtitle = currentUrl,
                navigateUp = onNavigateUp,
                navigationIcon = MiuixIcons.Glass.Close,
                actions = {
                    AppBarActions(
                        listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_webview_back),
                                icon = MiuixIcons.Glass.Back,
                                onClick = {
                                    if (navigator.canGoBack) {
                                        navigator.navigateBack()
                                    }
                                },
                                enabled = navigator.canGoBack,
                            ),
                            AppBar.Action(
                                title = stringResource(MR.strings.action_webview_forward),
                                icon = MiuixIcons.Glass.Forward,
                                onClick = {
                                    if (navigator.canGoForward) {
                                        navigator.navigateForward()
                                    }
                                },
                                enabled = navigator.canGoForward,
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_webview_refresh),
                                onClick = { navigator.reload() },
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_share),
                                onClick = { onShare(currentUrl) },
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_open_in_browser),
                                onClick = { onOpenInBrowser(currentUrl) },
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.pref_clear_cookies),
                                onClick = { onClearCookies(currentUrl) },
                            ),
                        ).toMutableList().apply {
                            if (windowStack.size > 1) {
                                add(
                                    0,
                                    AppBar.Action(
                                        title = stringResource(MR.strings.action_webview_close_tab),
                                        icon = MiuixIcons.Glass.Close,
                                        onClick = popState,
                                    ),
                                )
                            }
                        },
                    )
                },
                bottomContent = {
                    Column {
                        if (currentWindow.showCloudflareHelp) {
                            WarningBanner(
                                textRes = MR.strings.information_cloudflare_help,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clip(GlassShape(8.dp))
                                    .clickable {
                                        uriHandler.openUri(
                                            "https://mihon.app/docs/guides/troubleshooting/#cloudflare",
                                        )
                                    },
                            )
                        }
                        when (val loadingState = currentWindow.state.loadingState) {
                            is LoadingState.Initializing -> LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                            )
                            is LoadingState.Loading -> LinearProgressIndicator(
                                progress = { loadingState.progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            else -> {}
                        }
                    }
                },
            )
        },
    ) { contentPadding ->
        if (!isActive) return@Scaffold
        // We need to key the WebView composable to the window object since simply updating the WebView composable will
        // not cause it to re-invoke the WebView factory and render the new current window's WebView. This lets us
        // completely reset the WebView composable when the current window switches.
        key(currentWindow) {
            WebView(
                state = currentWindow.state,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                navigator = navigator,
                onCreated = { webView ->
                    webView.setDefaultSettings()

                    // Debug mode (chrome://inspect/#devices)
                    if (BuildConfig.DEBUG &&
                        0 != webView.context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE
                    ) {
                        WebView.setWebContentsDebuggingEnabled(true)
                    }

                    webView.setUserAgent(headers["user-agent"] ?: defaultUserAgentProvider())
                },
                onDispose = {
                    if (!isActive || currentWindow !in windowStack.items) {
                        currentWindow.destroy()
                    } else {
                        currentWindow.state.content = WebContent.NavigatorOnly
                    }
                },
                client = webClient,
                chromeClient = webChromeClient,
                factory = currentWindow::attach,
            )
        }
    }
}
