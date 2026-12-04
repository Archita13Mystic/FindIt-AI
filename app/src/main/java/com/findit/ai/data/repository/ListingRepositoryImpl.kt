
package com.findit.ai.data.repository

import com.findit.ai.data.remote.FirebaseProvider
import com.findit.ai.domain.model.Listing
import com.findit.ai.domain.repository.ListingRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class ListingRepositoryImpl : ListingRepository {

    private val firestore = FirebaseProvider.firestore

    private val listingsCollection =
        firestore.collection("listings")

    private val claimsCollection =
        firestore.collection("claims")

    // Explicitly map the Firestore document ID and resolution status.
    private fun mapListing(document: DocumentSnapshot): Listing? {
        val listing = document.toObject(Listing::class.java)
            ?: return null

        return listing.copy(
            id = document.id,
            isResolved = document.getBoolean("isResolved") ?: false
        )
    }

    override suspend fun createListing(listing: Listing): String {
        val document = listingsCollection.document()

        val listingWithId = listing.copy(
            id = document.id,
            createdAt = System.currentTimeMillis()
        )

        document.set(listingWithId).await()

        return document.id
    }

    // Browse receives only unresolved listings.
    override suspend fun getListings(): List<Listing> {
        val snapshot = listingsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents
            .mapNotNull { mapListing(it) }
            .filterNot { it.isResolved }
    }

    override suspend fun getListingsByStatus(
        status: String
    ): List<Listing> {
        val snapshot = listingsCollection
            .whereEqualTo("status", status)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            mapListing(it)
        }
    }

    override suspend fun getUserListings(
        userId: String
    ): List<Listing> {
        val snapshot = listingsCollection
            .whereEqualTo("reportedBy", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            mapListing(it)
        }
    }

    // Update the reporter name on all existing listings
    // belonging to the specified user.
    override suspend fun updateUserListingsName(
        userId: String,
        newName: String
    ) {
        val cleanName = newName.trim()

        if (cleanName.isBlank()) {
            throw IllegalArgumentException("Name cannot be empty.")
        }

        val snapshot = listingsCollection
            .whereEqualTo("reportedBy", userId)
            .get()
            .await()

        // Firestore allows a maximum of 500 writes per batch.
        snapshot.documents.chunked(450).forEach { documents ->

            val batch = firestore.batch()

            documents.forEach { document ->
                batch.update(
                    document.reference,
                    "reporterName",
                    cleanName
                )
            }

            batch.commit().await()
        }
    }

    override suspend fun updateListingStatus(
        listingId: String,
        isResolved: Boolean
    ) {
        listingsCollection
            .document(listingId)
            .update("isResolved", isResolved)
            .await()
    }

    override suspend fun updateListing(
        listing: Listing,
        userId: String
    ) {
        val listingRef = listingsCollection.document(listing.id)

        val snapshot = listingRef.get().await()

        if (!snapshot.exists()) {
            throw IllegalStateException("Listing not found.")
        }

        if (snapshot.getString("reportedBy") != userId) {
            throw SecurityException(
                "You can only edit listings you posted."
            )
        }

        listingRef.update(
            mapOf(
                "itemName" to listing.itemName,
                "status" to listing.status,
                "category" to listing.category,
                "location" to listing.location,
                "description" to listing.description,
                "imageUrl" to listing.imageUrl
            )
        ).await()
    }

    override suspend fun deleteListing(
        listingId: String,
        userId: String
    ) {
        val listingRef = listingsCollection.document(listingId)

        val listingSnapshot = listingRef.get().await()

        if (!listingSnapshot.exists()) {
            throw IllegalStateException("Listing not found.")
        }

        if (listingSnapshot.getString("reportedBy") != userId) {
            throw SecurityException(
                "You can only delete listings you posted."
            )
        }

        val claimsSnapshot = claimsCollection
            .whereEqualTo("listingId", listingId)
            .whereEqualTo("listingOwnerId", userId)
            .get()
            .await()

        val batch = firestore.batch()

        claimsSnapshot.documents.forEach { claimDocument ->
            batch.delete(claimDocument.reference)
        }

        batch.delete(listingRef)

        batch.commit().await()
    }
}
