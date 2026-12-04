
package com.findit.ai.domain.model

data class ChatConversation(
    val id: String = "",
    val listingId: String = "",
    val listingName: String = "",
    val listingOwnerId: String = "",
    val listingOwnerName: String = "",
    val otherUserId: String = "",
    val otherUserName: String = "",
    val participantIds: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val listingOwnerUnreadCount: Int = 0,
    val otherUserUnreadCount: Int = 0,
    val isResolved: Boolean = false
)

data class ChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
