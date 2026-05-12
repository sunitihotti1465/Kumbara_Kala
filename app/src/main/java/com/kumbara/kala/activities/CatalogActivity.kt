package com.kumbara.kala.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.kumbara.kala.R
import com.kumbara.kala.adapters.ProductAdapter
import com.kumbara.kala.data.DataSource
import com.kumbara.kala.databinding.ActivityCatalogBinding
import com.kumbara.kala.models.Category
import com.kumbara.kala.utils.AnimUtils

/**
 * CatalogActivity shows a filterable grid of products.
 */
class CatalogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogBinding
    private lateinit var productAdapter: ProductAdapter
    private var selectedCategory: Category? = null
    private var selectedChipView: TextView? = null

    companion object {
        private const val KEY_CATEGORY = "key_category"

        fun createIntent(context: Context, category: Category? = null): Intent {
            return Intent(context, CatalogActivity::class.java).apply {
                putExtra(KEY_CATEGORY, category?.name)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        readCategoryFromIntent()
        setupToolbar()
        setupRecyclerView()
        setupFilterChips()
        loadProducts()
    }

    private fun readCategoryFromIntent() {
        intent.getStringExtra(KEY_CATEGORY)?.let { categoryName ->
            selectedCategory = try {
                Category.valueOf(categoryName)
            } catch (e: IllegalArgumentException) {
                null
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val titleText = if (selectedCategory != null) {
            "${selectedCategory!!.emoji} ${selectedCategory!!.displayName}"
        } else {
            "All Products"
        }
        binding.tvCategoryTitle.text = titleText

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter { product ->
            openProductDetail(product.id)
        }

        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(this@CatalogActivity, 2)
            adapter = productAdapter
            addItemDecoration(GridSpacingItemDecoration(spacing = 8))
        }
    }

    private fun setupFilterChips() {
        val container = binding.chipContainer
        addChip(container, label = "All", category = null)
        Category.allCategories().forEach { category ->
            addChip(
                container = container,
                label = "${category.emoji} ${category.displayName}",
                category = category
            )
        }
    }

    private fun addChip(container: android.widget.LinearLayout, label: String, category: Category?) {
        val chip = TextView(this).apply {
            text = label
            textSize = 12f
            setPadding(dpToPx(14), dpToPx(7), dpToPx(14), dpToPx(7))

            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dpToPx(8)
            }

            setBackgroundResource(R.drawable.chip_inactive_background)
            setTextColor(getColor(R.color.text_secondary))
            isClickable = true
            isFocusable = true

            setOnClickListener {
                selectedCategory = category
                selectedChipView?.let { prev ->
                    prev.setBackgroundResource(R.drawable.chip_inactive_background)
                    prev.setTextColor(getColor(R.color.text_secondary))
                }
                setBackgroundResource(R.drawable.chip_active_background)
                setTextColor(getColor(R.color.text_on_primary))
                selectedChipView = this
                binding.tvCategoryTitle.text = if (category != null) {
                    "${category.emoji} ${category.displayName}"
                } else {
                    "All Products"
                }
                loadProducts()
            }
        }

        if (category == selectedCategory) {
            chip.setBackgroundResource(R.drawable.chip_active_background)
            chip.setTextColor(getColor(R.color.text_on_primary))
            selectedChipView = chip
        }
        container.addView(chip)
    }

    private fun loadProducts() {
        val products = when (selectedCategory) {
            null -> DataSource.getAllProducts()
            else -> DataSource.getProductsByCategory(selectedCategory!!)
        }
        productAdapter.updateProducts(products)
        binding.tvProductCount.text = "${products.size} product${if (products.size != 1) "s" else ""}"

        if (products.isEmpty()) {
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.rvProducts.visibility = View.GONE
        } else {
            binding.layoutEmptyState.visibility = View.GONE
            binding.rvProducts.visibility = View.VISIBLE
        }
    }

    private fun openProductDetail(productId: String) {
        startActivity(ProductDetailActivity.createIntent(this, productId))
        AnimUtils.slideForward(this)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}

class GridSpacingItemDecoration(private val spacing: Int) : androidx.recyclerview.widget.RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: android.graphics.Rect,
        view: View,
        parent: androidx.recyclerview.widget.RecyclerView,
        state: androidx.recyclerview.widget.RecyclerView.State
    ) {
        outRect.left = spacing
        outRect.right = spacing
        outRect.top = spacing
        outRect.bottom = spacing
    }
}