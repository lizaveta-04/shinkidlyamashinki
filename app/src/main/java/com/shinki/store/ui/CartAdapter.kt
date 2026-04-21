package com.shinki.store.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.shinki.store.data.Product
import com.shinki.store.databinding.ItemCartRowBinding

class CartAdapter(
    private val onDeleteClick: (Product) -> Unit,
    private val onQuantityChange: (Product, Int) -> Unit,
    private val isSelectionMode: () -> Boolean = { false },
    private val isSelected: (Product) -> Boolean = { false },
    private val onSelectionChanged: ((Long, Boolean) -> Unit)? = null
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private var products = listOf<Product>()
    private var quantities = mapOf<Long, Int>()

    fun submitList(list: List<Product>, quantitiesMap: Map<Long, Int>) {
        products = list
        quantities = quantitiesMap
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartRowBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    inner class CartViewHolder(
        private val binding: ItemCartRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            val quantity = quantities[product.id] ?: 1

            binding.cartProductName.text = product.name
            binding.cartProductPrice.text = formatPriceRub(product.priceRub)
            binding.cartProductImage.setImageResource(product.productImageRes())
            binding.cartProductQuantity.text = quantity.toString()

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

            // Клик по товару для выбора в режиме выбора
            binding.root.setOnClickListener {
                if (isSelectionMode()) {
                    binding.checkboxSelect.isChecked = !binding.checkboxSelect.isChecked
                }
            }

            // Увеличение количества
            binding.btnIncrease.setOnClickListener {
                val newQuantity = quantity + 1
                onQuantityChange(product, newQuantity)
            }

            // Уменьшение количества
            binding.btnDecrease.setOnClickListener {
                if (quantity > 1) {
                    val newQuantity = quantity - 1
                    onQuantityChange(product, newQuantity)
                } else {
                    // Если количество 1, показываем диалог удаления
                    onDeleteClick(product)
                }
            }

            // Кнопка удаления
            binding.btnDelete.setOnClickListener {
                onDeleteClick(product)
            }
        }
    }
}