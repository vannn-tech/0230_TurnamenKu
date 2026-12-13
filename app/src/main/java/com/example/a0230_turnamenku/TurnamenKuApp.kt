package com.example.a0230_turnamenku

import android.app.Application
import com.example.a0230_turnamenku.data.local.SessionStore
import com.example.a0230_turnamenku.data.remote.NetworkModule
import com.example.a0230_turnamenku.data.repository.AuthRepository
import com.example.a0230_turnamenku.data.repository.PertandinganRepository
import com.example.a0230_turnamenku.data.repository.TimRepository
import com.example.a0230_turnamenku.data.repository.TurnamenRepository

/** Wadah dependensi sederhana (tanpa library DI). */
class AppContainer(app: Application) {
    val sessionStore = SessionStore(app)
    private val network = NetworkModule(sessionStore)
    val authRepository = AuthRepository(network.api, sessionStore)
    val turnamenRepository = TurnamenRepository(network.api)
    val timRepository = TimRepository(network.api)
    val pertandinganRepository = PertandinganRepository(network.api)
}

class TurnamenKuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
