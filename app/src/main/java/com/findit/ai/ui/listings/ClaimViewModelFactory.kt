
package com.findit.ai.ui.listings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.findit.ai.data.repository.ClaimRepositoryImpl
import com.findit.ai.domain.repository.ClaimRepository

class ClaimViewModelFactory(
    private val repository: ClaimRepository = ClaimRepositoryImpl()
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(ClaimViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClaimViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
