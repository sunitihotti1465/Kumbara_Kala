package com.kumbara.kala.activities

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kumbara.kala.R
import com.kumbara.kala.data.DataSource
import com.kumbara.kala.databinding.ActivityArtisanBinding
import com.kumbara.kala.databinding.ItemArtisanProductBinding
import com.kumbara.kala.models.Artisan
import com.kumbara.kala.models.Product

/**
 * ArtisanActivity — the "Meet the Maker" screen.
 *
 * It can be launched in two ways:
 * 1. From home screen spotlight card → shows first artisan (Ramaiah)
 * 2. From ProductDetailActivity artisan strip → shows that product's artisan
 *
 * The companion object's createIntent() handles both cases.
 */
class ArtisanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArtisanBinding

    companion object {
        private const val KEY_ARTISAN_ID = "key_artisan_id"

        /**
         * Creates a correctly configured Intent.
         * artisanId is optional — if null, shows the first artisan.
         */
        fun createIntent(context: Context, artisanId: String? = null): Intent {
            return Intent(context, ArtisanActivity::class.java).apply {
                putExtra(KEY_ARTISAN_ID, artisanId)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArtisanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Read artisan ID from Intent, or fall back to first artisan
        val artisanId = intent.getStringExtra(KEY_ARTISAN_ID)
        val artisan = if (artisanId != null) {
            DataSource.getArtisanById(artisanId)
        } else {
            DataSource.getAllArtisans().firstOrNull()
        }

        // If somehow no artisan found, close safely
        artisan ?: run { finish(); return }

        setupToolbar()
        populateHeroSection(artisan)
        populateStorySection(artisan)
        setupProductsRecyclerView(artisan)
        setupContactButtons(artisan)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.btnBack.setOnClickListener { finish() }

        // Set the collapsing toolbar title (shown when scrolled up)
        binding.collapsingToolbar.title = "Meet the Maker"
    }

    /**
     * Fills the large collapsing hero section with artisan identity.
     */
    private fun populateHeroSection(artisan: Artisan) {

        // Generate initials — "Ramaiah Kumbara" → "RK"
        val initials = artisan.name
            .split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

        binding.tvHeroInitials.text = initials
        binding.tvHeroName.text = artisan.name
        binding.tvHeroLocation.text = "📍 ${artisan.village}, ${artisan.district}"

        // Experience badge — only show if > 0
        if (artisan.yearsOfExperience > 0) {
            binding.tvHeroExperience.text = "${artisan.yearsOfExperience} yrs experience"
        } else {
            binding.tvHeroExperience.visibility = View.GONE
        }

        // Speciality badge — only show if not empty
        if (artisan.speciality.isNotEmpty()) {
            binding.tvHeroSpeciality.text = artisan.speciality
        } else {
            binding.tvHeroSpeciality.visibility = View.GONE
        }
    }

    /**
     * Fills the heritage story and awards section.
     */
    private fun populateStorySection(artisan: Artisan) {

        // Wrap story text in quotes for the personal letter feel
        binding.tvHeritageStory.text = "\"${artisan.heritageStory}\""

        // Awards strip: show only if awards exist
        if (artisan.awards.isNotEmpty()) {
            binding.layoutAwards.visibility = View.VISIBLE
            binding.tvAwards.text = artisan.awards
        } else {
            binding.layoutAwards.visibility = View.GONE
        }
    }

    /**
     * Sets up the horizontal mini product RecyclerView.
     */
    private fun setupProductsRecyclerView(artisan: Artisan) {

        val artisanProducts = DataSource.getProductsByArtisan(artisan.id)

        /*
         * Inline RecyclerView.Adapter — defined here instead of a
         * separate file because it's only used in this one Activity.
         * For simple, single-use adapters this is clean and concise.
         */
        val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

            inner class VH(val binding: ItemArtisanProductBinding) :
                RecyclerView.ViewHolder(binding.root)

            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                VH(ItemArtisanProductBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false))

            override fun getItemCount() = artisanProducts.size

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val vh = holder as VH
                val product = artisanProducts[position]

                vh.binding.tvArtisanProductName.text = product.name

                Glide.with(vh.binding.root.context)
                    .load(product.imageResId)
                    .centerCrop()
                    .placeholder(R.drawable.product_placeholder)
                    .into(vh.binding.ivArtisanProduct)

                // Tap mini card → open full ProductDetailActivity
                vh.binding.root.setOnClickListener {
                    startActivity(ProductDetailActivity.createIntent(this@ArtisanActivity, product.id))
                }
            }
        }

        binding.rvArtisanProducts.apply {
            layoutManager = LinearLayoutManager(
                this@ArtisanActivity, LinearLayoutManager.HORIZONTAL, false)
            this.adapter = adapter
        }
    }

    /**
     * Wires up the Call and WhatsApp message buttons.
     */
    private fun setupContactButtons(artisan: Artisan) {

        binding.tvPhoneNumber.text = artisan.phoneNumber

        /*
         * Call button — launches the phone dialer with the number pre-filled.
         * Intent.ACTION_DIAL opens the dialer WITHOUT auto-calling.
         * The user still has to tap the green call button themselves.
         * This is intentional: CALL_PHONE permission would be needed
         * to auto-call, and it requires a very specific privacy justification
         * for Play Store approval. DIAL needs no special permission.
         *
         * Uri.parse("tel:+9194481...") is the standard tel: URI format.
         * The phone app recognises this scheme and fills the dial pad.
         */
        binding.btnCallArtisan.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${artisan.phoneNumber.replace(" ", "")}")
            }
            startActivity(dialIntent)
        }

        /*
         * WhatsApp message button — opens a WhatsApp chat directly
         * to the artisan's number without needing them in contacts.
         *
         * WhatsApp's URL scheme: https://wa.me/<number>
         * The number must be in international format without + or spaces.
         * "+91 94481 23456" → "919448123456"
         *
         * We strip all non-digit characters then set the Intent data.
         * ACTION_VIEW with a wa.me URL opens WhatsApp directly.
         */
        binding.btnWhatsAppArtisan.setOnClickListener {
            val cleanNumber = artisan.phoneNumber.replace(Regex("[^0-9]"), "")
            val waIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$cleanNumber")
                `package` = "com.whatsapp"
            }
            try {
                startActivity(waIntent)
            } catch (e: android.content.ActivityNotFoundException) {
                // WhatsApp not installed — open in browser instead
                val browserIntent = Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/$cleanNumber"))
                startActivity(browserIntent)
            }
        }
    }
}