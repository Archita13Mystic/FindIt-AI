
package com.findit.ai.ui.listings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.findit.ai.data.remote.CloudinaryImageService
import com.findit.ai.domain.model.ChatConversation
import com.findit.ai.domain.model.ChatMessage
import com.findit.ai.domain.repository.ChatRepository
import com.findit.ai.domain.repository.ClaimRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

data class ChatUiState(
    val conversations: List<ChatConversation> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val activeChatId: String? = null,
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val isResolving: Boolean = false,
    val error: String? = null
)

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val claimRepository: ClaimRepository,
    private val appContext: Context
) : ViewModel() {

    private val imageService = CloudinaryImageService()

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var currentConversationsUserId: String = ""
    private var messagesObservationJob: Job? = null
    private var conversationsObservationJob: Job? = null

    fun loadConversations(userId: String) {
        currentConversationsUserId = userId
        conversationsObservationJob?.cancel()

        conversationsObservationJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                chatRepository.observeConversations(userId).collect { chats ->
                    _uiState.value = _uiState.value.copy(
                        conversations = chats,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unable to load conversations."
                )
            }
        }
    }

    fun openConversation(
        listingId: String,
        listingName: String,
        listingOwnerId: String,
        listingOwnerName: String,
        otherUserId: String,
        otherUserName: String,
        currentUserId: String = ""
    ) {
        viewModelScope.launch {
            messagesObservationJob?.cancel()

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                messages = emptyList()
            )

            try {
                val chatId = chatRepository.getOrCreateConversation(
                    listingId = listingId,
                    listingName = listingName,
                    listingOwnerId = listingOwnerId,
                    listingOwnerName = listingOwnerName,
                    otherUserId = otherUserId,
                    otherUserName = otherUserName
                )

                if (currentUserId.isNotBlank()) {
                    chatRepository.markMessagesAsRead(
                        chatId = chatId,
                        userId = currentUserId,
                        isListingOwner = currentUserId == listingOwnerId
                    )
                }

                _uiState.value = _uiState.value.copy(
                    activeChatId = chatId,
                    isLoading = false
                )

                observeMessages(
                    chatId = chatId,
                    currentUserId = currentUserId,
                    listingOwnerId = listingOwnerId
                )

            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unable to open conversation."
                )
            }
        }
    }

    private fun observeMessages(
        chatId: String,
        currentUserId: String,
        listingOwnerId: String
    ) {
        messagesObservationJob?.cancel()

        messagesObservationJob = viewModelScope.launch {
            var isFirstSnapshot = true
            var previousMessageIds = emptySet<String>()

            try {
                chatRepository.observeMessages(chatId).collect { messages ->

                    if (!isFirstSnapshot && currentUserId.isNotBlank()) {
                        val newIncomingMessages = messages.filter { message ->
                            message.id !in previousMessageIds &&
                                    message.senderId != currentUserId
                        }

                        if (newIncomingMessages.isNotEmpty()) {
                            try {
                                chatRepository.markMessagesAsRead(
                                    chatId = chatId,
                                    userId = currentUserId,
                                    isListingOwner = currentUserId == listingOwnerId
                                )
                            } catch (e: Exception) {
                                if (e is CancellationException) throw e
                                _uiState.value = _uiState.value.copy(
                                    error = e.message
                                        ?: "Unable to update read status."
                                )
                            }
                        }
                    }

                    previousMessageIds = messages.map { it.id }.toSet()
                    isFirstSnapshot = false

                    _uiState.value = _uiState.value.copy(
                        messages = messages
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Unable to load messages."
                )
            }
        }
    }

    fun sendMessage(
        senderId: String,
        senderName: String,
        message: String,
        imageUri: Uri? = null
    ) {
        val chatId = _uiState.value.activeChatId ?: return

        val activeConversation = _uiState.value.conversations
            .firstOrNull { it.id == chatId }

        if (activeConversation?.isResolved == true) {
            _uiState.value = _uiState.value.copy(
                error = "This conversation has been resolved and is read-only."
            )
            return
        }

        if (message.isBlank() && imageUri == null) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSending = true,
                error = null
            )

            try {
                val imageUrl = imageUri?.let { uri ->
                    imageService.uploadImage(
                        context = appContext,
                        imageUri = uri
                    )
                } ?: ""

                if (imageUri != null && imageUrl.isBlank()) {
                    throw Exception("Image uploaded without a valid URL.")
                }

                chatRepository.sendMessage(
                    chatId = chatId,
                    senderId = senderId,
                    senderName = senderName,
                    message = message,
                    imageUrl = imageUrl
                )

                _uiState.value = _uiState.value.copy(
                    isSending = false
                )

            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.value = _uiState.value.copy(
                    isSending = false,
                    error = e.message ?: "Unable to send message."
                )
            }
        }
    }


    fun markConversationResolved(userId: String) {
        val chatId = _uiState.value.activeChatId ?: return

        if (_uiState.value.isResolving) return

        val activeConversation = _uiState.value.conversations
            .firstOrNull { it.id == chatId }

        if (activeConversation == null) {
            _uiState.value = _uiState.value.copy(
                error = "Unable to find the active conversation."
            )
            return
        }

        if (activeConversation.listingOwnerId != userId) {
            _uiState.value = _uiState.value.copy(
                error = "Only the listing owner can mark this item as returned."
            )
            return
        }

        if (activeConversation.isResolved) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isResolving = true,
                error = null
            )

            try {
                val claimantId = activeConversation.participantIds
                    .firstOrNull { it != userId }

                if (claimantId.isNullOrBlank()) {
                    throw IllegalStateException(
                        "Unable to identify the claimant in this conversation."
                    )
                }

                val claims = claimRepository.getClaimsForListing(
                    activeConversation.listingId
                )

                val matchingClaim = claims.firstOrNull {
                    it.status == "Approved" &&
                            it.claimantId == claimantId
                }

                if (matchingClaim == null) {
                    throw IllegalStateException(
                        "No approved claim was found for this conversation."
                    )
                }

                claimRepository.completeClaimAndResolveListing(
                    claimId = matchingClaim.id,
                    listingId = activeConversation.listingId
                )

                _uiState.value = _uiState.value.copy(
                    conversations = _uiState.value.conversations.map { conversation ->
                        if (conversation.listingId == activeConversation.listingId) {
                            conversation.copy(isResolved = true)
                        } else {
                            conversation
                        }
                    },
                    isResolving = false,
                    error = null
                )

            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.value = _uiState.value.copy(
                    isResolving = false,
                    error = e.message
                        ?: "Unable to mark item as returned."
                )
            }
        }
    }


    fun closeConversation() {
        messagesObservationJob?.cancel()
        messagesObservationJob = null

        _uiState.value = _uiState.value.copy(
            activeChatId = null,
            messages = emptyList(),
            isResolving = false,
            error = null
        )

        if (currentConversationsUserId.isNotBlank()) {
            loadConversations(currentConversationsUserId)
        }
    }
}
