package com.shinki.store

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.GridLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.shinki.store.data.AppDatabase
import com.shinki.store.data.DatabaseSeeder
import com.shinki.store.data.FavoriteItem
import com.shinki.store.data.Product
import com.shinki.store.databinding.ActivityMainBinding
import com.shinki.store.databinding.ItemProductGridBinding
import com.shinki.store.ui.openProduct
import com.shinki.store.ui.setupFooter
import com.shinki.store.ui.setupHeader
import com.shinki.store.ui.formatPriceRub
import com.shinki.store.ui.productImageRes
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val db by lazy { (application as ShinkiApp).database }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.includeHeader.setupHeader(this)
        binding.includeFooter.setupFooter(this, null)

        binding.includeSearch.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                refreshPopular(s?.toString().orEmpty())
            }
        })

        lifecycleScope.launch {
            DatabaseSeeder.seedIfEmpty(db)
            refreshPopular(binding.includeSearch.searchEditText.text?.toString().orEmpty())
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            refreshPopular(binding.includeSearch.searchEditText.text?.toString().orEmpty())
        }
    }

    private fun refreshPopular(query: String) {
        lifecycleScope.launch {
            val popular = db.productDao().getPopular()
            val q = query.trim()
            val list = if (q.isEmpty()) popular else popular.filter {
                it.name.contains(q, ignoreCase = true)
            }
            populatePopularGrid(list)
        }
    }

    private fun populatePopularGrid(products: List<Product>) {
        val grid = binding.gridPopular
        grid.removeAllViews()
        for (product in products) {
            val itemBinding = ItemProductGridBinding.inflate(layoutInflater, grid, false)
            itemBinding.productName.text = product.name
            itemBinding.productPrice.text = formatPriceRub(product.priceRub)
            itemBinding.productImage.setImageResource(product.productImageRes())
            itemBinding.root.setOnClickListener { openProduct(this, product.id) }
            itemBinding.btnFavorite.setOnClickListener {
                lifecycleScope.launch { toggleFavorite(product.id) }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(4, 4, 4, 4)
            }
            grid.addView(itemBinding.root, lp)
        }
    }

    private suspend fun toggleFavorite(productId: Long) {
        val dao = db.favoriteDao()
        if (dao.isFavorite(productId)) {
            dao.deleteByProductId(productId)
        } else {
            dao.insert(FavoriteItem(productId))
        }
    }
}
