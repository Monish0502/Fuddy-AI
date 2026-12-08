package com.example.fuddyai

import com.example.fuddyai.data.RecipeJsonParser
import com.example.fuddyai.data.StarterRecipes
import com.example.fuddyai.model.AiAnalysisResult
import com.example.fuddyai.model.RecipeSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeJsonParserTest {

    @Test
    fun parseRecipeResponse_parsesFencedJsonAndStringNumbers() {
        val raw = """
            ```json
            {
              "title": "Spicy Chickpea Bowl",
              "description": "Crispy roasted chickpeas with tahini drizzle.",
              "cuisine": "Mediterranean",
              "mealType": "Lunch",
              "prepTimeMinutes": "10 mins",
              "cookTimeMinutes": 20,
              "servings": 2,
              "difficulty": "Easy",
              "dietaryTags": ["Vegan", "High-Protein"],
              "ingredients": [
                { "name": "Chickpeas", "amount": "1 can", "notes": "drained" },
                "Olive oil"
              ],
              "steps": [
                { "stepNumber": 1, "instruction": "Roast chickpeas until crisp.", "durationMinutes": 20 }
              ],
              "nutrition": {
                "calories": 410,
                "proteinGrams": 17,
                "carbsGrams": 48,
                "fatGrams": 15,
                "fiberGrams": 11,
                "summary": "Fiber-rich plant protein bowl."
              },
              "tips": ["Pat chickpeas dry before roasting."]
            }
            ```
        """.trimIndent()

        val recipe = RecipeJsonParser.parseRecipeResponse(raw, source = RecipeSource.SCANNED)
        assertNotNull(recipe)
        recipe!!
        assertEquals("Spicy Chickpea Bowl", recipe.title)
        assertEquals(10, recipe.prepTimeMinutes)
        assertEquals(20, recipe.cookTimeMinutes)
        assertEquals(30, recipe.totalTimeMinutes)
        assertEquals(RecipeSource.SCANNED, recipe.source)
        assertEquals(2, recipe.ingredients.size)
        assertEquals("Olive oil", recipe.ingredients[1].name)
        assertEquals(1, recipe.steps.size)
        assertEquals(20, recipe.steps[0].durationMinutes)
        assertEquals(410, recipe.nutrition.calories)
    }

    @Test
    fun parseRecipeResponse_returnsNullForInvalidJson() {
        val result = RecipeJsonParser.parseRecipeResponse("Just a plain text paragraph with no JSON.")
        assertNull(result)
    }

    @Test
    fun parseNutritionResponse_parsesStructuredMacrosAndFallsBackOnPlainText() {
        val json = """
            {
              "dishName": "Blueberry Muffin",
              "servingSize": "1 medium muffin (110g)",
              "nutrition": {
                "calories": 340,
                "proteinGrams": 5,
                "carbsGrams": 52,
                "fatGrams": 13,
                "fiberGrams": 2,
                "summary": "Moderate-calorie sweet baked good."
              },
              "highlights": ["Source of quick carbohydrates"],
              "healthierSwaps": ["Use whole wheat pastry flour and Greek yogurt"]
            }
        """.trimIndent()

        val parsed = RecipeJsonParser.parseNutritionResponse(json)
        assertTrue(parsed is AiAnalysisResult.NutritionResult)
        val nutrition = parsed as AiAnalysisResult.NutritionResult
        assertEquals("Blueberry Muffin", nutrition.dishName)
        assertEquals(340, nutrition.nutrition.calories)
        assertEquals(1, nutrition.healthierSwaps.size)

        val fallback = RecipeJsonParser.parseNutritionResponse("Not JSON")
        assertTrue(fallback is AiAnalysisResult.TextFallback)
    }

    @Test
    fun encodeAndDecodeRecipeList_roundTripsCleanly() {
        val original = StarterRecipes.defaults()
        val encoded = RecipeJsonParser.encodeRecipeList(original)
        val decoded = RecipeJsonParser.decodeRecipeList(encoded)

        assertEquals(original.size, decoded.size)
        assertEquals(original[0].id, decoded[0].id)
        assertEquals(original[0].title, decoded[0].title)
        assertEquals(original[0].ingredients.size, decoded[0].ingredients.size)
        assertEquals(original[1].nutrition.calories, decoded[1].nutrition.calories)
    }
}
