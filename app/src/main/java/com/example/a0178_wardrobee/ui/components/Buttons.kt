package com.example.a0178_wardrobee.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Blue700
import com.example.a0178_wardrobee.ui.theme.BlueSoft
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.ErrorRed
import com.example.a0178_wardrobee.ui.theme.TextGray

// Wadah semua tombol gaya komik.
// Saat ditekan, tombol bergeser ke kanan bawah menutupi bayangannya,
// jadi terasa seperti tombol yang benar-benar ditekan.
@Composable
private fun ComicButtonBox(
    onClick: () -> Unit,
    shape: Shape,
    background: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shadowOffset: Dp = Dimens.ShadowOffset,
    content: @Composable () -> Unit
) {
    // Mendeteksi apakah tombol sedang ditekan
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Jarak geser tombol: penuh saat ditekan, 0 saat dilepas
    val shift = if (pressed && enabled) shadowOffset else 0.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .offset(x = shift, y = shift)
            .comicSurface(
                shape = shape,
                background = background,
                shadowOffset = if (enabled) shadowOffset - shift else 0.dp
            )
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        content()
    }
}

// Tombol utama: biru, besar, garis tepi tebal, dan bayangan tegas.
// isLoading = tampilkan lingkaran loading dan tombol tidak bisa diklik.
// isDestructive = warna merah, hanya untuk aksi hapus.
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isDestructive: Boolean = false
) {
    val background = when {
        !enabled -> BlueSoft
        isDestructive -> ErrorRed
        else -> Blue600
    }
    ComicButtonBox(
        onClick = onClick,
        shape = Dimens.ButtonShape,
        background = background,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.ButtonHeight)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 3.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) Color.White else TextGray
            )
        }
    }
}

// Tombol kedua: putih dengan teks biru, contoh: Cancel, Open File
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    ComicButtonBox(
        onClick = onClick,
        shape = Dimens.ButtonShape,
        background = Color.White,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.ButtonHeight)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) Blue700 else TextGray
        )
    }
}

// Tombol + di kanan bawah layar daftar untuk menambah data
@Composable
fun AddFab(onClick: () -> Unit, contentDescription: String) {
    ComicButtonBox(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        background = Blue600,
        modifier = Modifier.size(Dimens.FabSize)
    ) {
        Icon(
            Icons.Filled.Add,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(30.dp)
        )
    }
}

// Tombol ikon kecil di kartu daftar (ubah dan hapus)
@Composable
fun SmallIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit
) {
    ComicButtonBox(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        background = background,
        shadowOffset = Dimens.SmallShadowOffset,
        modifier = Modifier.size(40.dp)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
    }
}