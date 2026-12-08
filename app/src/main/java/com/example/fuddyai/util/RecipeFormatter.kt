package com.example.fuddyai.util

import com.example.fuddyai.model.Recipe

/**
 * Formats a [Recipe] into readable plain text for sharing or sending to AI Chef Chat.
 */
object RecipeFormatter {

    fun toShareText(recipe: Recipe): String = buildString {
        appendLine(recipe.title)
        if (recipe.description.isNotBlank()) {
            appendLine(recipe.description)
        }
        appendLine()
        appendLine("${recipe.cuisine} • ${recipe.mealType} • ${recipe.totalTimeMinutes} min • ${recipe.servings} servings")
        if (recipe.nutrition.hasMacros) {
            appendLine(
                "Nutrition/serving: ${recipe.nutrition.calories} kcal | " +
                    "P ${recipe.nutrition.proteinGrams}g | " +
                    "C ${recipe.nutrition.carbsGrams}g | " +
                    "F ${recipe.nutrition.fatGrams}g"
            )
        }
        appendLine()
        appendLine("Ingredients:")
        recipe.ingredients.forEach { ing ->
            val amountPart = if (ing.amount.isNotBlank()) "${ing.amount} " else ""
            val notesPart = if (ing.notes.isNotBlank()) " (${ing.notes})" else ""
            appendLine("• $amountPart${ing.name}$notesPart")
        }
        appendLine()
        appendLine("Instructions:")
        recipe.steps.forEach { step ->
            val timerPart = step.durationMinutes?.let { " [${it} min]" } ?: ""
            appendLine("${step.stepNumber}. ${step.instruction}$timerPart")
        }
        if (recipe.tips.isNotEmpty()) {
            appendLine()
            appendLine("Chef Tips:")
            recipe.tips.forEach { tip -> appendLine("• $tip") }
        }
        appendLine()
        append("Created with Fuddy Ai")
    }

    fun toChefContextPrompt(recipe: Recipe): String = buildString {
        appendLine("I'm cooking \"${recipe.title}\" (${recipe.servings} servings, ${recipe.totalTimeMinutes} min).")
        if (recipe.ingredients.isNotEmpty()) {
            append("Ingredients: ")
            appendLine(recipe.ingredients.joinToString(", ") { "${it.amount} ${it.name}".trim() })
        }
        append("Can you help me with tips, substitutions, or variations for this dish?")
    }
}
