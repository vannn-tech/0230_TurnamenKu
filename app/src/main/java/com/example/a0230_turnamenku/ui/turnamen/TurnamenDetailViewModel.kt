package com.example.a0230_turnamenku.ui.turnamen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.data.remote.TimItem
import com.example.a0230_turnamenku.data.remote.TurnamenDetail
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

data class TurnamenDetailState(
    val detail: UiState<TurnamenDetail> = UiState.Loading,
    val timQuery: String = "",
    val tim: UiState<List<TimItem>> = UiState.Loading,
    val message: String? = null,
    val deleted: Boolean = false,
    val deleting: Boolean = false,
)

@OptIn(FlowPreview::class)
class TurnamenDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val turnamenRepo: TurnamenRepository,
    private val timRepo: TimRepository,
) : ViewModel() {
    val turnamenId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _state = MutableStateFlow(TurnamenDetailState())
    val state: StateFlow<TurnamenDetailState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var timJob: Job? = null

    init {
        viewModelScope.launch {
            queryFlow.drop(1).debounce(400).distinctUntilChanged().collect { loadTim() }
        }
    }

    /** Dipanggil saat layar tampil kembali agar data terbaru (mis. setelah ubah tim). */
    fun reload() {
        loadDetail()
        loadTim()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            if (_state.value.detail !is UiState.Success) _state.update { it.copy(detail = UiState.Loading) }
            turnamenRepo.detail(turnamenId)
                .onSuccess { d -> _state.update { it.copy(detail = UiState.Success(d)) } }
                .onFailure { e -> _state.update { it.copy(detail = UiState.Error(e.message ?: "")) } }
        }
    }

    private fun loadTim() {
        timJob?.cancel()
        timJob = viewModelScope.launch {
            if (_state.value.tim !is UiState.Success) _state.update { it.copy(tim = UiState.Loading) }
            timRepo.listTim(turnamenId, _state.value.timQuery)
                .onSuccess { list -> _state.update { it.copy(tim = UiState.Success(list)) } }
                .onFailure { e -> _state.update { it.copy(tim = UiState.Error(e.message ?: "")) } }
        }
    }

    fun onTimQuery(v: String) {
        _state.update { it.copy(timQuery = v) }
        queryFlow.value = v
    }

    fun deleteTurnamen() {
        if (_state.value.deleting) return
        viewModelScope.launch {
            _state.update { it.copy(deleting = true) }
            turnamenRepo.delete(turnamenId)
                .onSuccess { _state.update { it.copy(deleting = false, deleted = true) } }
                .onFailure { e -> _state.update { it.copy(deleting = false, message = e.message) } }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}
