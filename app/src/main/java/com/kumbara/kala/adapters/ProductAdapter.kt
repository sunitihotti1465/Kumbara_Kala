package com.kumbara.kala.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kumbara.kala.R
import com.kumbara.kala.databinding.ItemProductBinding
import com.kumbara.kala.models.Product

/**
 * ProductAdapter binds a List<Product> to the 2-column grid RecyclerView.
 *
 * Key differences from CategoryAdapter (Phase 3):
 * 1. Uses DiffUtil for smart, animated list updates when filter changes
 * 2. Loads images with Glide (not just emoji text)
 * 3. The list is mutable — updateProducts() replaces it when user filters
 *
 * @param onProductClick  Lambda called with the tapped Product object.
 *   CatalogActivity uses this to open ProductDetailActivity.
 */
class ProductAdapter(
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    /*
     * WHY private mutable list here, not in constructor?
     * CategoryAdapter received a fixed list at construction time.
     * ProductAdapter's list changes when the user taps a filter chip.
     * So we start with an empty list and replace it via updateProducts().
     *
     * 'private set' means: this class can change currentProducts,
     * but outside code can only READ it, not replace it directly.
     * This protects the adapter from accidental external mutation.
     */
    private var currentProducts: List<Product> = emptyList()
        private set

    /**
     * Updates the displayed product list using DiffUtil for smooth animation.
     *
     * WHY DiffUtil instead of just reassigning the list?
     * Without DiffUtil:
     *   currentProducts = newProducts
     *   notifyDataSetChanged()  ← redraws ALL cards, no animation
     *
     * With DiffUtil:
     *   It compares old vs new lists item by item.
     *   Cards that didn't change stay still.
     *   New cards animate in. Removed cards animate out.
     *   The user sees a smooth, polished transition.
     *
     * @param newProducts  The replacement list (e.g. all POTS products)
     */
    fun updateProducts(newProducts: List<Product>) {
        /*
         * Step 1: Create a DiffUtil.Callback that defines how to compare items.
         * ProductDiffCallback (defined below this class) implements
         * the comparison logic.
         */
        val diffCallback = ProductDiffCallback(currentProducts, newProducts)

        /*
         * Step 2: DiffUtil.calculateDiff() runs the comparison algorithm.
         * It returns a DiffResult object containing the minimal set of
         * changes needed to transform the old list into the new one.
         * This runs synchronously — for large lists (1000+ items) you'd
         * run it on a background thread, but our list is small.
         */
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        // Step 3: Replace our list with the new one
        currentProducts = newProducts

        /*
         * Step 4: dispatchUpdatesTo(this) applies the diff result to the adapter.
         * It calls the appropriate notifyItem*() methods automatically —
         * notifyItemInserted(), notifyItemRemoved(), notifyItemChanged() —
         * with the exact positions that changed.
         * RecyclerView animates these changes smoothly.
         */
        diffResult.dispatchUpdatesTo(this)
    }

    // ── ViewHolder ─────────────────────────────────────────────────────

    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {

            // Product name
            binding.tvProductName.text = product.name

            // Short description (1-2 sentences from DataSource)
            binding.tvProductShortDesc.text = product.shortDescription

            // Price — uses the computed property from our Product data class
            // Outputs "₹350" or "Price on request"
            binding.tvProductPrice.text = product.displayPrice

            // Category label on the image badge
            // .name gives the enum constant name e.g. "POTS"
            // We use displayName for human-readable text e.g. "Pots"
            binding.tvProductCategory.text = product.category.displayName

            /*
             * Load product image with Glide.
             *
             * .load(product.imageResId) — loads from our @drawable resource
             * .centerCrop() — fills the ImageView frame, cropping edges
             * .placeholder() — shown instantly while real image loads,
             *   prevents the jarring "blank then image" flash
             * .error() — shown if the image fails to load (network error etc.)
             *   Using same placeholder as fallback keeps UI consistent
             * .into() — the ImageView to display the result in
             */
            Glide.with(binding.root.context)
                .load(product.imageResId)
                .centerCrop()
                .placeholder(R.drawable.product_placeholder)
                .error(R.drawable.product_placeholder)
                .into(binding.ivProduct)

            /*
             * Click listener on the entire card.
             * Passes the full Product object back to CatalogActivity
             * via the onProductClick lambda we received in the constructor.
             */
            binding.root.setOnClickListener {
                onProductClick(product)
            }
        }
    }

    // ── Standard RecyclerView overrides ────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(currentProducts[position])
    }

    override fun getItemCount(): Int = currentProducts.size
}

// ── DiffUtil Callback ───────────────────────────────────────────────────

/**
 * ProductDiffCallback tells DiffUtil how to compare two Product items.
 *
 * DiffUtil needs to know two things:
 * 1. areItemsTheSame   — are these two entries the SAME product?
 *    (used to decide if a card moved, was added, or was removed)
 * 2. areContentsTheSame — if they're the same product, did its DATA change?
 *    (used to decide if a card needs to be redrawn)
 *
 * WHY a separate class outside the adapter?
 * Kotlin requires DiffUtil.Callback to be an open class.
 * It can't be an inner class of a non-open class.
 * So we define it at the file level — still in the same file for tidiness.
 */
class ProductDiffCallback(
    private val oldList: List<Product>,
    private val newList: List<Product>
) : DiffUtil.Callback() {

    // Required: tell DiffUtil how many items are in each list
    override fun getOldListSize(): Int = oldList.size
    override fun getNewListSize(): Int = newList.size

    /**
     * Are these two positions representing the SAME product?
     * We compare by unique ID — not by name or position.
     * WHY ID and not position? Position changes when the list is filtered.
     * ID is stable — "pot_001" is always the curd pot regardless of where
     * it appears in the list.
     */
    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id == newList[newItemPosition].id
    }

    /**
     * Same item — but did its content change?
     * Data classes auto-generate equals() that compares ALL fields.
     * So product1 == product2 is true only if every single field matches.
     * This means if we update an artisan name or price, DiffUtil
     * will detect the change and redraw just that card.
     */
    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition] == newList[newItemPosition]
    }
}