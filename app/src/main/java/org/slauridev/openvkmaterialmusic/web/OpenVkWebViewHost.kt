package org.slauridev.openvkmaterialmusic.web

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale

/**
 * Hosts an OpenVK page without displaying its website UI.
 *
 * The WebView stays attached to the view hierarchy (1dp, nearly transparent)
 * so page scripts and lifecycle callbacks continue to run. Cookies are handled
 * by Android's CookieManager and persist between WebView instances.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OpenVkWebViewHost(
    pageUrl: String,
    modifier: Modifier = Modifier,
    visible: Boolean = false,
    onPageFinished: (WebView, String) -> Unit = { _, _ -> },
    onBridgeMessage: (String) -> Unit = {},
    onWebViewCreated: (WebView) -> Unit = {}
) {
    val context = LocalContext.current
    val currentOnPageFinished = rememberUpdatedState(onPageFinished)
    val currentOnBridgeMessage = rememberUpdatedState(onBridgeMessage)
    val currentOnWebViewCreated = rememberUpdatedState(onWebViewCreated)

    val initialHost = remember(pageUrl) {
        Uri.parse(pageUrl).host?.lowercase(Locale.ROOT)
    }

    val bridge = remember {
        OpenVkJavascriptBridge { message ->
            currentOnBridgeMessage.value(message)
        }
    }

    val hasStartedLoading = remember(pageUrl) { mutableStateOf(false) }

    val webView = remember(pageUrl) {
        CookieManager.getInstance().setAcceptCookie(true)
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = false
            settings.blockNetworkImage = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)

            addJavascriptInterface(bridge, "OpenVkNative")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    currentOnPageFinished.value(view, url)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val targetHost = request.url.host?.lowercase(Locale.ROOT)
                    // Do not navigate to another host with the native bridge attached.
                    return targetHost == null || targetHost != initialHost
                }
            }
        }
    }

    AndroidView(
        factory = { webView },
        modifier = if (visible) modifier else modifier.size(1.dp).alpha(0.01f),
        update = { view ->
            if (!hasStartedLoading.value) {
                hasStartedLoading.value = true
                view.loadUrl(pageUrl)
            }
            currentOnWebViewCreated.value(view)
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
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun postMessage(message: String) {
        mainHandler.post { onMessage(message) }
    }
}
