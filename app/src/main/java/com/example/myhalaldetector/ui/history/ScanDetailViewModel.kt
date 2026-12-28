package com.example.myhalaldetector.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.local.ImageStorage
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.data.repository.HistoryRepository
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.Validator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Form ubah data riwayat (REQ-HIST-4). */
data class EditScanForm(
    val productName: String,
    val brand: String,
    val category: String,
    val note: String,
    val productNameError: String? = null,
    val brandError: String? = null,
    val categoryError: String? = null,
    val noteError: String? = null,
    val isSaving: Boolean = false,
)

data class ScanDetailUiState(
    val scan: ScanDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isFavoriteLoading: Boolean = false,
    val noteDialog: NoteDialogState? = null,
    val editForm: EditScanForm? = null,
    val showDeleteConfirm: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false, // true = kembali ke halaman sebelumnya
    val message: String? = null,
)

/** Detail satu riwayat scan: lihat, ubah, favorit, dan hapus (F3 & F4). */
class ScanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: HistoryRepository,
    private val imageStorage: ImageStorage,
) : ViewModel() {

    // ID riwayat dikirim lewat rute navigasi "scan_detail/{id}"
    private val scanId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(ScanDetailUiState())
    val uiState: StateFlow<ScanDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getDetail(scanId)) {
                is Resource.Success -> _uiState.update { it.copy(scan = result.data, isLoading = false) }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    // ---------- Favorit (REQ-FAV-1, 4) ----------

    fun toggleFavorite() {
        val scan = _uiState.value.scan ?: return
        if (scan.isFavorite) {
            viewModelScope.launch {
                _uiState.update { it.copy(isFavoriteLoading = true) }
                when (val result = repository.setFavorite(scan.id, false)) {
                    is Resource.Success -> _uiState.update {
                        it.copy(scan = result.data, isFavoriteLoading = false, message = "Dihapus dari Favorit")
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isFavoriteLoading = false, message = result.message)
                    }
                }
            }
        } else {
            _uiState.update {
                it.copy(noteDialog = NoteDialogState(scan, markFavorite = true, text = scan.note.orEmpty()))
            }
        }
    }

    fun onNoteChange(value: String) = updateDialog { it.copy(text = value, error = null) }

    fun dismissNote() = _uiState.update { it.copy(noteDialog = null) }

    fun saveNote() {
        val dialog = _uiState.value.noteDialog ?: return
        val error = Validator.note(dialog.text)
        if (error != null) {
            updateDialog { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            updateDialog { it.copy(isSaving = true) }
            when (val result = repository.setFavorite(scanId, true, dialog.text.ifBlank { null })) {
                is Resource.Success -> _uiState.update {
                    it.copy(scan = result.data, noteDialog = null, message = "Ditambahkan ke Favorit")
                }
                is Resource.Error -> updateDialog {
                    it.copy(isSaving = false, error = result.fieldErrors["note"] ?: result.message)
                }
            }
        }
    }

    private fun updateDialog(transform: (NoteDialogState) -> NoteDialogState) =
        _uiState.update { state -> state.noteDialog?.let { state.copy(noteDialog = transform(it)) } ?: state }

    // ---------- Ubah data riwayat (REQ-HIST-4) ----------

    fun openEdit() {
        val scan = _uiState.value.scan ?: return
        _uiState.update {
            it.copy(
                editForm = EditScanForm(
                    productName = scan.productName.orEmpty(),
                    brand = scan.brand.orEmpty(),
                    category = scan.category.orEmpty(),
                    note = scan.note.orEmpty(),
                ),
            )
        }
    }

    fun closeEdit() = _uiState.update { it.copy(editForm = null) }

    fun onEditProductName(value: String) = updateForm { it.copy(productName = value, productNameError = null) }
    fun onEditBrand(value: String) = updateForm { it.copy(brand = value, brandError = null) }
    fun onEditCategory(value: String) = updateForm { it.copy(category = value, categoryError = null) }
    fun onEditNote(value: String) = updateForm { it.copy(note = value, noteError = null) }

    fun saveEdit() {
        val form = _uiState.value.editForm ?: return
        val productNameError = Validator.optionalProductText(form.productName, "Nama produk", 150)
        val brandError = Validator.optionalProductText(form.brand, "Merek", 100)
        val categoryError = Validator.optionalProductText(form.category, "Kategori", 100)
        val noteError = Validator.note(form.note)
        if (productNameError != null || brandError != null || categoryError != null || noteError != null) {
            updateForm {
                it.copy(
                    productNameError = productNameError,
                    brandError = brandError,
                    categoryError = categoryError,
                    noteError = noteError,
                )
            }
            return
        }

        viewModelScope.launch {
            updateForm { it.copy(isSaving = true) }
            when (
                val result = repository.updateInfo(scanId, form.productName, form.brand, form.category, form.note)
            ) {
                is Resource.Success -> _uiState.update {
                    it.copy(scan = result.data, editForm = null, message = "Riwayat berhasil diperbarui")
                }
                is Resource.Error -> {
                    updateForm {
                        it.copy(
                            isSaving = false,
                            productNameError = result.fieldErrors["product_name"],
                            brandError = result.fieldErrors["brand"],
                            categoryError = result.fieldErrors["category"],
                            noteError = result.fieldErrors["note"],
                        )
                    }
                    _uiState.update { it.copy(message = result.message) }
                }
            }
        }
    }

    private fun updateForm(transform: (EditScanForm) -> EditScanForm) =
        _uiState.update { state -> state.editForm?.let { state.copy(editForm = transform(it)) } ?: state }

    // ---------- Hapus satu riwayat (REQ-HIST-5) ----------

    fun askDelete() = _uiState.update { it.copy(showDeleteConfirm = true) }

    fun cancelDelete() = _uiState.update { it.copy(showDeleteConfirm = false) }

    fun confirmDelete() {
        val scan = _uiState.value.scan ?: return
        _uiState.update { it.copy(showDeleteConfirm = false, isDeleting = true) }
        viewModelScope.launch {
            when (val result = repository.delete(scan.id)) {
                is Resource.Success -> {
                    imageStorage.delete(scan.imagePath) // foto lokal ikut dihapus
                    _uiState.update { it.copy(isDeleting = false, isDeleted = true) }
                }
                is Resource.Error -> _uiState.update { it.copy(isDeleting = false, message = result.message) }
            }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }
}