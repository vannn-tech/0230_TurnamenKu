package com.example.a0230_turnamenku.data.repository

import com.example.a0230_turnamenku.data.remote.ApiService
import com.example.a0230_turnamenku.data.remote.PertandinganItem
import com.example.a0230_turnamenku.data.remote.PertandinganRequest

/** Repository pertandingan dan skor (SRS 3.6). */
class PertandinganRepository(private val api: ApiService) {
    suspend fun list(turnamenId: Int, q: String, status: String?): Result<List<PertandinganItem>> =
        callData { api.getPertandinganList(turnamenId, q.ifBlank { null }, status) }

    suspend fun detail(id: Int): Result<PertandinganItem> = callData { api.getPertandingan(id) }

    suspend fun create(turnamenId: Int, body: PertandinganRequest): Result<Unit> =
        callUnit { api.createPertandingan(turnamenId, body) }

    suspend fun update(id: Int, body: PertandinganRequest): Result<Unit> =
        callUnit { api.updatePertandingan(id, body) }

    suspend fun delete(id: Int): Result<Unit> = callUnit { api.deletePertandingan(id) }
}
