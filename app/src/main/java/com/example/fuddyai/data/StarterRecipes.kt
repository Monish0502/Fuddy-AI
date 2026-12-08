package com.example.fuddyai.data

import com.example.fuddyai.model.Ingredient
import com.example.fuddyai.model.NutritionInfo
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.RecipeSource
import com.example.fuddyai.model.RecipeStep

/**
 * Curated starter recipes seeded into the user's cookbook on first launch.
 */
object StarterRecipes {
    fun defaults(): List<Recipe> = listOf(
        Recipe(
            id = "starter-garlic-herb-pasta",
            title = "15-Minute Garlic Herb Pasta",
            description = "Silky olive oil, toasted garlic, cherry tomatoes, and fresh basil tossed with al dente spaghetti.",
            cuisine = "Italian",
            mealType = "Dinner",
            prepTimeMinutes = 5,
            cookTimeMinutes = 12,
            servings = 2,
            difficulty = "Easy",
            dietaryTags = listOf("Vegetarian", "Under 30 min"),
            ingredients = listOf(
                Ingredient("Spaghetti", "200 g"),
                Ingredient("Extra-virgin olive oil", "3 tbsp"),
                Ingredient("Garlic cloves", "4 cloves", "thinly sliced"),
                Ingredient("Cherry tomatoes", "1 cup", "halved"),
                Ingredient("Fresh basil leaves", "1/2 cup", "torn"),
                Ingredient("Red pepper flakes", "1/4 tsp", "optional"),
                Ingredient("Parmesan cheese", "1/4 cup", "grated")
            ),
            steps = listOf(
                RecipeStep(1, "Bring a large pot of salted water to a boil and cook spaghetti until al dente.", durationMinutes = 9),
                RecipeStep(2, "Warm olive oil over medium-low heat and gently toast sliced garlic with red pepper flakes until fragrant.", durationMinutes = 2),
                RecipeStep(3, "Add halved cherry tomatoes and a splash of pasta water, simmering until tomatoes soften.", durationMinutes = 3),
                RecipeStep(4, "Toss drained pasta with the sauce, fresh basil, and parmesan off the heat; season to taste.")
            ),
            nutrition = NutritionInfo(
                calories = 480,
                proteinGrams = 16,
                carbsGrams = 62,
                fatGrams = 19,
                fiberGrams = 4,
                summary = "Balanced quick vegetarian pasta rich in monounsaturated fats."
            ),
            tips = listOf(
                "Reserve 1/2 cup starchy pasta water to make the sauce glossy.",
                "Keep garlic on medium-low heat so it stays sweet and golden rather than bitter."
            ),
            isFavorite = true,
            source = RecipeSource.STARTER
        ),
        Recipe(
            id = "starter-berry-oat-pancakes",
            title = "Fluffy Berry Oat Pancakes",
            description = "Wholesome oat-and-yogurt pancakes studded with juicy blueberries and a touch of vanilla.",
            cuisine = "American",
            mealType = "Breakfast",
            prepTimeMinutes = 8,
            cookTimeMinutes = 10,
            servings = 2,
            difficulty = "Easy",
            dietaryTags = listOf("Vegetarian", "High-Protein", "Under 30 min"),
            ingredients = listOf(
                Ingredient("Rolled oats", "1 cup", "blended into flour"),
                Ingredient("Greek yogurt", "1/2 cup"),
                Ingredient("Eggs", "2 large"),
                Ingredient("Milk or oat milk", "1/3 cup"),
                Ingredient("Baking powder", "1 tsp"),
                Ingredient("Vanilla extract", "1 tsp"),
                Ingredient("Fresh blueberries", "3/4 cup")
            ),
            steps = listOf(
                RecipeStep(1, "Blend rolled oats into a fine flour, then whisk with baking powder and a pinch of salt."),
                RecipeStep(2, "In a second bowl, whisk eggs, Greek yogurt, milk, and vanilla until smooth."),
                RecipeStep(3, "Fold dry ingredients into wet batter and gently stir in blueberries; let rest 3 minutes.", durationMinutes = 3),
                RecipeStep(4, "Cook 1/4-cup scoops on a lightly oiled skillet over medium heat until bubbles form, then flip.", durationMinutes = 4)
            ),
            nutrition = NutritionInfo(
                calories = 370,
                proteinGrams = 21,
                carbsGrams = 46,
                fatGrams = 11,
                fiberGrams = 6,
                summary = "High-protein, whole-grain breakfast with slow-release carbs."
            ),
            tips = listOf(
                "Wait for small bubbles to pop on top before flipping so pancakes stay fluffy."
            ),
            isFavorite = false,
            source = RecipeSource.STARTER
        )
    )
}
