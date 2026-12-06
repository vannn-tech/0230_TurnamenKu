package com.example.a0230_turnamenku.data.repository

import com.example.a0230_turnamenku.data.remote.ApiService
import com.example.a0230_turnamenku.data.remote.PemainDto
import com.example.a0230_turnamenku.data.remote.PemainRequest
import com.example.a0230_turnamenku.data.remote.TimDetail
import com.example.a0230_turnamenku.data.remote.TimItem
import com.example.a0230_turnamenku.data.remote.TimRequest

/** Repository untuk tim dan pemain (pemain selalu berada di dalam tim). */
class TimRepository(private val api: ApiService) {
    suspend fun listTim(turnamenId: Int, q: String): Result<List<TimItem>> =
        callData { api.getTimList(turnamenId, q.ifBlank { null }) }

    suspend fun detailTim(id: Int): Result<TimDetail> = callData { api.getTim(id) }

    suspend fun createTim(turnamenId: Int, body: TimRequest): Result<Unit> =
        callUnit { api.createTim(turnamenId, body) }

    suspend fun updateTim(id: Int, body: TimRequest): Result<Unit> = callUnit { api.updateTim(id, body) }

    suspend fun deleteTim(id: Int): Result<Unit> = callUnit { api.deleteTim(id) }

    suspend fun listPemain(timId: Int, q: String): Result<List<PemainDto>> =
        callData { api.getPemainList(timId, q.ifBlank { null }) }

    suspend fun detailPemain(id: Int): Result<PemainDto> = callData { api.getPemain(id) }

    suspend fun createPemain(timId: Int, body: PemainRequest): Result<Unit> =
        callUnit { api.createPemain(timId, body) }

    suspend fun updatePemain(id: Int, body: PemainRequest): Result<Unit> =
        callUnit { api.updatePemain(id, body) }

    suspend fun deletePemain(id: Int): Result<Unit> = callUnit { api.deletePemain(id) }
}
