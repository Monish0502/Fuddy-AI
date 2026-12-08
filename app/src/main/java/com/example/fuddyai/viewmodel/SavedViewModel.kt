package com.example.fuddyai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fuddyai.data.RecipeRepository
import com.example.fuddyai.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class SavedScreenState(
    val recipes: List<Recipe> = emptyList(),
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val selectedTag: String? = null,
    val availableTags: List<String> = emptyList()
)

class SavedViewModel(
    private val recipeRepository: RecipeRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val favoritesOnly = MutableStateFlow(false)
    private val selectedTag = MutableStateFlow<String?>(null)

    val state: StateFlow<SavedScreenState> = combine(
        recipeRepository.recipes,
        searchQuery,
        favoritesOnly,
        selectedTag
    ) { allRecipes, query, favOnly, tag ->
        val tags = allRecipes.flatMap { it.dietaryTags }.distinct().sorted()
        val trimmedQuery = query.trim().lowercase()
        val filtered = allRecipes.filter { recipe ->
            val matchesFav = !favOnly || recipe.isFavorite
            val matchesTag = tag == null || recipe.dietaryTags.any { it.equals(tag, ignoreCase = true) }
            val matchesQuery = trimmedQuery.isEmpty() ||
                recipe.title.lowercase().contains(trimmedQuery) ||
                recipe.cuisine.lowercase().contains(trimmedQuery) ||
                recipe.ingredients.any { it.name.lowercase().contains(trimmedQuery) }
            matchesFav && matchesTag && matchesQuery
        }
        SavedScreenState(
            recipes = filtered,
            searchQuery = query,
            favoritesOnly = favOnly,
            selectedTag = tag,
            availableTags = tags
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SavedScreenState(recipes = recipeRepository.recipes.value)
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavoritesOnly() {
        favoritesOnly.update { !it }
    }

    fun selectTag(tag: String?) {
        selectedTag.update { current -> if (current == tag) null else tag }
    }

    fun toggleFavorite(recipeId: String) {
        recipeRepository.toggleFavorite(recipeId)
    }

    fun deleteRecipe(recipeId: String) {
        recipeRepository.deleteRecipe(recipeId)
    }
}
