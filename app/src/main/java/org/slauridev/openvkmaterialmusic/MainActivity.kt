package org.slauridev.openvkmaterialmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.SessionManager
import org.slauridev.openvkmaterialmusic.ui.screens.LoginScreen
import org.slauridev.openvkmaterialmusic.ui.screens.MainScreen
import org.slauridev.openvkmaterialmusic.ui.theme.OpenVKTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            OpenVKTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var accessToken by remember {
        mutableStateOf<String?>(null)
    }

    var instanceUrl by remember {
        mutableStateOf<String?>(null)
    }

    var isSessionLoaded by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        accessToken = SessionManager.getToken(context)
        instanceUrl = SessionManager.getInstanceUrl(context)
        isSessionLoaded = true
    }

    if (!isSessionLoaded) {
        return
    }

    if (accessToken != null) {
        MainScreen(
            accessToken = accessToken,
            instanceUrl = instanceUrl,
            onLogout = {
                scope.launch {
                    SessionManager.clearSession(context)

                    accessToken = null
                    instanceUrl = null
                }
            }
        )
    } else {
        LoginScreen(
            onLoginSuccess = { token, instance ->
                scope.launch {
                    SessionManager.saveSession(
                        context = context,
                        token = token,
                        instanceUrl = instance
                    )

                    accessToken = token
                    instanceUrl = instance
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    OpenVKTheme {
        AppRoot()
    }
}
