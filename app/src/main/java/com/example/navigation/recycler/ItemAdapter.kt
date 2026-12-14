package com.example.navigation.recycler

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.navigation.R
import com.example.navigation.databinding.LayoutItemBinding

// Adapter para el RecyclerView de elementos
class ItemAdapter(
    private val onFavClick: (Item) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    // Lista de elementos que se muestran (la actualiza el Fragment al observar el ViewModel)
    var items: List<Item> = emptyList()

    // Infla el layout para cada ítem
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = LayoutItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding, onFavClick)
    }

    // Asigna los valores de los datos a cada vista
    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    // Devuelve el tamaño de la lista
    override fun getItemCount(): Int {
        return items.size
    }

    class ItemViewHolder(
        private val binding: LayoutItemBinding,
        private val onFavClick: (Item) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(data: Item) {
            // Acceder a las vistas directamente a través del binding
            binding.tvTitle.text = data.title
            binding.tvDescription.text = data.description

            /* Cambiar la imagen del icono de favorito según el valor de fav */
            if (data.fav) {
                binding.btnFav.setImageResource(R.drawable.fav_selected)
            } else {
                binding.btnFav.setImageResource(R.drawable.fav_unselected)
            }

            /* Evento OnClick: gestión de favoritos (el ViewModel actualiza el estado) */
            binding.btnFav.setOnClickListener {
                onFavClick(data)
            }
        }
    }
}
