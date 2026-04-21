package com.shinki.store

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.shinki.store.data.CartItem
import com.shinki.store.data.Product
import com.shinki.store.databinding.ActivityCartBinding
import com.shinki.store.ui.CartAdapter
import com.shinki.store.ui.FooterTab
import com.shinki.store.ui.setupFooter
import com.shinki.store.ui.setupHeader
import kotlinx.coroutines.launch

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val db by lazy { (application as ShinkiApp).database }

    private var productsList = listOf<Product>()
    private var cartQuantities = mapOf<Long, Int>()
    private var isSelectionMode = false
    private val selectedProducts = mutableSetOf<Long>()

    private val adapter by lazy {
        CartAdapter(
            onDeleteClick = { product ->
                showDeleteSingleConfirmationDialog(product)
            },
            onQuantityChange = { product, newQuantity ->
                lifecycleScope.launch {
                    updateQuantity(product.id, newQuantity)
                    Toast.makeText(this@CartActivity, "Количество изменено: $newQuantity", Toast.LENGTH_SHORT).show()
                }
            },
            isSelectionMode = { isSelectionMode },
            isSelected = { product -> selectedProducts.contains(product.id) },
            onSelectionChanged = { productId, isChecked ->
                if (isChecked) {
                    selectedProducts.add(productId)
                } else {
                    selectedProducts.remove(productId)
                }
                updateSelectionMode()
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.includeHeader.setupHeader(this)
        binding.includeFooter.setupFooter(this, FooterTab.CART)

        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        binding.recyclerCart.adapter = adapter

        binding.btnGoToCatalogFromCart.setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }

        binding.btnDeleteSelected.setOnClickListener {
            if (selectedProducts.isNotEmpty()) {
                showDeleteSelectedConfirmationDialog()
            }
        }

        binding.btnCancelSelection.setOnClickListener {
            exitSelectionMode()
        }

        binding.recyclerCart.setOnLongClickListener {
            if (productsList.isNotEmpty()) {
                enterSelectionMode()
                true
            } else {
                false
            }
        }

        binding.btnCheckout.setOnClickListener {
            if (productsList.isNotEmpty()) {
                Toast.makeText(this, "Переход к оплате (демо)", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show()
            }
        }

        loadCart()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_cart, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_select_all -> {
                selectAll()
                true
            }
            R.id.action_delete_all -> {
                if (productsList.isNotEmpty()) {
                    showDeleteAllConfirmationDialog()
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        loadCart()
    }

    private fun loadCart() {
        lifecycleScope.launch {
            val cartItems = db.cartDao().getAll()
            cartQuantities = cartItems.associate { it.productId to it.quantity }
            val ids = cartItems.map { it.productId }
            productsList = if (ids.isEmpty()) emptyList() else db.productDao().getByIds(ids)
            adapter.submitList(productsList, cartQuantities)

            updateEmptyState(productsList.isEmpty())
            updateTotalPrice()

            if (productsList.isEmpty() && isSelectionMode) {
                exitSelectionMode()
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.recyclerCart.visibility = View.GONE
            binding.emptyCartLayout.visibility = View.VISIBLE
            binding.selectionBar.visibility = View.GONE
            binding.btnCheckout.visibility = View.GONE
        } else {
            binding.recyclerCart.visibility = View.VISIBLE
            binding.emptyCartLayout.visibility = View.GONE
            binding.btnCheckout.visibility = View.VISIBLE
        }
    }

    private fun updateTotalPrice() {
        var total = 0
        productsList.forEach { product ->
            val quantity = cartQuantities[product.id] ?: 1
            total += product.priceRub * quantity
        }
        binding.btnCheckout.text = "Оформить заказ • $total ₽"
    }

    private suspend fun updateQuantity(productId: Long, newQuantity: Int) {
        // Сначала удаляем старую запись
        db.cartDao().deleteByProductId(productId)
        // Добавляем с новым количеством
        db.cartDao().insert(CartItem(productId = productId, quantity = newQuantity))
        loadCart()
    }

    private fun enterSelectionMode() {
        if (productsList.isEmpty()) return
        isSelectionMode = true
        selectedProducts.clear()
        updateSelectionMode()
        adapter.notifyDataSetChanged()
    }

    private fun selectAll() {
        selectedProducts.clear()
        selectedProducts.addAll(productsList.map { it.id })
        updateSelectionMode()
        adapter.notifyDataSetChanged()
    }

    private fun updateSelectionMode() {
        if (isSelectionMode) {
            binding.selectionBar.visibility = View.VISIBLE
            binding.tvSelectedCount.text = "Выбрано: ${selectedProducts.size}"
            binding.btnCheckout.visibility = View.GONE
            supportActionBar?.title = "Выбрано: ${selectedProducts.size}"
        } else {
            binding.selectionBar.visibility = View.GONE
            binding.btnCheckout.visibility = View.VISIBLE
            updateTotalPrice()
            supportActionBar?.title = "Корзина"
        }
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        selectedProducts.clear()
        updateSelectionMode()
        adapter.notifyDataSetChanged()
    }

    private fun showDeleteSingleConfirmationDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Удалить из корзины")
            .setMessage("Вы действительно хотите удалить \"${product.name}\" из корзины?")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    db.cartDao().deleteByProductId(product.id)
                    Toast.makeText(this@CartActivity, "${product.name} удален из корзины", Toast.LENGTH_SHORT).show()
                    loadCart()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteSelectedConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Удалить из корзины")
            .setMessage("Вы действительно хотите удалить ${selectedProducts.size} товар(ов) из корзины?")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    var deletedCount = 0
                    selectedProducts.forEach { productId ->
                        db.cartDao().deleteByProductId(productId)
                        deletedCount++
                    }
                    Toast.makeText(this@CartActivity, "Удалено $deletedCount товар(ов) из корзины", Toast.LENGTH_SHORT).show()
                    exitSelectionMode()
                    loadCart()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteAllConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Очистить корзину")
            .setMessage("Вы действительно хотите удалить все товары из корзины?")
            .setPositiveButton("Очистить") { _, _ ->
                lifecycleScope.launch {
                    val count = productsList.size
                    productsList.forEach { product ->
                        db.cartDao().deleteByProductId(product.id)
                    }
                    Toast.makeText(this@CartActivity, "Корзина очищена ($count товаров)", Toast.LENGTH_SHORT).show()
                    loadCart()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}