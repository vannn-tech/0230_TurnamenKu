package com.example.a0230_turnamenku.data.repository

import com.example.a0230_turnamenku.data.remote.ApiService
import com.example.a0230_turnamenku.data.remote.TurnamenDetail
import com.example.a0230_turnamenku.data.remote.TurnamenPage
import com.example.a0230_turnamenku.data.remote.TurnamenRequest

class TurnamenRepository(private val api: ApiService) {
    suspend fun list(q: String, status: String?, page: Int): Result<TurnamenPage> =
        callData { api.getTurnamenList(q.ifBlank { null }, status, page) }

    suspend fun detail(id: Int): Result<TurnamenDetail> = callData { api.getTurnamen(id) }

    suspend fun create(body: TurnamenRequest): Result<Unit> = callUnit { api.createTurnamen(body) }

    suspend fun update(id: Int, body: TurnamenRequest): Result<Unit> = callUnit { api.updateTurnamen(id, body) }

    suspend fun delete(id: Int): Result<Unit> = callUnit { api.deleteTurnamen(id) }
}
