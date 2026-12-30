package com.example.a0178_wardrobee.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextDark

// Kolom pilihan (dropdown), contoh: pilih kategori, tema, outfit, atau status.
// Menu pilihan bergaya komik (garis tepi tebal) dan pilihan yang sedang dipakai diberi tanda centang.
@Composable
fun <T> DropdownField(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select ${label.lowercase()}",
    error: String? = null,
    enabled: Boolean = true
) {
    // true = daftar pilihan sedang terbuka
    var expanded by remember { mutableStateOf(false) }

    PickerField(
        label = label,
        value = selected?.let(optionLabel) ?: "",
        placeholder = placeholder,
        trailingIcon = Icons.Filled.ArrowDropDown,
        error = error,
        onClick = { expanded = true },
        enabled = enabled,
        modifier = modifier,
        dropdown = {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = Dimens.FieldShape,
                containerColor = Color.White,
                border = BorderStroke(Dimens.BorderWidth, Ink),
                shadowElevation = 0.dp
            ) {
                options.forEach { option ->
                    val isSelected = option == selected
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = optionLabel(option),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Blue600 else TextDark
                            )
                        },
                        trailingIcon = if (isSelected) {
                            { Icon(Icons.Filled.Check, contentDescription = null, tint = Blue600) }
                        } else null,
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    )
}