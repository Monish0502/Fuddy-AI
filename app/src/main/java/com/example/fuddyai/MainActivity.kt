package com.example.fuddyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.fuddyai.data.FirebaseFoodAiService
import com.example.fuddyai.data.LocalRecipeRepository
import com.example.fuddyai.ui.FuddyAiApp
import com.example.fuddyai.ui.theme.FuddyAiTheme
import com.example.fuddyai.viewmodel.FuddyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = LocalRecipeRepository(storageDir = filesDir)
        val aiService = FirebaseFoodAiService()
        val viewModelFactory = FuddyViewModelFactory(
            aiService = aiService,
            recipeRepository = repository
        )

        setContent {
            FuddyAiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FuddyAiApp(
                        factory = viewModelFactory,
                        recipeRepository = repository
                    )
                }
            }
        }
    }
}
