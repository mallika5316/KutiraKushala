package com.kutira.kushala.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kutira.kushala.databinding.ItemSellerCardBinding
import com.kutira.kushala.model.SavedSeller

class SavedSellerAdapter(private val onSellerClick: (String) -> Unit) :
    RecyclerView.Adapter<SavedSellerAdapter.SavedViewHolder>() {

    private var sellers: List<SavedSeller> = emptyList()

    fun submitList(list: List<SavedSeller>) {
        sellers = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        val binding = ItemSellerCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        holder.bind(sellers[position])
    }

    override fun getItemCount() = sellers.size

    inner class SavedViewHolder(private val binding: ItemSellerCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(seller: SavedSeller) {
            binding.tvBusinessName.text = seller.businessName
            binding.tvSkillArea.text = seller.skillArea
            binding.tvLocation.text = seller.location
            
            // Note: In a real app, you might want to fetch the live status here, 
            // but for simplicity we'll just hide the capacity and status for now 
            // or show placeholder text.
            binding.tvCapacity.text = "Saved on ${android.text.format.DateFormat.format("dd MMM", seller.savedAt)}"
            binding.tvStatusBadge.visibility = android.view.View.GONE

            if (seller.photoUrl.isNotEmpty()) {
                if (seller.photoUrl.startsWith("base64:")) {
                    val base64String = seller.photoUrl.removePrefix("base64:")
                    val imageBytes = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT)
                    Glide.with(binding.ivSellerPhoto.context).load(imageBytes).into(binding.ivSellerPhoto)
                } else {
                    Glide.with(binding.ivSellerPhoto.context).load(seller.photoUrl).into(binding.ivSellerPhoto)
                }
            }

            binding.root.setOnClickListener { onSellerClick(seller.sellerId) }
        }
    }
}
