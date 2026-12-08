package com.example.fuddyai.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.ui.components.DietaryFilterRow
import com.example.fuddyai.ui.components.GeneratedRecipeResultCard
import com.example.fuddyai.viewmodel.GeneratorUiResult
import com.example.fuddyai.viewmodel.GeneratorViewModel
import kotlin.math.roundToInt

private val cuisines = listOf("Any", "Italian", "Indian", "Mexican", "Asian", "Mediterranean", "Baking")
private val mealTypes = listOf("Any", "Breakfast", "Lunch", "Dinner", "Snack", "Dessert")
private val quickPantryItems = listOf("Eggs", "Chicken", "Pasta", "Rice", "Tomatoes", "Spinach", "Cheese", "Avocado", "Garlic")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    viewModel: GeneratorViewModel,
    onOpenRecipe: (Recipe) -> Unit,
    onAskChef: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "AI Recipe Creator",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Tell Fuddy what's in your kitchen and get a tailored recipe with nutrition.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Ingredient input + quick add chips
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.ingredientInput,
                    onValueChange = viewModel::updateIngredientInput,
                    label = { Text("Add ingredients") },
                    placeholder = { Text("e.g., salmon, lemon, asparagus") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { viewModel.addIngredient() }),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { viewModel.addIngredient() }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add ingredient")
                }
            }

            if (state.ingredients.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.ingredients.forEach { ingredient ->
                        InputChip(
                            selected = true,
                            onClick = { viewModel.removeIngredient(ingredient) },
                            label = { Text(ingredient) },
                            trailingIcon = {
                                Icon(Icons.Filled.Close, contentDescription = "Remove $ingredient")
                            }
                        )
                    }
                }
            }

            Text(
                text = "Quick pantry add",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPantryItems.forEach { item ->
                    AssistChip(
                        onClick = { viewModel.addIngredient(item) },
                        label = { Text("+ $item") }
                    )
                }
            }
        }

        // Cuisine & Meal type
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Cuisine", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cuisines.forEach { cuisine ->
                    FilterChip(
                        selected = state.selectedCuisine == cuisine,
                        onClick = { viewModel.selectCuisine(cuisine) },
                        label = { Text(cuisine) }
                    )
                }
            }

            Text("Meal Type", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mealTypes.forEach { meal ->
                    FilterChip(
                        selected = state.selectedMealType == meal,
                        onClick = { viewModel.selectMealType(meal) },
                        label = { Text(meal) }
                    )
                }
            }
        }

        // Dietary filters
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Dietary Preferences", style = MaterialTheme.typography.titleMedium)
            DietaryFilterRow(
                selectedFilters = state.selectedDietaryFilters,
                onToggle = viewModel::toggleDietaryFilter
            )
        }

        // Servings & Time sliders
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Servings: ${state.servings}",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = state.servings.toFloat(),
                onValueChange = { viewModel.updateServings(it.roundToInt()) },
                valueRange = 1f..8f,
                steps = 6
            )

            Text(
                text = "Max Cooking Time: ${state.maxTimeMinutes} min",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = state.maxTimeMinutes.toFloat(),
                onValueChange = { viewModel.updateMaxTime(((it / 15f).roundToInt() * 15).coerceIn(15, 90)) },
                valueRange = 15f..90f,
                steps = 4
            )
        }

        OutlinedTextField(
            value = state.extraNotes,
            onValueChange = viewModel::updateExtraNotes,
            label = { Text("Craving or equipment note (optional)") },
            placeholder = { Text("e.g., One-pan meal, high protein, crispy texture") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2
        )

        Button(
            onClick = viewModel::generateRecipe,
            enabled = state.resultState !is GeneratorUiResult.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate Recipe")
        }

        when (val result = state.resultState) {
            GeneratorUiResult.Idle -> Unit
            GeneratorUiResult.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Crafting your custom recipe...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is GeneratorUiResult.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = result.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is GeneratorUiResult.Success -> {
                val recipe = result.recipe
                GeneratedRecipeResultCard(
                    recipe = recipe,
                    isSaved = recipe.id in state.savedRecipeIds,
                    onSave = { viewModel.saveRecipe(recipe) },
                    onOpenDetail = { onOpenRecipe(recipe) },
                    onAskChef = { onAskChef(recipe) }
                )
            }
        }
    }
}
