
package com.findit.ai.data.repository

import com.findit.ai.domain.model.ChatConversation
import com.findit.ai.domain.model.ChatMessage
import com.findit.ai.domain.repository.ChatRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import kotlinx.coroutines.launch

class ChatRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ChatRepository {

    private val chatsCollection = firestore.collection("chats")
    private val listingsCollection = firestore.collection("listings")

    private fun createChatId(
        listingId: String,
        user1: String,
        user2: String
    ): String {
        val participants = listOf(user1, user2).sorted()
        val rawId = "$listingId-${participants[0]}-${participants[1]}"

        return MessageDigest.getInstance("SHA-256")
            .digest(rawId.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    override suspend fun getOrCreateConversation(
        listingId: String,
        listingName: String,
        listingOwnerId: String,
        listingOwnerName: String,
        otherUserId: String,
        otherUserName: String
    ): String {
        require(listingOwnerId != otherUserId) {
            "You cannot start a conversation with yourself."
        }

        val chatId = createChatId(
            listingId,
            listingOwnerId,
            otherUserId
        )

        val chatRef = chatsCollection.document(chatId)
        val existingChat = chatRef.get().await()

        if (!existingChat.exists()) {
            val conversation = ChatConversation(
                id = chatId,
                listingId = listingId,
                listingName = listingName,
                listingOwnerId = listingOwnerId,
                listingOwnerName = listingOwnerName,
                otherUserId = otherUserId,
                otherUserName = otherUserName,
                participantIds = listOf(
                    listingOwnerId,
                    otherUserId
                ),
                lastMessage = "",
                lastMessageSenderId = "",
                lastMessageAt = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis(),
                listingOwnerUnreadCount = 0,
                otherUserUnreadCount = 0
            )

            chatRef.set(conversation).await()
        }

        return chatId
    }

    override suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        message: String,
        imageUrl: String
    ) {
        val trimmedMessage = message.trim()
        val trimmedImageUrl = imageUrl.trim()

        require(
            trimmedMessage.isNotBlank() || trimmedImageUrl.isNotBlank()
        ) {
            "Message must contain text or an image."
        }

        require(trimmedMessage.length <= 2000) {
            "Message cannot exceed 2000 characters."
        }

        val chatRef = chatsCollection.document(chatId)
        val chatSnapshot = chatRef.get().await()

        require(chatSnapshot.exists()) {
            "Conversation does not exist."
        }

        require(chatSnapshot.getBoolean("isResolved") != true) {
            "This conversation has been resolved and is read-only."
        }

        val listingOwnerId =
            chatSnapshot.getString("listingOwnerId") ?: ""

        val otherUserId =
            chatSnapshot.getString("otherUserId") ?: ""

        val participants =
            chatSnapshot.get("participantIds") as? List<*>
                ?: emptyList<Any>()

        require(senderId in participants) {
            "You are not a participant in this conversation."
        }

        val unreadField = when (senderId) {
            listingOwnerId -> "otherUserUnreadCount"
            otherUserId -> "listingOwnerUnreadCount"
            else -> throw IllegalArgumentException(
                "Sender is not a valid conversation participant."
            )
        }

        val timestamp = System.currentTimeMillis()

        val messageRef = chatRef
            .collection("messages")
            .document()

        val chatMessage = ChatMessage(
            id = messageRef.id,
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            text = trimmedMessage,
            imageUrl = trimmedImageUrl,
            createdAt = timestamp
        )

        val conversationPreview = trimmedMessage.ifBlank {
            "📷 Photo"
        }

        val batch = firestore.batch()

        batch.set(messageRef, chatMessage)

        batch.update(
            chatRef,
            mapOf(
                "lastMessage" to conversationPreview,
                "lastMessageSenderId" to senderId,
                "lastMessageAt" to timestamp,
                unreadField to FieldValue.increment(1)
            )
        )

        batch.commit().await()
    }

    override suspend fun updateUserChatNames(
        userId: String,
        newName: String
    ) {
        val cleanName = newName.trim()

        if (cleanName.isBlank()) {
            throw IllegalArgumentException("Name cannot be empty.")
        }

        // Find all conversations involving this user.
        val conversations = chatsCollection
            .whereArrayContains("participantIds", userId)
            .get()
            .await()

        for (conversation in conversations.documents) {

            // Update only this user's name in the conversation.
            val listingOwnerId =
                conversation.getString("listingOwnerId")

            val otherUserId =
                conversation.getString("otherUserId")

            val conversationBatch = firestore.batch()

            if (listingOwnerId == userId) {
                conversationBatch.update(
                    conversation.reference,
                    "listingOwnerName",
                    cleanName
                )
            } else if (otherUserId == userId) {
                conversationBatch.update(
                    conversation.reference,
                    "otherUserName",
                    cleanName
                )
            }

            conversationBatch.commit().await()

            // Find messages sent by this user in this conversation.
            val messages = conversation.reference
                .collection("messages")
                .whereEqualTo("senderId", userId)
                .get()
                .await()

            // Update messages in batches below Firestore's 500-write limit.
            messages.documents.chunked(450).forEach { messageDocuments ->

                val messageBatch = firestore.batch()

                messageDocuments.forEach { message ->
                    messageBatch.update(
                        message.reference,
                        "senderName",
                        cleanName
                    )
                }

                messageBatch.commit().await()
            }
        }
    }


    override suspend fun markMessagesAsRead(
        chatId: String,
        userId: String,
        isListingOwner: Boolean
    ) {
        val chatRef = chatsCollection.document(chatId)
        val chatSnapshot = chatRef.get().await()

        require(chatSnapshot.exists()) {
            "Conversation does not exist."
        }

        val listingOwnerId =
            chatSnapshot.getString("listingOwnerId") ?: ""

        val otherUserId =
            chatSnapshot.getString("otherUserId") ?: ""

        require(
            if (isListingOwner) {
                userId == listingOwnerId
            } else {
                userId == otherUserId
            }
        ) {
            "You are not authorized to mark these messages as read."
        }

        val unreadField = if (isListingOwner) {
            "listingOwnerUnreadCount"
        } else {
            "otherUserUnreadCount"
        }

        chatRef.update(unreadField, 0).await()
    }

    override suspend fun markConversationResolved(
        chatId: String,
        userId: String
    ) {
        val chatRef = chatsCollection.document(chatId)

        firestore.runTransaction { transaction ->

            val chatSnapshot = transaction.get(chatRef)

            require(chatSnapshot.exists()) {
                "Conversation does not exist."
            }

            val listingOwnerId =
                chatSnapshot.getString("listingOwnerId") ?: ""

            val listingId =
                chatSnapshot.getString("listingId") ?: ""

            require(userId == listingOwnerId) {
                "Only the listing owner can resolve this conversation."
            }

            require(chatSnapshot.getBoolean("isResolved") != true) {
                "This conversation is already resolved."
            }

            require(listingId.isNotBlank()) {
                "Listing reference is missing."
            }

            val listingRef = listingsCollection.document(listingId)
            val listingSnapshot = transaction.get(listingRef)

            require(listingSnapshot.exists()) {
                "Listing does not exist."
            }

            require(
                listingSnapshot.getString("reportedBy") == userId
            ) {
                "You are not authorized to resolve this listing."
            }

            require(
                listingSnapshot.getBoolean("isResolved") != true
            ) {
                "This listing is already resolved."
            }

            transaction.update(listingRef, "isResolved", true)
            transaction.update(chatRef, "isResolved", true)

            null
        }.await()
    }

    override fun observeMessages(
        chatId: String
    ): Flow<List<ChatMessage>> = callbackFlow {

        val listener = chatsCollection
            .document(chatId)
            .collection("messages")
            .orderBy("createdAt")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val messages = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(ChatMessage::class.java)
                        ?.copy(id = document.id)
                } ?: emptyList()

                trySend(messages)
            }

        awaitClose {
            listener.remove()
        }
    }


    override fun observeConversations(
        userId: String
    ): Flow<List<ChatConversation>> = callbackFlow {

        val listener = chatsCollection
            .whereArrayContains("participantIds", userId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val documents = snapshot?.documents ?: emptyList()

                launch {
                    val conversations = documents.mapNotNull { document ->
                        document.toObject(ChatConversation::class.java)
                            ?.copy(id = document.id)
                    }

                    try {
                        // Find listings that are resolved but whose chats
                        // may still have the old isResolved value.
                        val unresolvedListingIds = conversations
                            .filterNot { it.isResolved }
                            .map { it.listingId }
                            .filter { it.isNotBlank() }
                            .distinct()

                        val resolvedListingIds = unresolvedListingIds
                            .filter { listingId ->
                                listingsCollection
                                    .document(listingId)
                                    .get()
                                    .await()
                                    .getBoolean("isResolved") == true
                            }
                            .toSet()

                        val syncedConversations = conversations
                            .map { conversation ->
                                conversation.copy(
                                    isResolved = conversation.isResolved ||
                                            conversation.listingId in resolvedListingIds
                                )
                            }
                            .sortedByDescending { it.lastMessageAt }

                        trySend(syncedConversations)

                    } catch (e: Exception) {
                        // Keep conversations visible if a listing lookup fails.
                        trySend(
                            conversations.sortedByDescending {
                                it.lastMessageAt
                            }
                        )
                    }
                }
            }

        awaitClose {
            listener.remove()
        }
    }
}
