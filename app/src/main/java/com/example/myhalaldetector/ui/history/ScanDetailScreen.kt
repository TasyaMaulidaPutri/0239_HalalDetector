package com.example.myhalaldetector.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.data.remote.dto.ScanDetailDto
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.ui.AppViewModelProvider
import com.example.myhalaldetector.ui.components.AppTextField
import com.example.myhalaldetector.ui.components.StatusBadge
import com.example.myhalaldetector.ui.favorite.FavoriteNoteDialog
import com.example.myhalaldetector.ui.scan.ImagePreview
import com.example.myhalaldetector.ui.theme.StatusSyubhat
import com.example.myhalaldetector.util.DateFormatter
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Warning

/** Halaman Detail Riwayat (REQ-HIST-3, 4, 5; REQ-FAV-1, 4). */
@Composable
fun ScanDetailScreen(
    onBack: () -> Unit,
    viewModel: ScanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Setelah riwayat dihapus, kembali ke daftar
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onBack()
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            val scan = state.scan
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Text(
                    "Detail Riwayat",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (scan != null) {
                    IconButton(onClick = { viewModel.toggleFavorite() }, enabled = !state.isFavoriteLoading) {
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
                    IconButton(onClick = { viewModel.openEdit() }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Ubah")
                    }
                    IconButton(onClick = { viewModel.askDelete() }, enabled = !state.isDeleting) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            when {
                state.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
                scan == null -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(state.errorMessage ?: "Riwayat tidak ditemukan", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }
                else -> ScanDetailContent(scan)
            }
        }
    }

    state.noteDialog?.let { dialog ->
        FavoriteNoteDialog(
            dialog = dialog,
            onTextChange = viewModel::onNoteChange,
            onSave = { viewModel.saveNote() },
            onDismiss = { viewModel.dismissNote() },
        )
    }

    state.editForm?.let { form ->
        EditScanDialog(
            form = form,
            onProductNameChange = viewModel::onEditProductName,
            onBrandChange = viewModel::onEditBrand,
            onCategoryChange = viewModel::onEditCategory,
            onNoteChange = viewModel::onEditNote,
            onSave = { viewModel.saveEdit() },
            onDismiss = { viewModel.closeEdit() },
        )
    }

    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelDelete() },
            title = { Text("Hapus riwayat ini?") },
            text = { Text("Riwayat beserta detail bahan dan fotonya akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmDelete() }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelDelete() }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun ScanDetailContent(scan: ScanDto) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // REQ-SCAN-3: foto dibaca kembali dari penyimpanan lokal
        ImagePreview(scan.imagePath)

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    scan.productName?.takeIf { it.isNotBlank() } ?: "Produk tanpa nama",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                InfoRow("Merek", scan.brand)
                InfoRow("Kategori", scan.category)
                InfoRow("Waktu scan", DateFormatter.scanTime(scan.scannedAt))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Status",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(96.dp),
                    )
                    StatusBadge(scan.overallStatus)
                }
            }
        }

        if (!scan.note.isNullOrBlank()) {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Catatan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(scan.note, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        val details = scan.details.orEmpty()
        Text(
            "Detail bahan (${details.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        details.forEach { DetailIngredientCard(it) }

        scan.ocrText?.takeIf { it.isNotBlank() }?.let {
            Text("Teks komposisi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    Row {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp),
        )
        Text(value?.takeIf { it.isNotBlank() } ?: "-", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DetailIngredientCard(item: ScanDetailDto) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.ingredientName.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(item.status)
            }
            item.explanation?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (item.status == "syubhat" || item.status == "tidak_dikenal") {
                Text("Perlu verifikasi", style = MaterialTheme.typography.labelSmall, color = StatusSyubhat)
            }
            if (item.isAvoided) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Bahan dihindari" + (item.avoidReason?.let { ": $it" } ?: ""),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditScanDialog(
    form: EditScanForm,
    onProductNameChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!form.isSaving) onDismiss() },
        title = { Text("Ubah Riwayat") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppTextField(
                    value = form.productName,
                    onValueChange = onProductNameChange,
                    label = "Nama produk",
                    error = form.productNameError,
                    enabled = !form.isSaving,
                )
                AppTextField(
                    value = form.brand,
                    onValueChange = onBrandChange,
                    label = "Merek",
                    error = form.brandError,
                    enabled = !form.isSaving,
                )
                AppTextField(
                    value = form.category,
                    onValueChange = onCategoryChange,
                    label = "Kategori",
                    error = form.categoryError,
                    enabled = !form.isSaving,
                )
                AppTextField(
                    value = form.note,
                    onValueChange = onNoteChange,
                    label = "Catatan",
                    error = form.noteError,
                    singleLine = false,
                    imeAction = ImeAction.Default,
                    enabled = !form.isSaving,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !form.isSaving) {
                Text(if (form.isSaving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !form.isSaving) { Text("Batal") }
        },
    )
}