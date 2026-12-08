package com.example.fuddyai.model

import java.util.UUID

/**
 * Source from which a recipe originated.
 */
enum class RecipeSource(val label: String) {
    SCANNED("Scanned"),
    GENERATED("AI Created"),
    STARTER("Chef Pick")
}

/**
 * Scan analysis modes for the Food & Ingredient Lens.
 */
enum class ScanMode(val title: String, val subtitle: String) {
    IDENTIFY_RECIPE("Dish & Recipe", "Identify food and craft a full recipe"),
    PANTRY_TO_MEAL("Pantry to Meal", "Turn visible ingredients into a meal"),
    NUTRITION_CHECK("Nutrition & Macros", "Estimate calories and macronutrients")
}

/**
 * Common dietary preferences and filters.
 */
enum class DietaryFilter(val label: String) {
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    GLUTEN_FREE("Gluten-Free"),
    DAIRY_FREE("Dairy-Free"),
    HIGH_PROTEIN("High-Protein"),
    LOW_CARB("Low-Carb"),
    QUICK("Under 30 min")
}

data class Ingredient(
    val name: String,
    val amount: String,
    val notes: String = ""
)

data class RecipeStep(
    val stepNumber: Int,
    val instruction: String,
    val durationMinutes: Int? = null
)

data class NutritionInfo(
    val calories: Int = 0,
    val proteinGrams: Int = 0,
    val carbsGrams: Int = 0,
    val fatGrams: Int = 0,
    val fiberGrams: Int = 0,
    val summary: String = ""
) {
    val hasMacros: Boolean
        get() = calories > 0 || proteinGrams > 0 || carbsGrams > 0 || fatGrams > 0
}

data class Recipe(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val cuisine: String = "International",
    val mealType: String = "Main",
    val prepTimeMinutes: Int = 15,
    val cookTimeMinutes: Int = 20,
    val servings: Int = 2,
    val difficulty: String = "Medium",
    val dietaryTags: List<String> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<RecipeStep> = emptyList(),
    val nutrition: NutritionInfo = NutritionInfo(),
    val tips: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val source: RecipeSource = RecipeSource.GENERATED
) {
    val totalTimeMinutes: Int
        get() = prepTimeMinutes + cookTimeMinutes
}

data class RecipeGenerationRequest(
    val ingredients: List<String>,
    val cuisine: String = "Any",
    val mealType: String = "Any",
    val dietaryFilters: List<DietaryFilter> = emptyList(),
    val servings: Int = 2,
    val maxTimeMinutes: Int = 45,
    val extraNotes: String = ""
)

sealed interface AiAnalysisResult {
    data class RecipeResult(val recipe: Recipe) : AiAnalysisResult
    data class NutritionResult(
        val dishName: String,
        val servingSize: String,
        val nutrition: NutritionInfo,
        val highlights: List<String>,
        val healthierSwaps: List<String>
    ) : AiAnalysisResult
    data class TextFallback(val rawText: String) : AiAnalysisResult
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isFromUser: Boolean,
    val timestampMillis: Long = System.currentTimeMillis(),
    val attachedImageLabel: String? = null,
    val isError: Boolean = false
)
