package org.slauridev.openvkmaterialmusic.ui.screens

import android.webkit.CookieManager
import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.json.JSONObject
import org.slauridev.openvkmaterialmusic.R
import org.slauridev.openvkmaterialmusic.web.OpenVkWebViewHost

@Composable
fun OpenVkLoginDiagnostics(
    pageUrl: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isOpen by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf(context.getString(R.string.login_diag_waiting)) }
    var result by remember { mutableStateOf("") }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var authConfirmed by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val uploadUrl = pageUrl.substringBeforeLast("/") + "/player/upload"

    Column(modifier = modifier) {
        TextButton(
            onClick = {
                result = ""
                status = context.getString(R.string.login_diag_opening)
                authConfirmed = false
                webView = null
                isOpen = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(context.getString(R.string.login_diag_open_upload))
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
                        text = context.getString(R.string.login_diag_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = context.getString(R.string.login_diag_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OpenVkWebViewHost(
                        pageUrl = pageUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        visible = true,
                        onWebViewCreated = { view ->
                            webView = view
                        },
                        onPageFinished = { view, url ->
                            val isUploadPage = url.substringBefore("?").trimEnd('/')
                                .endsWith("/player/upload")
                            if (isUploadPage) {
                                status = context.getString(R.string.login_diag_check_upload)
                                view.evaluateJavascript(UPLOAD_FORM_DIAGNOSTICS_SCRIPT, null)
                            } else if (!authConfirmed) {
                                status = context.getString(R.string.login_diag_check_session)
                                view.evaluateJavascript(AUTH_STATUS_SCRIPT, null)
                            }
                        },
                        onBridgeMessage = { message ->
                            result = message
                            val report = runCatching { JSONObject(message) }.getOrNull()
                            val messageType = report?.optString("type").orEmpty()
                            status = context.getString(
                                R.string.login_diag_received_message,
                                messageType.ifBlank { context.getString(R.string.login_diag_parse_failed) }
                            )
                            when (messageType) {
                                "auth_status" -> {
                                    val loginFormPresent =
                                        report?.optBoolean("loginFormStillPresent", true) ?: true
                                    val logoutDetected =
                                        report?.optBoolean("logoutLinkDetected", false) ?: false
                                    val authenticated = !loginFormPresent && logoutDetected
                                    if (authenticated) {
                                        if (!authConfirmed) {
                                            authConfirmed = true
                                            CookieManager.getInstance().flush()
                                            status = context.getString(R.string.login_diag_login_confirmed_redirect, uploadUrl)
                                            val targetWebView = webView
                                            if (targetWebView != null) {
                                                targetWebView.post {
                                                    targetWebView.loadUrl(uploadUrl)
                                                }
                                            } else {
                                                status = context.getString(R.string.login_diag_webview_unavailable)
                                            }
                                        } else {
                                            status = context.getString(R.string.login_diag_wait_upload)
                                        }
                                    } else {
                                        status = context.getString(
                                            R.string.login_diag_session_not_confirmed,
                                            loginFormPresent,
                                            logoutDetected
                                        )
                                    }
                                }

                                "upload_form_diagnostics" -> {
                                    val hasUploadForm =
                                        report?.optBoolean("uploadFormDetected", false) ?: false
                                    status = if (hasUploadForm) {
                                        context.getString(R.string.login_diag_form_found)
                                    } else {
                                        context.getString(R.string.login_diag_form_missing)
                                    }
                                }
                            }
                        }
                    )

                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (result.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 120.dp)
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
                                Text(context.getString(R.string.login_diag_copy))
                            }
                        }
                        TextButton(onClick = { isOpen = false }) {
                            Text(context.getString(R.string.action_close))
                        }
                    }
                }
            }
        }
    }
}

private val AUTH_STATUS_SCRIPT = """
(function() {
    const fields = Array.from(document.forms).flatMap(form =>
        Array.from(form.elements).filter(element => element.name)
            .map(element => element.name)
    );
    const report = {
        type: 'auth_status',
        url: location.href,
        title: document.title,
        readyState: document.readyState,
        loginFormStillPresent:
            fields.includes('login') && fields.includes('password'),
        logoutLinkDetected: Array.from(
            document.querySelectorAll('a[href]')
        ).some(link =>
            /logout|signout|log_out/i.test(link.href + ' ' + link.textContent)
        )
    };
    window.OpenVkNative?.postMessage(JSON.stringify(report));
    return true;
})()
""".trimIndent()

private val UPLOAD_FORM_DIAGNOSTICS_SCRIPT = """
(function() {
    const describe = element => ({
        tag: element.tagName.toLowerCase(),
        id: element.id || null,
        name: element.name || null,
        type: element.type || null,
        text: (element.innerText || element.textContent || '').trim().slice(0, 160)
    });
    const forms = Array.from(document.forms).map((form, index) => ({
        index: index,
        action: form.getAttribute('action') || location.href,
        method: (form.method || 'get').toUpperCase(),
        enctype: form.enctype,
        fields: Array.from(form.elements)
            .filter(element => element.name)
            .map(element => ({
                name: element.name,
                type: element.type || element.tagName.toLowerCase(),
                required: !!element.required
            }))
    }));
    const fileInputs = Array.from(
        document.querySelectorAll('input[type="file"]')
    ).map(describe);
    const uploadRelated = Array.from(
        document.querySelectorAll('[id*="upload" i], [class*="upload" i], [name*="upload" i]')
    ).slice(0, 30).map(describe);
    const iframes = Array.from(document.querySelectorAll('iframe')).map(frame => ({
        src: frame.getAttribute('src'),
        title: frame.title || null
    }));
    const uploadFormDetected = forms.some(form =>
        /player\\/upload/.test(form.action) &&
        form.method === 'POST' &&
        form.fields.some(field => field.name === 'blob' && field.type === 'file')
    ) || fileInputs.some(input => input.name === 'blob');
    const report = {
        type: 'upload_form_diagnostics',
        url: location.href,
        title: document.title,
        readyState: document.readyState,
        uploadFormDetected: uploadFormDetected,
        csrfMetaPresent: !!document.querySelector('meta[name="csrf"]'),
        bodyText: (document.body?.innerText || '').trim().slice(0, 1800),
        forms: forms,
        fileInputs: fileInputs,
        uploadRelatedElements: uploadRelated,
        iframes: iframes
    };
    window.OpenVkNative?.postMessage(JSON.stringify(report));
    return true;
})()
""".trimIndent()
