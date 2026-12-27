package com.example.myhalaldetector.ui.scan

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.local.ImageStorage
import com.example.myhalaldetector.data.ocr.TextRecognizerHelper
import com.example.myhalaldetector.data.remote.dto.AnalyzeResultDto
import com.example.myhalaldetector.data.repository.ScanRepository
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.Validator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

/** Tahapan di halaman Scan. */
enum class ScanStep { PICK, READING, EDIT, ANALYZING, RESULT }

data class ScanUiState(
    val step: ScanStep = ScanStep.PICK,
    val imagePath: String? = null,
    val ocrText: String = "",
    val ocrTextError: String? = null,
    val result: AnalyzeResultDto? = null,
    val productName: String = "",
    val brand: String = "",
    val productNameError: String? = null,
    val brandError: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null, // pesan sekali tampil (snackbar)
)

/**
 * Alur scan (SRS 3.2.2): ambil foto -> OCR ML Kit -> pengguna cek/ubah teks
 * -> analisis lewat backend (Gemini) -> tampilkan hasil -> simpan ke riwayat (opsional).
 */
class ScanViewModel(
    private val scanRepository: ScanRepository,
    private val imageStorage: ImageStorage,
    private val textRecognizer: TextRecognizerHelper,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    // File tujuan foto kamera, disiapkan sebelum aplikasi kamera dibuka
    private var pendingCameraFile: File? = null

    // ---------- Ambil foto ----------

    fun createCameraTarget(): Uri {
        val (file, uri) = imageStorage.createCameraFile()
        pendingCameraFile = file
        return uri
    }

    fun onCameraResult(success: Boolean) {
        val file = pendingCameraFile ?: return
        pendingCameraFile = null
        if (success && file.length() > 0) {
            readText(file)
        } else {
            // Kamera dibatalkan: hapus file kosong
            viewModelScope.launch { imageStorage.delete(file.absolutePath) }
        }
    }

    fun onGalleryPicked(uri: Uri?) {
        if (uri == null) return // pengguna batal memilih
        viewModelScope.launch {
            try {
                readText(imageStorage.copyFromGallery(uri))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(message = "Foto tidak bisa dibuka, coba pilih foto lain") }
            }
        }
    }

    // ---------- OCR ----------

    private fun readText(file: File) {
        discardUnsavedPhoto() // foto lama yang belum disimpan dibuang
        _uiState.value = ScanUiState(step = ScanStep.READING, imagePath = file.absolutePath)
        viewModelScope.launch {
            val text = try {
                textRecognizer.recognize(Uri.fromFile(file)).trim()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ""
            }
            _uiState.update {
                it.copy(
                    step = ScanStep.EDIT,
                    ocrText = text,
                    ocrTextError = if (text.isBlank()) {
                        "Teks tidak terbaca. Coba foto ulang dengan cahaya cukup, atau ketik komposisinya manual."
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun onOcrTextChange(value: String) =
        _uiState.update { it.copy(ocrText = value, ocrTextError = null) }

    // ---------- Analisis ----------

    fun analyze() {
        val state = _uiState.value
        val error = Validator.ocrText(state.ocrText)
        if (error != null) {
            _uiState.update { it.copy(ocrTextError = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(step = ScanStep.ANALYZING) }
            when (val result = scanRepository.analyze(state.ocrText)) {
                is Resource.Success -> _uiState.update {
                    it.copy(step = ScanStep.RESULT, result = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        step = ScanStep.EDIT,
                        ocrTextError = result.fieldErrors["ocr_text"],
                        message = result.message,
                    )
                }
            }
        }
    }

    /** Kembali ke langkah ubah teks dari halaman hasil. */
    fun backToEdit() = _uiState.update { it.copy(step = ScanStep.EDIT, result = null) }

    // ---------- Simpan ke riwayat ----------

    fun onProductNameChange(value: String) =
        _uiState.update { it.copy(productName = value, productNameError = null) }

    fun onBrandChange(value: String) =
        _uiState.update { it.copy(brand = value, brandError = null) }

    fun save() {
        val state = _uiState.value
        val result = state.result ?: return
        val imagePath = state.imagePath ?: return
        if (state.isSaving || state.isSaved) return

        val productNameError = Validator.optionalProductText(state.productName, "Nama produk", 150)
        val brandError = Validator.optionalProductText(state.brand, "Merek", 100)
        if (productNameError != null || brandError != null) {
            _uiState.update { it.copy(productNameError = productNameError, brandError = brandError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (
                val saved = scanRepository.saveScan(imagePath, state.ocrText, state.productName, state.brand, result)
            ) {
                is Resource.Success -> _uiState.update {
                    it.copy(isSaving = false, isSaved = true, message = "Hasil scan tersimpan di Riwayat")
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        message = saved.message,
                        productNameError = saved.fieldErrors["product_name"],
                        brandError = saved.fieldErrors["brand"],
                    )
                }
            }
        }
    }

    // ---------- Lain-lain ----------

    fun scanAgain() {
        discardUnsavedPhoto()
        _uiState.value = ScanUiState()
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun discardUnsavedPhoto() {
        val state = _uiState.value
        val path = state.imagePath
        if (path != null && !state.isSaved) {
            viewModelScope.launch { imageStorage.delete(path) }
        }
    }

    override fun onCleared() {
        // Keluar dari halaman Scan tanpa menyimpan: foto dihapus agar tidak menumpuk
        val state = _uiState.value
        val path = state.imagePath
        if (path != null && !state.isSaved) File(path).delete()
        pendingCameraFile?.delete()
    }
}