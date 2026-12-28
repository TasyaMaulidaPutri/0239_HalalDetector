package com.example.myhalaldetector.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.local.ImageStorage
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.data.repository.HistoryRepository
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Dialog catatan: menandai favorit + catatan (REQ-FAV-1) atau mengubah catatan (REQ-FAV-3). */
data class NoteDialogState(
    val scan: ScanDto,
    val markFavorite: Boolean,
    val text: String,
    val error: String? = null,
    val isSaving: Boolean = false,
)

data class ScanListUiState(
    val items: List<ScanDto> = emptyList(),
    val search: String = "",
    val statusFilter: String? = null, // null = semua status
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val page: Int = 1,
    val totalPages: Int = 1,
    val errorMessage: String? = null,
    val selectedIds: Set<Int> = emptySet(), // tidak kosong = mode pilih (hapus banyak)
    val showBulkDeleteConfirm: Boolean = false,
    val noteDialog: NoteDialogState? = null,
    val message: String? = null, // pesan sekali tampil (snackbar)
)

/**
 * Logika daftar riwayat yang dipakai bersama oleh halaman Riwayat (F3) dan Favorit (F4).
 * favoritesOnly = true hanya menampilkan riwayat dengan is_favorite = true.
 */
open class ScanListViewModel(
    private val repository: HistoryRepository,
    private val imageStorage: ImageStorage,
    private val favoritesOnly: Boolean,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanListUiState())
    val uiState: StateFlow<ScanListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    // ---------- Daftar, pencarian, filter ----------

    /** Dipanggil setiap halaman tampil, agar perubahan dari halaman detail ikut terlihat. */
    fun load(delayMs: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMs)
            // Loading penuh hanya saat belum ada data, supaya layar tidak berkedip saat refresh
            _uiState.update { it.copy(isLoading = it.items.isEmpty(), errorMessage = null) }
            val state = _uiState.value
            when (val result = repository.getList(state.search, state.statusFilter, favoritesOnly, 1)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        items = result.data.items,
                        page = result.data.page,
                        totalPages = result.data.totalPages,
                        isLoading = false,
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        message = if (it.items.isNotEmpty()) result.message else null,
                    )
                }
            }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        load(delayMs = 400) // tunggu sebentar agar API tidak dipanggil setiap huruf
    }

    fun onStatusFilterChange(status: String?) {
        _uiState.update { it.copy(statusFilter = status) }
        load()
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.page >= state.totalPages) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            when (val result = repository.getList(state.search, state.statusFilter, favoritesOnly, state.page + 1)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        items = (it.items + result.data.items).distinctBy { scan -> scan.id },
                        page = result.data.page,
                        totalPages = result.data.totalPages,
                        isLoadingMore = false,
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoadingMore = false, message = result.message)
                }
            }
        }
    }

    // ---------- Pilih & hapus banyak (REQ-HIST-5) ----------

    fun toggleSelect(scan: ScanDto) = _uiState.update { state ->
        val selected = if (scan.id in state.selectedIds) state.selectedIds - scan.id else state.selectedIds + scan.id
        state.copy(selectedIds = selected)
    }

    fun clearSelection() = _uiState.update { it.copy(selectedIds = emptySet()) }

    fun askBulkDelete() = _uiState.update { it.copy(showBulkDeleteConfirm = it.selectedIds.isNotEmpty()) }

    fun cancelBulkDelete() = _uiState.update { it.copy(showBulkDeleteConfirm = false) }

    fun confirmBulkDelete() {
        val state = _uiState.value
        val ids = state.selectedIds.toList()
        if (ids.isEmpty()) return
        val photoPaths = state.items.filter { it.id in state.selectedIds }.map { it.imagePath }
        _uiState.update { it.copy(showBulkDeleteConfirm = false) }

        viewModelScope.launch {
            when (val result = repository.bulkDelete(ids)) {
                is Resource.Success -> {
                    photoPaths.forEach { imageStorage.delete(it) } // foto lokal ikut dihapus
                    _uiState.update { s ->
                        s.copy(
                            items = s.items.filterNot { it.id in ids },
                            selectedIds = emptySet(),
                            message = result.data,
                        )
                    }
                }
                is Resource.Error -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    // ---------- Favorit (REQ-FAV-1, 3, 4) ----------

    /** Ikon hati: kalau sudah favorit -> keluarkan dari favorit; kalau belum -> buka dialog catatan. */
    fun onFavoriteClick(scan: ScanDto) {
        if (scan.isFavorite) {
            viewModelScope.launch {
                when (val result = repository.setFavorite(scan.id, false)) {
                    is Resource.Success -> {
                        replaceItem(result.data)
                        _uiState.update { it.copy(message = "Dihapus dari Favorit") }
                    }
                    is Resource.Error -> _uiState.update { it.copy(message = result.message) }
                }
            }
        } else {
            _uiState.update {
                it.copy(noteDialog = NoteDialogState(scan, markFavorite = true, text = scan.note.orEmpty()))
            }
        }
    }

    fun openEditNote(scan: ScanDto) = _uiState.update {
        it.copy(noteDialog = NoteDialogState(scan, markFavorite = false, text = scan.note.orEmpty()))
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
            val result = if (dialog.markFavorite) {
                repository.setFavorite(dialog.scan.id, true, dialog.text.ifBlank { null })
            } else {
                repository.updateNote(dialog.scan.id, dialog.text)
            }
            when (result) {
                is Resource.Success -> {
                    replaceItem(result.data)
                    _uiState.update {
                        it.copy(
                            noteDialog = null,
                            message = if (dialog.markFavorite) "Ditambahkan ke Favorit" else "Catatan diperbarui",
                        )
                    }
                }
                is Resource.Error -> updateDialog {
                    it.copy(isSaving = false, error = result.fieldErrors["note"] ?: result.message)
                }
            }
        }
    }

    private fun updateDialog(transform: (NoteDialogState) -> NoteDialogState) =
        _uiState.update { state -> state.noteDialog?.let { state.copy(noteDialog = transform(it)) } ?: state }

    /** Ganti satu item dengan data terbaru; di halaman Favorit, item yang tidak favorit lagi dikeluarkan. */
    private fun replaceItem(newItem: ScanDto) = _uiState.update { state ->
        val items = state.items.map { if (it.id == newItem.id) newItem else it }
        state.copy(items = if (favoritesOnly) items.filter { it.isFavorite } else items)
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }
}

/** ViewModel halaman Riwayat Scan (F3): semua riwayat milik pengguna. */
class HistoryViewModel(
    repository: HistoryRepository,
    imageStorage: ImageStorage,
) : ScanListViewModel(repository, imageStorage, favoritesOnly = false)