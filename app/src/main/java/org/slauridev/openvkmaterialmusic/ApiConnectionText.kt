package org.slauridev.openvkmaterialmusic

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun ApiConnectionTest(
    instanceUrl: String
) {
    var isLoading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = {
                if (!isLoading) {
                    isLoading = true
                    result = null

                    scope.launch {
                        try {
                            val api = OpenVkApiClient(instanceUrl)
                            val response = api.testConnection()

                            result = buildString {
                                appendLine("HTTP: ${response.optInt("http_code")}")
                                appendLine("Успех: ${response.optBoolean("successful")}")
                                appendLine("Сервер: ${response.optString("server")}")
                                appendLine()
                                append(response.optString("body_preview"))
                            }
                        } catch (e: Exception) {
                            result = "Ошибка подключения:\n${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                }
            },
            enabled = !isLoading
        ) {
            Text(
                if (isLoading) "Проверка..." else "Проверить подключение"
            )
        }

        if (result != null) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(result!!)
        }
    }
}