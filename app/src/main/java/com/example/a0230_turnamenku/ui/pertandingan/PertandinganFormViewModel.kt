package com.example.a0230_turnamenku.ui.pertandingan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.remote.PertandinganRequest
import com.example.a0230_turnamenku.data.remote.TimItem
import com.example.a0230_turnamenku.data.repository.PertandinganRepository
import com.example.a0230_turnamenku.data.repository.TimRepository
import com.example.a0230_turnamenku.ui.navigation.ARG_ID
import com.example.a0230_turnamenku.ui.navigation.ARG_TURNAMEN_ID
import com.example.a0230_turnamenku.ui.navigation.NO_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PertandinganFormState(
    val tim: List<TimItem> = emptyList(),
    val timAId: Int? = null,
    val timBId: Int? = null,
    val tanggal: String = "",
    val jam: String = "",
    val lokasi: String = "",
    val putaran: String = "1",
    val status: String = "terjadwal",
    val skorA: String = "",
    val skorB: String = "",
    val timAError: Int? = null,
    val timBError: Int? = null,
    val tanggalError: Int? = null,
    val jamError: Int? = null,
    val lokasiError: Int? = null,
    val putaranError: Int? = null,
    val skorAError: Int? = null,
    val skorBError: Int? = null,
    val loading: Boolean = true,
    val loaded: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

/** Form tambah/ubah pertandingan sekaligus input dan koreksi skor (SRS 3.6, UI-09). */
class PertandinganFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val timRepo: TimRepository,
    private val repo: PertandinganRepository,
) : ViewModel() {
    private val turnamenId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_TURNAMEN_ID))
    val editId: Int? = savedStateHandle.get<Int>(ARG_ID)?.takeIf { it != NO_ID }

    private val _state = MutableStateFlow(PertandinganFormState())
    val state: StateFlow<PertandinganFormState> = _state.asStateFlow()

    init {
        load()
    }

    /** Memuat daftar tim turnamen untuk pilihan Tim A dan B, serta data lama saat mengubah. */
    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val timResult = timRepo.listTim(turnamenId, "")
            val tim = timResult.getOrNull()
            if (tim == null) {
                _state.update { it.copy(loading = false, error = timResult.exceptionOrNull()?.message ?: "") }
                return@launch
            }
            if (editId == null) {
                _state.update { it.copy(tim = tim, loading = false, loaded = true) }
                return@launch
            }
            repo.detail(editId)
                .onSuccess { p ->
                    val bagian = p.jadwal.split(" ")
                    _state.update {
                        it.copy(
                            tim = tim,
                            timAId = p.timAId,
                            timBId = p.timBId,
                            tanggal = bagian.getOrElse(0) { "" },
                            jam = bagian.getOrElse(1) { "" },
                            lokasi = p.lokasi ?: "",
                            putaran = p.putaran.toString(),
                            status = p.status,
                            skorA = p.skorA?.toString() ?: "",
                            skorB = p.skorB?.toString() ?: "",
                            loading = false,
                            loaded = true,
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message ?: "") } }
        }
    }

    fun onTimA(id: Int) = _state.update { it.copy(timAId = id, timAError = null, timBError = null) }
    fun onTimB(id: Int) = _state.update { it.copy(timBId = id, timBError = null) }
    fun onTanggal(v: String) = _state.update { it.copy(tanggal = v, tanggalError = null) }
    fun onJam(v: String) = _state.update { it.copy(jam = v, jamError = null) }
    fun onLokasi(v: String) = _state.update { it.copy(lokasi = v, lokasiError = null) }
    fun onPutaran(v: String) = _state.update { it.copy(putaran = v.filter(Char::isDigit), putaranError = null) }
    fun onStatus(v: String) = _state.update { it.copy(status = v, skorAError = null, skorBError = null) }
    fun onSkorA(v: String) = _state.update { it.copy(skorA = v.filter(Char::isDigit), skorAError = null) }
    fun onSkorB(v: String) = _state.update { it.copy(skorB = v.filter(Char::isDigit), skorBError = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val timAError = if (s.timAId == null) R.string.err_pilih_tim else null
        val timBError = when {
            s.timBId == null -> R.string.err_pilih_tim
            s.timBId == s.timAId -> R.string.err_tim_sama // REQ-PTD-2
            else -> null
        }
        val tanggalError = if (s.tanggal.isBlank()) R.string.err_required else null
        val jamError = if (s.jam.isBlank()) R.string.err_required else null
        val lokasiError = if (s.lokasi.trim().length > 150) R.string.err_too_long else null
        val putaran = s.putaran.toIntOrNull()
        val putaranError = if (putaran == null || putaran < 1 || putaran > 255) R.string.err_putaran else null
        // Skor wajib berdua saat selesai; pada status lain skor tidak dikirim (REQ-PTD-3)
        val selesai = s.status == "selesai"
        val skorA = s.skorA.toIntOrNull()
        val skorB = s.skorB.toIntOrNull()
        val skorAError = if (selesai && (skorA == null || skorA > 999)) R.string.err_skor else null
        val skorBError = if (selesai && (skorB == null || skorB > 999)) R.string.err_skor else null
        if (listOf(timAError, timBError, tanggalError, jamError, lokasiError, putaranError, skorAError, skorBError)
                .any { it != null }
        ) {
            _state.update {
                it.copy(
                    timAError = timAError, timBError = timBError, tanggalError = tanggalError, jamError = jamError,
                    lokasiError = lokasiError, putaranError = putaranError, skorAError = skorAError,
                    skorBError = skorBError,
                )
            }
            return
        }
        val body = PertandinganRequest(
            timAId = checkNotNull(s.timAId),
            timBId = checkNotNull(s.timBId),
            jadwal = "${s.tanggal} ${s.jam}",
            lokasi = s.lokasi.trim().ifBlank { null },
            putaran = checkNotNull(putaran),
            skorA = if (selesai) skorA else null,
            skorB = if (selesai) skorB else null,
            status = s.status,
        )
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val result = if (editId == null) repo.create(turnamenId, body) else repo.update(editId, body)
            result
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message) } }
        }
    }
}
