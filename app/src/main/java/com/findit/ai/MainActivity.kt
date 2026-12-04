
package com.findit.ai

import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.MaterialTheme
import com.findit.ai.data.repository.ChatRepositoryImpl
import com.findit.ai.domain.model.Listing
import com.findit.ai.ui.auth.AuthViewModel
import com.findit.ai.ui.auth.AuthViewModelFactory
import com.findit.ai.ui.components.AppBottomBar
import com.findit.ai.ui.listings.ChatViewModel
import com.findit.ai.ui.listings.ChatViewModelFactory
import com.findit.ai.ui.listings.ClaimViewModel
import com.findit.ai.ui.listings.ClaimViewModelFactory
import com.findit.ai.ui.listings.ListingViewModel
import com.findit.ai.ui.listings.ListingViewModelFactory
import com.findit.ai.ui.screens.ChatScreen
import com.findit.ai.ui.screens.ClaimRequestsScreen
import com.findit.ai.ui.screens.EditListingScreen
import com.findit.ai.ui.screens.EmailVerificationScreen
import com.findit.ai.ui.screens.ForgotPasswordScreen
import com.findit.ai.ui.screens.HomeScreen
import com.findit.ai.ui.screens.ListingsScreen
import com.findit.ai.ui.screens.LoginScreen
import com.findit.ai.ui.screens.MyClaimsScreen
import com.findit.ai.ui.screens.ProfileScreen
import com.findit.ai.ui.screens.RegisterScreen
import com.findit.ai.ui.screens.ReportItemScreen
import com.findit.ai.ui.theme.FindItAITheme

import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.findit.ai.data.repository.ClaimRepositoryImpl
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check for debug builds
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
        }

        setContent {
            FindItAITheme {
                FindItApp()
            }
        }
    }
}

@Composable
fun FindItApp() {

    val authViewModel: AuthViewModel =
        viewModel(factory = AuthViewModelFactory())

    val listingViewModel: ListingViewModel =
        viewModel(factory = ListingViewModelFactory())

    val claimViewModel: ClaimViewModel =
        viewModel(factory = ClaimViewModelFactory())

    val chatRepository = remember {
        ChatRepositoryImpl()
    }

    val claimRepository = remember {
        ClaimRepositoryImpl()
    }

    val chatViewModel: ChatViewModel =
        viewModel(
            factory = ChatViewModelFactory(
                chatRepository = chatRepository,
                claimRepository = claimRepository,
                appContext = LocalContext.current.applicationContext
            )
        )

    val chatUiState by chatViewModel.uiState.collectAsState()
    val uiState by authViewModel.uiState.collectAsState()

    val appContext = LocalContext.current.applicationContext

    var currentScreen by remember {
        mutableStateOf("login")
    }

    val listingUiState by listingViewModel.uiState.collectAsState()

    var hasCheckedSession by remember {
        mutableStateOf(false)
    }

    var reportStatus by remember {
        mutableStateOf("Lost")
    }

    var reportReturnScreen by remember {
        mutableStateOf("listings")
    }

    var editingListing by remember {
        mutableStateOf<Listing?>(null)
    }

    var isClaimItemOpen by remember {
        mutableStateOf(false)
    }

    var messagesReturnScreen by remember {
        mutableStateOf("home")
    }

    // Handle existing login session
    LaunchedEffect(
        uiState.isLoading,
        uiState.currentUser?.uid,
        uiState.isEmailVerified
    ) {
        if (!hasCheckedSession && !uiState.isLoading) {

            if (uiState.currentUser != null) {
                currentScreen = if (uiState.isEmailVerified) {
                    "home"
                } else {
                    "verification"
                }
            }

            hasCheckedSession = true
        }
    }

    // Navigate to Home after successful verified login
    LaunchedEffect(
        uiState.isAuthenticated,
        uiState.isEmailVerified
    ) {
        if (uiState.isAuthenticated && uiState.isEmailVerified) {
            currentScreen = "home"
        }
    }

    // Show loading while checking the session
    if (!hasCheckedSession) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }
        return
    }

    // Load conversations for the signed-in user
    LaunchedEffect(uiState.currentUser?.uid) {
        val userId = uiState.currentUser?.uid

        if (!userId.isNullOrBlank()) {
            chatViewModel.loadConversations(userId)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {

            when (currentScreen) {

                "login" -> LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        authViewModel.clearMessages()
                        currentScreen = "register"
                    },
                    onForgotPassword = {
                        authViewModel.clearMessages()
                        currentScreen = "forgot_password"
                    }
                )

                "register" -> RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        authViewModel.clearMessages()
                        currentScreen = "login"
                    },
                    onRegistrationSuccess = {
                        currentScreen = "verification"
                    }
                )

                "verification" -> EmailVerificationScreen(
                    viewModel = authViewModel,
                    onVerificationSuccess = {
                        currentScreen = "home"
                    }
                )

                "forgot_password" -> ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBackToLogin = {
                        authViewModel.clearMessages()
                        currentScreen = "login"
                    }
                )

                "home" -> HomeScreen(
                    viewModel = authViewModel,
                    listingViewModel = listingViewModel,
                    onSignOut = {
                        currentScreen = "login"
                    },
                    onBrowseItems = {
                        currentScreen = "listings"
                    },
                    onReportLost = {
                        reportStatus = "Lost"
                        reportReturnScreen = "home"
                        currentScreen = "report_item"
                    },
                    onReportFound = {
                        reportStatus = "Found"
                        reportReturnScreen = "home"
                        currentScreen = "report_item"
                    },
                    onClaimRequests = {
                        currentScreen = "claim_requests"
                    },
                    onMyClaims = {
                        currentScreen = "my_claims"
                    },
                    onMessages = {
                        messagesReturnScreen = "home"
                        chatViewModel.closeConversation()
                        currentScreen = "messages"
                    }
                )

                "listings" -> ListingsScreen(
                    userName = uiState.currentUser?.name
                        ?.takeIf { it.isNotBlank() } ?: "User",
                    currentUserId = uiState.currentUser?.uid ?: "",
                    claimantName = uiState.currentUser?.name
                        ?.takeIf { it.isNotBlank() } ?: "User",
                    claimViewModel = claimViewModel,
                    onBack = {
                        currentScreen = "home"
                    },
                    onAddItem = {
                        reportStatus = "Lost"
                        reportReturnScreen = "listings"
                        currentScreen = "report_item"
                    },
                    onMyClaims = {
                        currentScreen = "my_claims"
                    },
                    onClaimRequests = {
                        currentScreen = "claim_requests"
                    },
                    onSignOut = {
                        authViewModel.logout()
                        currentScreen = "login"
                    },
                    listingViewModel = listingViewModel,
                    onClaimItemVisibilityChanged = { isOpen ->
                        isClaimItemOpen = isOpen
                    },
                    onContactLister = { listing ->

                        messagesReturnScreen = "listings"

                        chatViewModel.openConversation(
                            listingId = listing.id,
                            listingName = listing.itemName,
                            listingOwnerId = listing.reportedBy,
                            listingOwnerName = listing.reporterName
                                .ifBlank { "User" },
                            otherUserId = uiState.currentUser?.uid ?: "",
                            otherUserName = uiState.currentUser?.name
                                ?.takeIf { it.isNotBlank() } ?: "User",
                            currentUserId = uiState.currentUser?.uid.orEmpty()
                        )

                        currentScreen = "messages"
                    },
                    onEditListing = { listing ->
                        editingListing = listing
                        currentScreen = "edit_listing"
                    }
                )

                "claim_requests" -> ClaimRequestsScreen(
                    ownerId = uiState.currentUser?.uid ?: "",
                    viewModel = claimViewModel,
                    userName = uiState.currentUser?.name
                        ?.takeIf { it.isNotBlank() } ?: "User",
                    onBack = {
                        currentScreen = "home"
                    },
                    onHome = {
                        currentScreen = "home"
                    },
                    onMyClaims = {
                        currentScreen = "my_claims"
                    },
                    onClaimRequests = {
                        currentScreen = "claim_requests"
                    },
                    onReportItem = {
                        reportStatus = "Lost"
                        reportReturnScreen = "claim_requests"
                        currentScreen = "report_item"
                    },
                    onContactClaimant = { claim ->

                        messagesReturnScreen = "claim_requests"

                        chatViewModel.openConversation(
                            listingId = claim.listingId,
                            listingName = claim.listingName,
                            listingOwnerId = claim.listingOwnerId,
                            listingOwnerName = claim.listingOwnerName
                                .ifBlank { uiState.currentUser?.name ?: "User" },
                            otherUserId = claim.claimantId,
                            otherUserName = claim.claimantName
                                .ifBlank { "User" },
                            currentUserId = uiState.currentUser?.uid.orEmpty()
                        )

                        currentScreen = "messages"
                    },
                    onSignOut = {
                        authViewModel.logout()
                        currentScreen = "login"
                    }
                )

                "my_claims" -> MyClaimsScreen(
                    userId = uiState.currentUser?.uid ?: "",
                    viewModel = claimViewModel,
                    listingViewModel = listingViewModel,
                    userName = uiState.currentUser?.name
                        ?.takeIf { it.isNotBlank() } ?: "User",
                    onBack = {
                        currentScreen = "home"
                    },
                    onHome = {
                        currentScreen = "home"
                    },
                    onMyClaims = {
                        currentScreen = "my_claims"
                    },
                    onClaimRequests = {
                        currentScreen = "claim_requests"
                    },
                    onReportItem = {
                        reportStatus = "Lost"
                        reportReturnScreen = "my_claims"
                        currentScreen = "report_item"
                    },
                    onContactOwner = { claim ->
                        messagesReturnScreen = "my_claims"

                        val currentUserId = uiState.currentUser?.uid.orEmpty()

                        chatViewModel.openConversation(
                            listingId = claim.listingId,
                            listingName = claim.listingName,
                            listingOwnerId = claim.listingOwnerId,
                            listingOwnerName = claim.listingOwnerName.ifBlank { "User" },
                            otherUserId = currentUserId,
                            otherUserName = uiState.currentUser?.name
                                ?.takeIf { it.isNotBlank() } ?: "User",
                            currentUserId = currentUserId
                        )

                        currentScreen = "messages"
                    },
                    onSignOut = {
                        authViewModel.logout()
                        currentScreen = "login"
                    }
                )

                "profile" -> ProfileScreen(
                    userName = uiState.currentUser?.name
                        ?.takeIf { it.isNotBlank() } ?: "User",
                    userEmail = uiState.currentUser?.email ?: "",
                    isEmailVerified = uiState.isEmailVerified,
                    onMyClaims = {
                        currentScreen = "my_claims"
                    },
                    onClaimRequests = {
                        currentScreen = "claim_requests"
                    },
                    onReportItem = {
                        reportStatus = "Lost"
                        reportReturnScreen = "profile"
                        currentScreen = "report_item"
                    },
                    onUpdateName = { newName ->
                        authViewModel.updateName(newName)
                    },
                    onSignOut = {
                        authViewModel.logout()
                        currentScreen = "login"
                    },
                    onBack = {
                        currentScreen = "home"
                    }
                )


                "messages" -> ChatScreen(
                    currentUserId = uiState.currentUser?.uid ?: "",
                    currentUserName = uiState.currentUser?.name?.takeIf { it.isNotBlank() } ?: "User",
                    uiState = chatUiState,
                    onBack = {
                        if (chatUiState.activeChatId != null) {
                            chatViewModel.closeConversation()
                        } else {
                            if (messagesReturnScreen == "claim_requests") {
                                val ownerId = uiState.currentUser?.uid.orEmpty()

                                if (ownerId.isNotBlank()) {
                                    claimViewModel.loadClaimsForOwner(ownerId)
                                }
                            }

                            if (messagesReturnScreen == "my_claims") {
                                val userId = uiState.currentUser?.uid.orEmpty()

                                if (userId.isNotBlank()) {
                                    claimViewModel.loadClaimsByUser(userId)
                                    listingViewModel.loadListings()
                                }
                            }

                            currentScreen = messagesReturnScreen
                        }
                    },
                    onOpenConversation = { conversation ->
                        chatViewModel.openConversation(
                            listingId = conversation.listingId,
                            listingName = conversation.listingName,
                            listingOwnerId = conversation.listingOwnerId,
                            listingOwnerName = conversation.listingOwnerName,
                            otherUserId = conversation.otherUserId,
                            otherUserName = conversation.otherUserName,
                            currentUserId = uiState.currentUser?.uid.orEmpty()
                        )
                    },
                    onSendMessage = { message, imageUri ->
                        val currentUser = uiState.currentUser
                        if (currentUser != null) {
                            chatViewModel.sendMessage(
                                senderId = currentUser.uid,
                                senderName = currentUser.name,
                                message = message,
                                imageUri = imageUri
                            )
                        }
                    },
                    onMarkConversationResolved = {
                        val currentUserId = uiState.currentUser?.uid
                        if (!currentUserId.isNullOrBlank()) {
                            chatViewModel.markConversationResolved(currentUserId)
                        }
                    }
                )


                "edit_listing" -> {
                    val listingToEdit = editingListing

                    if (listingToEdit == null) {
                        currentScreen = "listings"
                    } else {
                        EditListingScreen(
                            listing = listingToEdit,
                            userName = uiState.currentUser?.name
                                ?.takeIf { it.isNotBlank() } ?: "User",
                            onBack = {
                                currentScreen = "listings"
                            },
                            onHome = {
                                currentScreen = "home"
                            },
                            onMyClaims = {
                                currentScreen = "my_claims"
                            },
                            onClaimRequests = {
                                currentScreen = "claim_requests"
                            },
                            onReportItem = {
                                reportStatus = "Lost"
                                reportReturnScreen = "edit_listing"
                                currentScreen = "report_item"
                            },
                            onSignOut = {
                                authViewModel.logout()
                                editingListing = null
                                currentScreen = "login"
                            },
                            onSave = { updatedListing, imageUri, removeImage ->
                                val currentUserId = uiState.currentUser?.uid

                                if (!currentUserId.isNullOrBlank()) {
                                    listingViewModel.updateListingWithImage(
                                        context = appContext,
                                        listing = updatedListing,
                                        userId = currentUserId,
                                        imageUri = imageUri,
                                        removeImage = removeImage,
                                        onSuccess = {
                                            editingListing = null
                                            listingViewModel.loadListings()
                                            currentScreen = "listings"
                                        }
                                    )
                                }
                            },
                            isSaving = listingUiState.isUpdatingListing,
                            saveError = listingUiState.updateError
                        )
                    }
                }

                "report_item" -> ReportItemScreen(
                    initialStatus = reportStatus,
                    userName = uiState.currentUser?.name
                        ?.takeIf { it.isNotBlank() } ?: "User",
                    onBack = {
                        currentScreen = reportReturnScreen
                    },
                    onSubmit = { draft ->
                        val currentUser = uiState.currentUser

                        if (currentUser != null) {
                            listingViewModel.submitListingWithImage(
                                context = appContext,
                                listing = Listing(
                                    itemName = draft.itemName,
                                    status = draft.status,
                                    category = draft.category,
                                    location = draft.location,
                                    description = draft.description,
                                    reportedBy = currentUser.uid,
                                    reporterName = currentUser.name
                                ),
                                imageUri = draft.imageUri?.let {
                                    Uri.parse(it)
                                },
                                onSuccess = {
                                    currentScreen = "listings"
                                }
                            )
                        }
                    },
                    onHome = {
                        currentScreen = "home"
                    },
                    onMyClaims = {
                        currentScreen = "my_claims"
                    },
                    onClaimRequests = {
                        currentScreen = "claim_requests"
                    },
                    onReportItem = {},
                    onSignOut = {
                        authViewModel.logout()
                        currentScreen = "login"
                    },
                    isSubmitting = listingUiState.isSubmitting,
                    submissionError = listingUiState.error
                )
            }
        }

        // Bottom navigation on main screens
        if (
            currentScreen == "home" ||
            (currentScreen == "listings" && !isClaimItemOpen) ||
            currentScreen == "my_claims" ||
            (currentScreen == "messages" && chatUiState.activeChatId == null) ||
            currentScreen == "profile"
        ) {
            AppBottomBar(
                currentScreen = currentScreen,
                onHome = {
                    currentScreen = "home"
                },
                onBrowse = {
                    currentScreen = "listings"
                },
                onMyClaims = {
                    currentScreen = "my_claims"
                },
                onMessages = {
                    messagesReturnScreen = "home"
                    chatViewModel.closeConversation()
                    currentScreen = "messages"
                },
                onProfile = {
                    currentScreen = "profile"
                }
            )
        }
    }
}
