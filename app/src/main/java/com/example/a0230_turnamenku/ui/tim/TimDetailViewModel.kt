package com.example.a0230_turnamenku.ui.tim

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.data.remote.PemainDto
import com.example.a0230_turnamenku.data.remote.TimDetail
import com.example.a0230_turnamenku.data.repository.TimRepository
import com.example.a0230_turnamenku.data.repository.TurnamenRepository
import com.example.a0230_turnamenku.ui.components.UiState
import com.example.a0230_turnamenku.ui.navigation.ARG_ID
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimDetailState(
    val tim: UiState<TimDetail> = UiState.Loading,
    /** id panitia pemilik turnamen, dipakai untuk menentukan hak ubah dan hapus. */
    val ownerId: Int? = null,
    val query: String = "",
    val pemain: UiState<List<PemainDto>> = UiState.Loading,
    val message: String? = null,
    val timDeleted: Boolean = false,
)

@OptIn(FlowPreview::class)
class TimDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val timRepo: TimRepository,
    private val turnamenRepo: TurnamenRepository,
) : ViewModel() {
    val timId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _state = MutableStateFlow(TimDetailState())
    val state: StateFlow<TimDetailState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var pemainJob: Job? = null

    init {
        viewModelScope.launch {
            queryFlow.drop(1).debounce(400).distinctUntilChanged().collect { loadPemain() }
        }
    }

    fun reload() {
        loadTim()
        loadPemain()
    }

    private fun loadTim() {
        viewModelScope.launch {
            if (_state.value.tim !is UiState.Success) _state.update { it.copy(tim = UiState.Loading) }
            timRepo.detailTim(timId)
                .onSuccess { d ->
                    _state.update { it.copy(tim = UiState.Success(d)) }
                    // Pemilik turnamen menentukan siapa yang boleh mengubah tim ini
                    turnamenRepo.detail(d.turnamenId)
                        .onSuccess { t -> _state.update { it.copy(ownerId = t.panitiaId) } }
                }
                .onFailure { e -> _state.update { it.copy(tim = UiState.Error(e.message ?: "")) } }
        }
    }

    private fun loadPemain() {
        pemainJob?.cancel()
        pemainJob = viewModelScope.launch {
            if (_state.value.pemain !is UiState.Success) _state.update { it.copy(pemain = UiState.Loading) }
            timRepo.listPemain(timId, _state.value.query)
                .onSuccess { l -> _state.update { it.copy(pemain = UiState.Success(l)) } }
                .onFailure { e -> _state.update { it.copy(pemain = UiState.Error(e.message ?: "")) } }
        }
    }

    fun onQuery(v: String) {
        _state.update { it.copy(query = v) }
        queryFlow.value = v
    }

    fun deleteTim() {
        viewModelScope.launch {
            timRepo.deleteTim(timId)
                .onSuccess { _state.update { it.copy(timDeleted = true) } }
                // Mis. 409 bila tim sudah memiliki pertandingan (REQ-TIM-5)
                .onFailure { e -> _state.update { it.copy(message = e.message) } }
        }
    }

    fun deletePemain(id: Int) {
        viewModelScope.launch {
            timRepo.deletePemain(id)
                .onSuccess { loadPemain(); loadTim() }
                .onFailure { e -> _state.update { it.copy(message = e.message) } }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
