package com.example.myhalaldetector.ui.avoided

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.data.remote.dto.AvoidedDto
import com.example.myhalaldetector.ui.AppViewModelProvider
import com.example.myhalaldetector.ui.components.AppTextField

private val REASONS = listOf("alergi" to "Alergi", "pribadi" to "Pribadi", "lainnya" to "Lainnya")

private fun reasonLabel(reason: String) = REASONS.firstOrNull { it.first == reason }?.second ?: reason

/** Halaman Bahan Dihindari (F5 / REQ-AVOID). */
@Composable
fun AvoidedScreen(
    viewModel: AvoidedViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbar) {
        state.snackbar?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.snackbarShown()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.openAdd() }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah bahan")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Text("Bahan Dihindari", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Bahan di daftar ini akan ditandai saat kamu scan produk.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Cari bahan...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.errorMessage != null && state.items.isEmpty() -> MessageBox(
                    message = state.errorMessage.orEmpty(),
                    actionText = "Coba lagi",
                    onAction = { viewModel.load() },
                )
                state.items.isEmpty() -> MessageBox(
                    message = if (state.search.isBlank()) {
                        "Belum ada bahan. Ketuk tombol + untuk menambahkan."
                    } else {
                        "Bahan \"${state.search}\" tidak ditemukan."
                    },
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp), // supaya item terakhir tidak tertutup tombol +
                ) {
                    items(state.items, key = { it.id }) { item ->
                        AvoidedItemCard(
                            item = item,
                            onToggle = { viewModel.toggleActive(item) },
                            onEdit = { viewModel.openEdit(item) },
                            onDelete = { viewModel.askDelete(item) },
                        )
                    }
                    if (state.page < state.totalPages) {
                        item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                if (state.isLoadingMore) {
                                    CircularProgressIndicator(Modifier.size(24.dp))
                                } else {
                                    TextButton(onClick = { viewModel.loadMore() }) { Text("Muat lebih banyak") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    state.form?.let { form ->
        AvoidedFormDialog(
            form = form,
            onNameChange = viewModel::onNameChange,
            onReasonChange = viewModel::onReasonChange,
            onNoteChange = viewModel::onNoteChange,
            onSave = { viewModel.save() },
            onDismiss = { viewModel.closeForm() },
        )
    }

    state.deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelDelete() },
            title = { Text("Hapus bahan?") },
            text = { Text("\"${item.name}\" akan dihapus dari daftar bahan dihindari. Tindakan ini tidak bisa dibatalkan.") },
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
private fun AvoidedItemCard(
    item: AvoidedDto,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isActive) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Text(
                    reasonLabel(item.reason) + if (item.isActive) "" else " · nonaktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                item.note?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Switch(checked = item.isActive, onCheckedChange = { onToggle() })
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AvoidedFormDialog(
    form: AvoidedForm,
    onNameChange: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!form.isSaving) onDismiss() },
        title = { Text(if (form.id == null) "Tambah Bahan" else "Ubah Bahan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = "Nama bahan",
                    error = form.nameError,
                    enabled = !form.isSaving,
                )
                Text("Alasan", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    REASONS.forEach { (value, label) ->
                        FilterChip(
                            selected = form.reason == value,
                            onClick = { onReasonChange(value) },
                            label = { Text(label) },
                            enabled = !form.isSaving,
                        )
                    }
                }
                AppTextField(
                    value = form.note,
                    onValueChange = onNoteChange,
                    label = "Catatan (opsional)",
                    error = form.noteError,
                    singleLine = false,
                    imeAction = ImeAction.Default,
                    enabled = !form.isSaving,
                )
                form.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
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
        Text(
            message,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionText) }
        }
    }
}