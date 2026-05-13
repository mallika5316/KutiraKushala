package com.kutira.kushala.buyer

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.chip.Chip
import com.kutira.kushala.adapter.SellerCardAdapter
import com.kutira.kushala.databinding.FragmentBuyerDiscoverBinding
import com.kutira.kushala.detail.SellerDetailActivity
import com.kutira.kushala.viewmodel.BuyerViewModel
import com.kutira.kushala.model.Seller

class DiscoverFragment : Fragment() {
    private var _binding: FragmentBuyerDiscoverBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: BuyerViewModel
    private lateinit var availableAdapter: SellerCardAdapter
    private lateinit var newAdapter: SellerCardAdapter
    private var currentCategory: String = "All"
    private val TAG = "DiscoverFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBuyerDiscoverBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[BuyerViewModel::class.java]

        availableAdapter = SellerCardAdapter { seller -> openSellerDetail(seller.userId) }
        newAdapter = SellerCardAdapter { seller -> openSellerDetail(seller.userId) }

        binding.rvAvailableSellers.adapter = availableAdapter
        binding.rvNewSellers.adapter = newAdapter

        viewModel.loadAllSellers()

        viewModel.sellers.observe(viewLifecycleOwner) { sellers ->
            Log.d(TAG, "Sellers observed: ${sellers.size}")
            filterSellers(sellers)
        }

        binding.chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            val chipId = checkedIds.firstOrNull()
            if (chipId != null) {
                val chip = group.findViewById<Chip>(chipId)
                currentCategory = chip.tag?.toString() ?: "All"
                Log.d(TAG, "Category selected: $currentCategory")
            } else {
                currentCategory = "All"
            }
            viewModel.sellers.value?.let { filterSellers(it) }
        }
    }

    private fun filterSellers(sellers: List<Seller>) {
        val filtered = if (currentCategory == "All") {
            sellers
        } else {
            sellers.filter { seller ->
                val matchesCategory = seller.productCategories.any { it.trim().equals(currentCategory, ignoreCase = true) }
                val matchesSkill = seller.skillArea.trim().equals(currentCategory, ignoreCase = true)
                
                // Debug log for individual matches if needed
                if (matchesCategory || matchesSkill) {
                    Log.d(TAG, "Seller ${seller.businessName} matches $currentCategory")
                }
                
                matchesCategory || matchesSkill
            }
        }

        Log.d(TAG, "Filtered count for $currentCategory: ${filtered.size}")

        // For "Available Now", we filter by isAvailable
        val availableSellers = filtered.filter { it.isAvailable }
        availableAdapter.submitList(availableSellers)
        
        // For "Recently Added", we show all in that category sorted by date
        val recentlyAdded = filtered.sortedByDescending { it.createdAt }
        newAdapter.submitList(recentlyAdded)
        
        // Toggle empty state visibility if you have it, or just logs for now
        if (filtered.isEmpty() && currentCategory != "All") {
            Log.w(TAG, "No sellers found for category: $currentCategory")
        }
    }

    private fun openSellerDetail(sellerId: String) {
        val intent = Intent(requireContext(), SellerDetailActivity::class.java)
        intent.putExtra("SELLER_ID", sellerId)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
