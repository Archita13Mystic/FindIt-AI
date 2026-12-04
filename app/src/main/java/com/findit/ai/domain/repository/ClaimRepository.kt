
package com.findit.ai.domain.repository

import com.findit.ai.domain.model.Claim

interface ClaimRepository {

    suspend fun createClaim(claim: Claim): String

    suspend fun getClaimsForListing(listingId: String): List<Claim>

    suspend fun getClaimsForOwner(ownerId: String): List<Claim>

    suspend fun getClaimsByUser(userId: String): List<Claim>

    suspend fun updateClaimStatus(claimId: String, status: String)

    suspend fun completeClaimAndResolveListing(
        claimId: String,
        listingId: String
    )
}
