package com.shinki.store.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.shinki.store.R
import com.shinki.store.data.Product
import com.shinki.store.databinding.ItemProductGridBinding

class ProductGridAdapter(
    private val onOpen: (Product) -> Unit,
    private val onFavoriteToggle: (Product) -> Unit,
    private val isSelectionMode: () -> Boolean = { false },
    private val isSelected: (Product) -> Boolean = { false },
    private val onSelectionChanged: ((Long, Boolean) -> Unit)? = null,
    private val isFavorite: (Product) -> Boolean = { false }
) : RecyclerView.Adapter<ProductGridAdapter.ProductViewHolder>() {

    private var products = listOf<Product>()

    fun submitList(list: List<Product>) {
        products = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductGridBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    inner class ProductViewHolder(
        private val binding: ItemProductGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.productName.text = product.name
            binding.productPrice.text = formatPriceRub(product.priceRub)

            // ИСПРАВЛЕНО: используем реальную картинку товара
            val imageRes = product.productImageRes()
            binding.productImage.setImageResource(imageRes)
            // Если нужно загружать из интернета, используйте Glide или Coil:
            // Glide.with(binding.productImage.context).load(product.productImageUrl()).into(binding.productImage)

            // Управление видимостью CheckBox
            if (isSelectionMode()) {
                binding.checkboxSelect.visibility = View.VISIBLE
                binding.checkboxSelect.isChecked = isSelected(product)
                binding.checkboxSelect.setOnCheckedChangeListener { _, isChecked ->
                    onSelectionChanged?.invoke(product.id, isChecked)
                }
            } else {
                binding.checkboxSelect.visibility = View.GONE
                binding.checkboxSelect.setOnCheckedChangeListener(null)
            }


            // Обработчик клика
            binding.root.setOnClickListener {
                if (isSelectionMode()) {
                    binding.checkboxSelect.isChecked = !binding.checkboxSelect.isChecked
                } else {
                    onOpen(product)
                }
            }

            binding.btnFavorite.setOnClickListener {
                onFavoriteToggle(product)
            }
        }
    }
}