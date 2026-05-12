package com.kumbara.kala.models

/**
 * Artisan represents a traditional potter.
 * The "Meet the Maker" screen displays this data.
 *
 * WHY separate from Product?
 * One artisan makes many products. Storing artisan info
 * inside each Product would duplicate data. Instead, Product
 * stores only artisanId, and we look up the full Artisan
 * object when needed.
 */
data class Artisan(

    // Unique ID — must match the artisanId stored in Product
    // Example: "artisan_001"
    val id: String,

    // Full name of the potter
    val name: String,

    // Village or town where the artisan lives and works
    val village: String,

    // District name — gives geographic context
    val district: String = "",

    // How many years they've been practicing pottery
    val yearsOfExperience: Int = 0,

    /*
     * A multi-line personal story — the emotional core of the
     * "Meet the Maker" screen. This is what makes customers
     * connect with the artisan as a person, not just a seller.
     */
    val heritageStory: String = "",

    // Speciality — what kind of pottery are they known for?
    val speciality: String = "",

    // Phone number — used for the "Call Artisan" button
    // and also printed on the generated Story Card
    val phoneNumber: String = "",

    // Optional photo of the artisan — drawable resource ID
    // Default 0 means we'll show a placeholder avatar
    val photoResId: Int = 0,

    // Awards, recognition, or certifications if any
    val awards: String = ""
)