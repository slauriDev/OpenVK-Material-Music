package org.slauridev.openvkmaterialmusic.web

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale

/**
 * Hosts an OpenVK page without displaying its website UI.
 *
 * The WebView remains attached to the view hierarchy (1dp, nearly transparent)
 * so JavaScript and page lifecycle callbacks continue to work. WebView cookies
 * are managed by Android's CookieManager and persist between WebView instances.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OpenVkWebViewHost(
    pageUrl: String,
    modifier: Modifier = Modifier,
    onPageFinished: (String) -> Unit = {},
    onBridgeMessage: (String) -> Unit = {},
    onWebViewCreated: (WebView) -> Unit = {}
) {
    val initialHost = remember(pageUrl) {
        Uri.parse(pageUrl).host?.lowercase(Locale.ROOT)
    }

    val bridge = remember(onBridgeMessage) {
        OpenVkJavascriptBridge(onBridgeMessage)
    }

    val webView = remember {
        WebView(androidx.compose.ui.platform.LocalContext.current).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = false
            settings.blockNetworkImage = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)

            addJavascriptInterface(bridge, "OpenVkNative")

            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    onPageFinished(url)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val targetHost = request.url.host?.lowercase(Locale.ROOT)
                    // Keep the bridge restricted to the configured OpenVK instance.
                    return targetHost == null || targetHost != initialHost
                }
            }
        }
    }

    AndroidView(
        factory = {
            onWebViewCreated(webView)
            webView
        },
        modifier = modifier.size(1.dp).alpha(0.01f),
        update = { view ->
            if (view.url != pageUrl) view.loadUrl(pageUrl)
            onWebViewCreated(view)
        }
    )

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.removeJavascriptInterface("OpenVkNative")
            webView.destroy()
        }
    }
}

private class OpenVkJavascriptBridge(
    private val onMessage: (String) -> Unit
) {
    @JavascriptInterface
    fun postMessage(message: String) {
        onMessage(message)
    }
}
