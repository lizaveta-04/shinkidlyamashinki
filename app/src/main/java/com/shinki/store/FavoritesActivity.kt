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
import androidx.recyclerview.widget.GridLayoutManager
import com.shinki.store.data.DatabaseSeeder
import com.shinki.store.data.FavoriteItem
import com.shinki.store.data.Product
import com.shinki.store.databinding.ActivityFavoritesBinding
import com.shinki.store.ui.FooterTab
import com.shinki.store.ui.openProduct
import com.shinki.store.ui.setupFooter
import com.shinki.store.ui.setupHeader
import com.shinki.store.ui.ProductGridAdapter  // ДОБАВИТЬ ЭТУ СТРОКУ
import kotlinx.coroutines.launch

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding
    private val db by lazy { (application as ShinkiApp).database }

    private var productsList = listOf<Product>()
    private var isSelectionMode = false
    private val selectedProducts = mutableSetOf<Long>()

    private val adapter by lazy {
        ProductGridAdapter(
            onOpen = { product ->
                openProduct(this, product.id)
            },
            onFavoriteToggle = { product ->
                lifecycleScope.launch {
                    removeFromFavorites(product.id, product.name)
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
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.includeHeader.setupHeader(this)
        binding.includeFooter.setupFooter(this, FooterTab.FAVORITES)

        binding.recyclerFavorites.layoutManager = GridLayoutManager(this, 3)
        binding.recyclerFavorites.adapter = adapter

        // Кнопка "Перейти в каталог" из пустого состояния
        binding.btnGoToCatalogFromFavorites.setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }

        // Кнопка "Удалить выбранные"
        binding.btnDeleteSelected.setOnClickListener {
            if (selectedProducts.isNotEmpty()) {
                showDeleteConfirmationDialog()
            }
        }

        // Кнопка "Отменить выбор"
        binding.btnCancelSelection.setOnClickListener {
            exitSelectionMode()
        }

        // Долгое нажатие для входа в режим выбора
        binding.recyclerFavorites.setOnLongClickListener {
            if (productsList.isNotEmpty()) {
                enterSelectionMode()
                true
            } else {
                false
            }
        }

        lifecycleScope.launch {
            DatabaseSeeder.seedIfEmpty(db)
            reload()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_favorites, menu)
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
        reload()
    }

    private fun reload() {
        lifecycleScope.launch {
            val ids = db.favoriteDao().getAllProductIds()
            productsList = if (ids.isEmpty()) emptyList() else db.productDao().getByIds(ids)
            adapter.submitList(productsList)

            updateEmptyState(productsList.isEmpty())

            // Если нет товаров, выходим из режима выбора
            if (productsList.isEmpty() && isSelectionMode) {
                exitSelectionMode()
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.recyclerFavorites.visibility = View.GONE
            binding.emptyFavoritesLayout.visibility = View.VISIBLE
            binding.selectionBar.visibility = View.GONE
        } else {
            binding.recyclerFavorites.visibility = View.VISIBLE
            binding.emptyFavoritesLayout.visibility = View.GONE
        }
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
            supportActionBar?.title = "Выбрано: ${selectedProducts.size}"
        } else {
            binding.selectionBar.visibility = View.GONE
            supportActionBar?.title = "Избранное"
        }
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        selectedProducts.clear()
        updateSelectionMode()
        adapter.notifyDataSetChanged()
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Удалить из избранного")
            .setMessage("Вы действительно хотите удалить ${selectedProducts.size} товар(ов) из избранного?")
            .setPositiveButton("Удалить") { _, _ ->
                deleteSelectedFavorites()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteAllConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Удалить всё")
            .setMessage("Вы действительно хотите удалить все товары из избранного?")
            .setPositiveButton("Удалить всё") { _, _ ->
                deleteAllFavorites()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun deleteSelectedFavorites() {
        lifecycleScope.launch {
            var deletedCount = 0
            selectedProducts.forEach { productId ->
                db.favoriteDao().deleteByProductId(productId)
                deletedCount++
            }
            Toast.makeText(this@FavoritesActivity, "Удалено $deletedCount товар(ов) из избранного", Toast.LENGTH_SHORT).show()
            exitSelectionMode()
            reload()
        }
    }

    private fun deleteAllFavorites() {
        lifecycleScope.launch {
            val count = productsList.size
            productsList.forEach { product ->
                db.favoriteDao().deleteByProductId(product.id)
            }
            Toast.makeText(this@FavoritesActivity, "Все товары ($count) удалены из избранного", Toast.LENGTH_SHORT).show()
            reload()
        }
    }

    private suspend fun removeFromFavorites(productId: Long, productName: String) {
        val dao = db.favoriteDao()
        if (dao.isFavorite(productId)) {
            dao.deleteByProductId(productId)
            Toast.makeText(this, "$productName удален из избранного", Toast.LENGTH_SHORT).show()
        } else {
            dao.insert(FavoriteItem(productId))
            Toast.makeText(this, "$productName добавлен в избранное", Toast.LENGTH_SHORT).show()
        }
        reload()
    }
}