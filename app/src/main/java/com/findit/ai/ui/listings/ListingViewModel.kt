
package com.findit.ai.ui.listings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.findit.ai.ai.GeminiItemMatch
import com.findit.ai.ai.GeminiMatchingService
import com.findit.ai.data.remote.CloudinaryImageService
import com.findit.ai.domain.model.Listing
import com.findit.ai.domain.repository.ListingRepository
import com.google.firebase.FirebaseNetworkException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class ListingUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val listings: List<Listing> = emptyList(),
    val searchQuery: String = "",
    val message: String? = null,
    val error: String? = null,
    val isMatching: Boolean = false,
    val matchResults: String? = null,
    val matchError: String? = null,
    val matchSuggestions: List<GeminiItemMatch> = emptyList(),
    val isDeletingListing: Boolean = false,
    val deleteError: String? = null,
    val isUpdatingListing: Boolean = false,
    val updateError: String? = null
)

class ListingViewModel(
    private val repository: ListingRepository
) : ViewModel() {

    private val geminiMatchingService = GeminiMatchingService()
    private val cloudinaryImageService = CloudinaryImageService()

    private val _uiState = MutableStateFlow(ListingUiState())
    val uiState: StateFlow<ListingUiState> = _uiState.asStateFlow()

    private fun getReadableError(
        exception: Exception,
        fallback: String
    ): String {

        val causes = mutableListOf<Throwable>()
        var current: Throwable? = exception

        while (current != null) {
            causes.add(current)
            current = current.cause
        }

        // Detect common network-related exceptions.
        val isNetworkError = causes.any {
            it is FirebaseNetworkException ||
                    it is UnknownHostException ||
                    it is SocketTimeoutException ||
                    it is ConnectException ||
                    it is NoRouteToHostException ||
                    it is SocketException
        }

        if (isNetworkError) {
            return if (causes.any { it is SocketTimeoutException }) {
                "Upload timed out. Please check your internet connection and try again."
            } else {
                "No internet connection. Please check your network and try again."
            }
        }

        // Check exception messages for network-related errors.
        val errorText = causes
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()

        val networkKeywords = listOf(
            "unable to resolve host",
            "failed to connect",
            "connection refused",
            "connection reset",
            "network is unreachable",
            "no route to host",
            "timed out",
            "timeout",
            "no internet",
            "network error",
            "connection error"
        )

        if (networkKeywords.any { errorText.contains(it) }) {
            return if (
                errorText.contains("timed out") ||
                errorText.contains("timeout")
            ) {
                "Upload timed out. Please check your internet connection and try again."
            } else {
                "No internet connection. Please check your network and try again."
            }
        }

        // Preserve useful Cloudinary or server error messages.
        return exception.message
            ?.takeIf { it.isNotBlank() }
            ?: fallback
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun submitListing(listing: Listing, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                error = null,
                message = null
            )

            try {
                repository.createListing(listing)

                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    message = "Your item has been reported successfully!"
                )
                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = getReadableError(
                        e,
                        "Unable to submit your report. Please try again."
                    )
                )
            }
        }
    }

    fun submitListingWithImage(
        context: Context,
        listing: Listing,
        imageUri: Uri?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                error = null,
                message = null
            )

            try {
                val imageUrl = if (imageUri != null) {
                    cloudinaryImageService.uploadImage(
                        context.applicationContext,
                        imageUri
                    )
                } else {
                    ""
                }

                repository.createListing(listing.copy(imageUrl = imageUrl))

                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    message = "Your item has been reported successfully!"
                )
                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e(
                    "FindItAI",
                    "Report submission failed",
                    e
                )

                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = getReadableError(
                        e,
                        "Unable to upload the image or submit your report. Please try again."
                    )
                )
            }
        }
    }

    fun updateListingWithImage(
        context: Context,
        listing: Listing,
        userId: String,
        imageUri: Uri?,
        removeImage: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isUpdatingListing = true,
                updateError = null,
                message = null
            )

            try {
                val updatedImageUrl = when {
                    imageUri != null -> cloudinaryImageService.uploadImage(
                        context.applicationContext,
                        imageUri
                    )
                    removeImage -> ""
                    else -> listing.imageUrl
                }

                val updatedListing = listing.copy(
                    imageUrl = updatedImageUrl
                )

                repository.updateListing(updatedListing, userId)

                _uiState.value = _uiState.value.copy(
                    isUpdatingListing = false,
                    listings = _uiState.value.listings.map {
                        if (it.id == updatedListing.id) updatedListing else it
                    },
                    message = "Listing updated successfully!"
                )
                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingListing = false,
                    updateError = getReadableError(
                        e,
                        "Unable to update this listing. Please try again."
                    )
                )
            }
        }
    }

    fun deleteListing(
        listingId: String,
        userId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDeletingListing = true,
                deleteError = null
            )

            try {
                repository.deleteListing(listingId, userId)

                _uiState.value = _uiState.value.copy(
                    isDeletingListing = false,
                    listings = _uiState.value.listings.filterNot {
                        it.id == listingId
                    }
                )
                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isDeletingListing = false,
                    deleteError = getReadableError(
                        e,
                        "Unable to delete this listing. Please try again."
                    )
                )
            }
        }
    }

    fun loadListings() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val listings = repository.getListings()

                val activeListings = listings.filterNot {
                    it.isResolved
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    listings = activeListings,
                    matchSuggestions = _uiState.value.matchSuggestions.filterNot {
                        it.listing.isResolved
                    }
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = getReadableError(
                        e,
                        "Unable to load listings. Please try again."
                    )
                )
            }
        }
    }

    fun findMatchesForLostItem(lostListing: Listing) {
        viewModelScope.launch {
            val foundListings = _uiState.value.listings.filter {
                it.status.equals("Found", ignoreCase = true) &&
                        !it.isResolved
            }

            if (foundListings.isEmpty()) {
                _uiState.value = _uiState.value.copy(
                    isMatching = false,
                    matchResults = null,
                    matchSuggestions = emptyList(),
                    matchError = null,
                    message = "No active found items are available to compare."
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isMatching = true,
                matchResults = null,
                matchSuggestions = emptyList(),
                matchError = null,
                message = null
            )

            try {
                val matches = geminiMatchingService.findMatches(
                    lostListing = lostListing,
                    foundListings = foundListings
                )

                _uiState.value = _uiState.value.copy(
                    isMatching = false,
                    matchSuggestions = matches.filterNot {
                        it.listing.isResolved
                    },
                    matchResults = null,
                    matchError = null,
                    message = if (matches.isEmpty()) {
                        "Gemini couldn't find any likely matches."
                    } else {
                        null
                    }
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isMatching = false,
                    matchSuggestions = emptyList(),
                    matchError = getReadableError(
                        e,
                        "Unable to find matches. Please check your connection and try again."
                    )
                )
            }
        }
    }
}
