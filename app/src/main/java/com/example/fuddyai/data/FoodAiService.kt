package com.example.fuddyai.data

import android.graphics.Bitmap
import com.example.fuddyai.model.AiAnalysisResult
import com.example.fuddyai.model.DietaryFilter
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.RecipeGenerationRequest
import com.example.fuddyai.model.RecipeSource
import com.example.fuddyai.model.ScanMode
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig

/**
 * Conversational AI chef session interface.
 */
interface ChefChatSession {
    suspend fun sendMessage(text: String, image: Bitmap? = null): String
}

/**
 * Abstraction over AI food analysis, recipe generation, and culinary chat.
 */
interface FoodAiService {
    suspend fun analyzeFoodImage(
        bitmap: Bitmap,
        mode: ScanMode,
        dietaryFilters: List<DietaryFilter>,
        customPrompt: String
    ): AiAnalysisResult

    suspend fun generateRecipe(request: RecipeGenerationRequest): Recipe

    fun startChefChat(): ChefChatSession
}

/**
 * Firebase AI Logic (Gemini) implementation of [FoodAiService].
 */
class FirebaseFoodAiService(
    private val modelName: String = "gemini-flash-latest"
) : FoodAiService {

    private val structuredModel by lazy {
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.7f
            }
        )
    }

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    You are Fuddy, a warm, practical AI Chef and Nutrition Companion.
                    Help users with cooking techniques, ingredient substitutions, meal planning,
                    food safety, baking science, and healthier adjustments.
                    Keep answers clear, well-structured, concise, and immediately actionable in a kitchen.
                    """.trimIndent()
                )
            }
        )
    }

    override suspend fun analyzeFoodImage(
        bitmap: Bitmap,
        mode: ScanMode,
        dietaryFilters: List<DietaryFilter>,
        customPrompt: String
    ): AiAnalysisResult {
        val prompt = buildScanPrompt(mode, dietaryFilters, customPrompt)
        val response = runAiCall {
            structuredModel.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                }
            )
        }
        val raw = response.text?.trim().orEmpty()
        if (raw.isEmpty()) {
            throw IllegalStateException("Empty response from Gemini.")
        }

        return when (mode) {
            ScanMode.NUTRITION_CHECK -> RecipeJsonParser.parseNutritionResponse(raw)
            ScanMode.IDENTIFY_RECIPE, ScanMode.PANTRY_TO_MEAL -> {
                RecipeJsonParser.parseRecipeResponse(raw, source = RecipeSource.SCANNED)
                    ?.let { AiAnalysisResult.RecipeResult(it) }
                    ?: AiAnalysisResult.TextFallback(raw)
            }
        }
    }

    override suspend fun generateRecipe(request: RecipeGenerationRequest): Recipe {
        val prompt = buildGeneratorPrompt(request)
        val response = runAiCall {
            structuredModel.generateContent(prompt)
        }
        val raw = response.text?.trim().orEmpty()
        if (raw.isEmpty()) {
            throw IllegalStateException("Empty response from Gemini.")
        }
        return RecipeJsonParser.parseRecipeResponse(raw, source = RecipeSource.GENERATED)
            ?: throw IllegalStateException("Could not parse recipe structure. Try refining your ingredients.")
    }

    override fun startChefChat(): ChefChatSession {
        return FirebaseChefChatSession(chatModel.startChat())
    }

    internal companion object {
        internal suspend inline fun <T> runAiCall(block: () -> T): T {
            return try {
                block()
            } catch (e: Exception) {
                val msg = e.localizedMessage.orEmpty()
                if (msg.contains("App Check", ignoreCase = true) ||
                    msg.contains("appcheck", ignoreCase = true)
                ) {
                    throw IllegalStateException(
                        "Firebase App Check rejected this debug APK ($msg). " +
                            "In Firebase Console -> App Check -> APIs -> Firebase AI Logic, " +
                            "either set enforcement to Unenforced for testing, or add your Logcat debug token under Apps -> Manage debug tokens.",
                        e
                    )
                }
                throw e
            }
        }
        fun buildScanPrompt(
            mode: ScanMode,
            dietaryFilters: List<DietaryFilter>,
            customPrompt: String
        ): String {
            val dietaryLine = if (dietaryFilters.isEmpty()) {
                "No special dietary restrictions."
            } else {
                "Strictly respect these dietary filters: ${dietaryFilters.joinToString { it.label }}."
            }
            val userNote = if (customPrompt.isBlank()) "" else "\nUser note: $customPrompt"

            return when (mode) {
                ScanMode.IDENTIFY_RECIPE -> """
                    Analyze the food or dish in this image and produce a complete, delicious recipe.
                    $dietaryLine$userNote
                    Respond ONLY with valid JSON matching this schema:
                    ${RECIPE_JSON_SCHEMA}
                """.trimIndent()

                ScanMode.PANTRY_TO_MEAL -> """
                    Identify the visible ingredients in this image and create the best practical recipe using them (plus common pantry staples like oil, salt, pepper, garlic).
                    $dietaryLine$userNote
                    Respond ONLY with valid JSON matching this schema:
                    ${RECIPE_JSON_SCHEMA}
                """.trimIndent()

                ScanMode.NUTRITION_CHECK -> """
                    Identify the food in this image and estimate its nutritional profile per serving.
                    $dietaryLine$userNote
                    Respond ONLY with valid JSON matching this schema:
                    {
                      "dishName": "string",
                      "servingSize": "string (e.g. 1 slice, ~180g)",
                      "nutrition": {
                        "calories": 0,
                        "proteinGrams": 0,
                        "carbsGrams": 0,
                        "fatGrams": 0,
                        "fiberGrams": 0,
                        "summary": "short 1-2 sentence nutrition takeaway"
                      },
                      "highlights": ["key nutritional highlight 1", "highlight 2"],
                      "healthierSwaps": ["practical swap 1", "swap 2"]
                    }
                """.trimIndent()
            }
        }

        fun buildGeneratorPrompt(request: RecipeGenerationRequest): String {
            val ingredientsText = if (request.ingredients.isEmpty()) {
                "chef's choice of fresh everyday ingredients"
            } else {
                request.ingredients.joinToString(", ")
            }
            val dietaryText = if (request.dietaryFilters.isEmpty()) {
                "None"
            } else {
                request.dietaryFilters.joinToString(", ") { it.label }
            }
            val extra = if (request.extraNotes.isBlank()) "" else "\nExtra preferences: ${request.extraNotes}"

            return """
                Create a complete, reliable home-cooking recipe tailored to these preferences:
                - Available ingredients: $ingredientsText
                - Cuisine: ${request.cuisine}
                - Meal type: ${request.mealType}
                - Servings: ${request.servings}
                - Target max total time: ${request.maxTimeMinutes} minutes
                - Dietary requirements: $dietaryText$extra

                Respond ONLY with valid JSON matching this exact schema:
                $RECIPE_JSON_SCHEMA
            """.trimIndent()
        }

        private const val RECIPE_JSON_SCHEMA = """
            {
              "title": "string",
              "description": "1-2 sentence appetizing summary",
              "cuisine": "string",
              "mealType": "Breakfast | Lunch | Dinner | Snack | Dessert",
              "prepTimeMinutes": 10,
              "cookTimeMinutes": 20,
              "servings": 2,
              "difficulty": "Easy | Medium | Hard",
              "dietaryTags": ["Vegetarian", "High-Protein"],
              "ingredients": [
                { "name": "string", "amount": "string", "notes": "optional prep note" }
              ],
              "steps": [
                { "stepNumber": 1, "instruction": "clear step", "durationMinutes": 5 }
              ],
              "nutrition": {
                "calories": 420,
                "proteinGrams": 18,
                "carbsGrams": 45,
                "fatGrams": 16,
                "fiberGrams": 5,
                "summary": "short per-serving nutrition summary"
              },
              "tips": ["helpful chef tip"]
            }
        """
    }
}

private class FirebaseChefChatSession(
    private val chat: Chat
) : ChefChatSession {
    override suspend fun sendMessage(text: String, image: Bitmap?): String {
        val promptContent = content {
            if (image != null) {
                image(image)
            }
            text(text)
        }
        val response = FirebaseFoodAiService.runAiCall {
            chat.sendMessage(promptContent)
        }
        return response.text?.trim().orEmpty().ifEmpty {
            throw IllegalStateException("Chef Fuddy did not return a reply. Please try again.")
        }
    }
}
