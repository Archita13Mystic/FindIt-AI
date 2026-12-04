
package com.findit.ai.domain.model

data class Claim(
    val id: String = "",
    val listingId: String = "",
    val listingName: String = "",
    val listingOwnerId: String = "",
    val listingOwnerName: String = "",
    val claimantId: String = "",
    val claimantName: String = "",
    val message: String = "",
    val status: String = "Pending",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
