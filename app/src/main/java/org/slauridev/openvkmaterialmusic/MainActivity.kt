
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

    var accessToken by remember { mutableStateOf<String?>(null) }
    var isSessionLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        accessToken = SessionManager.getToken(context)
        isSessionLoaded = true
    }

    if (!isSessionLoaded) {
        return
    }

    if (accessToken != null) {
        MainScreen(
            accessToken = accessToken!!
        )
    } else {
        LoginScreen(
            onLoginSuccess = { token ->
                scope.launch {
                    SessionManager.saveToken(context, token)
                    accessToken = token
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
