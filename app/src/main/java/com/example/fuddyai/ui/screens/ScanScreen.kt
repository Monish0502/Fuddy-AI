package com.example.fuddyai.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fuddyai.R
import com.example.fuddyai.model.AiAnalysisResult
import com.example.fuddyai.model.Recipe
import com.example.fuddyai.model.ScanMode
import com.example.fuddyai.ui.components.DietaryFilterRow
import com.example.fuddyai.ui.components.GeneratedRecipeResultCard
import com.example.fuddyai.ui.components.NutritionSummaryCard
import com.example.fuddyai.util.ImageUtils
import com.example.fuddyai.viewmodel.ScanUiResult
import com.example.fuddyai.viewmodel.ScanViewModel

private val sampleImages = listOf(
    R.drawable.baked_goods_1 to R.string.image1_description,
    R.drawable.baked_goods_2 to R.string.image2_description,
    R.drawable.baked_goods_3 to R.string.image3_description
)

@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    onOpenRecipe: (Recipe) -> Unit,
    onAskChef: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.setCustomBitmap(ImageUtils.downscaleBitmap(bitmap), "Camera photo")
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            ImageUtils.decodeScaledBitmap(context, uri)?.let { decoded ->
                viewModel.setCustomBitmap(decoded, "Gallery photo")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Fuddy Food Lens",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Snap a dish or fridge ingredients to get recipes or nutrition insights.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Camera & Gallery Pickers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { cameraLauncher.launch(null) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Camera")
            }
            OutlinedButton(
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gallery")
            }
        }

        // Captured / Uploaded Photo Preview OR Sample Dishes
        state.capturedBitmap?.let { customBitmap ->
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        bitmap = customBitmap.asImageBitmap(),
                        contentDescription = state.capturedSourceLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = state.capturedSourceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (state.capturedBitmap != null) "Or try a sample dish" else "Sample dishes",
                style = MaterialTheme.typography.titleMedium
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(sampleImages) { index, (drawableRes, labelRes) ->
                    val isSelected = state.selectedSampleIndex == index && state.capturedBitmap == null
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
                        tonalElevation = if (isSelected) 4.dp else 1.dp,
                        modifier = Modifier
                            .width(150.dp)
                            .clickable { viewModel.selectSample(index) }
                    ) {
                        Column {
                            Image(
                                painter = painterResource(drawableRes),
                                contentDescription = stringResource(labelRes),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            )
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scan Mode Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Analysis Mode", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScanMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.scanMode == mode,
                        onClick = { viewModel.selectScanMode(mode) },
                        label = { Text(mode.title) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Text(
                text = state.scanMode.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Dietary Filters
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Dietary Preferences", style = MaterialTheme.typography.titleMedium)
            DietaryFilterRow(
                selectedFilters = state.selectedDietaryFilters,
                onToggle = viewModel::toggleDietaryFilter
            )
        }

        OutlinedTextField(
            value = state.customPrompt,
            onValueChange = viewModel::updateCustomPrompt,
            label = { Text("Extra instructions (optional)") },
            placeholder = { Text("e.g., Make it spicy, air-fryer friendly, or nut-free") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2
        )

        Button(
            onClick = {
                val bitmap = state.capturedBitmap ?: run {
                    val sampleIdx = state.selectedSampleIndex ?: 0
                    val raw = BitmapFactory.decodeResource(context.resources, sampleImages[sampleIdx].first)
                    ImageUtils.downscaleBitmap(raw)
                }
                viewModel.analyzeImage(bitmap)
            },
            enabled = state.resultState !is ScanUiResult.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Analyze with Fuddy AI")
        }

        // Results Section
        when (val result = state.resultState) {
            ScanUiResult.Idle -> Unit
            ScanUiResult.Loading -> {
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
                            text = "Chef Fuddy is inspecting your photo...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is ScanUiResult.Error -> {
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

            is ScanUiResult.Success -> {
                when (val payload = result.result) {
                    is AiAnalysisResult.RecipeResult -> {
                        val recipe = payload.recipe
                        GeneratedRecipeResultCard(
                            recipe = recipe,
                            isSaved = recipe.id in state.savedRecipeIds,
                            onSave = { viewModel.saveRecipe(recipe) },
                            onOpenDetail = { onOpenRecipe(recipe) },
                            onAskChef = { onAskChef(recipe) }
                        )
                    }

                    is AiAnalysisResult.NutritionResult -> {
                        NutritionResultCard(payload)
                    }

                    is AiAnalysisResult.TextFallback -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = payload.rawText,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NutritionResultCard(result: AiAnalysisResult.NutritionResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = result.dishName, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Estimated serving: ${result.servingSize}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            NutritionSummaryCard(
                nutrition = result.nutrition,
                title = "Macros Breakdown"
            )
            if (result.highlights.isNotEmpty()) {
                Text("Highlights", style = MaterialTheme.typography.titleMedium)
                result.highlights.forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (result.healthierSwaps.isNotEmpty()) {
                Text("Smart Swaps", style = MaterialTheme.typography.titleMedium)
                result.healthierSwaps.forEach { swap ->
                    Text("• $swap", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
