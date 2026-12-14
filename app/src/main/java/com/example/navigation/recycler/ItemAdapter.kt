package com.example.navigation.recycler

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.navigation.R
import com.example.navigation.databinding.LayoutItemBinding

class ItemAdapter(
    private val onFavClick: (Item) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    var items: List<Item> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = LayoutItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding, onFavClick)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class ItemViewHolder(
        private val binding: LayoutItemBinding,
        private val onFavClick: (Item) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(data: Item) {
            binding.tvTitle.text = data.title
            binding.tvDescription.text = data.description

            if (data.fav) {
                binding.btnFav.setImageResource(R.drawable.fav_selected)
            } else {
                binding.btnFav.setImageResource(R.drawable.fav_unselected)
            }

            binding.btnFav.setOnClickListener {
                onFavClick(data)
            }
        }
    }
}
