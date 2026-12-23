package org.slauridev.openvkmaterialmusic

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.svg.SvgDecoder
import okhttp3.OkHttpClient
import org.slauridev.openvkmaterialmusic.data.OfflineModeManager
import org.slauridev.openvkmaterialmusic.data.OfflineNetworkInterceptor
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.SessionManager
import org.slauridev.openvkmaterialmusic.ui.screens.LoginScreen
import org.slauridev.openvkmaterialmusic.ui.screens.MainScreen
import org.slauridev.openvkmaterialmusic.ui.theme.OpenVKTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags("ru")
            )
        }

        OfflineModeManager.initialize(applicationContext)

        val imageClient = OkHttpClient.Builder()
            .addInterceptor(OfflineNetworkInterceptor())
            .build()

        SingletonImageLoader.setSafe {
            ImageLoader.Builder(it)
                .components {
                    add(SvgDecoder.Factory())
                    add(
                        OkHttpNetworkFetcherFactory(
                            callFactory = { imageClient }
                        )
                    )
                }
                .build()
        }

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

    var isAddingAccount by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        accessToken = SessionManager.getToken(context)
        instanceUrl = SessionManager.getInstanceUrl(context)
        isSessionLoaded = true
    }

    if (!isSessionLoaded) return

    if (accessToken != null && !isAddingAccount) {
        MainScreen(
            accessToken = accessToken,
            instanceUrl = instanceUrl,

            onLogout = {
                scope.launch {
                    SessionManager.clearSession(context)

                    accessToken = SessionManager.getToken(context)
                    instanceUrl = SessionManager.getInstanceUrl(context)
                }
            },

            onAddAccount = {
                isAddingAccount = true
            },

            onSwitchAccount = { accountId ->
                scope.launch {
                    SessionManager.switchAccount(context, accountId)

                    accessToken = SessionManager.getToken(context)
                    instanceUrl = SessionManager.getInstanceUrl(context)
                }
            }
        )
    } else {
        LoginScreen(
            isAddingAccount = isAddingAccount,
            onCancel = {
                isAddingAccount = false
            },
            onLoginSuccess = { token, instance ->
                scope.launch {
                    if (isAddingAccount) {
                        SessionManager.addAccount(
                            context = context,
                            token = token,
                            instanceUrl = instance
                        )
                    } else {
                        SessionManager.saveSession(
                            context = context,
                            token = token,
                            instanceUrl = instance
                        )
                    }

                    accessToken = SessionManager.getToken(context)
                    instanceUrl = SessionManager.getInstanceUrl(context)
                    isAddingAccount = false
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
