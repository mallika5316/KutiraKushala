package com.kutira.kushala.buyer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.kutira.kushala.adapter.SavedSellerAdapter
import com.kutira.kushala.databinding.FragmentBuyerSavedBinding
import com.kutira.kushala.detail.SellerDetailActivity
import com.kutira.kushala.viewmodel.BuyerViewModel

class SavedFragment : Fragment() {
    private var _binding: FragmentBuyerSavedBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: BuyerViewModel
    private lateinit var adapter: SavedSellerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBuyerSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[BuyerViewModel::class.java]

        setupRecyclerView()
        
        viewModel.loadSavedSellers()

        viewModel.savedSellers.observe(viewLifecycleOwner) { sellers ->
            if (sellers.isNullOrEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvSavedSellers.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvSavedSellers.visibility = View.VISIBLE
                adapter.submitList(sellers)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = SavedSellerAdapter { sellerId ->
            val intent = Intent(requireContext(), SellerDetailActivity::class.java)
            intent.putExtra("SELLER_ID", sellerId)
            startActivity(intent)
        }
        binding.rvSavedSellers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSavedSellers.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
