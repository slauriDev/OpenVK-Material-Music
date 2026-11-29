package org.slauridev.openvkmaterialmusic.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.graphicsLayer

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoginScreen() {
    var selectedInstance by remember { mutableStateOf("openvk.org") }
    var customInstance by remember { mutableStateOf("") }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var token by remember { mutableStateOf("") }
    var showTokenDialog by remember { mutableStateOf(false) }
    var showCustomInstanceDialog by remember { mutableStateOf(false) }
    var showInstanceMenu by remember { mutableStateOf(false) }

    var statusMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val buttonCorner by animateDpAsState(
        targetValue = if (isLoading) 14.dp else 26.dp,
        animationSpec = tween(350),
        label = "buttonCorner"
    )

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
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Добро пожаловать!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Войдите в свой аккаунт OpenVK\nили создайте новый",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Instance selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showInstanceMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = selectedInstance,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Start
                            )
                            Text("⌄")
                        }

                        DropdownMenu(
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
                                        selectedInstance = instance
                                        showInstanceMenu = false
                                    }
                                )
                            }

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("Свой инстанс…") },
                                onClick = {
                                    showInstanceMenu = false
                                    showCustomInstanceDialog = true
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Пароль") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { passwordVisible = !passwordVisible }
                            ) {
                                Text(if (passwordVisible) "Скрыть" else "Показать")
                            }
                        },
                        shape = RoundedCornerShape(18.dp)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val buttonWidthFraction by animateFloatAsState(
                        targetValue = if (isLoading) 0.16f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "buttonWidth"
                    )

                    val buttonScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.96f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "buttonScale"
                    )

                    val animatedCorner by animateDpAsState(
                        targetValue = if (isPressed || isLoading) 27.dp else buttonCorner,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "buttonCorner"
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = {
                                if (!isLoading) {
                                    coroutineScope.launch {
                                        isLoading = true
                                        statusMessage = ""

                                        delay(1200)

                                        isLoading = false
                                        statusMessage =
                                            "Авторизация будет подключена на следующем этапе"
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth(buttonWidthFraction)
                                .height(54.dp)
                                .graphicsLayer {
                                    scaleX = buttonScale
                                    scaleY = buttonScale
                                },
                            shape = RoundedCornerShape(animatedCorner),
                            enabled = !isLoading,
                            interactionSource = interactionSource
                        ) {
                            AnimatedContent(
                                targetState = isLoading,
                                label = "buttonContent"
                            ) { loading ->
                                if (loading) {
                                    ContainedLoadingIndicator(
                                        containerColor = MaterialTheme.colorScheme.onPrimary.copy(
                                            alpha = 0.12f
                                        ),
                                        indicatorColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Войти",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (statusMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = statusMessage,
                            color = MaterialTheme.colorScheme.primary,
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
                        TextButton(
                            onClick = {
                                statusMessage = "Регистрация будет подключена позже"
                            }
                        ) {
                            Text("Регистрация")
                        }

                        TextButton(
                            onClick = {
                                showTokenDialog = true
                            }
                        ) {
                            Text("Вход по токену")
                        }
                    }
                }
            }
        }
    }

    // Custom instance dialog
    if (showCustomInstanceDialog) {
        AlertDialog(
            onDismissRequest = { showCustomInstanceDialog = false },
            title = {
                Text("Свой инстанс")
            },
            text = {
                Column {
                    Text(
                        "Укажите адрес сервера OpenVK.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customInstance,
                        onValueChange = { customInstance = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("https://example.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val normalized = customInstance
                            .trim()
                            .removeSuffix("/")

                        if (normalized.isNotBlank()) {
                            selectedInstance = normalized
                            showCustomInstanceDialog = false
                            statusMessage = ""
                        }
                    }
                ) {
                    Text("ОК")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCustomInstanceDialog = false }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    // Token dialog
    if (showTokenDialog) {
        AlertDialog(
            onDismissRequest = { showTokenDialog = false },
            title = {
                Text("Вход по токену")
            },
            text = {
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Токен") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTokenDialog = false
                        statusMessage = if (token.isBlank()) {
                            "Введите токен"
                        } else {
                            "Авторизация по токену будет подключена позже"
                        }
                    }
                ) {
                    Text("ОК")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTokenDialog = false }
                ) {
                    Text("Отмена")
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
