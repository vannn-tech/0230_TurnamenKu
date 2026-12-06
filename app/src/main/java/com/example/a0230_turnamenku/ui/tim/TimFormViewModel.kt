package com.example.a0230_turnamenku.ui.tim

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.remote.TimRequest
import com.example.a0230_turnamenku.data.repository.TimRepository
import com.example.a0230_turnamenku.ui.navigation.ARG_ID
import com.example.a0230_turnamenku.ui.navigation.ARG_TURNAMEN_ID
import com.example.a0230_turnamenku.ui.navigation.NO_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimFormState(
    val nama: String = "",
    val singkatan: String = "",
    val asalInstansi: String = "",
    val namaManajer: String = "",
    val kontak: String = "",
    val namaError: Int? = null,
    val singkatanError: Int? = null,
    val instansiError: Int? = null,
    val manajerError: Int? = null,
    val kontakError: Int? = null,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

class TimFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: TimRepository,
) : ViewModel() {
    private val turnamenId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_TURNAMEN_ID))
    val editId: Int? = savedStateHandle.get<Int>(ARG_ID)?.takeIf { it != NO_ID }

    private val _state = MutableStateFlow(TimFormState(loading = editId != null))
    val state: StateFlow<TimFormState> = _state.asStateFlow()

    init {
        if (editId != null) loadExisting(editId)
    }

    fun loadExisting(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.detailTim(id)
                .onSuccess { d ->
                    _state.update {
                        it.copy(
                            nama = d.nama, singkatan = d.singkatan, asalInstansi = d.asalInstansi,
                            namaManajer = d.namaManajer, kontak = d.kontak ?: "", loading = false,
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun onNama(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun onSingkatan(v: String) = _state.update { it.copy(singkatan = v.uppercase(), singkatanError = null) }
    fun onInstansi(v: String) = _state.update { it.copy(asalInstansi = v, instansiError = null) }
    fun onManajer(v: String) = _state.update { it.copy(namaManajer = v, manajerError = null) }
    fun onKontak(v: String) = _state.update { it.copy(kontak = v, kontakError = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        fun req(v: String, max: Int): Int? = when {
            v.isBlank() -> R.string.err_required
            v.trim().length > max -> R.string.err_too_long
            else -> null
        }
        val namaError = req(s.nama, 60)
        val singkatanError = if (s.singkatan.trim().length !in 2..5) R.string.err_singkatan_len else null // REQ-TIM-1
        val instansiError = req(s.asalInstansi, 100)
        val manajerError = req(s.namaManajer, 100)
        val kontakError = if (s.kontak.trim().length > 20) R.string.err_too_long else null
        if (listOf(namaError, singkatanError, instansiError, manajerError, kontakError).any { it != null }) {
            _state.update {
                it.copy(
                    namaError = namaError, singkatanError = singkatanError, instansiError = instansiError,
                    manajerError = manajerError, kontakError = kontakError,
                )
            }
            return
        }
        val body = TimRequest(
            nama = s.nama.trim(),
            singkatan = s.singkatan.trim(),
            asalInstansi = s.asalInstansi.trim(),
            namaManajer = s.namaManajer.trim(),
            kontak = s.kontak.trim().ifBlank { null },
        )
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val result = if (editId == null) repo.createTim(turnamenId, body) else repo.updateTim(editId, body)
            result
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message) } }
        }
    }
}
