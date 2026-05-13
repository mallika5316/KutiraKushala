package com.kutira.kushala.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.kutira.kushala.model.Product
import com.kutira.kushala.utils.Constants
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

class ProductRepository {
    private val db = FirebaseFirestore.getInstance()
    private val TAG = "ProductRepository"

    suspend fun addProduct(product: Product): Result<String> {
        return try {
            val sellerRef = db.collection(Constants.SELLERS_COLLECTION).document(product.sellerId)
            val productRef = sellerRef.collection(Constants.PRODUCTS_COLLECTION).document()
            
            val productWithId = product.copy(productId = productRef.id)
            
            val batch = db.batch()
            batch.set(productRef, productWithId)
            
            // Add category to seller's searchable list
            batch.update(sellerRef, "productCategories", FieldValue.arrayUnion(product.category))
            
            batch.commit().await()
            Result.success(productRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding product", e)
            Result.failure(e)
        }
    }

    suspend fun getProducts(sellerId: String): List<Product> {
        return try {
            val snapshot = db.collection(Constants.SELLERS_COLLECTION)
                .document(sellerId)
                .collection(Constants.PRODUCTS_COLLECTION)
                .get().await()
            snapshot.toObjects(Product::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun convertImageToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val byteArray = outputStream.toByteArray()
            "base64:" + android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT)
        } catch (e: Exception) {
            Log.e(TAG, "Error converting image to base64", e)
            null
        }
    }
}
