package com.findit.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.findit.ai.ai.GeminiItemMatch
import com.findit.ai.domain.model.Listing
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.listings.ClaimViewModel
import com.findit.ai.ui.listings.ListingViewModel
import com.findit.ai.ui.theme.CrispOffWhite
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DustyViolet
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink
import com.findit.ai.ui.theme.WarmAmber
import java.text.DateFormat
import java.util.Date

@Composable
fun ListingsScreen(
    userName: String,
    currentUserId: String,
    claimantName: String,
    claimViewModel: ClaimViewModel,
    onBack: () -> Unit,
    onAddItem: () -> Unit,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onSignOut: () -> Unit,
    listingViewModel: ListingViewModel,
    onClaimItemVisibilityChanged: (Boolean) -> Unit,
    onContactLister: (Listing) -> Unit,
    onEditListing: (Listing) -> Unit
) {
    val uiState by listingViewModel.uiState.collectAsState()
    val claimUiState by claimViewModel.uiState.collectAsState()

    var listingPendingDelete by remember {
        mutableStateOf<Listing?>(null)
    }

    var previewImageUrl by remember {
        mutableStateOf<String?>(null)
    }

    var isAiMatchResultsVisible by rememberSaveable {
        mutableStateOf(true)
    }

    val searchQuery = uiState.searchQuery

    var selectedStatus by rememberSaveable {
        mutableStateOf("All")
    }

    var selectedOwnerFilter by rememberSaveable {
        mutableStateOf("All Listings")
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf("All")
    }

    var selectedListing by remember {
        mutableStateOf<Listing?>(null)
    }

    val listingToClaim = selectedListing

    LaunchedEffect(listingToClaim != null) {
        onClaimItemVisibilityChanged(listingToClaim != null)
    }

    if (listingToClaim != null) {
        ClaimItemScreen(
            listing = listingToClaim,
            claimantId = currentUserId,
            claimantName = claimantName,
            viewModel = claimViewModel,
            onHome = onBack,
            onMyClaims = onMyClaims,
            onClaimRequests = onClaimRequests,
            onReportItem = onAddItem,
            onSignOut = onSignOut,
            onBack = {
                selectedListing = null
            },
            onSuccess = {
                selectedListing = null
                listingViewModel.loadListings()
                claimViewModel.loadClaimsByUser(currentUserId)
            }
        )
        return
    }

    LaunchedEffect(Unit) {
        listingViewModel.loadListings()
    }

    LaunchedEffect(currentUserId) {
        claimViewModel.loadClaimsByUser(currentUserId)
    }

    val categories = listOf(
        "All",
        "Electronics",
        "Accessories",
        "Documents",
        "Clothing",
        "Books",
        "Other"
    )

    val filteredListings = uiState.listings.filter { listing ->

        // Hide successfully returned items from active Browse results.
        if (listing.isResolved) return@filter false

        val matchesSearch =
            listing.itemName.contains(searchQuery, ignoreCase = true) ||
                    listing.category.contains(searchQuery, ignoreCase = true) ||
                    listing.location.contains(searchQuery, ignoreCase = true) ||
                    listing.description.contains(searchQuery, ignoreCase = true)

        val matchesStatus =
            selectedStatus == "All" ||
                    listing.status.equals(selectedStatus, ignoreCase = true)

        val matchesCategory =
            selectedCategory == "All" ||
                    listing.category.equals(selectedCategory, ignoreCase = true)

        val matchesOwner = when (selectedOwnerFilter) {
            "My Listings" -> listing.reportedBy == currentUserId
            "Others' Listings" -> listing.reportedBy != currentUserId
            else -> true
        }

        matchesSearch && matchesStatus && matchesCategory && matchesOwner
    }

    val listingToDelete = listingPendingDelete

    if (listingToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isDeletingListing) {
                    listingPendingDelete = null
                }
            },
            title = {
                Text(
                    text = if (listingToDelete.isResolved) {
                        "Delete returned item?"
                    } else {
                        "Delete this listing?"
                    }
                )
            },
            text = {
                Column {
                    Text(
                        text = if (listingToDelete.isResolved) {
                            "This item has been successfully returned. " +
                                    "Do you want to permanently remove this listing " +
                                    "from your records? Associated claim requests " +
                                    "will also be deleted."
                        } else {
                            "This item has not been marked as returned. " +
                                    "Deleting it will permanently remove it from " +
                                    "Browse Items, so other users will no longer " +
                                    "be able to find or claim it. Associated claim " +
                                    "requests will also be deleted."
                        }
                    )

                    if (uiState.deleteError != null) {
                        Text(
                            text = uiState.deleteError!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        listingViewModel.deleteListing(
                            listingId = listingToDelete.id,
                            userId = currentUserId
                        ) {
                            listingPendingDelete = null
                            claimViewModel.loadClaimsByUser(currentUserId)
                        }
                    },
                    enabled = !uiState.isDeletingListing
                ) {
                    Text(
                        if (uiState.isDeletingListing) "Deleting..."
                        else "Delete"
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        listingPendingDelete = null
                    },
                    enabled = !uiState.isDeletingListing
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),

            topBar = {
                AppTopBar(
                    title = "Browse Items",
                    userName = userName,
                    showBackButton = true,
                    onBack = onBack,
                    onHome = onBack,
                    onMyClaims = onMyClaims,
                    onClaimRequests = onClaimRequests,
                    onReportItem = onAddItem,
                    onSignOut = onSignOut
                )
            },

            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddItem,
                    containerColor = WarmAmber,
                    contentColor = DeepCharcoal,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Report an item"
                    )
                }
            }
        ) { innerPadding ->

            // One continuous scroll area for filters and listings.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        listingViewModel.updateSearchQuery(it)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    placeholder = {
                        Text(
                            "Search items, categories or locations...",
                            color = SecondaryText,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = WarmAmber
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CrispOffWhite,
                        unfocusedTextColor = CrispOffWhite,
                        cursorColor = WarmAmber,
                        focusedBorderColor = WarmAmber,
                        unfocusedBorderColor = DustyViolet.copy(alpha = 0.5f),
                        focusedContainerColor = JetBlack,
                        unfocusedContainerColor = JetBlack
                    )
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Find what you're looking for",
                    color = CrispOffWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ITEM STATUS",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    listOf("All", "Lost", "Found").forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = {
                                selectedStatus = status
                            },
                            label = {
                                Text(
                                    status,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Lavender,
                                selectedLabelColor = DeepCharcoal,
                                containerColor = JetBlack,
                                labelColor = SecondaryText
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedStatus == status,
                                borderColor = DustyViolet.copy(alpha = 0.5f),
                                selectedBorderColor = Lavender
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "POSTED BY",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    listOf(
                        "All Listings",
                        "My Listings",
                        "Others' Listings"
                    ).forEach { filter ->
                        FilterChip(
                            selected = selectedOwnerFilter == filter,
                            onClick = {
                                selectedOwnerFilter = filter
                            },
                            label = {
                                Text(
                                    filter,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftPink,
                                selectedLabelColor = DeepCharcoal,
                                containerColor = JetBlack,
                                labelColor = SecondaryText
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedOwnerFilter == filter,
                                borderColor = DustyViolet.copy(alpha = 0.5f),
                                selectedBorderColor = SoftPink
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(17.dp))

                Text(
                    text = "CATEGORIES",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                            },
                            label = {
                                Text(
                                    category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Lavender,
                                selectedLabelColor = DeepCharcoal,
                                containerColor = JetBlack,
                                labelColor = SecondaryText
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == category,
                                borderColor = DustyViolet.copy(alpha = 0.5f),
                                selectedBorderColor = Lavender
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when {

                    uiState.isLoading && uiState.listings.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = WarmAmber
                            )
                        }
                    }

                    uiState.error != null && uiState.listings.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 35.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = uiState.error
                                    ?: "Unable to load items.",
                                color = SecondaryText,
                                fontSize = 13.sp
                            )

                            Button(
                                onClick = {
                                    listingViewModel.loadListings()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmAmber,
                                    contentColor = DeepCharcoal
                                )
                            ) {
                                Text("Try Again")
                            }
                        }
                    }

                    filteredListings.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (uiState.listings.isEmpty()) {
                                    "No items reported yet."
                                } else {
                                    "No matching items found."
                                },
                                color = SecondaryText,
                                fontSize = 14.sp
                            )
                        }
                    }

                    else -> {

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            if (
                                isAiMatchResultsVisible && (
                                        uiState.matchSuggestions.isNotEmpty() ||
                                                uiState.matchError != null ||
                                                uiState.message == "No active found items are available to compare." ||
                                                uiState.message == "Gemini couldn't find any likely matches."
                                        )
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "✨ Gemini AI Match Results",
                                            color = WarmAmber,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )

                                        IconButton(
                                            onClick = {
                                                isAiMatchResultsVisible = false
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Close AI match results",
                                                tint = CrispOffWhite
                                            )
                                        }
                                    }

                                    if (uiState.matchError != null) {
                                        Text(
                                            text = uiState.matchError!!,
                                            color = SecondaryText,
                                            fontSize = 13.sp
                                        )
                                    }

                                    if (
                                        uiState.matchSuggestions.isEmpty() &&
                                        uiState.matchError == null
                                    ) {
                                        Text(
                                            text = uiState.message
                                                ?: "No likely matches found.",
                                            color = SecondaryText,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                uiState.matchSuggestions.forEach { match ->
                                    AiMatchCard(
                                        match = match,
                                        onViewItem = {
                                            selectedListing = match.listing
                                        },
                                        onImageClick = { imageUrl ->
                                            previewImageUrl = imageUrl
                                        }
                                    )
                                }
                            }

                            filteredListings.forEach { listing ->

                                val existingClaim =
                                    claimUiState.claims.firstOrNull {
                                        it.listingId == listing.id
                                    }

                                val canShowClaimAction =
                                    listing.status.equals(
                                        "Found",
                                        ignoreCase = true
                                    ) &&
                                            !listing.isResolved &&
                                            listing.reportedBy != currentUserId

                                val canClaim =
                                    canShowClaimAction &&
                                            existingClaim == null &&
                                            !claimUiState.isLoading

                                ListingCard(
                                    listing = listing,
                                    canClaim = canClaim,
                                    claimStatus = existingClaim?.status,
                                    isCheckingClaims = claimUiState.isLoading,
                                    showClaimAction = canShowClaimAction,
                                    isMatching = uiState.isMatching,
                                    onClaimClick = {
                                        selectedListing = listing
                                    },
                                    onFindMatches = {
                                        isAiMatchResultsVisible = true
                                        listingViewModel.findMatchesForLostItem(
                                            listing
                                        )
                                    },
                                    showDeleteAction =
                                        listing.reportedBy == currentUserId,
                                    onDeleteClick = {
                                        listingPendingDelete = listing
                                    },
                                    showEditAction =
                                        listing.reportedBy == currentUserId,
                                    onEditClick = {
                                        onEditListing(listing)
                                    },
                                    onContactLister = {
                                        onContactLister(listing)
                                    },
                                    onImageClick = { imageUrl ->
                                        previewImageUrl = imageUrl
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(90.dp))
            }
        }

        previewImageUrl?.let { imageUrl ->
            ImagePreviewDialog(
                imageUrl = imageUrl,
                onDismiss = {
                    previewImageUrl = null
                }
            )
        }
    }
}

@Composable
private fun ListingCard(
    listing: Listing,
    canClaim: Boolean,
    claimStatus: String?,
    isCheckingClaims: Boolean,
    showClaimAction: Boolean,
    isMatching: Boolean,
    onClaimClick: () -> Unit,
    onFindMatches: () -> Unit,
    showDeleteAction: Boolean,
    onDeleteClick: () -> Unit,
    onContactLister: () -> Unit,
    showEditAction: Boolean,
    onEditClick: () -> Unit,
    onImageClick: (String) -> Unit
) {
    val itemIcon: ImageVector = when (listing.category) {
        "Electronics" -> Icons.Default.Headphones
        "Accessories" -> Icons.Default.Wallet
        else -> Icons.Default.Search
    }

    val reportedDate = DateFormat.getDateInstance(DateFormat.MEDIUM)
        .format(Date(listing.createdAt))

    val statusColor = when {
        listing.isResolved -> Color(0xFF9BBE9F)
        listing.status.equals("Lost", ignoreCase = true) -> Color(0xFFFF8A8A)
        else -> Color(0xFFFFB0A0)
    }

    val statusBackground = when {
        listing.isResolved -> Color(0xFF293D35)
        listing.status.equals("Lost", ignoreCase = true) -> Color(0xFF472B3B)
        else -> Color(0xFF49303A)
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(DeepCharcoal),
                    contentAlignment = Alignment.Center
                ) {
                    if (listing.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = listing.imageUrl,
                            contentDescription = "Photo of ${listing.itemName}",
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    onImageClick(listing.imageUrl)
                                },
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = itemIcon,
                            contentDescription = null,
                            tint = WarmAmber,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = listing.itemName,
                        color = CrispOffWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = listing.category,
                        color = WarmAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = listing.location,
                        color = SecondaryText,
                        fontSize = 12.sp
                    )

                    Text(
                        text = "Reported $reportedDate",
                        color = SecondaryText.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
            }

            // Listing description is now visible on the card.
            if (listing.description.isNotBlank()) {
                Text(
                    text = listing.description,
                    color = CrispOffWhite.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "POSTED BY",
                        color = SecondaryText.copy(alpha = 0.75f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = listing.reporterName.ifBlank {
                            "Unknown user"
                        },
                        color = CrispOffWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(statusBackground)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (listing.isResolved) {
                            "RESOLVED"
                        } else {
                            listing.status.uppercase()
                        },
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            if (showClaimAction) {
                val buttonText = when {
                    isCheckingClaims -> "Checking..."
                    claimStatus == "Pending" -> "Claim Pending"
                    claimStatus == "Approved" -> "Claim Approved"
                    claimStatus == "Rejected" -> "Claim Rejected"
                    claimStatus == "Completed" -> "Claim Completed"
                    else -> "Claim This Item"
                }

                Button(
                    onClick = onClaimClick,
                    enabled = canClaim,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmAmber,
                        contentColor = DeepCharcoal,
                        disabledContainerColor = DustyViolet,
                        disabledContentColor = CrispOffWhite
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        text = buttonText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (
                !listing.isResolved &&
                !showDeleteAction
            ) {
                Button(
                    onClick = onContactLister,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DustyViolet,
                        contentColor = CrispOffWhite
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        text = if (
                            listing.status.equals("Lost", ignoreCase = true)
                        ) {
                            "Contact Reporter"
                        } else {
                            "Contact Lister"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (
                listing.status.equals("Lost", ignoreCase = true) &&
                !listing.isResolved
            ) {
                Button(
                    onClick = onFindMatches,
                    enabled = !isMatching,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DustyViolet,
                        contentColor = CrispOffWhite,
                        disabledContainerColor = DustyViolet.copy(alpha = 0.5f),
                        disabledContentColor = CrispOffWhite
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    if (isMatching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CrispOffWhite,
                            strokeWidth = 2.dp
                        )

                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Text(
                        text = if (isMatching) {
                            "Gemini is finding matches..."
                        } else {
                            "✨ Find Matches with AI"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (showEditAction) {
                Button(
                    onClick = onEditClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepPlum,
                        contentColor = CrispOffWhite
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        "Edit Listing",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (showDeleteAction) {
                Button(
                    onClick = onDeleteClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8F304C),
                        contentColor = CrispOffWhite
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        "Delete Listing",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AiMatchCard(
    match: GeminiItemMatch,
    onViewItem: () -> Unit,
    onImageClick: (String) -> Unit
) {
    val confidenceColor = when (match.confidence.lowercase()) {
        "high" -> Color(0xFF9BBE9F)
        "medium" -> WarmAmber
        else -> SecondaryText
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✨",
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "AI Suggested Match",
                    color = WarmAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (match.listing.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = match.listing.imageUrl,
                    contentDescription = "Photo of ${match.listing.itemName}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .clickable {
                            onImageClick(match.listing.imageUrl)
                        },
                    contentScale = ContentScale.Crop
                )
            }

            Text(
                text = match.listing.itemName,
                color = CrispOffWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${match.listing.category} · ${match.listing.location}",
                color = SecondaryText,
                fontSize = 12.sp
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(confidenceColor.copy(alpha = 0.13f))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "${match.confidence} confidence",
                    color = confidenceColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Why this may match",
                color = WarmAmber,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = match.reason,
                color = CrispOffWhite,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Button(
                onClick = onViewItem,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmAmber,
                    contentColor = DeepCharcoal
                ),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text(
                    "View Item",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ImagePreviewDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Full-size item photo",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentScale = ContentScale.Fit
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
                    .background(
                        Color(0xCC2B2238),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close image preview",
                    tint = CrispOffWhite
                )
            }
        }
    }
}
