package com.kumbara.kala.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kumbara.kala.databinding.ItemCategoryBinding
import com.kumbara.kala.models.Category

/**
 * CategoryAdapter binds a List<Category> to the category RecyclerView.
 *
 * Constructor parameters explained:
 * @param categories  The list of Category enum values to display
 * @param onCategoryClick  A lambda (function) called when user taps a card.
 *   WHY pass a lambda? This keeps the adapter "dumb" — it doesn't know
 *   what should happen when a category is clicked. MainActivity decides
 *   that. This pattern is called "callback" or "listener" pattern.
 *   Example: onCategoryClick(Category.POTS) → MainActivity opens catalog
 */
class CategoryAdapter(
    private val categories: List<Category>,
    private val onCategoryClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    /**
     * ViewHolder holds references to the views INSIDE one card.
     *
     * WHY ViewHolder?
     * Without ViewHolder, RecyclerView would call findViewById() every
     * single time it displays a card. That's slow — especially when
     * scrolling fast. ViewHolder caches the view references so
     * findViewById() is called only ONCE per card, not on every scroll.
     *
     * WHY ViewBinding instead of findViewById?
     * ViewBinding generates a type-safe class from our XML layout.
     * binding.tvCategoryName is guaranteed to exist and be a TextView.
     * With findViewById, you could accidentally cast to the wrong type
     * and crash at runtime. ViewBinding catches mistakes at compile time.
     *
     * @param binding  The ViewBinding object generated from item_category.xml
     */
    inner class CategoryViewHolder(
        private val binding: ItemCategoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        /**
         * bind() fills this card's views with data for one specific Category.
         * Called by onBindViewHolder() for each visible card.
         *
         * @param category  The Category enum value for this position
         */
        fun bind(category: Category) {

            // Set the large emoji text (e.g. "🏺")
            // category.emoji comes from our enum definition in Phase 2
            binding.tvCategoryEmoji.text = category.emoji

            // Set the category name (e.g. "Pots")
            binding.tvCategoryName.text = category.displayName

            // Set the short description (e.g. "Water pots, curd pots…")
            binding.tvCategoryDescription.text = category.description

            /*
             * Set click listener on the entire card.
             * binding.root = the MaterialCardView (the outermost view in item_category.xml)
             *
             * When the user taps, we call onCategoryClick with this category.
             * MainActivity will receive this and open the CatalogActivity.
             *
             * WHY setOnClickListener on root and not on cardCategory?
             * binding.root IS the card (the root view of the item layout).
             * We could also use binding.cardCategory — they refer to the same view.
             * Using root is more conventional in RecyclerView adapters.
             */
            binding.root.setOnClickListener {
                onCategoryClick(category)
            }
        }
    }

    /**
     * onCreateViewHolder is called when RecyclerView needs a NEW card.
     * It inflates (creates) a card view from XML and wraps it in a ViewHolder.
     *
     * WHY LayoutInflater? XML layouts are text files. LayoutInflater
     * reads the XML and creates the actual View objects in memory.
     *
     * @param parent  The RecyclerView itself — needed for layout context
     * @param viewType  Used for multi-type lists (not needed here — we have one type)
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        // Step 1: Get a LayoutInflater from the parent's context
        val inflater = LayoutInflater.from(parent.context)

        /*
         * Step 2: Inflate our item layout using ViewBinding.
         * ItemCategoryBinding.inflate() reads item_category.xml and creates
         * a binding object that holds references to all views in that layout.
         *
         * Parameters:
         * - inflater: creates View objects from XML
         * - parent: the RecyclerView (needed for correct layout params)
         * - attachToParent = false: RecyclerView manages attaching itself
         *   Always false here — RecyclerView adds the view at the right time
         */
        val binding = ItemCategoryBinding.inflate(inflater, parent, false)

        // Step 3: Wrap the binding in our ViewHolder and return it
        return CategoryViewHolder(binding)
    }

    /**
     * onBindViewHolder is called when a card needs to SHOW specific data.
     * RecyclerView REUSES ViewHolders (that's the whole point of "Recycler").
     * A card that scrolled off the top gets reused for new items at the bottom.
     * onBindViewHolder fills it with fresh data each time.
     *
     * @param holder  The ViewHolder to fill with data
     * @param position  The index in our categories list (0, 1, 2, 3)
     */
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        // Get the Category for this position and call bind()
        holder.bind(categories[position])
    }

    /**
     * getItemCount tells RecyclerView how many items are in the list.
     * It uses this to know when to stop creating cards.
     * With 4 categories, this returns 4.
     */
    override fun getItemCount(): Int = categories.size
}