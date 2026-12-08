package com.example.fuddyai.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fuddyai.R
import com.example.fuddyai.data.RecipeRepository
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.ui.screens.ChatScreen
import com.example.fuddyai.ui.screens.GeneratorScreen
import com.example.fuddyai.ui.screens.RecipeDetailScreen
import com.example.fuddyai.ui.screens.SavedScreen
import com.example.fuddyai.ui.screens.ScanScreen
import com.example.fuddyai.util.RecipeFormatter
import com.example.fuddyai.viewmodel.ChatViewModel
import com.example.fuddyai.viewmodel.FuddyViewModelFactory
import com.example.fuddyai.viewmodel.GeneratorViewModel
import com.example.fuddyai.viewmodel.SavedViewModel
import com.example.fuddyai.viewmodel.ScanViewModel

private enum class FuddyTab(val titleRes: Int, val icon: ImageVector) {
    SCAN(R.string.nav_scan, Icons.Filled.CameraAlt),
    CREATE(R.string.nav_create, Icons.Filled.AutoAwesome),
    CHEF(R.string.nav_chef, Icons.Filled.ChatBubble),
    COOKBOOK(R.string.nav_cookbook, Icons.AutoMirrored.Filled.MenuBook)
}

@Composable
fun FuddyAiApp(
    factory: FuddyViewModelFactory,
    recipeRepository: RecipeRepository
) {
    val scanViewModel: ScanViewModel = viewModel(factory = factory)
    val generatorViewModel: GeneratorViewModel = viewModel(factory = factory)
    val chatViewModel: ChatViewModel = viewModel(factory = factory)
    val savedViewModel: SavedViewModel = viewModel(factory = factory)

    var selectedTab by remember { mutableStateOf(FuddyTab.SCAN) }
    var activeRecipe by remember { mutableStateOf<Recipe?>(null) }
    val savedRecipes by recipeRepository.recipes.collectAsState()

    val askChefAbout: (Recipe) -> Unit = { recipe ->
        activeRecipe = null
        selectedTab = FuddyTab.CHEF
        chatViewModel.sendMessage(RecipeFormatter.toChefContextPrompt(recipe))
    }

    val currentDetail = activeRecipe
    if (currentDetail != null) {
        val synced = savedRecipes.firstOrNull { it.id == currentDetail.id } ?: currentDetail
        val isSaved = savedRecipes.any { it.id == currentDetail.id }
        RecipeDetailScreen(
            recipe = synced,
            isSaved = isSaved,
            onBack = { activeRecipe = null },
            onSave = { recipeRepository.saveRecipe(synced) },
            onToggleFavorite = { recipeRepository.toggleFavorite(synced.id) },
            onAskChef = { askChefAbout(synced) }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                FuddyTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.titleRes)) },
                        label = { Text(stringResource(tab.titleRes)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                FuddyTab.SCAN -> ScanScreen(
                    viewModel = scanViewModel,
                    onOpenRecipe = { activeRecipe = it },
                    onAskChef = askChefAbout
                )

                FuddyTab.CREATE -> GeneratorScreen(
                    viewModel = generatorViewModel,
                    onOpenRecipe = { activeRecipe = it },
                    onAskChef = askChefAbout
                )

                FuddyTab.CHEF -> ChatScreen(viewModel = chatViewModel)

                FuddyTab.COOKBOOK -> SavedScreen(
                    viewModel = savedViewModel,
                    onOpenRecipe = { activeRecipe = it }
                )
            }
        }
    }
}
