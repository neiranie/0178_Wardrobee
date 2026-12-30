package com.example.a0178_wardrobee.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.a0178_wardrobee.ui.theme.Blue100
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.ErrorRed
import com.example.a0178_wardrobee.ui.theme.ErrorRedLight
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray

// Dialog gaya komik yang sama di seluruh aplikasi: ikon bulat, judul, pesan,
// isi tambahan (misalnya kolom form), lalu tombol Cancel dan tombol konfirmasi.
// isDestructive = true hanya untuk dialog hapus (ikon dan tombol berwarna merah).
@Composable
fun AppDialog(
    title: String,
    icon: ImageVector,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    message: String? = null,
    isDestructive: Boolean = false,
    isLoading: Boolean = false,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    // Saat sedang menyimpan, dialog tidak bisa ditutup supaya proses tidak terputus
    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        // Ruang kosong di kanan bawah supaya bayangan dialog tidak terpotong
        Box(modifier = Modifier.padding(end = 6.dp, bottom = 6.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .comicSurface(shape = Dimens.DialogShape, background = Color.White, shadowOffset = 6.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                IconBox(
                    icon = icon,
                    tint = if (isDestructive) ErrorRed else Blue600,
                    background = if (isDestructive) ErrorRedLight else Blue100,
                    size = 60.dp,
                    iconSize = 28.dp,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )
                if (message != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
                if (content != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.FieldSpacing),
                        content = content
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryButton(
                        text = confirmText,
                        onClick = onConfirm,
                        isLoading = isLoading,
                        isDestructive = isDestructive,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// Dialog konfirmasi sebelum menghapus atau mengubah data penting.
// Bawaan: ikon tempat sampah dan tombol merah "Delete".
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Delete",
    icon: ImageVector = Icons.Filled.Delete,
    isDestructive: Boolean = true
) {
    AppDialog(
        title = title,
        icon = icon,
        message = message,
        confirmText = confirmText,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isDestructive = isDestructive
    )
}