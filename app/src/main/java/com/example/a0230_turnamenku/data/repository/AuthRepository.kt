package com.example.a0230_turnamenku.data.repository

import com.example.a0230_turnamenku.data.local.Session
import com.example.a0230_turnamenku.data.local.SessionStore
import com.example.a0230_turnamenku.data.remote.ApiService
import com.example.a0230_turnamenku.data.remote.LoginRequest
import com.example.a0230_turnamenku.data.remote.RefreshRequest
import com.example.a0230_turnamenku.data.remote.RegisterRequest
import com.example.a0230_turnamenku.data.remote.toSession
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val store: SessionStore,
) {
    val session: Flow<Session?> = store.session

    suspend fun login(email: String, password: String): Result<Unit> =
        callData { api.login(LoginRequest(email.trim(), password)) }
            .map { store.save(it.toSession()) }

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        peran: String,
        kodePanitia: String?,
    ): Result<Unit> = callUnit {
        api.register(RegisterRequest(nama.trim(), email.trim(), password, peran, kodePanitia))
    }

    /** Mencabut refresh token di server lalu menghapus sesi lokal (REQ-AUTH-11). */
    suspend fun logout() {
        val current = store.current()
        if (current != null) {
            callUnit { api.logout(RefreshRequest(current.refreshToken)) } // kegagalan diabaikan
        }
        store.clear()
    }
}
