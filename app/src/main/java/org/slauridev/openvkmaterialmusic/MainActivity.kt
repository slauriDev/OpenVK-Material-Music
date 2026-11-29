package org.slauridev.openvkmaterialmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.slauridev.openvkmaterialmusic.ui.screens.LoginScreen
import org.slauridev.openvkmaterialmusic.ui.theme.OpenVKTheme
import org.slauridev.openvkmaterialmusic.ui.screens.MainScreen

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
    var accessToken by remember { mutableStateOf<String?>(null) }

    if (accessToken != null) {
        MainScreen(
            accessToken = accessToken!!
        )
    } else {
        LoginScreen(
            onLoginSuccess = { token ->
                accessToken = token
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
