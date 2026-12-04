
package com.findit.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.domain.model.Claim
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.listings.ClaimViewModel
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DescriptionText
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink
import com.findit.ai.ui.theme.WarmCream

@Composable
fun ClaimRequestsScreen(
    ownerId: String,
    viewModel: ClaimViewModel,
    onBack: () -> Unit,
    userName: String = "User",
    onHome: () -> Unit,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onReportItem: () -> Unit,
    onContactClaimant: (Claim) -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(ownerId) {
        viewModel.loadClaimsForOwner(ownerId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {
        AppTopBar(
            title = "Claim Requests",
            userName = userName,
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
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Incoming Claims",
                color = WarmCream,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Review people claiming items you reported as found.",
                style = MaterialTheme.typography.bodyMedium,
                color = DescriptionText
            )

            Spacer(modifier = Modifier.height(22.dp))

            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Lavender)
                    }
                }

                uiState.error != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = JetBlack
                        )
                    ) {
                        Text(
                            text = uiState.error ?: "Unable to load claims.",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }

                uiState.claims.isEmpty() -> {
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
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No Requests Yet",
                                color = Lavender,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "When someone submits a claim for one of your listings, it will appear here.",
                                color = SecondaryText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = uiState.claims,
                            key = { it.id }
                        ) { claim ->
                            ClaimRequestCard(
                                claim = claim,
                                onApprove = {
                                    viewModel.updateClaimStatus(
                                        claim.id,
                                        "Approved"
                                    )
                                },
                                onReject = {
                                    viewModel.updateClaimStatus(
                                        claim.id,
                                        "Rejected"
                                    )
                                },
                                onComplete = {
                                    viewModel.completeClaimAndResolveListing(
                                        claimId = claim.id,
                                        listingId = claim.listingId
                                    )
                                },
                                onContactClaimant = {
                                    onContactClaimant(claim)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClaimRequestCard(
    claim: Claim,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onComplete: () -> Unit,
    onContactClaimant: () -> Unit
) {
    val statusColor = when (claim.status) {
        "Approved", "Completed" -> Color(0xFF8BCF9B)
        "Rejected" -> Color(0xFFFF8A8A)
        else -> SoftPink
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = JetBlack
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Claim Request",
                color = Lavender,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Product",
                    color = SoftPink,
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = claim.listingName.ifBlank { "Unknown Item" },
                    color = WarmCream,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Claimant",
                    color = SoftPink,
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = claim.claimantName.ifBlank { "User" },
                    color = WarmCream,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Message",
                    color = SoftPink,
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = claim.message,
                    color = DescriptionText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (claim.status != "Completed") {
                Button(
                    onClick = onContactClaimant,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lavender,
                        contentColor = DeepCharcoal
                    )
                ) {
                    Text(
                        text = "Contact Claimant",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = DeepPlum,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Request Status",
                    color = WarmCream,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = claim.status,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }

            if (claim.status == "Pending") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Lavender,
                            contentColor = DeepCharcoal
                        )
                    ) {
                        Text(
                            text = "Approve",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SoftPink
                        )
                    ) {
                        Text(
                            text = "Reject",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (claim.status == "Approved") {
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftPink,
                        contentColor = DeepCharcoal
                    )
                ) {
                    Text(
                        text = "Mark as Completed",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (claim.status == "Completed") {
                Text(
                    text = "Item successfully returned!",
                    color = Color(0xFF8BCF9B),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
