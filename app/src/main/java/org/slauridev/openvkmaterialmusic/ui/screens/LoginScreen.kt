package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.runtime.snapshotFlow
import org.slauridev.openvkmaterialmusic.ApiException
import org.slauridev.openvkmaterialmusic.OpenVkApiClient

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun LoginScreen(
    isAddingAccount: Boolean = false,
    onCancel: (() -> Unit)? = null,
    onLoginSuccess: (String, String) -> Unit
) {
    var selectedInstance by remember { mutableStateOf("openvk.org") }
    var customInstance by remember { mutableStateOf("") }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var token by remember { mutableStateOf("") }

    val selectedInstanceFieldState = rememberTextFieldState(
        initialText = selectedInstance
    )
    val customInstanceFieldState = rememberTextFieldState(
        initialText = customInstance
    )
    val emailFieldState = rememberTextFieldState(
        initialText = email
    )
    val passwordFieldState = rememberTextFieldState(
        initialText = password
    )
    val tokenFieldState = rememberTextFieldState(
        initialText = token
    )
    var accessToken by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedInstanceFieldState) {
        snapshotFlow { selectedInstanceFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { selectedInstance = it }
    }
    LaunchedEffect(customInstanceFieldState) {
        snapshotFlow { customInstanceFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { customInstance = it }
    }
    LaunchedEffect(emailFieldState) {
        snapshotFlow { emailFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { email = it }
    }
    LaunchedEffect(passwordFieldState) {
        snapshotFlow { passwordFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { password = it }
    }
    LaunchedEffect(tokenFieldState) {
        snapshotFlow { tokenFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { token = it }
    }

    var showTokenDialog by remember { mutableStateOf(false) }
    var showCustomInstanceDialog by remember { mutableStateOf(false) }
    var showInstanceMenu by remember { mutableStateOf(false) }
    var showTwoFactorDialog by remember { mutableStateOf(false) }

    var twoFactorCode by remember { mutableStateOf("") }
    var twoFactorError by remember { mutableStateOf("") }
    val twoFactorFieldState = rememberTextFieldState(
        initialText = twoFactorCode
    )

    LaunchedEffect(twoFactorFieldState) {
        snapshotFlow { twoFactorFieldState.text.toString() }
            .distinctUntilChanged()
            .collect {
                val normalizedCode = it.filter(Char::isDigit).take(8)
                if (normalizedCode != it) {
                    twoFactorFieldState.setTextAndPlaceCursorAtEnd(normalizedCode)
                }
                twoFactorCode = normalizedCode
                twoFactorError = ""
            }
    }


    var statusMessage by remember { mutableStateOf("") }
    var statusIsError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun normalizeInstance(instance: String): String {
        val normalized = instance.trim().trimEnd('/')

        return if (
            normalized.startsWith("https://", ignoreCase = true) ||
            normalized.startsWith("http://", ignoreCase = true)
        ) {
            normalized
        } else {
            "https://$normalized"
        }
    }

    fun authenticate(code: String? = null) {
        if (isLoading) return

        if (email.isBlank() || password.isBlank()) {
            statusMessage = context.getString(R.string.login_enter_credentials)
            statusIsError = true
            return
        }

        isLoading = true
        statusMessage = ""
        twoFactorError = ""

        coroutineScope.launch {
            try {
                val api = OpenVkApiClient(
                    instanceUrl = normalizeInstance(selectedInstance)
                )

                val result = api.authorize(
                    login = email.trim(),
                    password = password,
                    code = code
                )

                result.fold(
                    onSuccess = { receivedToken ->
                        accessToken = receivedToken
                        showTwoFactorDialog = false
                        twoFactorFieldState.setTextAndPlaceCursorAtEnd("")
                    
                        onLoginSuccess(
                            receivedToken,
                            normalizeInstance(selectedInstance)
                        )
                    },
                    onFailure = { error ->
                        val apiError = error as? ApiException

                        if (apiError?.requiresTwoFactor == true) {
                            showTwoFactorDialog = true
                            twoFactorError = apiError.message
                                ?: context.getString(R.string.login_enter_confirmation_code)
                        } else {
                            showTwoFactorDialog = false
                            statusMessage = error.message
                                ?: context.getString(R.string.login_failed)
                            statusIsError = true
                        }
                    }
                )
            } catch (error: Exception) {
                statusMessage = error.message
                    ?: context.getString(R.string.login_unknown_error)
                statusIsError = true
            } finally {
                isLoading = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedBackground()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(
                        alpha = 0.94f
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isAddingAccount && onCancel != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            TextButton(
                                onClick = onCancel,
                                enabled = !isLoading
                            ) {
                                Text(stringResource(R.string.action_back_arrow))
                            }
                        }
                    
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = if (isAddingAccount) {
                            stringResource(R.string.login_add_account)
                        } else {
                            stringResource(R.string.login_welcome)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isAddingAccount) {
                            stringResource(R.string.login_other_account)
                        } else {
                            stringResource(R.string.login_welcome_description)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Instance selector
                    ExposedDropdownMenuBox(
                        expanded = showInstanceMenu,
                        onExpandedChange = { showInstanceMenu = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            state = selectedInstanceFieldState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            readOnly = true,
                            label = { Text(stringResource(R.string.login_instance)) },
                            lineLimits = TextFieldLineLimits.SingleLine,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = showInstanceMenu)
                            },
                            enabled = !isLoading
                        )

                        ExposedDropdownMenu(
                            expanded = showInstanceMenu,
                            onDismissRequest = { showInstanceMenu = false }
                        ) {
                            listOf(
                                "openvk.org",
                                "openvk.xyz",
                                "vepurovk.fun",
                                "vepurovk.xyz"
                            ).forEach { instance ->
                                DropdownMenuItem(
                                    text = { Text(instance) },
                                    onClick = {
                                        selectedInstanceFieldState.setTextAndPlaceCursorAtEnd(instance)
                                        showInstanceMenu = false
                                        statusMessage = ""
                                    }
                                )
                            }

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.login_custom_instance)) },
                                onClick = {
                                    showInstanceMenu = false
                                    showCustomInstanceDialog = true
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        state = emailFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.login_email_or_username)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        enabled = !isLoading
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SecureTextField(
                        state = passwordFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.login_password)) },
                        textObfuscationMode = if (passwordVisible) {
                            TextObfuscationMode.Visible
                        } else {
                            TextObfuscationMode.Hidden
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    passwordVisible = !passwordVisible
                                },
                                enabled = !isLoading
                            ) {
                                Text(if (passwordVisible) stringResource(R.string.action_hide) else stringResource(R.string.action_show))
                            }
                        },
                        enabled = !isLoading
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = {
                            authenticate()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shapes = ButtonDefaults.shapes(
                            shape = if (isLoading) RoundedCornerShape(12.dp)
                            else ButtonDefaults.shape,
                            pressedShape = ButtonDefaults.pressedShape
                        ),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            ContainedLoadingIndicator(
                                modifier = Modifier.size(40.dp),
                                containerColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (isAddingAccount) stringResource(R.string.login_add_account) else stringResource(R.string.login_sign_in),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OpenVkLoginDiagnostics(
                        pageUrl = "${normalizeInstance(selectedInstance).trimEnd('/')}/login"
                    )

                    if (statusMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = statusMessage,
                            color = if (statusIsError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ElevatedButton(
                            onClick = {
                                val url = "${normalizeInstance(selectedInstance)}/?register"
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(url)
                                )
                                context.startActivity(intent)
                            },
                            shapes = ButtonDefaults.shapes(),
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.widthIn(min = 6.dp))
                            Text(stringResource(R.string.login_register))
                        }

                        ElevatedButton(
                            onClick = {
                                showTokenDialog = true
                            },
                            shapes = ButtonDefaults.shapes(),
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.widthIn(min = 6.dp))
                            Text(stringResource(R.string.login_by_token))
                        }
                    }
                }
            }
        }
    }

    // Custom instance dialog
    if (showCustomInstanceDialog) {
        AlertDialog(
            onDismissRequest = {
                showCustomInstanceDialog = false
            },
            title = {
                Text(stringResource(R.string.login_custom_instance))
            },
            text = {
                Column {
                    Text(
                        stringResource(R.string.login_instance_prompt),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        state = customInstanceFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("https://example.com") },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val normalized = customInstanceFieldState.text.toString()
                            .trim()
                            .removeSuffix("/")

                        if (normalized.isNotBlank()) {
                            selectedInstanceFieldState.setTextAndPlaceCursorAtEnd(normalized)
                            showCustomInstanceDialog = false
                            statusMessage = ""
                            statusIsError = false
                        }
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showCustomInstanceDialog = false
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Two-factor authentication dialog
    if (showTwoFactorDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    showTwoFactorDialog = false
                    twoFactorFieldState.setTextAndPlaceCursorAtEnd("")
                    twoFactorError = ""
                }
            },
            title = {
                Text(stringResource(R.string.login_two_factor))
            },
            text = {
                Column {
                    Text(
                        "Введите код подтверждения из приложения " +
                            "аутентификации."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        state = twoFactorFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.login_confirmation_code)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        enabled = !isLoading
                    )

                    if (twoFactorError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = twoFactorError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (twoFactorCode.isNotBlank()) {
                            authenticate(twoFactorCode)
                        } else {
                            twoFactorError = context.getString(R.string.login_enter_confirmation_code)
                        }
                    },
                    enabled = !isLoading && twoFactorCode.isNotBlank(),
                    shapes = ButtonDefaults.shapes()
                ) {
                    if (isLoading) {
                        ContainedLoadingIndicator(
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(stringResource(R.string.action_confirm))
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showTwoFactorDialog = false
                        twoFactorFieldState.setTextAndPlaceCursorAtEnd("")
                        twoFactorError = ""
                    },
                    enabled = !isLoading,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Token dialog
    if (showTokenDialog) {
        AlertDialog(
            onDismissRequest = {
                showTokenDialog = false
            },
            title = {
                Text(stringResource(R.string.login_token_title))
            },
            text = {
                OutlinedTextField(
                    state = tokenFieldState,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.login_token)) },
                    lineLimits = TextFieldLineLimits.SingleLine
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTokenDialog = false
                        statusMessage = if (token.isBlank()) {
                            context.getString(R.string.login_token_prompt)
                        } else {
                            context.getString(R.string.login_token_unavailable)
                        }
                        statusIsError = token.isBlank()
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showTokenDialog = false
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun AnimatedBackground() {
    val transition = rememberInfiniteTransition(label = "background")

    val movement1 by transition.animateFloat(
        initialValue = -24f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "movement1"
    )

    val movement2 by transition.animateFloat(
        initialValue = 20f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "movement2"
    )

    val rotation by transition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    val colors = MaterialTheme.colorScheme

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val width = size.width
        val height = size.height

        // Large soft circle
        drawCircle(
            color = colors.primary.copy(alpha = 0.16f),
            radius = 110.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(
                width * 0.12f + movement1,
                height * 0.18f
            )
        )

        // Rotating rounded square
        rotate(
            degrees = rotation,
            pivot = androidx.compose.ui.geometry.Offset(
                width * 0.82f,
                height * 0.22f + movement2
            )
        ) {
            drawRoundRect(
                color = colors.tertiary.copy(alpha = 0.20f),
                topLeft = androidx.compose.ui.geometry.Offset(
                    width * 0.73f,
                    height * 0.14f + movement2
                ),
                size = androidx.compose.ui.geometry.Size(
                    100.dp.toPx(),
                    100.dp.toPx()
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                    34.dp.toPx()
                )
            )
        }

        // Floating oval
        drawOval(
            color = colors.secondary.copy(alpha = 0.18f),
            topLeft = androidx.compose.ui.geometry.Offset(
                width * 0.72f + movement1,
                height * 0.72f
            ),
            size = androidx.compose.ui.geometry.Size(
                150.dp.toPx(),
                70.dp.toPx()
            )
        )

        // Small circle
        drawCircle(
            color = colors.tertiary.copy(alpha = 0.23f),
            radius = 32.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(
                width * 0.18f,
                height * 0.78f + movement2
            )
        )

        // Diamond
        rotate(
            degrees = 45f + rotation,
            pivot = androidx.compose.ui.geometry.Offset(
                width * 0.90f,
                height * 0.53f
            )
        ) {
            drawRoundRect(
                color = colors.primary.copy(alpha = 0.13f),
                topLeft = androidx.compose.ui.geometry.Offset(
                    width * 0.86f,
                    height * 0.49f
                ),
                size = androidx.compose.ui.geometry.Size(
                    50.dp.toPx(),
                    50.dp.toPx()
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                    12.dp.toPx()
                )
            )
        }
    }
}
