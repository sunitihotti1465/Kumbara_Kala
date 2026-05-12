package com.kumbara.kala.activities

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.kumbara.kala.R
import com.kumbara.kala.data.DataSource
import com.kumbara.kala.databinding.ActivityProductDetailBinding
import com.kumbara.kala.models.Artisan
import com.kumbara.kala.models.Product
import com.kumbara.kala.utils.AnimUtils
import com.kumbara.kala.utils.ShareResult
import com.kumbara.kala.utils.ShareUtils
import com.kumbara.kala.utils.StoryCardGenerator

/**
 * ProductDetailActivity shows the full product information and
 * hosts the Story Card generation feature.
 */
class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    private var currentProduct: Product? = null
    private var currentArtisan: Artisan? = null
    private var generatedCardBitmap: Bitmap? = null

    companion object {
        private const val KEY_PRODUCT_ID = "key_product_id"

        fun createIntent(context: Context, productId: String): Intent {
            return Intent(context, ProductDetailActivity::class.java).apply {
                putExtra(KEY_PRODUCT_ID, productId)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productId = intent.getStringExtra(KEY_PRODUCT_ID)

        if (productId == null) {
            finish()
            return
        }

        currentProduct = DataSource.getProductById(productId)
        currentProduct?.let { product ->
            currentArtisan = DataSource.getArtisanById(product.artisanId)
            setupToolbar(product)
            populateProductData(product)
            currentArtisan?.let { populateArtisanData(it) }
            setupClickListeners(product)
        } ?: finish()
    }

    private fun setupToolbar(product: Product) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.tvToolbarTitle.text = product.name
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun populateProductData(product: Product) {
        Glide.with(this)
            .load(product.imageResId)
            .centerCrop()
            .placeholder(R.drawable.product_placeholder)
            .into(binding.ivProductHero)

        binding.tvProductName.text = product.name
        binding.tvProductPrice.text = product.displayPrice
        binding.tvProductCategory.text = product.category.displayName
        binding.tvFullDescription.text = product.fullDescription

        if (product.healthBenefits.isNotEmpty()) {
            binding.layoutHealthBenefits.visibility = View.VISIBLE
            product.healthBenefits.forEach { benefit ->
                addBenefitRow(binding.containerHealthBenefits, benefit, isHealth = true)
            }
        } else {
            binding.layoutHealthBenefits.visibility = View.GONE
        }

        if (product.ecoBenefits.isNotEmpty()) {
            binding.layoutEcoBenefits.visibility = View.VISIBLE
            product.ecoBenefits.forEach { benefit ->
                addBenefitRow(binding.containerEcoBenefits, benefit, isHealth = false)
            }
        } else {
            binding.layoutEcoBenefits.visibility = View.GONE
        }
    }

    private fun addBenefitRow(container: LinearLayout, benefitText: String, isHealth: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dpToPx(8) }
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val dot = TextView(this).apply {
            text = "●"
            textSize = 10f
            setTextColor(
                if (isHealth) getColor(R.color.health_orange)
                else getColor(R.color.eco_green)
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = dpToPx(10) }
        }

        val text = TextView(this).apply {
            this.text = benefitText
            textSize = 13f
            setTextColor(getColor(R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        row.addView(dot)
        row.addView(text)
        container.addView(row)
    }

    private fun populateArtisanData(artisan: Artisan) {
        val initials = artisan.name
            .split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

        binding.tvArtisanInitials.text = initials
        binding.tvArtisanName.text = artisan.name
        binding.tvArtisanLocation.text = "${artisan.village}, Karnataka"
    }

    private fun setupClickListeners(product: Product) {
        binding.btnGenerateCard.setOnClickListener {
            AnimUtils.pulse(binding.btnGenerateCard)
            generateStoryCard(product)
        }

        binding.btnShareWhatsApp.setOnClickListener {
            val bitmap = generatedCardBitmap ?: run {
                showSnackbar("Please generate the card first.")
                return@setOnClickListener
            }
            binding.btnShareWhatsApp.text = "⏳  Preparing to share…"
            binding.btnShareWhatsApp.isEnabled = false

            when (ShareUtils.saveAndShare(this, bitmap, product.name)) {
                is ShareResult.SUCCESS -> {
                    binding.btnShareWhatsApp.text = "📲  Share on WhatsApp"
                    binding.btnShareWhatsApp.isEnabled = true
                }
                is ShareResult.SAVE_FAILED -> {
                    binding.btnShareWhatsApp.text = "📲  Share on WhatsApp"
                    binding.btnShareWhatsApp.isEnabled = true
                    showSnackbar("Could not save card. Please free up storage space.")
                }
                is ShareResult.SHARE_FAILED -> {
                    binding.btnShareWhatsApp.text = "📲  Share on WhatsApp"
                    binding.btnShareWhatsApp.isEnabled = true
                    showSnackbar("Sharing failed. Please try again.")
                }
            }
        }

        binding.cardArtisan.setOnClickListener {
            currentArtisan?.let { artisan ->
                startActivity(ArtisanActivity.createIntent(this, artisan.id))
                AnimUtils.slideForward(this)
            }
        }
    }

    private fun showSnackbar(message: String) {
        com.google.android.material.snackbar.Snackbar.make(
            binding.root,
            message,
            com.google.android.material.snackbar.Snackbar.LENGTH_LONG
        ).show()
    }

    private fun generateStoryCard(product: Product) {
        val artisan = currentArtisan ?: return

        binding.btnGenerateCard.text = "⏳  Generating…"
        binding.btnGenerateCard.isEnabled = false

        generatedCardBitmap = StoryCardGenerator.generate(this, product, artisan)
        binding.ivGeneratedCard.setImageBitmap(generatedCardBitmap)

        AnimUtils.fadeIn(binding.layoutCardPreview)

        binding.btnGenerateCard.text = "✨  Regenerate Card"
        binding.btnGenerateCard.isEnabled = true

        binding.root.post {
            (binding.root as? androidx.core.widget.NestedScrollView)
                ?.smoothScrollTo(0, binding.layoutCardPreview.top)
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()
}