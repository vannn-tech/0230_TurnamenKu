package com.example.a0230_turnamenku.data.repository

import com.example.a0230_turnamenku.data.remote.EmptyResponse
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

private val errorJson = Json { ignoreUnknownKeys = true }

/** Galat yang pesannya siap ditampilkan kepada pengguna. */
class ApiException(message: String, val code: Int = 0) : Exception(message)

private fun HttpException.toApiException(): ApiException {
    val body = try {
        response()?.errorBody()?.string()
    } catch (e: IOException) {
        null
    }
    val message = try {
        if (body.isNullOrBlank()) null else errorJson.decodeFromString<EmptyResponse>(body).message
    } catch (e: Exception) {
        null
    }
    return ApiException(message?.takeIf { it.isNotBlank() } ?: "Terjadi kesalahan (kode ${code()})", code())
}

private fun Throwable.toUserFacing(): Throwable = when (this) {
    is HttpException -> toApiException()
    is IOException -> ApiException("Tidak dapat terhubung ke server. Periksa koneksi Anda.")
    else -> ApiException(message ?: "Terjadi kesalahan tak terduga")
}

/** Memanggil API dan mengembalikan data (wajib ada) sebagai Result. */
suspend fun <T> callData(block: suspend () -> com.example.a0230_turnamenku.data.remote.ApiResponse<T>): Result<T> =
    try {
        val data = block().data
        if (data != null) Result.success(data) else Result.failure(ApiException("Respons server kosong"))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.toUserFacing())
    }

/** Memanggil API yang tidak mengembalikan data penting (create, update, delete). */
suspend fun callUnit(block: suspend () -> EmptyResponse): Result<Unit> =
    try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.toUserFacing())
    }
