package com.shinki.store

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.shinki.store.data.CartItem
import com.shinki.store.data.DatabaseSeeder
import com.shinki.store.data.FavoriteItem
import com.shinki.store.data.Product
import com.shinki.store.databinding.ActivityCatalogBinding
import com.shinki.store.ui.openProduct
import com.shinki.store.ui.setupFooter
import com.shinki.store.ui.setupHeader
import com.shinki.store.ui.ProductGridAdapter
import kotlinx.coroutines.launch

class CatalogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogBinding
    private val db by lazy { (application as ShinkiApp).database }

    private enum class SortMode(val displayName: String) {
        NAME("По названию"),
        PRICE_ASC("↑ дешёвые"),
        PRICE_DESC("↓ дорогие")
    }

    private var sortMode = SortMode.NAME
    private var filterMaxPrice: Int? = null
    private var favoriteIds = setOf<Long>()

    private val adapter by lazy {
        ProductGridAdapter(
            onOpen = { product ->
                openProduct(this, product.id)
            },
            onFavoriteToggle = { product ->
                lifecycleScope.launch {
                    toggleFavorite(product.id, product.name)
                }
            },
            isFavorite = { product ->
                favoriteIds.contains(product.id)
            }
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.includeHeader.setupHeader(this)
        binding.includeFooter.setupFooter(this, null)

        binding.recyclerCatalog.layoutManager = GridLayoutManager(this, 3)
        binding.recyclerCatalog.adapter = adapter

        binding.includeSearch.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                reload()
            }
        })

        binding.btnSort.setOnClickListener {
            showSortDialog()
        }

        binding.btnClearSort.setOnClickListener {
            resetSort()
        }

        binding.btnFilter.setOnClickListener {
            showFilterDialog()
        }

        binding.btnClearFilter.setOnClickListener {
            resetFilter()
        }

        lifecycleScope.launch {
            DatabaseSeeder.seedIfEmpty(db)
            reload()
        }
    }

    // Обновление отображения статуса сортировки
    private fun updateSortStatus() {
        val statusText = when (sortMode) {
            SortMode.NAME -> ""
            SortMode.PRICE_ASC -> "↑ дешёвые"
            SortMode.PRICE_DESC -> "↓ дорогие"
        }
        binding.tvSortStatus.text = statusText
        binding.btnClearSort.visibility = if (sortMode != SortMode.NAME) View.VISIBLE else View.GONE
    }

    // Обновление отображения статуса фильтра
    private fun updateFilterStatus() {
        val statusText = when (filterMaxPrice) {
            null -> ""
            5000 -> "до 5 000 ₽"
            20000 -> "до 20 000 ₽"
            50000 -> "до 50 000 ₽"
            else -> ""
        }
        binding.tvFilterStatus.text = statusText
        binding.btnClearFilter.visibility = if (filterMaxPrice != null) View.VISIBLE else View.GONE
    }

    // Сброс сортировки
    private fun resetSort() {
        sortMode = SortMode.NAME
        updateSortStatus()
        reload()
        Toast.makeText(this, "Сортировка сброшена", Toast.LENGTH_SHORT).show()
    }

    // Сброс фильтра
    private fun resetFilter() {
        filterMaxPrice = null
        updateFilterStatus()
        reload()
        Toast.makeText(this, "Фильтр сброшен", Toast.LENGTH_SHORT).show()
    }

    // ДИАЛОГ СОРТИРОВКИ
    private fun showSortDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_sort, null)
        val radioGroup = dialogView.findViewById<RadioGroup>(R.id.radioGroupSort)
        val btnApply = dialogView.findViewById<Button>(R.id.btnApplySort)
        val btnClear = dialogView.findViewById<Button>(R.id.btnClearSort)

        when (sortMode) {
            SortMode.NAME -> radioGroup.check(R.id.radioName)
            SortMode.PRICE_ASC -> radioGroup.check(R.id.radioPriceAsc)
            SortMode.PRICE_DESC -> radioGroup.check(R.id.radioPriceDesc)
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnApply.setOnClickListener {
            sortMode = when (radioGroup.checkedRadioButtonId) {
                R.id.radioName -> SortMode.NAME
                R.id.radioPriceAsc -> SortMode.PRICE_ASC
                R.id.radioPriceDesc -> SortMode.PRICE_DESC
                else -> SortMode.NAME
            }
            updateSortStatus()
            reload()
            dialog.dismiss()
        }

        btnClear.setOnClickListener {
            sortMode = SortMode.NAME
            updateSortStatus()
            reload()
            dialog.dismiss()
            Toast.makeText(this, "Сортировка сброшена", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    // ДИАЛОГ ФИЛЬТРА
    // ДИАЛОГ ФИЛЬТРА
    private fun showFilterDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_filter, null)
        val seekBar = dialogView.findViewById<SeekBar>(R.id.priceSeekBar)
        val tvMaxPrice = dialogView.findViewById<TextView>(R.id.tvMaxPrice)
        val btnPrice5k = dialogView.findViewById<Button>(R.id.btnPrice5k)
        val btnPrice20k = dialogView.findViewById<Button>(R.id.btnPrice20k)
        val btnPrice50k = dialogView.findViewById<Button>(R.id.btnPrice50k)
        val btnPriceAll = dialogView.findViewById<Button>(R.id.btnPriceAll)
        val btnClear = dialogView.findViewById<Button>(R.id.btnClearFilter)
        val btnApply = dialogView.findViewById<Button>(R.id.btnApplyFilter)

        // Максимальная цена для SeekBar (самый дорогой товар ~ 100 000)
        val maxProductPrice = 100000
        var currentMaxPrice = filterMaxPrice ?: maxProductPrice

        // Устанавливаем прогресс SeekBar (прямое значение, без процентов)
        seekBar.max = maxProductPrice
        seekBar.progress = currentMaxPrice
        tvMaxPrice.text = formatPrice(currentMaxPrice)

        // Обработчик SeekBar
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentMaxPrice = progress
                tvMaxPrice.text = formatPrice(currentMaxPrice)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Быстрые кнопки
        btnPrice5k.setOnClickListener {
            currentMaxPrice = 5000
            seekBar.progress = 5000
            tvMaxPrice.text = formatPrice(5000)
        }

        btnPrice20k.setOnClickListener {
            currentMaxPrice = 20000
            seekBar.progress = 20000
            tvMaxPrice.text = formatPrice(20000)
        }

        btnPrice50k.setOnClickListener {
            currentMaxPrice = 50000
            seekBar.progress = 50000
            tvMaxPrice.text = formatPrice(50000)
        }

        btnPriceAll.setOnClickListener {
            currentMaxPrice = maxProductPrice
            seekBar.progress = maxProductPrice
            tvMaxPrice.text = formatPrice(maxProductPrice)
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnApply.setOnClickListener {
            filterMaxPrice = if (currentMaxPrice >= maxProductPrice) null else currentMaxPrice
            updateFilterStatus()
            reload()
            dialog.dismiss()
            val message = if (filterMaxPrice != null) "Фильтр применён: до ${formatPrice(currentMaxPrice)}" else "Фильтр снят"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        btnClear.setOnClickListener {
            filterMaxPrice = null
            currentMaxPrice = maxProductPrice
            seekBar.progress = maxProductPrice
            tvMaxPrice.text = formatPrice(maxProductPrice)
            updateFilterStatus()
            reload()
            dialog.dismiss()
            Toast.makeText(this, "Фильтр сброшен", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun formatPrice(price: Int): String {
        return when {
            price >= 1000 -> String.format("%,d", price).replace(",", " ") + " ₽"
            else -> "$price ₽"
        }
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        lifecycleScope.launch {
            favoriteIds = db.favoriteDao().getAllProductIds().toSet()

            val base = when (sortMode) {
                SortMode.NAME -> db.productDao().getAllOrderedByName()
                SortMode.PRICE_ASC -> db.productDao().getAllOrderedByPriceAsc()
                SortMode.PRICE_DESC -> db.productDao().getAllOrderedByPriceDesc()
            }

            val q = binding.includeSearch.searchEditText.text?.toString()?.trim().orEmpty()
            val searched = if (q.isEmpty()) base else base.filter { it.name.contains(q, ignoreCase = true) }
            val filtered = filterMaxPrice?.let { max -> searched.filter { it.priceRub <= max } } ?: searched

            adapter.submitList(filtered)
        }
    }

    private suspend fun toggleFavorite(productId: Long, productName: String) {
        val dao = db.favoriteDao()
        if (dao.isFavorite(productId)) {
            dao.deleteByProductId(productId)
            Toast.makeText(this, "$productName удален из избранного", Toast.LENGTH_SHORT).show()
            favoriteIds = favoriteIds.toMutableSet().apply { remove(productId) }
        } else {
            dao.insert(FavoriteItem(productId))
            Toast.makeText(this, "$productName добавлен в избранное", Toast.LENGTH_SHORT).show()
            favoriteIds = favoriteIds.toMutableSet().apply { add(productId) }
        }
        adapter.notifyDataSetChanged()
    }
}