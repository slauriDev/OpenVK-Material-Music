package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.slauridev.openvkmaterialmusic.web.OpenVkWebViewHost

@Composable
fun OpenVkLoginDiagnostics(
    pageUrl: String,
    modifier: Modifier = Modifier
) {
    var isOpen by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }

    Column(modifier = modifier) {
        TextButton(
            onClick = {
                result = ""
                isLoading = true
                isOpen = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Проверить веб-форму")
        }

        if (isOpen) {
            OpenVkWebViewHost(
                pageUrl = pageUrl,
                onPageFinished = { url ->
                    if (url.startsWith(pageUrl.substringBefore("/login"))) {
                        isLoading = true
                    }
                },
                onBridgeMessage = { message ->
                    result = message
                    isLoading = false
                },
                onWebViewCreated = { webView ->
                    if (webView.url == pageUrl && result.isEmpty()) {
                        webView.evaluateJavascript(
                            LOGIN_FORM_DIAGNOSTICS_SCRIPT,
                            null
                        )
                    }
                }
            )

            AlertDialog(
                onDismissRequest = {
                    isOpen = false
                },
                title = {
                    Text("Диагностика OpenVK")
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        when {
                            result.isNotEmpty() -> Text(
                                text = result,
                                style = MaterialTheme.typography.bodySmall
                            )

                            isLoading -> Text("Загружаю страницу и анализирую форму…")

                            else -> Text("Ожидание загрузки страницы…")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { isOpen = false }) {
                        Text("Закрыть")
                    }
                }
            )
        }
    }
}

private val LOGIN_FORM_DIAGNOSTICS_SCRIPT = """
(function() {
    const forms = Array.from(document.forms).map((form, index) => ({
        index: index,
        action: form.getAttribute('action') || location.href,
        method: (form.method || 'get').toUpperCase(),
        fields: Array.from(form.elements)
            .filter(element => element.name)
            .map(element => ({
                name: element.name,
                type: element.type || element.tagName.toLowerCase(),
                required: Boolean(element.required),
                autocomplete: element.autocomplete || null
            }))
    }));

    const report = {
        type: 'login_form_diagnostics',
        url: location.href,
        title: document.title,
        readyState: document.readyState,
        csrfMetaPresent: Boolean(document.querySelector('meta[name="csrf"]')),
        twoFactorFieldDetected: forms.some(form =>
            form.fields.some(field => /code|otp|2fa|second/i.test(field.name))
        ),
        forms: forms
    };

    if (window.OpenVkNative) {
        window.OpenVkNative.postMessage(JSON.stringify(report));
    }
    return true;
})()
""".trimIndent()
