package com.example.myhalaldetector.ui.avoided

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.remote.dto.AvoidedDto
import com.example.myhalaldetector.data.repository.AvoidedRepository
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Isi form tambah/ubah. id = null berarti mode tambah. */
data class AvoidedForm(
    val id: Int? = null,
    val name: String = "",
    val reason: String = "alergi",
    val note: String = "",
    val nameError: String? = null,
    val noteError: String? = null,
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
)

data class AvoidedUiState(
    val items: List<AvoidedDto> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val page: Int = 1,
    val totalPages: Int = 1,
    val errorMessage: String? = null,
    val form: AvoidedForm? = null,          // tidak null = dialog form terbuka
    val deleteTarget: AvoidedDto? = null,   // tidak null = dialog hapus terbuka
    val snackbar: String? = null,
)

class AvoidedViewModel(private val repository: AvoidedRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AvoidedUiState())
    val uiState: StateFlow<AvoidedUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    // ---------- Daftar & pencarian ----------

    /** Muat ulang dari halaman 1. delayMs dipakai agar pencarian tidak memanggil API tiap huruf. */
    fun load(delayMs: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMs)
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getList(_uiState.value.search, 1)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        items = result.data.items,
                        page = result.data.page,
                        totalPages = result.data.totalPages,
                        isLoading = false,
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        load(delayMs = 400)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.page >= state.totalPages) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            when (val result = repository.getList(state.search, state.page + 1)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        items = (it.items + result.data.items).distinctBy { item -> item.id },
                        page = result.data.page,
                        totalPages = result.data.totalPages,
                        isLoadingMore = false,
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoadingMore = false, snackbar = result.message)
                }
            }
        }
    }

    // ---------- Form tambah / ubah ----------

    fun openAdd() = _uiState.update { it.copy(form = AvoidedForm()) }

    fun openEdit(item: AvoidedDto) = _uiState.update {
        it.copy(form = AvoidedForm(id = item.id, name = item.name, reason = item.reason, note = item.note.orEmpty()))
    }

    fun closeForm() = _uiState.update { it.copy(form = null) }

    fun onNameChange(value: String) = updateForm { it.copy(name = value, nameError = null, errorMessage = null) }
    fun onReasonChange(value: String) = updateForm { it.copy(reason = value) }
    fun onNoteChange(value: String) = updateForm { it.copy(note = value, noteError = null, errorMessage = null) }

    fun save() {
        val form = _uiState.value.form ?: return
        val nameError = Validator.ingredientName(form.name)
        val noteError = Validator.note(form.note)
        if (nameError != null || noteError != null) {
            updateForm { it.copy(nameError = nameError, noteError = noteError) }
            return
        }

        viewModelScope.launch {
            updateForm { it.copy(isSaving = true, errorMessage = null) }
            val result = if (form.id == null) {
                repository.add(form.name, form.reason, form.note)
            } else {
                repository.update(form.id, form.name, form.reason, form.note)
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(form = null, snackbar = result.data) }
                    load()
                }
                is Resource.Error -> updateForm {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.message, // mis. "Bahan ini sudah ada..." (REQ-AVOID-7)
                        nameError = result.fieldErrors["name"],
                        noteError = result.fieldErrors["note"],
                    )
                }
            }
        }
    }

    private fun updateForm(transform: (AvoidedForm) -> AvoidedForm) =
        _uiState.update { state -> state.form?.let { state.copy(form = transform(it)) } ?: state }

    // ---------- Aktif / nonaktif ----------

    fun toggleActive(item: AvoidedDto) {
        val newValue = !item.isActive
        replaceItem(item.copy(isActive = newValue)) // langsung berubah di layar
        viewModelScope.launch {
            when (val result = repository.setActive(item.id, newValue)) {
                is Resource.Success -> replaceItem(result.data)
                is Resource.Error -> {
                    replaceItem(item) // gagal: kembalikan seperti semula
                    _uiState.update { it.copy(snackbar = result.message) }
                }
            }
        }
    }

    private fun replaceItem(newItem: AvoidedDto) = _uiState.update { state ->
        state.copy(items = state.items.map { if (it.id == newItem.id) newItem else it })
    }

    // ---------- Hapus (dengan konfirmasi) ----------

    fun askDelete(item: AvoidedDto) = _uiState.update { it.copy(deleteTarget = item) }

    fun cancelDelete() = _uiState.update { it.copy(deleteTarget = null) }

    fun confirmDelete() {
        val target = _uiState.value.deleteTarget ?: return
        _uiState.update { it.copy(deleteTarget = null) }
        viewModelScope.launch {
            when (val result = repository.delete(target.id)) {
                is Resource.Success -> _uiState.update { state ->
                    state.copy(items = state.items.filterNot { it.id == target.id }, snackbar = result.data)
                }
                is Resource.Error -> _uiState.update { it.copy(snackbar = result.message) }
            }
        }
    }

    fun snackbarShown() = _uiState.update { it.copy(snackbar = null) }
}