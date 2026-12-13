package com.example.a0230_turnamenku.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0230_turnamenku.TurnamenKuApp
import com.example.a0230_turnamenku.ui.auth.LoginViewModel
import com.example.a0230_turnamenku.ui.auth.RegisterViewModel
import com.example.a0230_turnamenku.ui.home.HomeViewModel
import com.example.a0230_turnamenku.ui.pemain.PemainFormViewModel
import com.example.a0230_turnamenku.ui.pertandingan.PertandinganFormViewModel
import com.example.a0230_turnamenku.ui.profile.ProfileViewModel
import com.example.a0230_turnamenku.ui.tim.TimDetailViewModel
import com.example.a0230_turnamenku.ui.tim.TimFormViewModel
import com.example.a0230_turnamenku.ui.turnamen.TurnamenDetailViewModel
import com.example.a0230_turnamenku.ui.turnamen.TurnamenFormViewModel

fun CreationExtras.app(): TurnamenKuApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TurnamenKuApp

/** Pabrik ViewModel tunggal; Composable tidak pernah memanggil API langsung (REQ-NAV-4). */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(app().container.authRepository) }
        initializer { RegisterViewModel(app().container.authRepository) }
        initializer { ProfileViewModel(app().container.authRepository) }
        initializer { HomeViewModel(app().container.turnamenRepository) }
        initializer {
            TurnamenFormViewModel(createSavedStateHandle(), app().container.turnamenRepository)
        }
        initializer {
            TurnamenDetailViewModel(
                createSavedStateHandle(),
                app().container.turnamenRepository,
                app().container.timRepository,
                app().container.pertandinganRepository,
            )
        }
        initializer { TimFormViewModel(createSavedStateHandle(), app().container.timRepository) }
        initializer {
            TimDetailViewModel(
                createSavedStateHandle(),
                app().container.timRepository,
                app().container.turnamenRepository,
            )
        }
        initializer { PemainFormViewModel(createSavedStateHandle(), app().container.timRepository) }
        initializer {
            PertandinganFormViewModel(
                createSavedStateHandle(),
                app().container.timRepository,
                app().container.pertandinganRepository,
            )
        }
    }
}
