package com.kumbara.kala.data

import com.kumbara.kala.R
import com.kumbara.kala.models.Artisan
import com.kumbara.kala.models.Category
import com.kumbara.kala.models.Product

/**
 * DataSource is the single source of truth for all app data.
 *
 * WHY 'object' instead of 'class'?
 * 'object' in Kotlin = singleton. Only one instance ever exists.
 * You access it anywhere with: DataSource.getAllProducts()
 * No need to create an instance: val ds = DataSource() ← NOT needed
 *
 * In a real app this would be a database or API.
 * For now, we hardcode sample data directly here.
 * This approach is called "local static data" — no internet needed.
 */
object DataSource {

    // ─────────────────────────────────────────────
    // ARTISANS
    // ─────────────────────────────────────────────

    /*
     * WHY 'lazy'?
     * 'by lazy' means this list is created only the first time
     * someone accesses it, not when the app starts.
     * This saves startup time — very important on low-end devices.
     */
    val artisans: List<Artisan> by lazy {
        listOf(

            Artisan(
                id = "artisan_001",
                name = "Ramaiah Kumbara",
                village = "Dharwad",
                district = "Dharwad District, Karnataka",
                yearsOfExperience = 35,
                heritageStory = "My grandfather taught me to feel the earth with my hands before shaping it. " +
                        "Every pot I make carries the memory of his hands guiding mine on the wheel. " +
                        "In our family, we say the clay speaks — you just have to listen. " +
                        "For 35 years I have made pots the old way, without machines, without shortcuts. " +
                        "Each piece is unique, like a fingerprint of the earth.",
                speciality = "Traditional water pots and curd vessels",
                phoneNumber = "+91 94481 23456",
                photoResId = R.drawable.artisan_placeholder,
                awards = "Karnataka Rajyotsava Handicraft Award 2019"
            ),

            Artisan(
                id = "artisan_002",
                name = "Yellamma Halavagi",
                village = "Bijapur",
                district = "Vijayapura District, Karnataka",
                yearsOfExperience = 28,
                heritageStory = "I learned pottery from my mother who learned from her mother. " +
                        "The women of our village have shaped clay for seven generations. " +
                        "My specialty is the festival lamp — each diya I make is a prayer " +
                        "sent into the world with fire. When a family lights my lamp, " +
                        "they are carrying our village's light into their home.",
                speciality = "Festival lamps, diyas, and decorative items",
                phoneNumber = "+91 98456 78901",
                photoResId = R.drawable.artisan_placeholder,
                awards = "State Crafts Exhibition Gold Medal 2021"
            ),

            Artisan(
                id = "artisan_003",
                name = "Basavraj Chimmalagi",
                village = "Gulbarga",
                district = "Kalaburagi District, Karnataka",
                yearsOfExperience = 20,
                heritageStory = "When plastic cups appeared in our village, I was afraid my craft would die. " +
                        "Then I realized — people don't know what they're missing. " +
                        "A clay cup of chai tastes different. It tastes like home. " +
                        "My mission now is to put a clay cup in every modern hand " +
                        "and let them taste the difference themselves.",
                speciality = "Clay utensils, mugs, and kitchen pottery",
                phoneNumber = "+91 90999 11223",
                photoResId = R.drawable.artisan_placeholder,
                awards = ""
            )
        )
    }

    // ─────────────────────────────────────────────
    // PRODUCTS
    // ─────────────────────────────────────────────

    val products: List<Product> by lazy {
        listOf(

            // ── POTS ──────────────────────────────

            Product(
                id = "pot_001",
                name = "Clay Curd Pot",
                shortDescription = "Traditional curd-setting vessel with natural cooling",
                fullDescription = "This handcrafted clay curd pot has been used in Karnataka " +
                        "households for centuries. The micro-porous walls allow gentle " +
                        "evaporation, keeping curd at the perfect temperature for natural " +
                        "fermentation. The result is curd with richer probiotic content " +
                        "than any steel or plastic container can achieve.",
                category = Category.POTS,
                imageResId = R.drawable.product_curd_pot,
                healthBenefits = listOf(
                    "Maintains natural pH balance",
                    "Enhances probiotic content",
                    "No chemical leaching"
                ),
                ecoBenefits = listOf(
                    "100% biodegradable",
                    "Zero carbon in production",
                    "Eco-friendly alternative to plastic"
                ),
                artisanId = "artisan_001",
                isFeatured = true,
                priceRupees = 350
            ),

            Product(
                id = "pot_002",
                name = "Earthen Water Pot",
                shortDescription = "Naturally cool drinking water — no electricity needed",
                fullDescription = "The clay water pot is nature's own refrigerator. " +
                        "The porous surface allows water to seep and evaporate, " +
                        "cooling the remaining water by 5–10°C naturally. " +
                        "Clay also adds beneficial minerals like calcium and iron " +
                        "to the water as it sits.",
                category = Category.POTS,
                imageResId = R.drawable.product_water_pot,
                healthBenefits = listOf(
                    "Keeps water naturally cool",
                    "Adds beneficial minerals",
                    "Alkaline pH — aids digestion"
                ),
                ecoBenefits = listOf(
                    "No electricity required",
                    "Completely biodegradable",
                    "Replaces plastic water bottles"
                ),
                artisanId = "artisan_001",
                isFeatured = true,
                priceRupees = 280
            ),

            Product(
                id = "pot_003",
                name = "Clay Cooking Handi",
                shortDescription = "Traditional slow-cooking vessel for authentic flavours",
                fullDescription = "The clay handi distributes heat evenly and retains moisture, " +
                        "making it perfect for slow cooking dals, curries, and biryanis. " +
                        "Food cooked in clay requires less oil and retains more nutrients " +
                        "than steel or aluminium cookware.",
                category = Category.POTS,
                imageResId = R.drawable.product_cooking_handi,
                healthBenefits = listOf(
                    "Retains 20% more nutrients",
                    "Requires less cooking oil",
                    "Even heat distribution"
                ),
                ecoBenefits = listOf(
                    "No synthetic coatings",
                    "Lasts decades with care",
                    "Naturally non-stick when seasoned"
                ),
                artisanId = "artisan_003",
                isFeatured = false,
                priceRupees = 520
            ),

            // ── LAMPS ─────────────────────────────

            Product(
                id = "lamp_001",
                name = "Festival Diya Set",
                shortDescription = "Handmade earthen diyas for Diwali and daily prayer",
                fullDescription = "Each diya in this set is individually hand-shaped on the wheel " +
                        "and sun-dried for three days before kiln-firing. The wide mouth " +
                        "allows a stable flame that burns cleanly. These diyas have been " +
                        "part of Karnataka festivals for over 400 years.",
                category = Category.LAMPS,
                imageResId = R.drawable.product_diya_set,
                healthBenefits = listOf(
                    "Natural clay — no toxic fumes",
                    "Pure flame — clean burning"
                ),
                ecoBenefits = listOf(
                    "Compostable after use",
                    "Supports local artisans",
                    "Zero plastic waste"
                ),
                artisanId = "artisan_002",
                isFeatured = true,
                priceRupees = 120
            ),

            Product(
                id = "lamp_002",
                name = "Hanging Clay Lantern",
                shortDescription = "Decorative lantern with geometric cutwork patterns",
                fullDescription = "This decorative hanging lantern features intricate hand-cut " +
                        "geometric patterns inspired by Bijapur architecture. When a " +
                        "candle is placed inside, light filters through the patterns, " +
                        "casting beautiful shadows across the room.",
                category = Category.LAMPS,
                imageResId = R.drawable.product_clay_lantern,
                healthBenefits = listOf(
                    "Natural material — no plasticisers",
                    "Calming ambient light"
                ),
                ecoBenefits = listOf(
                    "Handmade — zero machine energy",
                    "Biodegradable at end of life"
                ),
                artisanId = "artisan_002",
                isFeatured = false,
                priceRupees = 450
            ),

            // ── UTENSILS ──────────────────────────

            Product(
                id = "utensil_001",
                name = "Clay Chai Kulhad",
                shortDescription = "Traditional single-use chai cup — earthy aroma included",
                fullDescription = "The kulhad is India's original disposable cup — 100% natural, " +
                        "compostable, and it actually improves the taste of chai. " +
                        "The micro-porous clay absorbs a tiny amount of liquid, " +
                        "creating the unique 'mitti' aroma that chai lovers know and love.",
                category = Category.UTENSILS,
                imageResId = R.drawable.product_kulhad,
                healthBenefits = listOf(
                    "No plastic taste contamination",
                    "Earthen minerals enhance flavour",
                    "Safe for hot liquids"
                ),
                ecoBenefits = listOf(
                    "Compostable within 2 weeks",
                    "Replaces 1000s of plastic cups",
                    "Zero chemical production"
                ),
                artisanId = "artisan_003",
                isFeatured = true,
                priceRupees = 15
            ),

            Product(
                id = "utensil_002",
                name = "Clay Serving Bowl",
                shortDescription = "Deep bowl for salads, curries and traditional meals",
                fullDescription = "This wide, deep serving bowl is ideal for traditional " +
                        "meals served on festive occasions. The rustic texture and " +
                        "warm earth tone make every meal feel like a celebration. " +
                        "Naturally food-safe — no glazes or chemical finishes.",
                category = Category.UTENSILS,
                imageResId = R.drawable.product_clay_bowl,
                healthBenefits = listOf(
                    "Unglazed — fully food safe",
                    "Keeps food warm longer",
                    "No metallic taste"
                ),
                ecoBenefits = listOf(
                    "Made from local Karnataka clay",
                    "Supports zero-waste kitchen"
                ),
                artisanId = "artisan_003",
                isFeatured = false,
                priceRupees = 290
            ),

            // ── DECORATIVE ────────────────────────

            Product(
                id = "decor_001",
                name = "Clay Ganesha Figurine",
                shortDescription = "Eco-friendly Ganesha for festivals and home decor",
                fullDescription = "This hand-sculpted Ganesha figurine is made from natural " +
                        "Karnataka clay with traditional mineral-based colours. " +
                        "Unlike Plaster of Paris idols that pollute water bodies, " +
                        "this figurine dissolves completely and safely in water " +
                        "during Ganesh immersion ceremonies.",
                category = Category.DECORATIVE,
                imageResId = R.drawable.product_ganesha,
                healthBenefits = listOf(
                    "Mineral colours — non-toxic",
                    "Safe for children to handle"
                ),
                ecoBenefits = listOf(
                    "Water-soluble for safe immersion",
                    "Replaces PoP pollution",
                    "Enriches soil after immersion"
                ),
                artisanId = "artisan_002",
                isFeatured = true,
                priceRupees = 650
            ),

            Product(
                id = "decor_002",
                name = "Clay Wall Medallion",
                shortDescription = "Traditional Bidriware-inspired wall decoration",
                fullDescription = "Inspired by the ancient Bidriware craft of North Karnataka, " +
                        "this wall medallion features geometric and floral motifs " +
                        "pressed by hand into the clay before firing. Each piece is " +
                        "unique — the slight imperfections are the signature of " +
                        "human hands, not a factory.",
                category = Category.DECORATIVE,
                imageResId = R.drawable.product_wall_medallion,
                healthBenefits = emptyList(),
                ecoBenefits = listOf(
                    "Natural pigments only",
                    "No synthetic sealants",
                    "Handmade — zero emissions"
                ),
                artisanId = "artisan_001",
                isFeatured = false,
                priceRupees = 890
            )
        )
    }

    // ─────────────────────────────────────────────
    // QUERY FUNCTIONS
    // These are helper functions that Activities and
    // Adapters will call to get the data they need.
    // ─────────────────────────────────────────────

    /** Returns all products */
    fun getAllProducts(): List<Product> = products

    /**
     * Returns products filtered by category.
     * Example: DataSource.getProductsByCategory(Category.POTS)
     * returns [curd pot, water pot, cooking handi]
     */
    fun getProductsByCategory(category: Category): List<Product> {
        return products.filter { it.category == category }
    }

    /**
     * Returns only the featured products for the home screen banner.
     * WHY filter? We don't want to show ALL products on the home screen —
     * just the hand-picked highlights.
     */
    fun getFeaturedProducts(): List<Product> {
        return products.filter { it.isFeatured }
    }

    /**
     * Find a single product by its ID.
     * Used when a user taps a product card — we pass the product ID
     * in the Intent, then look up the full object here.
     * Returns null if no product matches — always handle this safely!
     */
    fun getProductById(id: String): Product? {
        return products.find { it.id == id }
    }

    /**
     * Find a single artisan by their ID.
     * Used on the product detail screen to show "Made by: Ramaiah Kumbara"
     */
    fun getArtisanById(id: String): Artisan? {
        return artisans.find { it.id == id }
    }

    /**
     * Get all products made by a specific artisan.
     * Used on the Artisan Profile screen to show their portfolio.
     */
    fun getProductsByArtisan(artisanId: String): List<Product> {
        return products.filter { it.artisanId == artisanId }
    }

    /** Returns all artisans — used on home screen "Meet the Makers" section */
    fun getAllArtisans(): List<Artisan> = artisans
}