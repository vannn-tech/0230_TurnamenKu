package com.example.a0230_turnamenku.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.a0230_turnamenku.R

enum class MainTab { HOME, PROFILE }

/** Bottom navigation Beranda dan Profil (Berkas Tersimpan menyusul pada pertemuan 15). */
@Composable
fun MainBottomBar(selected: MainTab, onHome: () -> Unit, onProfile: () -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = selected == MainTab.HOME,
            onClick = onHome,
            icon = { Icon(AppIcons.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_home)) },
        )
        NavigationBarItem(
            selected = selected == MainTab.PROFILE,
            onClick = onProfile,
            icon = { Icon(AppIcons.Person, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_profile)) },
        )
    }
}
