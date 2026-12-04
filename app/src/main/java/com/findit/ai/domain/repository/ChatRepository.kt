
package com.findit.ai.domain.repository

import com.findit.ai.domain.model.ChatConversation
import com.findit.ai.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    suspend fun getOrCreateConversation(
        listingId: String,
        listingName: String,
        listingOwnerId: String,
        listingOwnerName: String,
        otherUserId: String,
        otherUserName: String
    ): String

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        message: String,
        imageUrl: String = ""
    )

    suspend fun updateUserChatNames(
        userId: String,
        newName: String
    )

    suspend fun markMessagesAsRead(
        chatId: String,
        userId: String,
        isListingOwner: Boolean
    )

    suspend fun markConversationResolved(
        chatId: String,
        userId: String
    )

    fun observeMessages(
        chatId: String
    ): Flow<List<ChatMessage>>

    fun observeConversations(
        userId: String
    ): Flow<List<ChatConversation>>
}
