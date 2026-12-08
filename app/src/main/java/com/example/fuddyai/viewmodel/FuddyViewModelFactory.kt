package com.example.fuddyai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.fuddyai.data.FoodAiService
import com.example.fuddyai.data.RecipeRepository

/**
 * Factory providing shared [FoodAiService] and [RecipeRepository] instances to screen ViewModels.
 */
class FuddyViewModelFactory(
    private val aiService: FoodAiService,
    private val recipeRepository: RecipeRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(ScanViewModel::class.java) ->
            ScanViewModel(aiService, recipeRepository) as T
        modelClass.isAssignableFrom(GeneratorViewModel::class.java) ->
            GeneratorViewModel(aiService, recipeRepository) as T
        modelClass.isAssignableFrom(ChatViewModel::class.java) ->
            ChatViewModel(aiService) as T
        modelClass.isAssignableFrom(SavedViewModel::class.java) ->
            SavedViewModel(recipeRepository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
