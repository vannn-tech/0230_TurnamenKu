package com.example.a0230_turnamenku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0230_turnamenku.TurnamenKuApp
import com.example.a0230_turnamenku.data.local.Session
import com.example.a0230_turnamenku.ui.auth.LoginScreen
import com.example.a0230_turnamenku.ui.auth.RegisterScreen
import com.example.a0230_turnamenku.ui.components.LoadingBox
import com.example.a0230_turnamenku.ui.home.HomeScreen
import com.example.a0230_turnamenku.ui.pemain.PemainFormScreen
import com.example.a0230_turnamenku.ui.pertandingan.PertandinganFormScreen
import com.example.a0230_turnamenku.ui.profile.ProfileScreen
import com.example.a0230_turnamenku.ui.tim.TimDetailScreen
import com.example.a0230_turnamenku.ui.tim.TimFormScreen
import com.example.a0230_turnamenku.ui.turnamen.TurnamenDetailScreen
import com.example.a0230_turnamenku.ui.turnamen.TurnamenFormScreen
import kotlinx.coroutines.flow.map

private sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

/** Satu NavHost untuk seluruh aplikasi (REQ-NAV-1). */
@Composable
fun AppNavHost() {
    val app = LocalContext.current.applicationContext as TurnamenKuApp
    val sessionFlow = remember { app.container.authRepository.session.map { it.toState() } }
    val state by sessionFlow.collectAsStateWithLifecycle(initialValue = SessionState.Loading)
    when (val s = state) {
        SessionState.Loading -> LoadingBox()
        else -> NavContent(s)
    }
}

private fun Session?.toState(): SessionState =
    if (this == null) SessionState.LoggedOut else SessionState.LoggedIn(this)

private fun NavController.clearAndGo(route: String) {
    navigate(route) { popUpTo(graph.id) { inclusive = true } }
}

@Composable
private fun NavContent(state: SessionState) {
    val nav = rememberNavController()
    // Tujuan awal ditentukan sekali: sesi tersimpan melewati layar Login (REQ-AUTH-10)
    val start = remember { if (state is SessionState.LoggedIn) AppRoute.HOME.pattern else AppRoute.LOGIN.pattern }
    var lastSession by remember { mutableStateOf<Session?>(null) }
    if (state is SessionState.LoggedIn) lastSession = state.session
    val session = (state as? SessionState.LoggedIn)?.session ?: lastSession

    // Login berhasil membuka Beranda; logout atau refresh gagal kembali ke Login (REQ-AUTH-9, REQ-NAV-2)
    LaunchedEffect(state) {
        val current = nav.currentDestination?.route ?: return@LaunchedEffect
        val onAuthScreen = current == AppRoute.LOGIN.pattern || current == AppRoute.REGISTER.pattern
        if (state is SessionState.LoggedOut && !onAuthScreen) nav.clearAndGo(AppRoute.LOGIN.pattern)
        if (state is SessionState.LoggedIn && onAuthScreen) nav.clearAndGo(AppRoute.HOME.pattern)
    }

    NavHost(navController = nav, startDestination = start) {
        composable(AppRoute.LOGIN.pattern) {
            LoginScreen(onNavigateRegister = { nav.navigate(AppRoute.REGISTER.pattern) })
        }
        composable(AppRoute.REGISTER.pattern) {
            RegisterScreen(
                onRegistered = { nav.popBackStack() },
                onNavigateLogin = { nav.popBackStack() },
            )
        }
        composable(AppRoute.HOME.pattern) {
            session?.let {
                HomeScreen(
                    session = it,
                    onOpenTurnamen = { id -> nav.navigate(turnamenDetail(id)) },
                    onAddTurnamen = { nav.navigate(turnamenForm()) },
                    onOpenProfile = {
                        nav.navigate(AppRoute.PROFIL.pattern) {
                            popUpTo(AppRoute.HOME.pattern)
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
        composable(AppRoute.PROFIL.pattern) {
            session?.let {
                ProfileScreen(session = it, onOpenHome = { nav.popBackStack(AppRoute.HOME.pattern, false) })
            }
        }
        composable(
            AppRoute.TURNAMEN_FORM.pattern,
            arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID }),
        ) {
            TurnamenFormScreen(onBack = { nav.popBackStack() })
        }
        composable(
            AppRoute.TURNAMEN_DETAIL.pattern,
            arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType }),
        ) {
            session?.let {
                TurnamenDetailScreen(
                    session = it,
                    onBack = { nav.popBackStack() },
                    onEdit = { id -> nav.navigate(turnamenForm(id)) },
                    onOpenTim = { id -> nav.navigate(timDetail(id)) },
                    onAddTim = { id -> nav.navigate(timForm(id)) },
                    onAddPertandingan = { id -> nav.navigate(pertandinganForm(id)) },
                    onEditPertandingan = { turnamenId, id -> nav.navigate(pertandinganForm(turnamenId, id)) },
                )
            }
        }
        composable(
            AppRoute.TIM_FORM.pattern,
            arguments = listOf(
                navArgument(ARG_TURNAMEN_ID) { type = NavType.IntType },
                navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID },
            ),
        ) {
            TimFormScreen(onBack = { nav.popBackStack() })
        }
        composable(
            AppRoute.TIM_DETAIL.pattern,
            arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType }),
        ) {
            session?.let {
                TimDetailScreen(
                    session = it,
                    onBack = { nav.popBackStack() },
                    onEditTim = { turnamenId, timId -> nav.navigate(timForm(turnamenId, timId)) },
                    onAddPemain = { timId -> nav.navigate(pemainForm(timId)) },
                    onEditPemain = { timId, pemainId -> nav.navigate(pemainForm(timId, pemainId)) },
                )
            }
        }
        composable(
            AppRoute.PEMAIN_FORM.pattern,
            arguments = listOf(
                navArgument(ARG_TIM_ID) { type = NavType.IntType },
                navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID },
            ),
        ) {
            PemainFormScreen(onBack = { nav.popBackStack() })
        }
        composable(
            AppRoute.PERTANDINGAN_FORM.pattern,
            arguments = listOf(
                navArgument(ARG_TURNAMEN_ID) { type = NavType.IntType },
                navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID },
            ),
        ) {
            PertandinganFormScreen(onBack = { nav.popBackStack() })
        }
    }
}
