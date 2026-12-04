
package com.findit.ai.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.findit.ai.domain.model.ChatConversation
import com.findit.ai.domain.model.ChatMessage
import com.findit.ai.ui.listings.ChatUiState
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DescriptionText
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink
import com.findit.ai.ui.theme.WarmCream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    currentUserId: String,
    currentUserName: String,
    uiState: ChatUiState,
    onBack: () -> Unit,
    onOpenConversation: (ChatConversation) -> Unit,
    onSendMessage: (String, Uri?) -> Unit,
    onMarkConversationResolved: () -> Unit
) {
    val activeConversation = uiState.conversations.find {
        it.id == uiState.activeChatId
    }

    val isResolved = activeConversation?.isResolved == true
    val isListingOwner =
        activeConversation?.listingOwnerId == currentUserId

    var showResolveDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Holds the URL of the image currently being previewed.
    var imageToPreview by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Lavender
                )
            }

            Column {
                Text(
                    text = if (uiState.activeChatId == null) {
                        "Messages"
                    } else {
                        activeConversation?.listingName ?: "Conversation"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmCream,
                    fontWeight = FontWeight.Bold
                )

                if (activeConversation != null) {
                    val otherName =
                        if (currentUserId == activeConversation.listingOwnerId) {
                            activeConversation.otherUserName
                        } else {
                            activeConversation.listingOwnerName
                        }

                    Text(
                        text = if (isResolved) {
                            "Resolved conversation"
                        } else {
                            "Chat with $otherName"
                        },
                        color = if (isResolved) Lavender else SecondaryText,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        text = "Your conversations",
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Lavender
            )
        }

        uiState.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        if (uiState.activeChatId == null) {
            ConversationList(
                conversations = uiState.conversations,
                currentUserId = currentUserId,
                onOpenConversation = onOpenConversation,
                modifier = Modifier.weight(1f)
            )
        } else {
            if (isListingOwner && !isResolved) {
                Button(
                    onClick = {
                        showResolveDialog = true
                    },
                    enabled = !uiState.isResolving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lavender,
                        contentColor = DeepCharcoal,
                        disabledContainerColor = DeepPlum,
                        disabledContentColor = SecondaryText
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (uiState.isResolving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = DeepCharcoal,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Marking as returned...")
                    } else {
                        Text(
                            text = "Mark as Returned",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isResolved) {
                Text(
                    text = "✓ Item returned — this conversation is now resolved.",
                    color = Lavender,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(
                            color = DeepPlum,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                )
            }

            MessageList(
                messages = uiState.messages,
                currentUserId = currentUserId,
                onImageClick = { imageUrl ->
                    imageToPreview = imageUrl
                },
                modifier = Modifier.weight(1f)
            )

            if (isResolved) {
                Text(
                    text = "Messaging is disabled for this resolved conversation.",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp)
                )
            } else {
                MessageInput(
                    isSending = uiState.isSending,
                    onSendMessage = onSendMessage
                )
            }
        }
    }

    // Full-screen image preview.
    imageToPreview?.let { imageUrl ->
        Dialog(
            onDismissRequest = {
                imageToPreview = null
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Full-size chat image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = {
                        imageToPreview = null
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .background(
                            color = DeepPlum,
                            shape = RoundedCornerShape(50.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close image preview",
                        tint = WarmCream
                    )
                }
            }
        }
    }

    if (showResolveDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isResolving) {
                    showResolveDialog = false
                }
            },
            title = {
                Text(
                    text = "Mark Item as Returned?",
                    color = WarmCream
                )
            },
            text = {
                Text(
                    text = "Confirm that the item has been returned to its owner. This will mark the listing and conversation as resolved. You will no longer be able to send messages in this chat.",
                    color = DescriptionText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResolveDialog = false
                        onMarkConversationResolved()
                    },
                    enabled = !uiState.isResolving
                ) {
                    Text(
                        text = "Confirm",
                        color = Lavender,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResolveDialog = false
                    },
                    enabled = !uiState.isResolving
                ) {
                    Text(
                        text = "Cancel",
                        color = SecondaryText
                    )
                }
            },
            containerColor = DeepPlum
        )
    }
}

@Composable
private fun ConversationList(
    conversations: List<ChatConversation>,
    currentUserId: String,
    onOpenConversation: (ChatConversation) -> Unit,
    modifier: Modifier = Modifier
) {
    if (conversations.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No Conversations Yet",
                color = Lavender,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Contact a lister to start chatting.",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = conversations,
            key = { it.id }
        ) { conversation ->

            val otherName =
                if (currentUserId == conversation.listingOwnerId) {
                    conversation.otherUserName
                } else {
                    conversation.listingOwnerName
                }

            val unreadCount =
                if (currentUserId == conversation.listingOwnerId) {
                    conversation.listingOwnerUnreadCount
                } else {
                    conversation.otherUserUnreadCount
                }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenConversation(conversation)
                    },
                colors = CardDefaults.cardColors(
                    containerColor = JetBlack
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = conversation.listingName,
                            color = Lavender,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )

                        if (conversation.isResolved) {
                            Text(
                                text = "Resolved",
                                color = DeepCharcoal,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(
                                        color = Lavender,
                                        shape = RoundedCornerShape(50.dp)
                                    )
                                    .padding(
                                        horizontal = 10.dp,
                                        vertical = 5.dp
                                    )
                            )
                        } else if (unreadCount > 0) {
                            Text(
                                text = "$unreadCount new",
                                color = DeepCharcoal,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(
                                        color = SoftPink,
                                        shape = RoundedCornerShape(50.dp)
                                    )
                                    .padding(
                                        horizontal = 10.dp,
                                        vertical = 5.dp
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "With $otherName",
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = conversation.lastMessage.ifBlank {
                            "Start a conversation"
                        },
                        color = DescriptionText,
                        maxLines = 2,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageList(
    messages: List<ChatMessage>,
    currentUserId: String,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    if (messages.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No Messages Yet",
                color = Lavender,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Say hello and start the conversation!",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        state = listState,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = messages,
            key = { it.id }
        ) { message ->

            val isMine = message.senderId == currentUserId

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isMine) {
                    Arrangement.End
                } else {
                    Arrangement.Start
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .background(
                            color = if (isMine) DeepPlum else JetBlack,
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp
                            )
                        )
                        .padding(14.dp)
                ) {
                    if (!isMine) {
                        Text(
                            text = message.senderName,
                            color = SoftPink,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))
                    }

                    if (message.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = message.imageUrl,
                            contentDescription = "Shared chat image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onImageClick(message.imageUrl)
                                },
                            contentScale = ContentScale.Crop
                        )

                        if (message.text.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            color = WarmCream,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = SimpleDateFormat(
                            "h:mm a",
                            Locale.getDefault()
                        ).format(Date(message.createdAt)),
                        color = SecondaryText,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageInput(
    isSending: Boolean,
    onSendMessage: (String, Uri?) -> Unit
) {
    var message by rememberSaveable {
        mutableStateOf("")
    }

    var selectedImageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    val canSend = (message.isNotBlank() || selectedImageUri != null) &&
            !isSending

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        selectedImageUri?.let { imageUri ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Selected image preview",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = {
                        selectedImageUri = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove selected image",
                        tint = SoftPink
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    imagePicker.launch("image/*")
                },
                enabled = !isSending,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = DeepPlum,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Attach image",
                    tint = Lavender
                )
            }

            OutlinedTextField(
                value = message,
                onValueChange = {
                    if (it.length <= 2000) {
                        message = it
                    }
                },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Type a message...",
                        color = SecondaryText
                    )
                },
                shape = RoundedCornerShape(16.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (canSend) {
                            onSendMessage(
                                message.trim(),
                                selectedImageUri
                            )
                            message = ""
                            selectedImageUri = null
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WarmCream,
                    unfocusedTextColor = WarmCream,
                    focusedBorderColor = Lavender,
                    unfocusedBorderColor = DeepPlum,
                    cursorColor = Lavender,
                    focusedContainerColor = JetBlack,
                    unfocusedContainerColor = JetBlack
                )
            )

            IconButton(
                onClick = {
                    if (canSend) {
                        onSendMessage(
                            message.trim(),
                            selectedImageUri
                        )
                        message = ""
                        selectedImageUri = null
                    }
                },
                enabled = canSend,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (canSend) Lavender else DeepPlum,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = WarmCream
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = DeepCharcoal
                    )
                }
            }
        }
    }
}
