package com.kumbara.kala.models

/**
 * Product represents a single clay item in our catalog.
 *
 * Every field has a default value — this means you can create
 * a Product by specifying only the fields you need:
 *   val p = Product(id = "1", name = "Curd Pot")
 * The rest fill in automatically. Very beginner-friendly.
 */
data class Product(

    // Unique identifier — used to look up a specific product
    // Example: "pot_001"
    val id: String,

    // The product's display name shown on catalog cards
    // Example: "Clay Curd Pot"
    val name: String,

    // A short 1-2 sentence description for catalog cards
    val shortDescription: String = "",

    // Full description shown on the detail screen
    val fullDescription: String = "",

    // Which category this product belongs to
    // Links to our Category enum above
    val category: Category,

    /*
     * WHY Int for image?
     * Android references drawable resources using integer IDs.
     * R.drawable.pot_curd returns an Int at compile time.
     * We store that Int here so any screen can load the image with:
     *   Glide.with(context).load(product.imageResId).into(imageView)
     *
     * Default value: 0 means "no image set yet"
     */
    val imageResId: Int = 0,

    /*
     * WHY List<String> for benefits?
     * Each product has multiple benefit bullet points.
     * Storing them as a list lets us loop through them in the UI
     * and display each one as a separate chip/tag.
     * emptyList() means "no benefits listed yet" — safe default.
     */
    val healthBenefits: List<String> = emptyList(),

    val ecoBenefits: List<String> = emptyList(),

    // The artisan who made this product — links to Artisan data class
    // We store just the ID here, then look up the full Artisan object
    // from DataSource using this ID. This avoids duplicating artisan data.
    val artisanId: String = "",

    // Whether this product appears in the "Featured" section on home screen
    val isFeatured: Boolean = false,

    // Price in rupees — shown on detail screen (no payment, display only)
    val priceRupees: Int = 0

) {
    /*
     * WHY a computed property?
     * This is a property that calculates its value on demand.
     * We combine all benefits into one list for the Story Card generator —
     * it needs a flat list to draw on the canvas, regardless of type.
     * No need to store this separately; it's always derived from the two lists above.
     */
    val allBenefits: List<String>
        get() = healthBenefits + ecoBenefits

    // A formatted price string: 0 becomes "Price on request", others become "₹450"
    val displayPrice: String
        get() = if (priceRupees == 0) "Price on request" else "₹$priceRupees"
}