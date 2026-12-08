package com.example.fuddyai.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fuddyai.data.FoodAiService
import com.example.fuddyai.data.RecipeRepository
import com.example.fuddyai.model.AiAnalysisResult
import com.example.fuddyai.model.DietaryFilter
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.ScanMode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ScanUiResult {
    data object Idle : ScanUiResult
    data object Loading : ScanUiResult
    data class Success(val result: AiAnalysisResult) : ScanUiResult
    data class Error(val message: String) : ScanUiResult
}

data class ScanScreenState(
    val selectedSampleIndex: Int? = 0,
    val capturedBitmap: Bitmap? = null,
    val capturedSourceLabel: String = "",
    val scanMode: ScanMode = ScanMode.IDENTIFY_RECIPE,
    val selectedDietaryFilters: Set<DietaryFilter> = emptySet(),
    val customPrompt: String = "",
    val resultState: ScanUiResult = ScanUiResult.Idle,
    val savedRecipeIds: Set<String> = emptySet()
)

class ScanViewModel(
    private val aiService: FoodAiService,
    private val recipeRepository: RecipeRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(ScanScreenState())
    val state: StateFlow<ScanScreenState> = _state.asStateFlow()

    fun selectSample(index: Int) {
        _state.update {
            it.copy(
                selectedSampleIndex = index,
                capturedBitmap = null,
                capturedSourceLabel = ""
            )
        }
    }

    fun setCustomBitmap(bitmap: Bitmap, sourceLabel: String) {
        _state.update {
            it.copy(
                selectedSampleIndex = null,
                capturedBitmap = bitmap,
                capturedSourceLabel = sourceLabel
            )
        }
    }

    fun selectScanMode(mode: ScanMode) {
        _state.update { it.copy(scanMode = mode) }
    }

    fun toggleDietaryFilter(filter: DietaryFilter) {
        _state.update { current ->
            val updated = current.selectedDietaryFilters.toMutableSet()
            if (!updated.add(filter)) updated.remove(filter)
            current.copy(selectedDietaryFilters = updated)
        }
    }

    fun updateCustomPrompt(prompt: String) {
        _state.update { it.copy(customPrompt = prompt) }
    }

    fun analyzeImage(bitmap: Bitmap) {
        val snapshot = _state.value
        _state.update { it.copy(resultState = ScanUiResult.Loading) }

        viewModelScope.launch(ioDispatcher) {
            try {
                val result = aiService.analyzeFoodImage(
                    bitmap = bitmap,
                    mode = snapshot.scanMode,
                    dietaryFilters = snapshot.selectedDietaryFilters.toList(),
                    customPrompt = snapshot.customPrompt.trim()
                )
                _state.update { it.copy(resultState = ScanUiResult.Success(result)) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        resultState = ScanUiResult.Error(
                            e.localizedMessage ?: "Failed to analyze the food image. Check your connection and try again."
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
