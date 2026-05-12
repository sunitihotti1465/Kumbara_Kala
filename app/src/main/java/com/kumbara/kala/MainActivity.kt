package com.kumbara.kala

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kumbara.kala.activities.ArtisanActivity
import com.kumbara.kala.activities.CatalogActivity
import com.kumbara.kala.activities.ProductDetailActivity
import com.kumbara.kala.adapters.CategoryAdapter
import com.kumbara.kala.adapters.FeaturedAdapter
import com.kumbara.kala.data.DataSource
import com.kumbara.kala.databinding.ActivityMainBinding
import com.kumbara.kala.models.Category
import com.kumbara.kala.utils.AnimUtils

/**
 * MainActivity is the home screen — the first screen the user sees.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var featuredAdapter: FeaturedAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        setupCategoriesRecyclerView()
        setupFeaturedRecyclerView()
        setupClickListeners()
    }

    private fun setupCategoriesRecyclerView() {
        val categories = Category.allCategories()
        categoryAdapter = CategoryAdapter(categories) { category ->
            openCatalog(category)
        }

        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupFeaturedRecyclerView() {
        val featuredProducts = DataSource.getFeaturedProducts()
        featuredAdapter = FeaturedAdapter(featuredProducts) { product ->
            openProductDetail(product.id)
        }

        binding.rvFeatured.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = featuredAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.cardArtisanSpotlight.setOnClickListener {
            openArtisanProfile()
        }
    }

    private fun openCatalog(category: Category) {
        startActivity(CatalogActivity.createIntent(this, category))
    }

    private fun openProductDetail(productId: String) {
        startActivity(ProductDetailActivity.createIntent(this, productId))
    }

    private fun openArtisanProfile() {
        startActivity(ArtisanActivity.createIntent(this))
        AnimUtils.slideForward(this)
    }
}