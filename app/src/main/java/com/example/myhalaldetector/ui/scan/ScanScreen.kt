package com.example.myhalaldetector.ui.scan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.ui.AppViewModelProvider

/** Halaman Scan Komposisi (F2 / REQ-SCAN). */
@Composable
fun ScanScreen(
    onBack: () -> Unit,
    viewModel: ScanViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Kamera: hasil foto langsung ditulis ke file yang disiapkan ViewModel
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onCameraResult(success)
    }
    // Galeri: photo picker bawaan Android, tidak perlu izin penyimpanan
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onGalleryPicked(uri)
    }
    val openCamera = { cameraLauncher.launch(viewModel.createCameraTarget()) }
    val openGallery = {
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Text("Scan Komposisi", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))

            when (state.step) {
                ScanStep.PICK -> PickPhotoContent(onCamera = openCamera, onGallery = openGallery)

                ScanStep.READING -> LoadingContent(state.imagePath, "Membaca teks komposisi...")

                ScanStep.EDIT -> EditTextContent(
                    imagePath = state.imagePath,
                    text = state.ocrText,
                    error = state.ocrTextError,
                    onTextChange = viewModel::onOcrTextChange,
                    onAnalyze = viewModel::analyze,
                    onRetake = openCamera,
                    onPickGallery = openGallery,
                )

                ScanStep.ANALYZING -> LoadingContent(
                    state.imagePath,
                    "Menganalisis bahan dengan AI...\nProses ini bisa memakan waktu beberapa detik.",
                )

                ScanStep.RESULT -> {
                    val result = state.result
                    if (result != null) {
                        ScanResultContent(
                            result = result,
                            productName = state.productName,
                            brand = state.brand,
                            productNameError = state.productNameError,
                            brandError = state.brandError,
                            isSaving = state.isSaving,
                            isSaved = state.isSaved,
                            onProductNameChange = viewModel::onProductNameChange,
                            onBrandChange = viewModel::onBrandChange,
                            onSave = viewModel::save,
                            onEditText = viewModel::backToEdit,
                            onScanAgain = viewModel::scanAgain,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickPhotoContent(onCamera: () -> Unit, onGallery: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Icon(
            Icons.Filled.DocumentScanner,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Foto label komposisi produk",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            "Pastikan tulisan komposisi terlihat jelas, tidak buram, dan cukup cahaya.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onCamera,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Ambil Foto")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onGallery,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Pilih dari Galeri")
        }
    }
}

@Composable
private fun LoadingContent(imagePath: String?, text: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        imagePath?.let { ImagePreview(it) }
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text(
            text,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EditTextContent(
    imagePath: String?,
    text: String,
    error: String?,
    onTextChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onRetake: () -> Unit,
    onPickGallery: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        imagePath?.let { ImagePreview(it) }
        Spacer(Modifier.height(16.dp))
        Text("Teks komposisi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Periksa hasil bacaan dan perbaiki bila ada huruf yang salah.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            minLines = 6,
            isError = error != null,
            supportingText = if (error != null) {
                { Text(error) }
            } else {
                null
            },
            placeholder = { Text("Contoh: gula, tepung terigu, gelatin, E471") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onAnalyze,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text("Analisis Kehalalan")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = onRetake) { Text("Foto ulang") }
            TextButton(onClick = onPickGallery) { Text("Pilih foto lain") }
        }
    }
}