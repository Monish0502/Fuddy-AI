package com.example.fuddyai

import android.graphics.Bitmap
import com.example.fuddyai.data.ChefChatSession
import com.example.fuddyai.data.FoodAiService
import com.example.fuddyai.data.LocalRecipeRepository
import com.example.fuddyai.model.AiAnalysisResult
import com.example.fuddyai.model.DietaryFilter
import com.example.fuddyai.model.Ingredient
import com.example.fuddyai.model.NutritionInfo
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.RecipeGenerationRequest
import com.example.fuddyai.model.ScanMode
import com.example.fuddyai.util.RecipeFormatter
import com.example.fuddyai.viewmodel.ChatViewModel
import com.example.fuddyai.viewmodel.GeneratorUiResult
import com.example.fuddyai.viewmodel.GeneratorViewModel
import com.example.fuddyai.viewmodel.SavedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun generatorViewModel_addsIngredientsGeneratesAndSavesRecipe() = runTest(testDispatcher) {
        val repo = LocalRecipeRepository(tempFolder.newFolder("gen"), seedDefaults = false)
        val fakeAi = FakeFoodAiService()
        val vm = GeneratorViewModel(fakeAi, repo, ioDispatcher = testDispatcher)

        vm.updateIngredientInput("eggs, spinach, Eggs")
        vm.addIngredient()
        assertEquals(listOf("eggs", "spinach"), vm.state.value.ingredients)

        vm.toggleDietaryFilter(DietaryFilter.HIGH_PROTEIN)
        vm.generateRecipe()
        advanceUntilIdle()

        val result = vm.state.value.resultState
        assertTrue(result is GeneratorUiResult.Success)
        val recipe = (result as GeneratorUiResult.Success).recipe
        assertEquals("Herb Spinach Omelette", recipe.title)

        vm.saveRecipe(recipe)
        assertTrue(recipe.id in vm.state.value.savedRecipeIds)
        assertEquals(1, repo.recipes.value.size)
    }

    @Test
    fun chatViewModel_sendsAndResetsConversation() = runTest(testDispatcher) {
        val fakeAi = FakeFoodAiService()
        val vm = ChatViewModel(fakeAi, ioDispatcher = testDispatcher)

        vm.updateDraft("What substitutes for buttermilk?")
        vm.sendMessage()
        advanceUntilIdle()

        val messages = vm.state.value.messages
        assertEquals(3, messages.size)
        assertTrue(messages[1].isFromUser)
        assertEquals("Use milk plus 1 tbsp lemon juice.", messages[2].text)

        vm.clearChat()
        assertEquals(1, vm.state.value.messages.size)
    }

    @Test
    fun savedViewModel_filtersBySearchFavoritesAndDietaryTag() = runTest(testDispatcher) {
        val repo = LocalRecipeRepository(tempFolder.newFolder("saved"), seedDefaults = true)
        val vm = SavedViewModel(repo)

        val initial = vm.state.first { it.recipes.size == 2 }
        assertEquals(2, initial.recipes.size)

        vm.toggleFavoritesOnly()
        val favOnly = vm.state.first { it.favoritesOnly && it.recipes.size == 1 }
        assertEquals("15-Minute Garlic Herb Pasta", favOnly.recipes.first().title)

        vm.toggleFavoritesOnly()
        vm.updateSearchQuery("blueberries")
        val byIngredient = vm.state.first { !it.favoritesOnly && it.searchQuery == "blueberries" && it.recipes.size == 1 }
        assertEquals("Fluffy Berry Oat Pancakes", byIngredient.recipes.first().title)
    }

    @Test
    fun recipeFormatter_formatsShareTextCleanly() {
        val recipe = Recipe(
            title = "Avocado Toast",
            cuisine = "Modern",
            mealType = "Breakfast",
            prepTimeMinutes = 5,
            cookTimeMinutes = 5,
            servings = 1,
            ingredients = listOf(Ingredient("Sourdough", "2 slices")),
            nutrition = NutritionInfo(calories = 310, proteinGrams = 9, carbsGrams = 32, fatGrams = 16)
        )
        val shared = RecipeFormatter.toShareText(recipe)
        assertTrue(shared.contains("Avocado Toast"))
        assertTrue(shared.contains("310 kcal"))
        assertTrue(shared.contains("2 slices Sourdough"))
    }

    private class FakeFoodAiService : FoodAiService {
        override suspend fun analyzeFoodImage(
            bitmap: Bitmap,
            mode: ScanMode,
            dietaryFilters: List<DietaryFilter>,
            customPrompt: String
        ): AiAnalysisResult = AiAnalysisResult.TextFallback("Unused")

        override suspend fun generateRecipe(request: RecipeGenerationRequest): Recipe = Recipe(
            id = "gen-1",
            title = "Herb Spinach Omelette",
            cuisine = request.cuisine,
            mealType = request.mealType,
            servings = request.servings
        )

        override fun startChefChat(): ChefChatSession = object : ChefChatSession {
            override suspend fun sendMessage(text: String, image: Bitmap?): String {
                return "Use milk plus 1 tbsp lemon juice."
            }
        }
    }
}
