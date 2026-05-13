package com.kutira.kushala.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kutira.kushala.model.SavedSeller
import com.kutira.kushala.model.Seller
import com.kutira.kushala.repository.BuyerRepository
import com.kutira.kushala.repository.SellerRepository
import kotlinx.coroutines.launch

class BuyerViewModel(
    private val sellerRepo: SellerRepository = SellerRepository(),
    private val buyerRepo: BuyerRepository = BuyerRepository()
) : ViewModel() {

    private val _sellers = MutableLiveData<List<Seller>>()
    val sellers: LiveData<List<Seller>> = _sellers

    private val _isSaved = MutableLiveData<Boolean>()
    val isSaved: LiveData<Boolean> = _isSaved

    private val _savedSellers = MutableLiveData<List<SavedSeller>>()
    val savedSellers: LiveData<List<SavedSeller>> = _savedSellers

    private val TAG = "BuyerViewModel"

    fun loadAllSellers() {
        Log.d(TAG, "Starting to load all sellers")
        viewModelScope.launch {
            sellerRepo.getAllSellers().addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e(TAG, "Error listening for sellers", e)
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(Seller::class.java) ?: emptyList()
                Log.d(TAG, "Fetched ${list.size} sellers")
                _sellers.value = list
            }
        }
    }

    fun incrementViewCount(sellerId: String) {
        viewModelScope.launch {
            sellerRepo.incrementProfileViews(sellerId)
        }
    }

    fun checkIsSaved(sellerId: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _isSaved.value = buyerRepo.isSellerSaved(userId, sellerId)
        }
    }

    fun toggleSaveSeller(seller: Seller) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            val currentlySaved = _isSaved.value ?: false
            if (currentlySaved) {
                val result = buyerRepo.unsaveSeller(userId, seller.userId)
                if (result.isSuccess) _isSaved.value = false
            } else {
                val savedSeller = SavedSeller(
                    buyerId = userId,
                    sellerId = seller.userId,
                    businessName = seller.businessName,
                    skillArea = seller.skillArea,
                    location = "${seller.village}, ${seller.district}",
                    photoUrl = seller.teamPhotoUrl
                )
                val result = buyerRepo.saveSeller(savedSeller)
                if (result.isSuccess) _isSaved.value = true
            }
        }
    }

    fun loadSavedSellers() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        buyerRepo.getSavedSellers(userId).addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            _savedSellers.value = snapshot?.toObjects(SavedSeller::class.java) ?: emptyList()
        }
    }
}
