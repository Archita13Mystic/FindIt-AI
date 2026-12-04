
package com.findit.ai.ui.listings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.findit.ai.domain.model.Claim
import com.findit.ai.domain.repository.ClaimRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClaimUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val claims: List<Claim> = emptyList(),
    val message: String? = null,
    val error: String? = null
)

class ClaimViewModel(
    private val repository: ClaimRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimUiState())
    val uiState: StateFlow<ClaimUiState> = _uiState.asStateFlow()

    fun submitClaim(
        claim: Claim,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                error = null,
                message = null
            )

            try {
                repository.createClaim(claim)

                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    message = "Your claim has been submitted successfully!"
                )

                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = e.message ?: "Unable to submit your claim."
                )
            }
        }
    }

    fun loadClaimsForListing(listingId: String) {
        loadClaims {
            repository.getClaimsForListing(listingId)
        }
    }

    fun loadClaimsForOwner(ownerId: String) {
        loadClaims {
            repository.getClaimsForOwner(ownerId)
        }
    }

    fun loadClaimsByUser(userId: String) {
        loadClaims {
            repository.getClaimsByUser(userId)
        }
    }

    private fun loadClaims(
        fetch: suspend () -> List<Claim>
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val claims = fetch()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    claims = claims
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unable to load claims."
                )
            }
        }
    }

    fun updateClaimStatus(
        claimId: String,
        status: String
    ) {
        if (status !in listOf("Approved", "Rejected", "Completed")) {
            _uiState.value = _uiState.value.copy(
                error = "Invalid claim status."
            )
            return
        }

        viewModelScope.launch {
            try {
                repository.updateClaimStatus(claimId, status)

                _uiState.value = _uiState.value.copy(
                    claims = _uiState.value.claims.map { claim ->
                        if (claim.id == claimId) {
                            claim.copy(
                                status = status,
                                updatedAt = System.currentTimeMillis()
                            )
                        } else {
                            claim
                        }
                    },
                    message = "Claim status updated successfully.",
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Unable to update claim status."
                )
            }
        }
    }

    fun completeClaimAndResolveListing(
        claimId: String,
        listingId: String
    ) {
        viewModelScope.launch {
            try {
                repository.completeClaimAndResolveListing(
                    claimId = claimId,
                    listingId = listingId
                )

                _uiState.value = _uiState.value.copy(
                    claims = _uiState.value.claims.map { claim ->
                        if (claim.id == claimId) {
                            claim.copy(
                                status = "Completed",
                                updatedAt = System.currentTimeMillis()
                            )
                        } else {
                            claim
                        }
                    },
                    message = "Claim completed and listing resolved.",
                    error = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message
                        ?: "Unable to complete the claim."
                )
            }
        }
    }

}
