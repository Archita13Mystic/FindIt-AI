
package com.findit.ai.domain.model

data class Listing(
    val id: String = "",
    val itemName: String = "",
    val status: String = "Lost",
    val category: String = "Other",
    val location: String = "",
    val description: String = "",
    val reportedBy: String = "",
    val reporterName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false,
    val imageUrl: String = ""
)
