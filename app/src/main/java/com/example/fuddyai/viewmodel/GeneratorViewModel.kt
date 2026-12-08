package com.example.fuddyai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fuddyai.data.FoodAiService
import com.example.fuddyai.data.RecipeRepository
import com.example.fuddyai.model.DietaryFilter
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.RecipeGenerationRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GeneratorUiResult {
    data object Idle : GeneratorUiResult
    data object Loading : GeneratorUiResult
    data class Success(val recipe: Recipe) : GeneratorUiResult
    data class Error(val message: String) : GeneratorUiResult
}

data class GeneratorScreenState(
    val ingredientInput: String = "",
    val ingredients: List<String> = emptyList(),
    val selectedCuisine: String = "Any",
    val selectedMealType: String = "Any",
    val selectedDietaryFilters: Set<DietaryFilter> = emptySet(),
    val servings: Int = 2,
    val maxTimeMinutes: Int = 45,
    val extraNotes: String = "",
    val resultState: GeneratorUiResult = GeneratorUiResult.Idle,
    val savedRecipeIds: Set<String> = emptySet()
)

class GeneratorViewModel(
    private val aiService: FoodAiService,
    private val recipeRepository: RecipeRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(GeneratorScreenState())
    val state: StateFlow<GeneratorScreenState> = _state.asStateFlow()

    fun updateIngredientInput(value: String) {
        _state.update { it.copy(ingredientInput = value) }
    }

    fun addIngredient(rawIngredient: String = _state.value.ingredientInput) {
        val parts = rawIngredient.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (parts.isEmpty()) return

        _state.update { current ->
            val merged = (current.ingredients + parts).distinctBy { it.lowercase() }
            current.copy(
                ingredients = merged,
                ingredientInput = if (rawIngredient == current.ingredientInput) "" else current.ingredientInput
            )
        }
    }

    fun removeIngredient(ingredient: String) {
        _state.update { current ->
            current.copy(ingredients = current.ingredients.filterNot { it == ingredient })
        }
    }

    fun selectCuisine(cuisine: String) {
        _state.update { it.copy(selectedCuisine = cuisine) }
    }

    fun selectMealType(mealType: String) {
        _state.update { it.copy(selectedMealType = mealType) }
    }

    fun toggleDietaryFilter(filter: DietaryFilter) {
        _state.update { current ->
            val updated = current.selectedDietaryFilters.toMutableSet()
            if (!updated.add(filter)) updated.remove(filter)
            current.copy(selectedDietaryFilters = updated)
        }
    }

    fun updateServings(servings: Int) {
        _state.update { it.copy(servings = servings.coerceIn(1, 10)) }
    }

    fun updateMaxTime(minutes: Int) {
        _state.update { it.copy(maxTimeMinutes = minutes) }
    }

    fun updateExtraNotes(notes: String) {
        _state.update { it.copy(extraNotes = notes) }
    }

    fun generateRecipe() {
        val current = _state.value
        val pending = current.ingredientInput.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val allIngredients = (current.ingredients + pending).distinctBy { it.lowercase() }

        _state.update {
            it.copy(
                ingredients = allIngredients,
                ingredientInput = "",
                resultState = GeneratorUiResult.Loading
            )
        }

        val request = RecipeGenerationRequest(
            ingredients = allIngredients,
            cuisine = current.selectedCuisine,
            mealType = current.selectedMealType,
            dietaryFilters = current.selectedDietaryFilters.toList(),
            servings = current.servings,
            maxTimeMinutes = current.maxTimeMinutes,
            extraNotes = current.extraNotes.trim()
        )

        viewModelScope.launch(ioDispatcher) {
            try {
                val recipe = aiService.generateRecipe(request)
                _state.update { it.copy(resultState = GeneratorUiResult.Success(recipe)) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        resultState = GeneratorUiResult.Error(
                            e.localizedMessage ?: "Unable to generate recipe right now. Please try again."
                        )
                    )
                }
            }
        }
    }

    fun saveRecipe(recipe: Recipe) {
        recipeRepository.saveRecipe(recipe)
        _state.update { it.copy(savedRecipeIds = it.savedRecipeIds + recipe.id) }
    }
}
