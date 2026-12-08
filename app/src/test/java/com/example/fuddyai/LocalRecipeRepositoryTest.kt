package com.example.fuddyai

import com.example.fuddyai.data.LocalRecipeRepository
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.RecipeSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalRecipeRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun seedsDefaultsAndPersistsCrudOperationsAcrossInstances() {
        val dir = tempFolder.newFolder("recipes")
        val repo1 = LocalRecipeRepository(storageDir = dir, seedDefaults = true)

        assertEquals(2, repo1.recipes.value.size)

        val custom = Recipe(
            id = "custom-1",
            title = "Mango Chia Pudding",
            cuisine = "Tropical",
            mealType = "Breakfast",
            source = RecipeSource.GENERATED
        )
        repo1.saveRecipe(custom)
        assertEquals(3, repo1.recipes.value.size)

        repo1.toggleFavorite("custom-1")
        assertTrue(repo1.findById("custom-1")!!.isFavorite)

        // Reload from disk in a new repository instance
        val repo2 = LocalRecipeRepository(storageDir = dir, seedDefaults = true)
        assertEquals(3, repo2.recipes.value.size)
        assertTrue(repo2.findById("custom-1")!!.isFavorite)

        repo2.toggleFavorite("custom-1")
        assertFalse(repo2.findById("custom-1")!!.isFavorite)

        repo2.deleteRecipe("custom-1")
        assertNull(repo2.findById("custom-1"))
        assertEquals(2, repo2.recipes.value.size)
    }
}
