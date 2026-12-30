package com.example.myhalaldetector.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

/** Ikon status, agar status tidak hanya dibedakan lewat warna (SRS 4.1). */
fun statusIcon(status: String): ImageVector = when (status) {
    "halal" -> Icons.Filled.CheckCircle
    "haram" -> Icons.Filled.Cancel
    "syubhat" -> Icons.Filled.Warning
    else -> Icons.Filled.QuestionMark
}

/** Label kecil berisi ikon + teks + warna status. */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(statusIcon(status), contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            text = statusLabel(status),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}