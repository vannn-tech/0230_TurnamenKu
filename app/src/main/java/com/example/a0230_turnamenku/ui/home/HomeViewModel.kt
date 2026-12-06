package com.example.a0230_turnamenku.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.data.remote.TurnamenItem
import com.example.a0230_turnamenku.data.repository.TurnamenRepository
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

data class HomeUiState(
    val query: String = "",
    val status: String? = null,
    val items: List<TurnamenItem> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

@OptIn(FlowPreview::class)
class HomeViewModel(private val repo: TurnamenRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var loadJob: Job? = null

    init {
        // Pencarian diproses di server dengan jeda 400 ms (REQ-TRN-7)
        viewModelScope.launch {
            queryFlow.drop(1).debounce(400).distinctUntilChanged().collect { reload() }
        }
    }

    fun onQuery(v: String) {
        _state.update { it.copy(query = v) }
        queryFlow.value = v
    }

    fun onStatus(status: String?) {
        if (_state.value.status == status) return
        _state.update { it.copy(status = status) }
        reload()
    }

    /** Memuat ulang dari halaman pertama (juga dipakai pull-to-refresh dan saat layar kembali tampil). */
    fun reload() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(refreshing = true, loading = it.items.isEmpty(), error = null) }
            val s = _state.value
            repo.list(s.query, s.status, 1)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            items = page.items, page = 1, total = page.total,
                            loading = false, refreshing = false, error = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(loading = false, refreshing = false, error = e.message) }
                }
        }
    }

    fun loadMore() {
        val s = _state.value
        if (s.loadingMore || s.items.size >= s.total) return
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            repo.list(s.query, s.status, s.page + 1)
                .onSuccess { page ->
                    _state.update {
                        it.copy(items = it.items + page.items, page = page.page, total = page.total, loadingMore = false)
                    }
                }
                .onFailure { e -> _state.update { it.copy(loadingMore = false, error = e.message) } }
        }
    }
}
