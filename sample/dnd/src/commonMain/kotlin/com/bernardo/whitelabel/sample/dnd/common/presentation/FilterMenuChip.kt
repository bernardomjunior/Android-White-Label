package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.components.AppDropdownMenu
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_arrow_drop_down
import org.jetbrains.compose.resources.painterResource

/**
 * A filter chip that opens a menu: "any" (no filter) plus one entry per option. The chip shows the
 * selected option, or [anyLabel] when nothing is selected. Labels are localized by the caller.
 */
@Composable
internal fun <T : Any> FilterMenuChip(
    selected: T?,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    anyLabel: String,
    onSelected: (T?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = { Text(if (selected == null) anyLabel else optionLabel(selected)) },
            trailingIcon = { Icon(painterResource(Res.drawable.ic_arrow_drop_down), contentDescription = null) },
        )
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(anyLabel) },
                onClick = {
                    expanded = false
                    onSelected(null)
                },
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}
