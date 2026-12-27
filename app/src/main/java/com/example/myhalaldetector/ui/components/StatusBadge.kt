package com.example.myhalaldetector.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myhalaldetector.ui.theme.StatusHalal
import com.example.myhalaldetector.ui.theme.StatusHaram
import com.example.myhalaldetector.ui.theme.StatusSyubhat
import com.example.myhalaldetector.ui.theme.StatusUnknown

/** Warna status sesuai SRS 4.1: hijau halal, merah haram, kuning syubhat, abu-abu tidak dikenal. */
fun statusColor(status: String): Color = when (status) {
    "halal" -> StatusHalal
    "haram" -> StatusHaram
    "syubhat" -> StatusSyubhat
    else -> StatusUnknown
}

fun statusLabel(status: String): String = when (status) {
    "halal" -> "Halal"
    "haram" -> "Haram"
    "syubhat" -> "Syubhat"
    else -> "Tidak Dikenal"
}

/** Label kecil berwarna untuk status bahan / produk. */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Text(
        text = statusLabel(status),
        color = color,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}