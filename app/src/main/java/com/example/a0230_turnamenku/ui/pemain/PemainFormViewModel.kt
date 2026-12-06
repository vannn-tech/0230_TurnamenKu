package com.example.a0230_turnamenku.ui.pemain

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.remote.PemainRequest
import com.example.a0230_turnamenku.data.repository.TimRepository
import com.example.a0230_turnamenku.ui.navigation.ARG_ID
import com.example.a0230_turnamenku.ui.navigation.ARG_TIM_ID
import com.example.a0230_turnamenku.ui.navigation.NO_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PemainFormState(
    val nama: String = "",
    val nomor: String = "",
    val posisi: String = "",
    val aktif: Boolean = true,
    val namaError: Int? = null,
    val nomorError: Int? = null,
    val posisiError: Int? = null,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

class PemainFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: TimRepository,
) : ViewModel() {
    private val timId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_TIM_ID))
    val editId: Int? = savedStateHandle.get<Int>(ARG_ID)?.takeIf { it != NO_ID }

    private val _state = MutableStateFlow(PemainFormState(loading = editId != null))
    val state: StateFlow<PemainFormState> = _state.asStateFlow()

    init {
        if (editId != null) loadExisting(editId)
    }

    fun loadExisting(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.detailPemain(id)
                .onSuccess { d ->
                    _state.update {
                        it.copy(
                            nama = d.nama, nomor = d.nomorPunggung.toString(),
                            posisi = d.posisi ?: "", aktif = d.aktif, loading = false,
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun onNama(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun onNomor(v: String) = _state.update { it.copy(nomor = v.filter { c -> c.isDigit() }, nomorError = null) }
    fun onPosisi(v: String) = _state.update { it.copy(posisi = v, posisiError = null) }
    fun onAktif(v: Boolean) = _state.update { it.copy(aktif = v) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val namaError = when {
            s.nama.isBlank() -> R.string.err_required
            s.nama.trim().length > 80 -> R.string.err_too_long
            else -> null
        }
        val nomorInt = s.nomor.toIntOrNull()
        val nomorError = if (nomorInt == null || nomorInt !in 0..999) R.string.err_nomor_range else null
        val posisiError = if (s.posisi.trim().length > 50) R.string.err_too_long else null
        if (namaError != null || nomorError != null || posisiError != null) {
            _state.update { it.copy(namaError = namaError, nomorError = nomorError, posisiError = posisiError) }
            return
        }
        val body = PemainRequest(
            nama = s.nama.trim(),
            nomorPunggung = nomorInt ?: 0,
            posisi = s.posisi.trim().ifBlank { null },
            aktif = s.aktif,
        )
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val result = if (editId == null) repo.createPemain(timId, body) else repo.updatePemain(editId, body)
            result
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message) } }
        }
    }
}
