package com.kumbara.kala.models

/**
 * WHY AN ENUM?
 * Enums represent a closed set of named constants.
 * Instead of writing "pots" as a string everywhere (error-prone),
 * we write Category.POTS — the compiler guarantees it's always valid.
 *
 * Each enum value carries three pieces of display data:
 * - displayName  : the text shown on screen in the UI
 * - emoji        : a visual icon shown on category cards
 * - description  : a short line shown below the category name
 */
enum class Category(
    val displayName: String,
    val emoji: String,
    val description: String
) {

    POTS(
        displayName = "Pots",
        emoji = "🏺",
        description = "Water pots, curd pots, cooking vessels"
    ),

    LAMPS(
        displayName = "Lamps",
        emoji = "🪔",
        description = "Diyas, festival lamps, decorative lights"
    ),

    UTENSILS(
        displayName = "Clay Utensils",
        emoji = "🫙",
        description = "Mugs, bowls, plates, cooking pots"
    ),

    DECORATIVE(
        displayName = "Decorative",
        emoji = "🎨",
        description = "Figurines, wall art, gift items"
    );

    /*
     * WHY companion object?
     * companion object is like a static method in Java.
     * This helper lets you find a Category by its name string —
     * useful when reading from saved state or intent extras.
     */
    companion object {
        fun fromDisplayName(name: String): Category? {
            return entries.find { it.displayName == name }
        }

        // Returns all categories as a list — used to build the home screen grid
        fun allCategories(): List<Category> = entries.toList()
    }
}