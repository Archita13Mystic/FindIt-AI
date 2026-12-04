
package com.findit.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.ui.auth.AuthViewModel
import com.findit.ai.ui.components.AuthFooter
import com.findit.ai.ui.components.AuthHeader
import com.findit.ai.ui.components.AuthPrimaryButton
import com.findit.ai.ui.components.AuthTextField
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.LostText
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegistrationSuccess: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.currentUser?.uid, uiState.isLoading) {
        if (
            uiState.currentUser != null &&
            !uiState.isLoading &&
            !uiState.isEmailVerified
        ) {
            onRegistrationSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {

        // Cosmic Lavender background.
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Lavender.copy(alpha = 0.24f),
                        DeepPlum.copy(alpha = 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = size.width * 0.85f,
                        y = size.height * 0.08f
                    ),
                    radius = size.maxDimension * 0.95f
                )
            )

            val firstWave = Path().apply {
                moveTo(0f, size.height * 0.78f)
                cubicTo(
                    size.width * 0.30f, size.height * 0.68f,
                    size.width * 0.65f, size.height * 0.94f,
                    size.width, size.height * 0.80f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            drawPath(
                path = firstWave,
                color = Lavender.copy(alpha = 0.10f)
            )

            val secondWave = Path().apply {
                moveTo(0f, size.height * 0.87f)
                cubicTo(
                    size.width * 0.35f, size.height * 0.78f,
                    size.width * 0.70f, size.height * 1.02f,
                    size.width, size.height * 0.89f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            drawPath(
                path = secondWave,
                color = SoftPink.copy(alpha = 0.08f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = JetBlack
                ),
                border = BorderStroke(
                    1.dp,
                    Lavender.copy(alpha = 0.25f)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 24.dp,
                        vertical = 30.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    AuthHeader(
                        title = "Create Account",
                        subtitle = "Join your campus lost-and-found community"
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    AuthTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Full Name"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AuthTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        isEmail = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AuthTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        isPassword = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AuthTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Confirm Password",
                        isPassword = true
                    )

                    validationError?.let { error ->
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = error,
                            color = LostText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    uiState.error?.let { error ->
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = error,
                            color = LostText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    uiState.message?.let { message ->
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = message,
                            color = SoftPink,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (uiState.isLoading) {
                        Spacer(modifier = Modifier.height(18.dp))

                        CircularProgressIndicator(
                            color = Lavender,
                            strokeWidth = 3.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    AuthPrimaryButton(
                        text = if (uiState.isLoading) {
                            "Creating Account..."
                        } else {
                            "Sign Up"
                        },
                        onClick = {
                            validationError = null
                            viewModel.clearMessages()

                            when {
                                name.isBlank() -> {
                                    validationError =
                                        "Please enter your full name."
                                }

                                email.isBlank() -> {
                                    validationError =
                                        "Please enter your email address."
                                }

                                password.length < 6 -> {
                                    validationError =
                                        "Password must be at least 6 characters."
                                }

                                password != confirmPassword -> {
                                    validationError =
                                        "Passwords do not match."
                                }

                                else -> {
                                    viewModel.register(
                                        name.trim(),
                                        email.trim(),
                                        password
                                    )
                                }
                            }
                        },
                        enabled = !uiState.isLoading
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    AuthFooter(
                        text = "Already have an account?",
                        actionText = "Login",
                        onClick = onNavigateToLogin
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Find what matters. Return what belongs.",
                        color = SecondaryText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
