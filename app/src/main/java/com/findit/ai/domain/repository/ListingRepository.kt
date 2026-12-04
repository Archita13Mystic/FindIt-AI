
package com.findit.ai.domain.repository

import com.findit.ai.domain.model.Listing

interface ListingRepository {

    suspend fun createListing(listing: Listing): String

    suspend fun getListings(): List<Listing>

    suspend fun getListingsByStatus(status: String): List<Listing>

    suspend fun getUserListings(userId: String): List<Listing>

    suspend fun updateListing(
        listing: Listing,
        userId: String
    )

    suspend fun updateListingStatus(
        listingId: String,
        isResolved: Boolean
    )

    suspend fun deleteListing(
        listingId: String,
        userId: String
    )

    suspend fun updateUserListingsName(
        userId: String,
        newName: String
    )
}
