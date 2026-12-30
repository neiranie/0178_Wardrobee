package com.example.a0178_wardrobee.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.a0178_wardrobee.ui.components.inkBottomLine
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.HeaderGradient
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextGray

// Header biru di bagian atas layar Login dan Register:
// logo aplikasi, nama aplikasi, judul, dan keterangan. Ada garis gelap tebal di bawahnya.
@Composable
fun AuthHeader(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(HeaderGradient, Dimens.HeaderShape)
            .inkBottomLine()
            .statusBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 60.dp)
    ) {
        Column {
            // Logo sederhana: ikon biru di dalam kotak putih bergaris tepi tebal
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White, Dimens.IconBoxShape)
                    .border(Dimens.BorderWidth, Ink, Dimens.IconBoxShape)
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = Blue600)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Wardrobee",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Baris teks di bawah form, contoh: "Don't have an account? Register"
// Hanya teks aksinya (actionText) yang berwarna biru dan bisa diklik
@Composable
fun AuthSwitchText(text: String, actionText: String, onClick: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = TextGray)
        Text(
            text = actionText,
            style = MaterialTheme.typography.titleSmall,
            color = Blue600,
            modifier = Modifier
                .clip(Dimens.PillShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 8.dp)
        )
    }
}