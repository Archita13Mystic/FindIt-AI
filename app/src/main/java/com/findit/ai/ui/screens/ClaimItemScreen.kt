
package com.findit.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.domain.model.Claim
import com.findit.ai.domain.model.Listing
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.listings.ClaimViewModel
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DescriptionText
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.WarmCream

@Composable
fun ClaimItemScreen(
    listing: Listing,
    claimantId: String,
    claimantName: String,
    viewModel: ClaimViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    onHome: () -> Unit,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onReportItem: () -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var message by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {

        AppTopBar(
            title = "Claim Item",
            userName = claimantName,
            showBackButton = true,
            onBack = onBack,
            onHome = onHome,
            onMyClaims = onMyClaims,
            onClaimRequests = onClaimRequests,
            onReportItem = onReportItem,
            onSignOut = onSignOut
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Heading
            Text(
                text = "Claim this item",
                color = WarmCream,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Provide details to help the owner verify that this item belongs to you.",
                color = DescriptionText,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )

            // Item details card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = JetBlack
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(19.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ITEM DETAILS",
                        color = Lavender,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )

                    Text(
                        text = listing.itemName,
                        color = WarmCream,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Category: ${listing.category}",
                        color = DescriptionText,
                        fontSize = 13.sp
                    )

                    Text(
                        text = "Location: ${listing.location}",
                        color = SecondaryText,
                        fontSize = 13.sp
                    )
                }
            }

            // Claim message
            Column(
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    text = "Why is this item yours?",
                    color = WarmCream,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Mention identifying details only the owner or rightful owner would know.",
                    color = SecondaryText,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }

            OutlinedTextField(
                value = message,
                onValueChange = {
                    message = it
                    errorMessage = null
                },
                label = {
                    Text("Your message")
                },
                placeholder = {
                    Text("Describe the item and provide identifying details...")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WarmCream,
                    unfocusedTextColor = WarmCream,
                    focusedBorderColor = Lavender,
                    unfocusedBorderColor = DeepPlum,
                    focusedLabelColor = Lavender,
                    unfocusedLabelColor = SecondaryText,
                    cursorColor = Lavender,
                    focusedContainerColor = JetBlack,
                    unfocusedContainerColor = JetBlack,
                    focusedPlaceholderColor = SecondaryText,
                    unfocusedPlaceholderColor = SecondaryText
                )
            )

            // Validation error
            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // Submission error
            uiState.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // Submit button
            Button(
                onClick = {
                    if (message.isBlank()) {
                        errorMessage = "Please enter a message."
                    } else if (claimantId == listing.reportedBy) {
                        errorMessage = "You cannot claim your own listing."
                    } else {
                        viewModel.submitClaim(
                            Claim(
                                listingId = listing.id,
                                listingOwnerId = listing.reportedBy,
                                claimantId = claimantId,
                                claimantName = claimantName,
                                message = message.trim()
                            ),
                            onSuccess = onSuccess
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(15.dp),
                enabled = !uiState.isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Lavender,
                    contentColor = DeepCharcoal,
                    disabledContainerColor = DeepPlum,
                    disabledContentColor = SecondaryText
                )
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = DeepCharcoal,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Submit Claim",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Cancel button
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Lavender
                )
            ) {
                Text(
                    text = "Cancel",
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
