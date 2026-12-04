
package com.findit.ai.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.findit.ai.domain.model.Listing
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.listings.ClaimViewModel
import com.findit.ai.ui.listings.ListingViewModel
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DescriptionText
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink
import com.findit.ai.ui.theme.WarmCream

@Composable
fun MyClaimsScreen(
    userId: String,
    viewModel: ClaimViewModel,
    listingViewModel: ListingViewModel,
    onBack: () -> Unit,
    userName: String = "User",
    onHome: () -> Unit,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onReportItem: () -> Unit,
    onContactOwner: (Claim) -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val listingState by listingViewModel.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModel.loadClaimsByUser(userId)
        listingViewModel.loadListings()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {
        AppTopBar(
            title = "My Claims",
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
                text = "Your Claims",
                color = WarmCream,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Track the claims you've submitted.",
                color = DescriptionText,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(22.dp))

            when {
                uiState.isLoading || listingState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        contentAlignment = Alignment.Center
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
                                text = "No Claims Yet",
                                color = Lavender,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "When you submit a claim for an item, it will appear here.",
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
                            val listing = listingState.listings
                                .find { it.id == claim.listingId }

                            MyClaimCard(
                                claim = claim,
                                listing = listing,
                                onContactOwner = {
                                    onContactOwner(claim)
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
private fun MyClaimCard(
    claim: Claim,
    listing: Listing?,
    onContactOwner: () -> Unit
) {
    val statusColor = when (claim.status) {
        "Approved" -> Color(0xFF8BCF9B)
        "Rejected" -> Color(0xFFFF8A8A)
        "Completed" -> Color(0xFF8BCF9B)
        else -> SoftPink
    }

    val itemName = listing?.itemName
        ?.takeIf { it.isNotBlank() }
        ?: claim.listingName.ifBlank { "Item details unavailable" }

    val ownerName = claim.listingOwnerName
        .takeIf { it.isNotBlank() }
        ?: listing?.reporterName?.takeIf { it.isNotBlank() }
        ?: "User"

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
                text = itemName,
                color = Lavender,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Owner: $ownerName",
                color = WarmCream,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            if (listing != null) {
                Text(
                    text = "Category: ${listing.category}",
                    color = WarmCream,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Location: ${listing.location.ifBlank { "Not specified" }}",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Description",
                        color = SoftPink,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge
                    )

                    Text(
                        text = listing.description.ifBlank {
                            "No description provided."
                        },
                        color = DescriptionText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text(
                    text = "The original listing may have been deleted.",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (claim.status != "Completed" && listing?.isResolved != true) {
                Button(
                    onClick = onContactOwner,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lavender,
                        contentColor = DeepCharcoal
                    )
                ) {
                    Text(
                        text = "Contact Owner",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Your Message",
                    color = SoftPink,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = claim.message,
                    color = DescriptionText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = DeepPlum,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(
                        horizontal = 14.dp,
                        vertical = 12.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Claim Status",
                    color = WarmCream,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = claim.status,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
