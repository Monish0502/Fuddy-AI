package com.example.fuddyai.data

import com.example.fuddyai.model.AiAnalysisResult
import com.example.fuddyai.model.Ingredient
import com.example.fuddyai.model.NutritionInfo
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.RecipeSource
import com.example.fuddyai.model.RecipeStep
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Parses AI-generated JSON responses and serializes/deserializes local recipe storage.
 */
object RecipeJsonParser {

    fun stripMarkdownFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewline = trimmed.indexOf('\n')
        val withoutStart = if (firstNewline != -1) trimmed.substring(firstNewline + 1) else trimmed.removePrefix("```")
        val lastFence = withoutStart.lastIndexOf("```")
        return if (lastFence != -1) withoutStart.substring(0, lastFence).trim() else withoutStart.trim()
    }

    fun parseRecipeResponse(
        rawText: String,
        source: RecipeSource = RecipeSource.GENERATED
    ): Recipe? {
        val cleaned = extractJsonObject(rawText) ?: return null
        return runCatching {
            val obj = JSONObject(cleaned)
            recipeFromJson(obj, fallbackSource = source)
        }.getOrNull()?.takeIf { it.title.isNotBlank() }
    }

    fun parseNutritionResponse(rawText: String): AiAnalysisResult {
        val cleaned = extractJsonObject(rawText) ?: return AiAnalysisResult.TextFallback(rawText)
        return runCatching {
            val obj = JSONObject(cleaned)
            val dishName = obj.optString("dishName", "").ifBlank {
                obj.optString("title", "Analyzed Dish")
            }
            val servingSize = obj.optString("servingSize", "1 serving")
            val nutritionObj = obj.optJSONObject("nutrition") ?: obj
            val nutrition = nutritionFromJson(nutritionObj)
            val highlights = stringListFromJson(obj.optJSONArray("highlights"))
            val swaps = stringListFromJson(obj.optJSONArray("healthierSwaps"))
            if (!nutrition.hasMacros && dishName == "Analyzed Dish") {
                AiAnalysisResult.TextFallback(rawText)
            } else {
                AiAnalysisResult.NutritionResult(
                    dishName = dishName,
                    servingSize = servingSize,
                    nutrition = nutrition,
                    highlights = highlights,
                    healthierSwaps = swaps
                )
            }
        }.getOrElse { AiAnalysisResult.TextFallback(rawText) }
    }

    fun encodeRecipeList(recipes: List<Recipe>): String {
        val array = JSONArray()
        recipes.forEach { array.put(recipeToJson(it)) }
        return array.toString(2)
    }

    fun decodeRecipeList(jsonText: String): List<Recipe> {
        if (jsonText.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(jsonText)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(recipeFromJson(obj, fallbackSource = RecipeSource.STARTER))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun extractJsonObject(raw: String): String? {
        val stripped = stripMarkdownFences(raw)
        if (stripped.startsWith("{") && stripped.endsWith("}")) return stripped
        val start = stripped.indexOf('{')
        val end = stripped.lastIndexOf('}')
        if (start == -1 || end <= start) return null
        return stripped.substring(start, end + 1)
    }

    private fun recipeToJson(recipe: Recipe): JSONObject = JSONObject().apply {
        put("id", recipe.id)
        put("title", recipe.title)
        put("description", recipe.description)
        put("cuisine", recipe.cuisine)
        put("mealType", recipe.mealType)
        put("prepTimeMinutes", recipe.prepTimeMinutes)
        put("cookTimeMinutes", recipe.cookTimeMinutes)
        put("servings", recipe.servings)
        put("difficulty", recipe.difficulty)
        put("dietaryTags", JSONArray(recipe.dietaryTags))
        put("ingredients", JSONArray().apply {
            recipe.ingredients.forEach { ing ->
                put(JSONObject().apply {
                    put("name", ing.name)
                    put("amount", ing.amount)
                    put("notes", ing.notes)
                })
            }
        })
        put("steps", JSONArray().apply {
            recipe.steps.forEach { step ->
                put(JSONObject().apply {
                    put("stepNumber", step.stepNumber)
                    put("instruction", step.instruction)
                    if (step.durationMinutes != null) {
                        put("durationMinutes", step.durationMinutes)
                    }
                })
            }
        })
        put("nutrition", JSONObject().apply {
            put("calories", recipe.nutrition.calories)
            put("proteinGrams", recipe.nutrition.proteinGrams)
            put("carbsGrams", recipe.nutrition.carbsGrams)
            put("fatGrams", recipe.nutrition.fatGrams)
            put("fiberGrams", recipe.nutrition.fiberGrams)
            put("summary", recipe.nutrition.summary)
        })
        put("tips", JSONArray(recipe.tips))
        put("isFavorite", recipe.isFavorite)
        put("createdAtMillis", recipe.createdAtMillis)
        put("source", recipe.source.name)
    }

    private fun recipeFromJson(obj: JSONObject, fallbackSource: RecipeSource): Recipe {
        val ingredients = parseIngredients(obj.optJSONArray("ingredients"))
        val steps = parseSteps(obj.optJSONArray("steps"))
        val sourceName = obj.optString("source", fallbackSource.name)
        val source = RecipeSource.entries.firstOrNull { it.name == sourceName } ?: fallbackSource

        return Recipe(
            id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
            title = obj.optString("title", "").trim(),
            description = obj.optString("description", "").trim(),
            cuisine = obj.optString("cuisine", "International").ifBlank { "International" },
            mealType = obj.optString("mealType", "Main").ifBlank { "Main" },
            prepTimeMinutes = obj.optIntSafe("prepTimeMinutes", 15),
            cookTimeMinutes = obj.optIntSafe("cookTimeMinutes", 20),
            servings = obj.optIntSafe("servings", 2).coerceAtLeast(1),
            difficulty = obj.optString("difficulty", "Medium").ifBlank { "Medium" },
            dietaryTags = stringListFromJson(obj.optJSONArray("dietaryTags")),
            ingredients = ingredients,
            steps = steps,
            nutrition = obj.optJSONObject("nutrition")?.let(::nutritionFromJson) ?: NutritionInfo(),
            tips = stringListFromJson(obj.optJSONArray("tips")),
            isFavorite = obj.optBoolean("isFavorite", false),
            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
            source = source
        )
    }

    private fun parseIngredients(array: JSONArray?): List<Ingredient> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                when (val item = array.opt(i)) {
                    is JSONObject -> {
                        val name = item.optString("name", "").trim()
                        if (name.isNotEmpty()) {
                            add(
                                Ingredient(
                                    name = name,
                                    amount = item.optString("amount", "").trim(),
                                    notes = item.optString("notes", "").trim()
                                )
                            )
                        }
                    }
                    is String -> {
                        if (item.isNotBlank()) {
                            add(Ingredient(name = item.trim(), amount = ""))
                        }
                    }
                }
            }
        }
    }

    private fun parseSteps(array: JSONArray?): List<RecipeStep> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                when (val item = array.opt(i)) {
                    is JSONObject -> {
                        val instruction = item.optString("instruction", "").trim()
                        if (instruction.isNotEmpty()) {
                            val duration = if (item.has("durationMinutes") && !item.isNull("durationMinutes")) {
                                item.optIntSafe("durationMinutes", 0).takeIf { it > 0 }
                            } else {
                                null
                            }
                            add(
                                RecipeStep(
                                    stepNumber = item.optIntSafe("stepNumber", i + 1),
                                    instruction = instruction,
                                    durationMinutes = duration
                                )
                            )
                        }
                    }
                    is String -> {
                        if (item.isNotBlank()) {
                            add(RecipeStep(stepNumber = i + 1, instruction = item.trim()))
                        }
                    }
                }
            }
        }
    }

    private fun nutritionFromJson(obj: JSONObject): NutritionInfo = NutritionInfo(
        calories = obj.optIntSafe("calories", 0),
        proteinGrams = obj.optIntSafe("proteinGrams", 0),
        carbsGrams = obj.optIntSafe("carbsGrams", 0),
        fatGrams = obj.optIntSafe("fatGrams", 0),
        fiberGrams = obj.optIntSafe("fiberGrams", 0),
        summary = obj.optString("summary", "").trim()
    )

    private fun stringListFromJson(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val text = array.optString(i, "").trim()
                if (text.isNotEmpty()) add(text)
            }
        }
    }

    private fun JSONObject.optIntSafe(key: String, default: Int): Int {
        if (!has(key) || isNull(key)) return default
        return when (val value = opt(key)) {
            is Number -> value.toInt()
            is String -> value.filter { it.isDigit() }.toIntOrNull() ?: default
            else -> default
        }
    }
}
