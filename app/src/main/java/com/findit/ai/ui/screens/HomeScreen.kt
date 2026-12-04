
package com.findit.ai.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.ui.auth.AuthViewModel
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.listings.ListingViewModel
import com.findit.ai.ui.theme.CrispOffWhite
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DustyViolet
import com.findit.ai.ui.theme.FoundBackground
import com.findit.ai.ui.theme.FoundCoral
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.LostBackground
import com.findit.ai.ui.theme.LostCoral
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.WarmAmber

private val HomeCardDescription = Color(0xFFE5DCEF)
private val HomeAccentBorder = Color(0xFF66527D)

@Composable
fun HomeScreen(
    viewModel: AuthViewModel,
    listingViewModel: ListingViewModel,
    onSignOut: () -> Unit,
    onBrowseItems: () -> Unit,
    onReportLost: () -> Unit,
    onReportFound: () -> Unit,
    onClaimRequests: () -> Unit,
    onMyClaims: () -> Unit,
    onMessages: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val listingState by listingViewModel.uiState.collectAsState()

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    val userName = uiState.currentUser?.name
        ?.takeIf { it.isNotBlank() } ?: "User"

    LaunchedEffect(Unit) {
        listingViewModel.loadListings()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DustyViolet.copy(alpha = 0.48f),
                        DustyViolet.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = size.width * 0.85f,
                        y = size.height * 0.12f
                    ),
                    radius = size.maxDimension * 0.72f
                )
            )

            val waveOne = Path().apply {
                moveTo(0f, size.height * 0.30f)
                quadraticTo(
                    size.width * 0.45f,
                    size.height * 0.24f,
                    size.width,
                    size.height * 0.34f
                )
            }

            val waveTwo = Path().apply {
                moveTo(0f, size.height * 0.34f)
                quadraticTo(
                    size.width * 0.52f,
                    size.height * 0.27f,
                    size.width,
                    size.height * 0.38f
                )
            }

            drawPath(
                path = waveOne,
                color = DustyViolet.copy(alpha = 0.35f),
                style = Stroke(width = 2.dp.toPx())
            )

            drawPath(
                path = waveTwo,
                color = HomeAccentBorder.copy(alpha = 0.45f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
            topBar = {
                AppTopBar(
                    title = "FindIt AI",
                    userName = userName,
                    showBackButton = false,
                    onMyClaims = onMyClaims,
                    onClaimRequests = onClaimRequests,
                    onSignOut = {
                        viewModel.logout()
                        onSignOut()
                    }
                )
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 22.dp, vertical = 22.dp)
            ) {

                // Welcome section
                Text(
                    text = "Hello, $userName!",
                    color = CrispOffWhite,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(9.dp))

                Text(
                    text = "Let's help lost things find their way home.",
                    color = SecondaryText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                // Search
                Text(
                    text = "Find something?",
                    color = CrispOffWhite,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(13.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Search for items...",
                            color = SecondaryText
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            listingViewModel.updateSearchQuery(searchQuery.trim())
                            onBrowseItems()
                        }
                    ),
                    shape = RoundedCornerShape(17.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CrispOffWhite,
                        unfocusedTextColor = CrispOffWhite,
                        cursorColor = WarmAmber,
                        focusedBorderColor = WarmAmber,
                        unfocusedBorderColor = HomeAccentBorder,
                        focusedContainerColor = JetBlack,
                        unfocusedContainerColor = JetBlack,
                        focusedPlaceholderColor = SecondaryText,
                        unfocusedPlaceholderColor = SecondaryText
                    )
                )

                Spacer(modifier = Modifier.height(30.dp))

                // Quick Actions
                Text(
                    text = "Quick Actions",
                    color = CrispOffWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Lost action
                    Card(
                        onClick = onReportLost,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(21.dp),
                        border = BorderStroke(
                            1.dp,
                            LostCoral.copy(alpha = 0.75f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = LostBackground
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(17.dp)
                        ) {
                            Text(
                                text = "LOST",
                                color = LostCoral,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            )

                            Spacer(modifier = Modifier.height(19.dp))

                            Text(
                                text = "Lost Item",
                                color = CrispOffWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Report something you've lost.",
                                color = HomeCardDescription,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(15.dp))

                            Text(
                                text = "REPORT LOST  →",
                                color = LostCoral,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Found action
                    Card(
                        onClick = onReportFound,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(21.dp),
                        border = BorderStroke(
                            1.dp,
                            FoundCoral.copy(alpha = 0.75f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = FoundBackground
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(17.dp)
                        ) {
                            Text(
                                text = "FOUND",
                                color = FoundCoral,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            )

                            Spacer(modifier = Modifier.height(19.dp))

                            Text(
                                text = "Found Item",
                                color = CrispOffWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Help someone reclaim their item.",
                                color = HomeCardDescription,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(15.dp))

                            Text(
                                text = "REPORT FOUND  →",
                                color = FoundCoral,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(23.dp))

                // Claim Requests
                Card(
                    onClick = onClaimRequests,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(19.dp),
                    border = BorderStroke(
                        1.dp,
                        HomeAccentBorder.copy(alpha = 0.55f)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = JetBlack
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(19.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Claim Requests",
                                color = CrispOffWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Review people claiming your found items.",
                                color = HomeCardDescription,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }

                        Text(
                            text = "→",
                            color = WarmAmber,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // My Claims
                Card(
                    onClick = onMyClaims,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(19.dp),
                    border = BorderStroke(
                        1.dp,
                        HomeAccentBorder.copy(alpha = 0.55f)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = JetBlack
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(19.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "My Claims",
                                color = CrispOffWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Track the items you've claimed.",
                                color = HomeCardDescription,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }

                        Text(
                            text = "→",
                            color = WarmAmber,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Recent Listings heading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Listings",
                        color = CrispOffWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "VIEW ALL  →",
                        color = WarmAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.clickable {
                            onBrowseItems()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                // Firestore-backed Recent Listings
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.dp,
                        HomeAccentBorder.copy(alpha = 0.55f)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = JetBlack
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(19.dp)
                    ) {
                        when {
                            listingState.isLoading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 22.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = WarmAmber,
                                        strokeWidth = 3.dp
                                    )
                                }
                            }

                            listingState.error != null &&
                                    listingState.listings.isEmpty() -> {
                                Text(
                                    text = "Couldn't load listings.",
                                    color = CrispOffWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = listingState.error
                                        ?: "Please try again.",
                                    color = HomeCardDescription,
                                    fontSize = 12.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "RETRY  →",
                                    color = WarmAmber,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        listingViewModel.loadListings()
                                    }
                                )
                            }

                            listingState.listings.isEmpty() -> {
                                Text(
                                    text = "Nothing here just yet",
                                    color = CrispOffWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "New lost and found reports will appear here.",
                                    color = HomeCardDescription,
                                    fontSize = 12.sp
                                )
                            }

                            else -> {
                                listingState.listings
                                    .take(3)
                                    .forEachIndexed { index, listing ->
                                        Column(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = listing.itemName,
                                                        color = CrispOffWhite,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )

                                                    Spacer(modifier = Modifier.height(5.dp))

                                                    Text(
                                                        text = "${listing.category} • ${listing.location}",
                                                        color = HomeCardDescription,
                                                        fontSize = 11.sp,
                                                        lineHeight = 16.sp
                                                    )
                                                }

                                                Spacer(modifier = Modifier.size(8.dp))

                                                Text(
                                                    text = if (listing.isResolved) {
                                                        "RESOLVED"
                                                    } else {
                                                        listing.status.uppercase()
                                                    },
                                                    color = if (listing.isResolved) {
                                                        FoundCoral
                                                    } else {
                                                        WarmAmber
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            if (index < listingState.listings.take(3).lastIndex) {
                                                Spacer(modifier = Modifier.height(14.dp))

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.dp)
                                                        .background(
                                                            HomeAccentBorder.copy(alpha = 0.35f)
                                                        )
                                                )

                                                Spacer(modifier = Modifier.height(14.dp))
                                            }
                                        }
                                    }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
