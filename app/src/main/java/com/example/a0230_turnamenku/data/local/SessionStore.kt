package com.example.a0230_turnamenku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

/** Sesi pengguna yang tersimpan di DataStore (REQ-AUTH-10). */
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: Int,
    val nama: String,
    val email: String,
    val peran: String,
) {
    val isPanitia: Boolean get() = peran == "panitia"
}

class SessionStore(private val context: Context) {
    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val NAMA = stringPreferencesKey("nama")
        val EMAIL = stringPreferencesKey("email")
        val PERAN = stringPreferencesKey("peran")
    }

    /** null berarti belum login. */
    val session: Flow<Session?> = context.sessionDataStore.data.map { p ->
        val access = p[Keys.ACCESS]
        val refresh = p[Keys.REFRESH]
        val id = p[Keys.USER_ID]
        if (access == null || refresh == null || id == null) {
            null
        } else {
            Session(
                accessToken = access,
                refreshToken = refresh,
                userId = id,
                nama = p[Keys.NAMA] ?: "",
                email = p[Keys.EMAIL] ?: "",
                peran = p[Keys.PERAN] ?: "peserta",
            )
        }
    }

    suspend fun current(): Session? = session.first()

    suspend fun save(s: Session) {
        context.sessionDataStore.edit { p ->
            p[Keys.ACCESS] = s.accessToken
            p[Keys.REFRESH] = s.refreshToken
            p[Keys.USER_ID] = s.userId
            p[Keys.NAMA] = s.nama
            p[Keys.EMAIL] = s.email
            p[Keys.PERAN] = s.peran
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
