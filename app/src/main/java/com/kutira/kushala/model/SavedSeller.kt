package com.kutira.kushala.model

data class SavedSeller(
    val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val businessName: String = "",
    val skillArea: String = "",
    val location: String = "",
    val photoUrl: String = "",
    val savedAt: Long = System.currentTimeMillis()
)
