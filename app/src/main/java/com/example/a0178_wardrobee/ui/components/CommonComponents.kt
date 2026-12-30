package com.example.a0178_wardrobee.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.a0178_wardrobee.ui.theme.Blue100
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Blue700
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.ErrorRed
import com.example.a0178_wardrobee.ui.theme.ErrorRedLight
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray

// ===================== Gaya komik =====================

// Memberi gaya komik pada komponen apa pun:
// 1. bayangan padat berwarna gelap yang bergeser ke kanan bawah,
// 2. warna latar,
// 3. garis tepi tebal.
// shadowOffset = 0.dp berarti tanpa bayangan (contoh: kolom form).
fun Modifier.comicSurface(
    shape: Shape,
    background: Color = Color.White,
    borderColor: Color = Ink,
    borderWidth: Dp = Dimens.BorderWidth,
    shadowOffset: Dp = Dimens.ShadowOffset,
    shadowColor: Color = Ink
): Modifier = this
    .drawBehind {
        if (shadowOffset > 0.dp) {
            // Bentuk bayangan sama persis dengan bentuk komponen, hanya digeser
            val outline = shape.createOutline(size, layoutDirection, this)
            translate(left = shadowOffset.toPx(), top = shadowOffset.toPx()) {
                drawOutline(outline, color = shadowColor)
            }
        }
    }
    .background(background, shape)
    .border(borderWidth, borderColor, shape)

// Garis gelap tebal di bagian bawah komponen (dipakai di bawah header).
// Digambar setelah isi komponen, supaya garisnya tidak tertutup warna latar.
fun Modifier.inkBottomLine(width: Dp = Dimens.HeaderLineWidth): Modifier = this.drawWithContent {
    drawContent()
    val line = width.toPx()
    drawRect(color = Ink, topLeft = Offset(0f, size.height - line), size = Size(size.width, line))
}

// Garis gelap tebal di bagian atas komponen (dipakai di atas menu bawah)
fun Modifier.inkTopLine(width: Dp = Dimens.HeaderLineWidth): Modifier = this.drawWithContent {
    drawContent()
    drawRect(color = Ink, topLeft = Offset.Zero, size = Size(size.width, width.toPx()))
}

// ===================== Status layar =====================

// Lingkaran loading di tengah layar
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Blue600, strokeWidth = 4.dp)
    }
}

// Tampilan kalau daftar masih kosong: ikon, judul, dan keterangan
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconBox(icon = icon, size = 76.dp, iconSize = 34.dp, shape = CircleShape)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextDark,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray,
            textAlign = TextAlign.Center
        )
    }
}

// Tampilan kalau data gagal dimuat, dengan tombol untuk mencoba lagi
@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconBox(icon = Icons.Filled.Warning, size = 76.dp, iconSize = 34.dp, shape = CircleShape)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Something went wrong",
            style = MaterialTheme.typography.titleLarge,
            color = TextDark,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        PrimaryButton(text = "Try Again", onClick = onRetry, modifier = Modifier.width(190.dp))
    }
}

// ===================== Kartu dan isi kartu =====================

// Kartu putih gaya komik (garis tepi tebal dan bayangan tegas), dipakai sebagai wadah isi layar.
// Kalau onClick diisi, seluruh kartu bisa diklik.
@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(Dimens.CardPadding),
    content: @Composable ColumnScope.() -> Unit
) {
    val base = modifier
        .fillMaxWidth()
        .comicSurface(shape = Dimens.CardShape)
        .clip(Dimens.CardShape)
    Column(
        modifier = (if (onClick != null) base.clickable(onClick = onClick) else base)
            .padding(contentPadding),
        content = content
    )
}

// Kotak ikon biru muda dengan garis tepi gelap, dipakai di kartu daftar, menu, dan dialog
@Composable
fun IconBox(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = Blue600,
    background: Color = Blue100,
    size: Dp = Dimens.IconBoxSize,
    iconSize: Dp = 24.dp,
    shape: Shape = Dimens.IconBoxShape
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .background(background, shape)
            .border(Dimens.BorderWidth, Ink, shape)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

// Satu baris data di daftar: ikon di kiri, judul, keterangan, isi tambahan,
// lalu tombol ubah (biru) dan hapus (merah) di kanan. Dipakai di semua layar CRUD.
@Composable
fun ItemCard(
    title: String,
    subtitle: String,
    leading: @Composable () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    WhiteCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            leading()
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                extra()
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallIconButton(
                    icon = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = Blue600,
                    background = Blue100,
                    onClick = onEdit
                )
                SmallIconButton(
                    icon = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    background = ErrorRed,
                    onClick = onDelete
                )
            }
        }
    }
}

// Label kecil berbentuk kapsul dengan garis tepi, contoh: tema outfit, status wishlist, role
@Composable
fun Chip(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Blue100,
    textColor: Color = TextDark,
    borderColor: Color = Ink
) {
    Text(
        text = text,
        color = textColor,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(background, Dimens.PillShape)
            .border(1.5.dp, borderColor, Dimens.PillShape)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

// Baris pilihan filter berbentuk kapsul, contoh: All, Campus, Formal (bisa digeser ke samping).
// selected = null berarti "All" (tanpa filter). Pilihan yang aktif berwarna biru penuh.
@Composable
fun FilterChipRow(
    options: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        // null = All, lalu diikuti semua pilihan
        (listOf<String?>(null) + options).forEach { option ->
            val isSelected = option == selected
            Text(
                text = option ?: "All",
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) Color.White else Blue700,
                modifier = Modifier
                    .clip(Dimens.PillShape)
                    .background(if (isSelected) Blue600 else Color.White)
                    .border(1.5.dp, Ink, Dimens.PillShape)
                    .clickable { onSelect(option) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

// Judul bagian di dalam kartu atau di atas daftar, contoh: "Clothes Details"
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = TextDark,
        modifier = modifier
    )
}

// Kotak pesan error dari server di dalam form, contoh: "Category already exists"
@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .background(ErrorRedLight, Dimens.FieldShape)
            .border(Dimens.BorderWidth, ErrorRed, Dimens.FieldShape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = ErrorRed,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = ErrorRed)
    }
}

// Menampilkan pesan singkat (Toast) satu kali, lalu menghapus pesannya dari ViewModel
@Composable
fun ShowMessage(message: String?, onShown: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            onShown()
        }
    }
}