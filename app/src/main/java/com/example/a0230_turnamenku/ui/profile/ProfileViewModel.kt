package com.example.a0230_turnamenku.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.data.repository.AuthRepository
import kotlinx.coroutines.launch

class ProfileViewModel(private val repo: AuthRepository) : ViewModel() {
    /** Setelah sesi terhapus, NavHost otomatis kembali ke layar Login. */
    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}
