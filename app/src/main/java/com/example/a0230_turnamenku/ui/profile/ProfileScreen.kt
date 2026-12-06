package com.example.a0230_turnamenku.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.local.Session
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.MainBottomBar
import com.example.a0230_turnamenku.ui.components.MainTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    session: Session,
    onOpenHome: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_profile)) }) },
        bottomBar = { MainBottomBar(MainTab.PROFILE, onHome = onOpenHome, onProfile = {}) },
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(session.nama, style = MaterialTheme.typography.titleLarge)
                    Text(session.email, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(
                            R.string.profile_role,
                            stringResource(if (session.isPanitia) R.string.role_panitia else R.string.role_peserta),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Button(onClick = viewModel::logout, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_logout))
            }
        }
    }
}
