package com.example.myhalaldetector.ui.favorite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.ui.AppViewModelProvider
import com.example.myhalaldetector.ui.history.ScanList

/** Halaman Favorit (F4 / REQ-FAV): riwayat dengan is_favorite = true. */
@Composable
fun FavoriteScreen(
    onOpenDetail: (Int) -> Unit,
    viewModel: FavoriteViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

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
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Text("Favorit", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Produk yang sering kamu cek. Ketuk ikon hati untuk mengeluarkan dari Favorit.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Cari di favorit...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))

            ScanList(
                state = state,
                emptyMessage = if (state.search.isBlank()) {
                    "Belum ada favorit. Tandai riwayat scan dengan ikon hati."
                } else {
                    "Favorit tidak ditemukan."
                },
                onItemClick = { scan -> onOpenDetail(scan.id) },
                onItemLongClick = { },
                onFavoriteClick = viewModel::onFavoriteClick,
                onEditNote = viewModel::openEditNote,
                onLoadMore = { viewModel.loadMore() },
                onRetry = { viewModel.load() },
            )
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
}