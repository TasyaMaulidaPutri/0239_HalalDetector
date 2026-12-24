package com.example.myhalaldetector.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.NoFood
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.ui.AppViewModelProvider
import com.example.myhalaldetector.ui.profile.ProfileViewModel
import com.example.myhalaldetector.ui.theme.StatusHalal
import com.example.myhalaldetector.ui.theme.StatusHaram
import com.example.myhalaldetector.ui.theme.StatusSyubhat
import com.example.myhalaldetector.ui.theme.StatusUnknown

@Composable
fun HomeScreen(
    onOpenAvoided: () -> Unit,
    // Memakai ProfileViewModel hanya untuk mengambil nama pengguna dari sesi
    profileViewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val name by profileViewModel.userName.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("Halo, ${name.ifBlank { "Pengguna" }}", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Mau cek produk apa hari ini?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))

        // Kartu Scan (diaktifkan di tahap Scan)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Scan Komposisi",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    "Foto label komposisi dan lihat status kehalalan tiap bahan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { /* Tahap Scan: buka halaman Scan */ },
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimary,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text("Mulai Scan (segera)")
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedCard(onClick = onOpenAvoided, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.NoFood, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Bahan Dihindari", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Atur bahan alergi atau pilihan pribadi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Keterangan warna status (SRS 4.1)
        Spacer(Modifier.height(24.dp))
        Text("Arti status", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        StatusLegend("Halal", "Bahan jelas halal", StatusHalal)
        StatusLegend("Haram", "Mengandung bahan yang diharamkan", StatusHaram)
        StatusLegend("Syubhat", "Sumber bahan tidak jelas, perlu verifikasi", StatusSyubhat)
        StatusLegend("Tidak Dikenal", "Bahan tidak dikenali, perlu verifikasi", StatusUnknown)
    }
}

@Composable
private fun StatusLegend(title: String, description: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Box(
            Modifier
                .size(12.dp)
                .background(color, CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}