
package com.findit.ai.data.repository

import com.findit.ai.data.remote.FirebaseProvider
import com.findit.ai.domain.model.Claim
import com.findit.ai.domain.repository.ClaimRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class ClaimRepositoryImpl : ClaimRepository {

    private val claimsCollection =
        FirebaseProvider.firestore.collection("claims")

    private val listingsCollection =
        FirebaseProvider.firestore.collection("listings")

    private val chatsCollection =
        FirebaseProvider.firestore.collection("chats")

    override suspend fun createClaim(claim: Claim): String {
        val document = claimsCollection.document()

        val claimWithId = claim.copy(
            id = document.id,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        document.set(claimWithId).await()

        return document.id
    }

    private suspend fun attachListingDetails(claim: Claim): Claim {
        val listingSnapshot = listingsCollection
            .document(claim.listingId)
            .get()
            .await()

        return claim.copy(
            listingName = listingSnapshot.getString("itemName")
                ?: claim.listingName.ifBlank { "Unknown Item" },

            listingOwnerName = listingSnapshot.getString("reporterName")
                ?: claim.listingOwnerName
        )
    }

    override suspend fun getClaimsForListing(
        listingId: String
    ): List<Claim> {
        val snapshot = claimsCollection
            .whereEqualTo("listingId", listingId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val claims = snapshot.documents.mapNotNull {
            it.toObject(Claim::class.java)
        }

        return claims.map { attachListingDetails(it) }
    }

    override suspend fun getClaimsForOwner(
        ownerId: String
    ): List<Claim> {
        val snapshot = claimsCollection
            .whereEqualTo("listingOwnerId", ownerId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val claims = snapshot.documents.mapNotNull {
            it.toObject(Claim::class.java)
        }

        return claims.map { attachListingDetails(it) }
    }

    override suspend fun getClaimsByUser(
        userId: String
    ): List<Claim> {
        val snapshot = claimsCollection
            .whereEqualTo("claimantId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val claims = snapshot.documents.mapNotNull {
            it.toObject(Claim::class.java)
        }

        return claims.map { attachListingDetails(it) }
    }

    override suspend fun updateClaimStatus(
        claimId: String,
        status: String
    ) {
        claimsCollection
            .document(claimId)
            .update(
                mapOf(
                    "status" to status,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    override suspend fun completeClaimAndResolveListing(
        claimId: String,
        listingId: String
    ) {
        val claimRef = claimsCollection.document(claimId)
        val listingRef = listingsCollection.document(listingId)

        val initialClaimSnapshot = claimRef.get().await()

        if (!initialClaimSnapshot.exists()) {
            throw IllegalStateException("Claim not found.")
        }

        val listingOwnerId =
            initialClaimSnapshot.getString("listingOwnerId") ?: ""

        val relatedChats = chatsCollection
            .whereArrayContains("participantIds", listingOwnerId)
            .get()
            .await()
            .documents
            .filter {
                it.getString("listingId") == listingId
            }
            .filter {
                it.getBoolean("isResolved") != true
            }

        FirebaseProvider.firestore.runTransaction { transaction ->

            val claimSnapshot = transaction.get(claimRef)
            val listingSnapshot = transaction.get(listingRef)

            if (!claimSnapshot.exists()) {
                throw IllegalStateException("Claim not found.")
            }

            if (!listingSnapshot.exists()) {
                throw IllegalStateException("Listing not found.")
            }

            val claimStatus = claimSnapshot.getString("status")
            val claimListingId = claimSnapshot.getString("listingId")

            if (claimStatus != "Approved") {
                throw IllegalStateException(
                    "Only approved claims can be completed."
                )
            }

            if (claimListingId != listingId) {
                throw IllegalStateException(
                    "Claim does not belong to this listing."
                )
            }

            if (
                claimSnapshot.getString("listingOwnerId") != listingOwnerId ||
                listingSnapshot.getString("reportedBy") != listingOwnerId
            ) {
                throw IllegalStateException(
                    "Listing owner does not match the claim."
                )
            }

            if (listingSnapshot.getBoolean("isResolved") == true) {
                throw IllegalStateException(
                    "This listing is already resolved."
                )
            }

            val currentTime = System.currentTimeMillis()

            transaction.update(
                claimRef,
                mapOf(
                    "status" to "Completed",
                    "updatedAt" to currentTime
                )
            )

            transaction.update(listingRef, "isResolved", true)

            relatedChats.forEach { chatDocument ->
                transaction.update(
                    chatsCollection.document(chatDocument.id),
                    "isResolved",
                    true
                )
            }

            true
        }.await()
    }
}
