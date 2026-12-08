# Fuddy Ai

An Android AI Food & Recipe Companion built with **Kotlin**, **Jetpack Compose (Material 3)**, and **Firebase AI Logic (Gemini)**.

## Features

- **Food & Ingredient Lens (`Scan`)**: Snap a photo with your camera, pick an image from your gallery, or test with sample dishes. Analyze in three modes:
  - *Dish & Recipe*: Identify food and generate a complete structured recipe.
  - *Pantry to Meal*: Turn visible ingredients into a practical home-cooked meal.
  - *Nutrition & Macros*: Estimate calories, protein, carbs, fat, fiber, and healthier swaps.
- **AI Recipe Creator (`Create`)**: Enter available ingredients, choose cuisine, meal type, servings, max cooking time, and dietary preferences (`Vegetarian`, `Vegan`, `Gluten-Free`, `Dairy-Free`, `High-Protein`, `Low-Carb`, `Under 30 min`).
- **Chef Fuddy AI Chat (`Chef AI`)**: Multi-turn culinary assistant for substitutions, cooking techniques, meal prep, and photo-based Q&A.
- **Offline Cookbook & Cooking Mode (`Cookbook`)**:
  - Locally persisted JSON recipe storage with search, favorites, and dietary tag filtering.
  - Interactive Cooking Mode with ingredient checkboxes, step-by-step countdown timers, nutrition breakdown, and Android share support.

## Tech Stack

- **UI**: Jetpack Compose, Material 3, Material Icons Extended
- **Architecture**: MVVM with `StateFlow`, repository pattern, and dependency-injected `FoodAiService` / `RecipeRepository`
- **AI**: Firebase AI Logic (`com.google.firebase:firebase-ai`) with `gemini-flash-latest`
- **Testing**: JUnit 4, `kotlinx-coroutines-test`, `org.json`

## Project Setup

1. Open the project in Android Studio.
2. Ensure `app/google-services.json` is configured for your Firebase project with Firebase AI Logic enabled.
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
