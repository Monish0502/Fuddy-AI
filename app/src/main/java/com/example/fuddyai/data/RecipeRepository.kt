package com.example.fuddyai.data

import com.example.fuddyai.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File

/**
 * Abstraction for storing and querying user-saved and starter recipes.
 */
interface RecipeRepository {
    val recipes: StateFlow<List<Recipe>>
    fun saveRecipe(recipe: Recipe)
    fun deleteRecipe(id: String)
    fun toggleFavorite(id: String)
    fun findById(id: String): Recipe?
}

/**
 * File-backed JSON repository storing recipes inside the app's private files directory.
 */
class LocalRecipeRepository(
    storageDir: File,
    seedDefaults: Boolean = true
) : RecipeRepository {

    private val file = File(storageDir, "fuddy_recipes.json")
    private val lock = Any()

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    override val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    init {
        val initial = loadInitialRecipes(seedDefaults)
        _recipes.value = initial
    }

    override fun saveRecipe(recipe: Recipe) {
        synchronized(lock) {
            _recipes.update { current ->
                val index = current.indexOfFirst { it.id == recipe.id }
                val updated = if (index >= 0) {
                    current.toMutableList().apply { set(index, recipe) }
                } else {
                    listOf(recipe) + current
                }
                persist(updated)
                updated
            }
        }
    }

    override fun deleteRecipe(id: String) {
        synchronized(lock) {
            _recipes.update { current ->
                val updated = current.filterNot { it.id == id }
                persist(updated)
                updated
            }
        }
    }

    override fun toggleFavorite(id: String) {
        synchronized(lock) {
            _recipes.update { current ->
                val updated = current.map { recipe ->
                    if (recipe.id == id) recipe.copy(isFavorite = !recipe.isFavorite) else recipe
                }
                persist(updated)
                updated
            }
        }
    }

    override fun findById(id: String): Recipe? = _recipes.value.firstOrNull { it.id == id }

    private fun loadInitialRecipes(seedDefaults: Boolean): List<Recipe> {
        synchronized(lock) {
            if (file.exists()) {
                val decoded = RecipeJsonParser.decodeRecipeList(file.readText())
                if (decoded.isNotEmpty() || !seedDefaults) {
                    return decoded
                }
            }
            if (!seedDefaults) return emptyList()
            val seeded = StarterRecipes.defaults()
            persist(seeded)
            return seeded
        }
    }

    private fun persist(recipes: List<Recipe>) {
        file.parentFile?.mkdirs()
        file.writeText(RecipeJsonParser.encodeRecipeList(recipes))
    }
}
