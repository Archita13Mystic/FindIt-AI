
package com.findit.ai.ui.listings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.findit.ai.domain.repository.ChatRepository
import com.findit.ai.domain.repository.ClaimRepository

class ChatViewModelFactory(
    private val chatRepository: ChatRepository,
    private val claimRepository: ClaimRepository,
    private val appContext: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(
                chatRepository = chatRepository,
                claimRepository = claimRepository,
                appContext = appContext.applicationContext
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
