package com.example.a0230_turnamenku.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Daftar endpoint REST API (SRS Tabel 5). Cakupan saat ini: auth, turnamen, tim, pemain, pertandingan. */
interface ApiService {
    // ----- Auth -----
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): EmptyResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthData>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): ApiResponse<AuthData>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): EmptyResponse

    // ----- Turnamen -----
    @GET("api/turnamen")
    suspend fun getTurnamenList(
        @Query("q") q: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): ApiResponse<TurnamenPage>

    @GET("api/turnamen/{id}")
    suspend fun getTurnamen(@Path("id") id: Int): ApiResponse<TurnamenDetail>

    @POST("api/turnamen")
    suspend fun createTurnamen(@Body body: TurnamenRequest): EmptyResponse

    @PUT("api/turnamen/{id}")
    suspend fun updateTurnamen(@Path("id") id: Int, @Body body: TurnamenRequest): EmptyResponse

    @DELETE("api/turnamen/{id}")
    suspend fun deleteTurnamen(@Path("id") id: Int): EmptyResponse

    // ----- Tim -----
    @GET("api/turnamen/{id}/tim")
    suspend fun getTimList(@Path("id") turnamenId: Int, @Query("q") q: String? = null): ApiResponse<List<TimItem>>

    @POST("api/turnamen/{id}/tim")
    suspend fun createTim(@Path("id") turnamenId: Int, @Body body: TimRequest): EmptyResponse

    @GET("api/tim/{id}")
    suspend fun getTim(@Path("id") id: Int): ApiResponse<TimDetail>

    @PUT("api/tim/{id}")
    suspend fun updateTim(@Path("id") id: Int, @Body body: TimRequest): EmptyResponse

    @DELETE("api/tim/{id}")
    suspend fun deleteTim(@Path("id") id: Int): EmptyResponse

    // ----- Pemain -----
    @GET("api/tim/{id}/pemain")
    suspend fun getPemainList(@Path("id") timId: Int, @Query("q") q: String? = null): ApiResponse<List<PemainDto>>

    @POST("api/tim/{id}/pemain")
    suspend fun createPemain(@Path("id") timId: Int, @Body body: PemainRequest): EmptyResponse

    @GET("api/pemain/{id}")
    suspend fun getPemain(@Path("id") id: Int): ApiResponse<PemainDto>

    @PUT("api/pemain/{id}")
    suspend fun updatePemain(@Path("id") id: Int, @Body body: PemainRequest): EmptyResponse

    @DELETE("api/pemain/{id}")
    suspend fun deletePemain(@Path("id") id: Int): EmptyResponse

    // ----- Pertandingan -----
    @GET("api/turnamen/{id}/pertandingan")
    suspend fun getPertandinganList(
        @Path("id") turnamenId: Int,
        @Query("q") q: String? = null,
        @Query("status") status: String? = null,
    ): ApiResponse<List<PertandinganItem>>

    @POST("api/turnamen/{id}/pertandingan")
    suspend fun createPertandingan(@Path("id") turnamenId: Int, @Body body: PertandinganRequest): EmptyResponse

    @GET("api/pertandingan/{id}")
    suspend fun getPertandingan(@Path("id") id: Int): ApiResponse<PertandinganItem>

    @PUT("api/pertandingan/{id}")
    suspend fun updatePertandingan(@Path("id") id: Int, @Body body: PertandinganRequest): EmptyResponse

    @DELETE("api/pertandingan/{id}")
    suspend fun deletePertandingan(@Path("id") id: Int): EmptyResponse
}
