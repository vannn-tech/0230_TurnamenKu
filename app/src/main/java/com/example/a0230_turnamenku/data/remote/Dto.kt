package com.example.a0230_turnamenku.data.remote

import com.example.a0230_turnamenku.data.local.Session
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Format respons seragam dari API: { success, message, data } (SRS 4.4). */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
)

typealias EmptyResponse = ApiResponse<JsonElement>

// ---------- Auth ----------
@Serializable
data class UserDto(val id: Int, val nama: String, val email: String, val peran: String)

@Serializable
data class AuthData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: UserDto,
)

fun AuthData.toSession() = Session(accessToken, refreshToken, user.id, user.nama, user.email, user.peran)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val peran: String,
    @SerialName("kode_panitia") val kodePanitia: String? = null,
)

@Serializable
data class RefreshRequest(@SerialName("refresh_token") val refreshToken: String)

// ---------- Turnamen ----------
@Serializable
data class TurnamenItem(
    val id: Int,
    @SerialName("panitia_id") val panitiaId: Int,
    @SerialName("panitia_nama") val panitiaNama: String = "",
    val nama: String,
    val cabang: String,
    val lokasi: String,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    @SerialName("tanggal_selesai") val tanggalSelesai: String,
    val status: String,
)

@Serializable
data class TurnamenPage(
    val items: List<TurnamenItem> = emptyList(),
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
)

@Serializable
data class TurnamenDetail(
    val id: Int,
    @SerialName("panitia_id") val panitiaId: Int,
    @SerialName("panitia_nama") val panitiaNama: String = "",
    val nama: String,
    val cabang: String,
    val lokasi: String,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    @SerialName("tanggal_selesai") val tanggalSelesai: String,
    val deskripsi: String? = null,
    val status: String,
    @SerialName("jumlah_tim") val jumlahTim: Int = 0,
    @SerialName("jumlah_pertandingan") val jumlahPertandingan: Int = 0,
)

@Serializable
data class TurnamenRequest(
    val nama: String,
    val cabang: String,
    val lokasi: String,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    @SerialName("tanggal_selesai") val tanggalSelesai: String,
    val deskripsi: String? = null,
    val status: String,
)

// ---------- Tim dan Pemain ----------
@Serializable
data class TimItem(
    val id: Int,
    @SerialName("turnamen_id") val turnamenId: Int,
    val nama: String,
    val singkatan: String,
    @SerialName("asal_instansi") val asalInstansi: String,
    @SerialName("nama_manajer") val namaManajer: String,
    val kontak: String? = null,
    @SerialName("jumlah_pemain") val jumlahPemain: Int = 0,
)

@Serializable
data class PemainDto(
    val id: Int,
    @SerialName("tim_id") val timId: Int,
    val nama: String,
    @SerialName("nomor_punggung") val nomorPunggung: Int,
    val posisi: String? = null,
    val aktif: Boolean = true,
)

@Serializable
data class TimDetail(
    val id: Int,
    @SerialName("turnamen_id") val turnamenId: Int,
    val nama: String,
    val singkatan: String,
    @SerialName("asal_instansi") val asalInstansi: String,
    @SerialName("nama_manajer") val namaManajer: String,
    val kontak: String? = null,
    val pemain: List<PemainDto> = emptyList(),
)

@Serializable
data class TimRequest(
    val nama: String,
    val singkatan: String,
    @SerialName("asal_instansi") val asalInstansi: String,
    @SerialName("nama_manajer") val namaManajer: String,
    val kontak: String? = null,
)

@Serializable
data class PemainRequest(
    val nama: String,
    @SerialName("nomor_punggung") val nomorPunggung: Int,
    val posisi: String? = null,
    val aktif: Boolean = true,
)

// ---------- Pertandingan ----------
@Serializable
data class PertandinganItem(
    val id: Int,
    @SerialName("turnamen_id") val turnamenId: Int,
    @SerialName("tim_a_id") val timAId: Int,
    @SerialName("tim_b_id") val timBId: Int,
    @SerialName("tim_a_nama") val timANama: String,
    @SerialName("tim_a_singkatan") val timASingkatan: String = "",
    @SerialName("tim_b_nama") val timBNama: String,
    @SerialName("tim_b_singkatan") val timBSingkatan: String = "",
    val jadwal: String,
    val lokasi: String? = null,
    val putaran: Int = 1,
    @SerialName("skor_a") val skorA: Int? = null,
    @SerialName("skor_b") val skorB: Int? = null,
    val status: String,
)

@Serializable
data class PertandinganRequest(
    @SerialName("tim_a_id") val timAId: Int,
    @SerialName("tim_b_id") val timBId: Int,
    val jadwal: String,
    val lokasi: String? = null,
    val putaran: Int,
    @SerialName("skor_a") val skorA: Int? = null,
    @SerialName("skor_b") val skorB: Int? = null,
    val status: String,
)
