package com.example.myhalaldetector.ui.favorite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.myhalaldetector.ui.components.AppTextField
import com.example.myhalaldetector.ui.history.NoteDialogState

/** Dialog tambah ke favorit dengan catatan opsional (REQ-FAV-1) atau ubah catatan (REQ-FAV-3). */
@Composable
fun FavoriteNoteDialog(
    dialog: NoteDialogState,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!dialog.isSaving) onDismiss() },
        title = { Text(if (dialog.markFavorite) "Tambah ke Favorit" else "Ubah Catatan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    dialog.scan.productName?.takeIf { it.isNotBlank() } ?: "Produk tanpa nama",
                    style = MaterialTheme.typography.titleSmall,
                )
                AppTextField(
                    value = dialog.text,
                    onValueChange = onTextChange,
                    label = "Catatan (opsional)",
                    error = dialog.error,
                    singleLine = false,
                    imeAction = ImeAction.Default,
                    enabled = !dialog.isSaving,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !dialog.isSaving) {
                Text(if (dialog.isSaving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !dialog.isSaving) { Text("Batal") }
        },
    )
}
