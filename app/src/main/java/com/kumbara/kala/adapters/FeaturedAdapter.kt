package com.kumbara.kala.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kumbara.kala.databinding.ItemFeaturedBinding
import com.kumbara.kala.models.Product

/**
 * FeaturedAdapter binds a List<Product> to the featured products RecyclerView.
 * Same Adapter pattern as CategoryAdapter — study that one first.
 *
 * Key difference: we use Glide to load product images into the ImageView.
 */
class FeaturedAdapter(
    private val products: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<FeaturedAdapter.FeaturedViewHolder>() {

    inner class FeaturedViewHolder(
        private val binding: ItemFeaturedBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {

            // Set the product name
            binding.tvFeaturedName.text = product.name

            // Set the price using our computed property from Phase 2
            // e.g. "₹350" or "Price on request"
            binding.tvFeaturedPrice.text = product.displayPrice

            /*
             * Load the product image using Glide.
             *
             * WHY Glide and not just setImageResource()?
             * setImageResource() runs on the MAIN thread — for large images
             * it can freeze the UI during scrolling. Glide loads images on a
             * background thread and posts the result to the main thread when ready.
             * It also caches images so the same image isn't decoded twice.
             *
             * .with(context)     = give Glide an Android context
             * .load(resId)       = what to load (drawable resource ID from Phase 2)
             * .centerCrop()      = fill the ImageView, cropping edges if needed
             * .placeholder()     = shown while image loads (prevents blank flash)
             * .into(imageView)   = which ImageView to display it in
             */
            Glide.with(binding.root.context)
                .load(product.imageResId)
                .centerCrop()
                .placeholder(com.kumbara.kala.R.drawable.product_placeholder)
                .into(binding.ivFeaturedProduct)

            // Click listener — passes this product back to MainActivity
            binding.root.setOnClickListener {
                onProductClick(product)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeaturedViewHolder {
        val binding = ItemFeaturedBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FeaturedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeaturedViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size
}