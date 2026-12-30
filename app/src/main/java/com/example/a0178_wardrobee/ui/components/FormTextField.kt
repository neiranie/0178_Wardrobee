package com.example.a0178_wardrobee.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.ErrorRed
import com.example.a0178_wardrobee.ui.theme.FieldFill
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray

// Warna isi kolom form. Garis bawaan dibuat transparan,
// karena garis tepi tebal gaya komik digambar sendiri lewat fieldBorder().
@Composable
fun appFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextDark,
    unfocusedTextColor = TextDark,
    disabledTextColor = TextDark,
    errorTextColor = TextDark,
    focusedContainerColor = FieldFill,
    unfocusedContainerColor = FieldFill,
    disabledContainerColor = FieldFill,
    errorContainerColor = FieldFill,
    cursorColor = Blue600,
    errorCursorColor = ErrorRed,
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    disabledBorderColor = Color.Transparent,
    errorBorderColor = Color.Transparent,
    focusedLeadingIconColor = Blue600,
    unfocusedLeadingIconColor = TextGray,
    disabledLeadingIconColor = TextGray,
    errorLeadingIconColor = ErrorRed,
    focusedTrailingIconColor = Blue600,
    unfocusedTrailingIconColor = TextDark,
    disabledTrailingIconColor = TextGray,
    errorTrailingIconColor = ErrorRed,
    focusedPlaceholderColor = TextGray,
    unfocusedPlaceholderColor = TextGray,
    disabledPlaceholderColor = TextGray,
    errorPlaceholderColor = TextGray,
    focusedPrefixColor = TextGray,
    unfocusedPrefixColor = TextGray,
    errorPrefixColor = TextGray
)

// Garis tepi tebal kolom form: merah saat error, biru saat diketik, gelap saat biasa
private fun Modifier.fieldBorder(isError: Boolean, isFocused: Boolean): Modifier {
    val color = when {
        isError -> ErrorRed
        isFocused -> Blue600
        else -> Ink
    }
    return this.border(Dimens.BorderWidth, color, Dimens.FieldShape)
}

// Label di atas kolom form. optional = tampilkan tulisan "(optional)"
@Composable
fun FieldLabel(text: String, optional: Boolean = false) {
    Row {
        Text(text = text, style = MaterialTheme.typography.titleSmall, color = TextDark)
        if (optional) {
            Text(
                text = " (optional)",
                style = MaterialTheme.typography.bodySmall,
                color = TextGray,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// Baris di bawah kolom form: pesan error di kiri, jumlah karakter di kanan (kalau counter diisi)
@Composable
fun FieldFooter(error: String?, counter: String? = null) {
    if (error == null && counter == null) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 4.dp)
    ) {
        Text(
            text = error.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = ErrorRed,
            modifier = Modifier.weight(1f)
        )
        if (counter != null) {
            Text(text = counter, style = MaterialTheme.typography.bodySmall, color = TextGray)
        }
    }
}

// Kolom isian form dengan label di atas dan pesan error di bawah (dipakai di semua form).
// maxLength  = batas karakter, ketikan lebih dari batas otomatis dipotong
// inputFilter = menyaring ketikan, contoh: hanya angka untuk harga
// prefix     = teks di depan isi kolom, contoh: "Rp"
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    optional: Boolean = false,
    maxLength: Int? = null,
    prefix: String? = null,
    enabled: Boolean = true,
    inputFilter: ((String) -> String)? = null
) {
    // Untuk kolom password: true = isi password terlihat
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    // Untuk mengetahui apakah kolom sedang diketik (warna garis berubah biru)
    val interaction = remember { MutableInteractionSource() }
    val isFocused by interaction.collectIsFocusedAsState()

    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = label, optional = optional)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { raw ->
                var text = inputFilter?.invoke(raw) ?: raw
                if (maxLength != null) text = text.take(maxLength)
                onValueChange(text)
            },
            placeholder = if (placeholder.isNotBlank()) {
                { Text(text = placeholder, style = MaterialTheme.typography.bodyLarge) }
            } else null,
            prefix = if (prefix != null) {
                { Text(text = "$prefix ", style = MaterialTheme.typography.bodyLarge) }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    // Tombol teks untuk menampilkan atau menyembunyikan password
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        style = MaterialTheme.typography.labelMedium,
                        color = Blue600,
                        modifier = Modifier
                            .clip(Dimens.PillShape)
                            .clickable { passwordVisible = !passwordVisible }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else null,
            isError = error != null,
            enabled = enabled,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            maxLines = if (singleLine) 1 else 5,
            textStyle = MaterialTheme.typography.bodyLarge,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                keyboardType = keyboardType,
                imeAction = if (singleLine) imeAction else ImeAction.Default
            ),
            interactionSource = interaction,
            shape = Dimens.FieldShape,
            colors = appFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .fieldBorder(isError = error != null, isFocused = isFocused)
        )
        // Kolom banyak baris (catatan) menampilkan jumlah karakter, contoh: 12/200
        val counter = if (maxLength != null && !singleLine) "${value.length}/$maxLength" else null
        FieldFooter(error = error, counter = counter)
    }
}

// Kolom yang tidak bisa diketik, hanya bisa diklik (untuk dropdown dan kalender)
@Composable
fun PickerField(
    label: String,
    value: String,
    placeholder: String,
    trailingIcon: ImageVector,
    error: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dropdown: @Composable () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = label)
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                placeholder = { Text(text = placeholder, style = MaterialTheme.typography.bodyLarge) },
                trailingIcon = { Icon(trailingIcon, contentDescription = null) },
                isError = error != null,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = Dimens.FieldShape,
                colors = appFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .fieldBorder(isError = error != null, isFocused = false)
            )
            // Lapisan transparan di atas kolom supaya seluruh kolom bisa diklik
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(Dimens.FieldShape)
                    .clickable(enabled = enabled, onClick = onClick)
            )
            // Menu dropdown ditempel di bawah kolom ini
            dropdown()
        }
        FieldFooter(error = error)
    }
}

// Kolom pencarian berbentuk kapsul gaya komik, dengan ikon kaca pembesar dan tombol hapus
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.take(50)) },
        placeholder = { Text(text = placeholder, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
            }
        } else null,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = Dimens.PillShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedLeadingIconColor = Blue600,
            unfocusedLeadingIconColor = Blue600,
            focusedTrailingIconColor = TextDark,
            unfocusedTrailingIconColor = TextDark,
            focusedPlaceholderColor = TextGray,
            unfocusedPlaceholderColor = TextGray,
            focusedTextColor = TextDark,
            unfocusedTextColor = TextDark,
            cursorColor = Blue600
        ),
        modifier = modifier
            .fillMaxWidth()
            .comicSurface(shape = Dimens.PillShape, shadowOffset = Dimens.SmallShadowOffset + 1.dp)
    )
}