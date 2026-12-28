package com.example.myhalaldetector.ui.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.ui.AppViewModelProvider
import com.example.myhalaldetector.ui.favorite.FavoriteNoteDialog

// Filter status keseluruhan (REQ-HIST-6); null = semua
private val STATUS_FILTERS = listOf(null to "Semua", "halal" to "Halal", "haram" to "Haram", "syubhat" to "Syubhat")

/** Halaman Riwayat Scan (F3 / REQ-HIST). */
@Composable
fun HistoryScreen(
    onOpenDetail: (Int) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val selectionMode = state.selectedIds.isNotEmpty()

    // Muat ulang setiap halaman tampil, mis. setelah kembali dari Detail atau setelah scan baru disimpan
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    // Tombol back saat mode pilih = batal memilih
    BackHandler(enabled = selectionMode) { viewModel.clearSelection() }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            if (selectionMode) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.clearSelection() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Batal memilih")
                    }
                    Text(
                        "${state.selectedIds.size} dipilih",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { viewModel.askBulkDelete() }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Hapus yang dipilih",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            } else {
                Text("Riwayat Scan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Tekan lama sebuah riwayat untuk memilih beberapa sekaligus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Cari nama produk atau merek...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                STATUS_FILTERS.forEach { (value, label) ->
                    FilterChip(
                        selected = state.statusFilter == value,
                        onClick = { viewModel.onStatusFilterChange(value) },
                        label = { Text(label) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            ScanList(
                state = state,
                emptyMessage = if (state.search.isBlank() && state.statusFilter == null) {
                    "Belum ada riwayat. Simpan hasil scan agar muncul di sini."
                } else {
                    "Riwayat tidak ditemukan."
                },
                onItemClick = { scan ->
                    if (selectionMode) viewModel.toggleSelect(scan) else onOpenDetail(scan.id)
                },
                onItemLongClick = viewModel::toggleSelect,
                onFavoriteClick = viewModel::onFavoriteClick,
                onEditNote = null,
                onLoadMore = { viewModel.loadMore() },
                onRetry = { viewModel.load() },
            )
        }
    }

    if (state.showBulkDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelBulkDelete() },
            title = { Text("Hapus ${state.selectedIds.size} riwayat?") },
            text = { Text("Riwayat yang dipilih beserta detail bahannya akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmBulkDelete() }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelBulkDelete() }) { Text("Batal") }
            },
        )
    }

    state.noteDialog?.let { dialog ->
        FavoriteNoteDialog(
            dialog = dialog,
            onTextChange = viewModel::onNoteChange,
            onSave = { viewModel.saveNote() },
            onDismiss = { viewModel.dismissNote() },
        )
    }
}