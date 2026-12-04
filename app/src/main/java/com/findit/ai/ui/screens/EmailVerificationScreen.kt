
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.ui.auth.AuthViewModel
import com.findit.ai.ui.components.AuthPrimaryButton
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.LostText
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink
import com.findit.ai.ui.theme.WarmCream

@Composable
fun EmailVerificationScreen(
    viewModel: AuthViewModel,
    onVerificationSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val email = uiState.currentUser?.email ?: ""

    // Navigate forward once verification succeeds.
    LaunchedEffect(uiState.isEmailVerified) {
        if (uiState.isEmailVerified) {
            onVerificationSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal),
        contentAlignment = Alignment.Center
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

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 24.dp, vertical = 28.dp),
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
                    vertical = 32.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Verify Your Email",
                    color = WarmCream,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "One last step to get started with FindIt AI.",
                    color = SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "We've sent a verification link to:",
                    color = SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = email,
                    color = SoftPink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Open the link in your inbox to verify your account. Once verified, return here and tap the button below.",
                    color = SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                AuthPrimaryButton(
                    text = "I've Verified My Email",
                    onClick = {
                        viewModel.refreshVerification()
                    },
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.resendVerificationEmail()
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Lavender),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Lavender
                    )
                ) {
                    Text(
                        text = "Resend Verification Email",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                if (uiState.isLoading) {
                    Spacer(modifier = Modifier.height(22.dp))

                    CircularProgressIndicator(
                        color = Lavender,
                        strokeWidth = 3.dp
                    )
                }

                uiState.message?.let { message ->
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = message,
                        color = SoftPink,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }

                uiState.error?.let { error ->
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = error,
                        color = LostText,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Can't find the email? Check your spam or junk folder.",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
