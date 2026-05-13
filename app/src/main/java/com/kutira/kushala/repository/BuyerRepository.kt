package com.kutira.kushala.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.kutira.kushala.model.Inquiry
import com.kutira.kushala.model.SavedSeller
import com.kutira.kushala.utils.Constants
import kotlinx.coroutines.tasks.await

class BuyerRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun sendInquiry(inquiry: Inquiry): Result<String> {
        return try {
            val docRef = db.collection(Constants.INQUIRIES_COLLECTION).document()
            val finalInquiry = inquiry.copy(inquiryId = docRef.id)
            docRef.set(finalInquiry).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getInquiriesForSeller(sellerId: String) = 
        db.collection(Constants.INQUIRIES_COLLECTION)
            .whereEqualTo("sellerId", sellerId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)

    fun getInquiriesForBuyer(buyerId: String) = 
        db.collection(Constants.INQUIRIES_COLLECTION)
            .whereEqualTo("buyerId", buyerId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)

    suspend fun saveSeller(savedSeller: SavedSeller): Result<Unit> {
        return try {
            val docRef = db.collection(Constants.BUYERS_COLLECTION)
                .document(savedSeller.buyerId)
                .collection("saved_sellers")
                .document(savedSeller.sellerId)
            docRef.set(savedSeller).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unsaveSeller(buyerId: String, sellerId: String): Result<Unit> {
        return try {
            db.collection(Constants.BUYERS_COLLECTION)
                .document(buyerId)
                .collection("saved_sellers")
                .document(sellerId)
                .delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSavedSellers(buyerId: String) = 
        db.collection(Constants.BUYERS_COLLECTION)
            .document(buyerId)
            .collection("saved_sellers")

    suspend fun isSellerSaved(buyerId: String, sellerId: String): Boolean {
        return try {
            val doc = db.collection(Constants.BUYERS_COLLECTION)
                .document(buyerId)
                .collection("saved_sellers")
                .document(sellerId).get().await()
            doc.exists()
        } catch (e: Exception) {
            false
        }
    }
}
