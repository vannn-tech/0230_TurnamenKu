package com.example.a0230_turnamenku.ui.turnamen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.remote.TurnamenRequest
import com.example.a0230_turnamenku.data.repository.TurnamenRepository
import com.example.a0230_turnamenku.ui.navigation.ARG_ID
import com.example.a0230_turnamenku.ui.navigation.NO_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TurnamenFormState(
    val nama: String = "",
    val cabang: String = "",
    val lokasi: String = "",
    val tanggalMulai: String = "",
    val tanggalSelesai: String = "",
    val deskripsi: String = "",
    val status: String = "akan_datang",
    val namaError: Int? = null,
    val cabangError: Int? = null,
    val lokasiError: Int? = null,
    val mulaiError: Int? = null,
    val selesaiError: Int? = null,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

class TurnamenFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: TurnamenRepository,
) : ViewModel() {
    val editId: Int? = savedStateHandle.get<Int>(ARG_ID)?.takeIf { it != NO_ID }

    private val _state = MutableStateFlow(TurnamenFormState(loading = editId != null))
    val state: StateFlow<TurnamenFormState> = _state.asStateFlow()

    init {
        if (editId != null) loadExisting(editId)
    }

    fun loadExisting(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.detail(id)
                .onSuccess { d ->
                    _state.update {
                        it.copy(
                            nama = d.nama, cabang = d.cabang, lokasi = d.lokasi,
                            tanggalMulai = d.tanggalMulai, tanggalSelesai = d.tanggalSelesai,
                            deskripsi = d.deskripsi ?: "", status = d.status, loading = false,
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }

    fun onNama(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun onCabang(v: String) = _state.update { it.copy(cabang = v, cabangError = null) }
    fun onLokasi(v: String) = _state.update { it.copy(lokasi = v, lokasiError = null) }
    fun onMulai(v: String) = _state.update { it.copy(tanggalMulai = v, mulaiError = null, selesaiError = null) }
    fun onSelesai(v: String) = _state.update { it.copy(tanggalSelesai = v, selesaiError = null) }
    fun onDeskripsi(v: String) = _state.update { it.copy(deskripsi = v) }
    fun onStatus(v: String) = _state.update { it.copy(status = v) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        fun req(v: String, max: Int): Int? = when {
            v.isBlank() -> R.string.err_required
            v.trim().length > max -> R.string.err_too_long
            else -> null
        }
        val namaError = req(s.nama, 100)
        val cabangError = req(s.cabang, 50)
        val lokasiError = req(s.lokasi, 150)
        val mulaiError = if (s.tanggalMulai.isBlank()) R.string.err_required else null
        val selesaiError = when {
            s.tanggalSelesai.isBlank() -> R.string.err_required
            s.tanggalMulai.isNotBlank() && s.tanggalSelesai < s.tanggalMulai -> R.string.err_date_order // REQ-TRN-2
            else -> null
        }
        if (listOf(namaError, cabangError, lokasiError, mulaiError, selesaiError).any { it != null }) {
            _state.update {
                it.copy(
                    namaError = namaError, cabangError = cabangError, lokasiError = lokasiError,
                    mulaiError = mulaiError, selesaiError = selesaiError,
                )
            }
            return
        }
        val body = TurnamenRequest(
            nama = s.nama.trim(),
            cabang = s.cabang.trim(),
            lokasi = s.lokasi.trim(),
            tanggalMulai = s.tanggalMulai,
            tanggalSelesai = s.tanggalSelesai,
            deskripsi = s.deskripsi.trim().ifBlank { null },
            status = s.status,
        )
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val result = if (editId == null) repo.create(body) else repo.update(editId, body)
            result
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message) } }
        }
    }
}
