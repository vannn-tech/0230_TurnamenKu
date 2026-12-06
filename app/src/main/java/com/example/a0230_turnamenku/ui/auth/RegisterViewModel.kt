package com.example.a0230_turnamenku.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val confirm: String = "",
    val peran: String = "peserta",
    val kode: String = "",
    val namaError: Int? = null,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val confirmError: Int? = null,
    val kodeError: Int? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onNama(v: String) = _state.update { it.copy(nama = v, namaError = null, error = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null, error = null) }
    fun onConfirm(v: String) = _state.update { it.copy(confirm = v, confirmError = null, error = null) }
    fun onPeran(v: String) = _state.update { it.copy(peran = v, kodeError = null, error = null) }
    fun onKode(v: String) = _state.update { it.copy(kode = v, kodeError = null, error = null) }

    fun submit() {
        val s = _state.value
        if (s.loading) return
        // REQ-AUTH-2: validasi registrasi
        val namaError = if (s.nama.isBlank()) R.string.err_required else null
        val emailError = when {
            s.email.isBlank() -> R.string.err_required
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> R.string.err_email_invalid
            else -> null
        }
        val passwordError = if (s.password.length < 8) R.string.err_password_min else null
        val confirmError = if (s.confirm != s.password) R.string.err_password_match else null
        val kodeError = if (s.peran == "panitia" && s.kode.isBlank()) R.string.err_required else null
        if (listOf(namaError, emailError, passwordError, confirmError, kodeError).any { it != null }) {
            _state.update {
                it.copy(
                    namaError = namaError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    kodeError = kodeError,
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.register(s.nama, s.email, s.password, s.peran, if (s.peran == "panitia") s.kode else null)
                .onSuccess { _state.update { it.copy(loading = false, success = true) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }
}
