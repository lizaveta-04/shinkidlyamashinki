package com.shinki.store

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.shinki.store.data.CartItem
import com.shinki.store.data.FavoriteItem
import com.shinki.store.databinding.ActivityItemBinding
import com.shinki.store.ui.EXTRA_PRODUCT_ID
import com.shinki.store.ui.setupFooter
import com.shinki.store.ui.setupHeader
import com.shinki.store.ui.formatPriceRub
import com.shinki.store.ui.productImageRes  // Добавить импорт
import com.shinki.store.ui.placeholderDrawableRes
import kotlinx.coroutines.launch

class ItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemBinding
    private val db by lazy { (application as ShinkiApp).database }

    private var productId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productId = intent.getLongExtra(EXTRA_PRODUCT_ID, -1L)
        if (productId < 0) {
            finish()
            return
        }

        binding.includeHeader.setupHeader(this)
        binding.includeFooter.setupFooter(this, null)

        binding.includeSearch.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.itemBtnAddCart.setOnClickListener {
            lifecycleScope.launch {
                db.cartDao().insert(CartItem(productId = productId, quantity = 1))
                Toast.makeText(this@ItemActivity, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
            }
        }

        binding.itemBtnFavorite.setOnClickListener {
            lifecycleScope.launch { toggleFavorite(productId) }
        }

        loadProduct()
    }

    override fun onResume() {
        super.onResume()
        loadProduct()
    }

    private fun loadProduct() {
        lifecycleScope.launch {
            val p = db.productDao().getById(productId) ?: run {
                finish()
                return@launch
            }
            binding.itemProductName.text = p.name
            binding.itemProductPrice.text = formatPriceRub(p.priceRub)
            binding.itemDescription.text = p.description

            // ИСПРАВЛЕНО: используем реальную картинку товара
            val imageRes = p.productImageRes()
            binding.itemProductImage.setImageResource(imageRes)
        }
    }

    private suspend fun toggleFavorite(id: Long) {
        val dao = db.favoriteDao()
        if (dao.isFavorite(id)) {
            dao.deleteByProductId(id)
            Toast.makeText(this, "Товар удален из избранного", Toast.LENGTH_SHORT).show()
        } else {
            dao.insert(FavoriteItem(id))
            Toast.makeText(this, "Товар добавлен в избранное", Toast.LENGTH_SHORT).show()
        }
    }
}