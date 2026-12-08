package com.example.fuddyai.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fuddyai.model.DietaryFilter

@Composable
fun DietaryFilterRow(
    selectedFilters: Set<DietaryFilter>,
    onToggle: (DietaryFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DietaryFilter.entries.forEach { filter ->
            val selected = filter in selectedFilters
            FilterChip(
                selected = selected,
                onClick = { onToggle(filter) },
                label = { Text(filter.label) },
                leadingIcon = if (selected) {
                    { Icon(Icons.Filled.Check, contentDescription = null) }
                } else {
                    null
                }
            )
        }
    }
}
