package com.example.a0230_turnamenku.data.remote

import com.example.a0230_turnamenku.data.local.SessionStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object NetworkConfig {
    /**
     * Alamat server API.
     * - Emulator Android : http://10.0.2.2:3000/
     * - Perangkat fisik  : http://<IP-laptop>:3000/ (satu jaringan Wi-Fi dengan laptop)
     */
    const val BASE_URL = "http://localhost:3000/"
    const val TIMEOUT_SECONDS = 15L // SRS 4.4
}

class NetworkModule(private val sessionStore: SessionStore) {
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    // Level BASIC: hanya baris permintaan, agar password dan token tidak masuk log (REQ-SEC-1)
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }

    private val plainClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(NetworkConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(NetworkConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(NetworkConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(NetworkConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    // Klien tanpa Authenticator, dipakai hanya untuk memanggil /auth/refresh
    private val refreshApi: ApiService = retrofit(plainClient).create(ApiService::class.java)

    private val authClient: OkHttpClient = plainClient.newBuilder()
        .addInterceptor(AuthInterceptor(sessionStore))
        .authenticator(TokenAuthenticator(sessionStore, refreshApi))
        .build()

    val api: ApiService = retrofit(authClient).create(ApiService::class.java)
}

/** Menyertakan access token pada setiap permintaan (REQ-AUTH-7). */
class AuthInterceptor(private val store: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = runBlocking { store.current()?.accessToken }
        val newRequest = if (token != null && request.header("Authorization") == null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(newRequest)
    }
}

/**
 * Dipanggil OkHttp saat server membalas 401. Memanggil /auth/refresh satu kali lalu
 * mengulang permintaan semula (REQ-AUTH-8). Bila refresh gagal, sesi lokal dihapus
 * sehingga aplikasi kembali ke layar Login (REQ-AUTH-9).
 */
class TokenAuthenticator(
    private val store: SessionStore,
    private val refreshApi: ApiService,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Jangan menyegarkan token untuk endpoint auth itu sendiri
        if (response.request.url.encodedPath.startsWith("/api/auth/")) return null
        // Sudah pernah diulang, menyerah agar tidak berputar terus
        if (responseCount(response) >= 2) return null
        return synchronized(this) { refreshAndRetry(response) }
    }

    private fun refreshAndRetry(response: Response): Request? {
        val session = runBlocking { store.current() } ?: return null
        val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
        // Permintaan lain sudah menyegarkan token: cukup ulangi dengan token terbaru
        if (sentToken != null && sentToken != session.accessToken) {
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${session.accessToken}")
                .build()
        }
        return try {
            val data = runBlocking { refreshApi.refresh(RefreshRequest(session.refreshToken)) }.data
            if (data == null) {
                runBlocking { store.clear() }
                null
            } else {
                runBlocking { store.save(data.toSession()) }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${data.accessToken}")
                    .build()
            }
        } catch (e: HttpException) {
            runBlocking { store.clear() }
            null
        } catch (e: IOException) {
            null // jaringan bermasalah: sesi dipertahankan
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
