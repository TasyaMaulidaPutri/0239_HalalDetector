package com.example.myhalaldetector.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.ui.components.StatusBadge
import com.example.myhalaldetector.util.DateFormatter

/** Daftar riwayat yang dipakai bersama oleh halaman Riwayat dan Favorit. */
@Composable
fun ScanList(
    state: ScanListUiState,
    emptyMessage: String,
    onItemClick: (ScanDto) -> Unit,
    onItemLongClick: (ScanDto) -> Unit,
    onFavoriteClick: (ScanDto) -> Unit,
    onEditNote: ((ScanDto) -> Unit)?,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    when {
        state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        state.errorMessage != null && state.items.isEmpty() -> MessageBox(
            message = state.errorMessage,
            actionText = "Coba lagi",
            onAction = onRetry,
        )
        state.items.isEmpty() -> MessageBox(message = emptyMessage)
        else -> LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            items(state.items, key = { it.id }) { scan ->
                ScanListItem(
                    scan = scan,
                    selected = scan.id in state.selectedIds,
                    selectionMode = state.selectedIds.isNotEmpty(),
                    onClick = { onItemClick(scan) },
                    onLongClick = { onItemLongClick(scan) },
                    onFavoriteClick = { onFavoriteClick(scan) },
                    onEditNote = onEditNote?.let { edit -> { edit(scan) } },
                )
            }
            if (state.page < state.totalPages) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (state.isLoadingMore) {
                            CircularProgressIndicator(Modifier.size(24.dp))
                        } else {
                            TextButton(onClick = onLoadMore) { Text("Muat lebih banyak") }
                        }
                    }
                }
            }
        }
    }
}

/** Satu kartu riwayat: nama produk, merek, status, waktu, catatan, dan ikon favorit. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScanListItem(
    scan: ScanDto,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onEditNote: (() -> Unit)?,
) {
    OutlinedCard(
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    scan.productName?.takeIf { it.isNotBlank() } ?: "Produk tanpa nama",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val info = listOfNotNull(
                    scan.brand?.takeIf { it.isNotBlank() },
                    scan.category?.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (info.isNotEmpty()) {
                    Text(
                        info,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(scan.overallStatus)
                    Text(
                        DateFormatter.scanTime(scan.scannedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                scan.note?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        "Catatan: $it",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (onEditNote != null && !selectionMode) {
                    TextButton(onClick = onEditNote, contentPadding = PaddingValues(0.dp)) {
                        Text("Ubah catatan")
                    }
                }
            }
            if (selectionMode) {
                Checkbox(checked = selected, onCheckedChange = { onClick() })
            } else {
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        if (scan.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (scan.isFavorite) "Hapus dari Favorit" else "Tambah ke Favorit",
                        tint = if (scan.isFavorite) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBox(
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionText) }
        }
    }
}