package org.slauridev.openvkmaterialmusic.ui.screens

import android.webkit.CookieManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.slauridev.openvkmaterialmusic.web.OpenVkWebViewHost

@Composable
fun OpenVkLoginDiagnostics(
    pageUrl: String,
    modifier: Modifier = Modifier
) {
    var isOpen by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    var cookieCount by remember { mutableIntStateOf(0) }
    val clipboardManager = LocalClipboardManager.current

    Column(modifier = modifier) {
        TextButton(
            onClick = {
                result = ""
                cookieCount = 0
                isLoading = true
                isOpen = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Войти через WebView")
        }
    }

    if (isOpen) {
        Dialog(
            onDismissRequest = { isOpen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = true
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Вход через OpenVK",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Войди на сайте обычным способом. После перехода со страницы входа приложение проверит состояние страницы и наличие cookies. Их значения не читаются и не показываются.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OpenVkWebViewHost(
                        pageUrl = pageUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        visible = true,
                        onPageFinished = { webView, url ->
                            val cookies = CookieManager.getInstance().getCookie(url)
                            cookieCount = cookies
                                ?.split(";")
                                ?.count { it.substringBefore("=").isNotBlank() }
                                ?: 0
                            isLoading = true
                            webView.evaluateJavascript(
                                LOGIN_RESULT_DIAGNOSTICS_SCRIPT,
                                null
                            )
                        },
                        onBridgeMessage = { message ->
                            result = message
                            isLoading = false
                        }
                    )

                    Text(
                        text = when {
                            isLoading -> "Проверяю состояние страницы…"
                            result.isNotBlank() -> "Проверка обновлена. Cookies на текущем адресе: $cookieCount"
                            else -> "Ожидание загрузки…"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (result.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 140.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = result,
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (result.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(result))
                                }
                            ) {
                                Text("Скопировать диагностику")
                            }
                        }
                        TextButton(onClick = { isOpen = false }) {
                            Text("Закрыть")
                        }
                    }
                }
            }
        }
    }
}

private val LOGIN_RESULT_DIAGNOSTICS_SCRIPT = """
(function() {
    const forms = Array.from(document.forms).map((form, index) => ({
        index: index,
        action: form.getAttribute('action') || location.href,
        method: (form.method || 'get').toUpperCase(),
        fields: Array.from(form.elements)
            .filter(element => element.name)
            .map(element => ({
                name: element.name,
                type: element.type || element.tagName.toLowerCase()
            }))
    }));

    const allFieldNames = forms.flatMap(form =>
        form.fields.map(field => field.name)
    );
    const loginFormStillPresent =
        allFieldNames.includes('login') &&
        allFieldNames.includes('password');
    const twoFactorFieldDetected = allFieldNames.some(name =>
        /code|otp|2fa|second/i.test(name)
    );
    const logoutLinkDetected = Array.from(
        document.querySelectorAll('a[href]')
    ).some(link =>
        /logout|signout|log_out/i.test(
            link.href + ' ' + link.textContent
        )
    );

    const report = {
        type: 'webview_login_status',
        url: location.href,
        title: document.title,
        readyState: document.readyState,
        loginFormStillPresent: loginFormStillPresent,
        twoFactorFieldDetected: twoFactorFieldDetected,
        logoutLinkDetected: logoutLinkDetected,
        forms: forms
    };

    if (window.OpenVkNative) {
        window.OpenVkNative.postMessage(JSON.stringify(report));
    }
    return true;
})()
""".trimIndent()
