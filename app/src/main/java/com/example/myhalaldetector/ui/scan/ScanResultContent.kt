package com.example.myhalaldetector.ui.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.myhalaldetector.data.remote.dto.AnalyzeResultDto
import com.example.myhalaldetector.data.remote.dto.IngredientResultDto
import com.example.myhalaldetector.ui.components.AppTextField
import com.example.myhalaldetector.ui.components.LoadingButton
import com.example.myhalaldetector.ui.components.StatusBadge
import com.example.myhalaldetector.ui.components.statusColor
import com.example.myhalaldetector.ui.components.statusLabel
import com.example.myhalaldetector.ui.theme.StatusSyubhat

private val AVOID_REASONS = listOf("alergi" to "Alergi", "pribadi" to "Pribadi", "lainnya" to "Lainnya")

/** Hasil analisis: status keseluruhan, peringatan bahan dihindari, detail per bahan, dan form simpan. */
@Composable
fun ScanResultContent(
    result: AnalyzeResultDto,
    productName: String,
    brand: String,
    category: String,
    productNameError: String?,
    brandError: String?,
    categoryError: String?,
    isSaving: Boolean,
    isSaved: Boolean,
    avoidedAdded: Set<String>,
    avoidTarget: IngredientResultDto?,
    isAddingAvoided: Boolean,
    onProductNameChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSave: () -> Unit,
    onEditText: () -> Unit,
    onScanAgain: () -> Unit,
    onAvoidClick: (IngredientResultDto) -> Unit,
    onConfirmAvoid: (String) -> Unit,
    onCancelAvoid: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OverallStatusCard(result.overallStatus, result.ingredients.size)

        // REQ-SCAN-17: peringatan terpisah, tidak mengubah status keseluruhan
        if (result.hasAvoided) {
            AvoidedWarningCard(result.ingredients.filter { it.isAvoided })
        }

        Text(
            "Detail bahan (${result.ingredients.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        result.ingredients.forEach { item ->
            IngredientCard(
                item = item,
                added = item.ingredientName in avoidedAdded,
                onAvoid = { onAvoidClick(item) },
            )
        }

        // REQ-SCAN-11: disclaimer
        result.disclaimer?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        HorizontalDivider()

        if (isSaved) {
            Card(
                colors = CardDefaults.cardColors(containerColor = statusColor("halal").copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = statusColor("halal"))
                    Spacer(Modifier.width(12.dp))
                    Text("Hasil scan sudah tersimpan di Riwayat.")
                }
            }
            LoadingButton(text = "Scan Produk Lain", isLoading = false, onClick = onScanAgain)
        } else {
            Text("Simpan ke Riwayat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            AppTextField(
                value = productName,
                onValueChange = onProductNameChange,
                label = "Nama produk (opsional)",
                error = productNameError,
                enabled = !isSaving,
            )
            AppTextField(
                value = brand,
                onValueChange = onBrandChange,
                label = "Merek (opsional)",
                error = brandError,
                enabled = !isSaving,
            )
            AppTextField(
                value = category,
                onValueChange = onCategoryChange,
                label = "Kategori (opsional), mis. Makanan ringan",
                error = categoryError,
                imeAction = ImeAction.Done,
                enabled = !isSaving,
            )
            LoadingButton(text = "Simpan ke Riwayat", isLoading = isSaving, onClick = onSave)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onEditText, enabled = !isSaving) { Text("Ubah teks") }
                TextButton(onClick = onScanAgain, enabled = !isSaving) { Text("Scan ulang tanpa simpan") }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    avoidTarget?.let { target ->
        AvoidIngredientDialog(
            name = target.ingredientName,
            isLoading = isAddingAvoided,
            onConfirm = onConfirmAvoid,
            onDismiss = onCancelAvoid,
        )
    }
}

@Composable
private fun OverallStatusCard(status: String, ingredientCount: Int) {
    val color = statusColor(status)
    val (icon, description) = when (status) {
        "halal" -> Icons.Filled.CheckCircle to "Semua bahan yang terbaca tergolong halal."
        "haram" -> Icons.Filled.Cancel to "Ditemukan bahan yang tergolong haram."
        else -> Icons.Filled.Warning to "Ada bahan syubhat atau tidak dikenali. Periksa logo halal resmi pada kemasan."
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(48.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    "Status produk",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    statusLabel(status),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
                Text(
                    "$description ($ingredientCount bahan dianalisis)",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun AvoidedWarningCard(items: List<IngredientResultDto>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Mengandung bahan yang kamu hindari",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    items.joinToString { it.ingredientName },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}

@Composable
private fun IngredientCard(
    item: IngredientResultDto,
    added: Boolean,
    onAvoid: () -> Unit,
) {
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
            // REQ-SCAN-9: label "perlu verifikasi" untuk syubhat / tidak dikenal
            if (item.needsVerification) {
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
            // REQ-SCAN-18: tambahkan ke daftar Bahan Dihindari
            when {
                added -> Text(
                    "Sudah ditambahkan ke Bahan Dihindari",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                !item.isAvoided -> TextButton(onClick = onAvoid, contentPadding = PaddingValues(0.dp)) {
                    Text("Hindari bahan ini")
                }
            }
        }
    }
}

@Composable
private fun AvoidIngredientDialog(
    name: String,
    isLoading: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var reason by remember { mutableStateOf("alergi") }
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Hindari bahan ini?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("\"$name\" akan ditambahkan ke daftar Bahan Dihindari dan ditandai pada scan berikutnya.")
                Text("Alasan", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AVOID_REASONS.forEach { (value, label) ->
                        FilterChip(
                            selected = reason == value,
                            onClick = { reason = value },
                            label = { Text(label) },
                            enabled = !isLoading,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(reason) }, enabled = !isLoading) {
                Text(if (isLoading) "Menambahkan..." else "Tambahkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) { Text("Batal") }
        },
    )
}