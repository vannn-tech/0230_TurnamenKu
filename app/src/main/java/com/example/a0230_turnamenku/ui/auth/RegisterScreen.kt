package com.example.a0230_turnamenku.ui.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.FormField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onNavigateLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successText = stringResource(R.string.msg_register_success)
    LaunchedEffect(state.success) {
        if (state.success) {
            Toast.makeText(context, successText, Toast.LENGTH_SHORT).show()
            onRegistered()
        }
    }
    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.title_register), style = MaterialTheme.typography.headlineMedium)
            FormField(
                value = state.nama, onValueChange = viewModel::onNama,
                label = stringResource(R.string.label_nama), errorRes = state.namaError,
            )
            FormField(
                value = state.email, onValueChange = viewModel::onEmail,
                label = stringResource(R.string.label_email), errorRes = state.emailError,
                keyboardType = KeyboardType.Email,
            )
            FormField(
                value = state.password, onValueChange = viewModel::onPassword,
                label = stringResource(R.string.label_password), errorRes = state.passwordError,
                keyboardType = KeyboardType.Password, isPassword = true,
            )
            FormField(
                value = state.confirm, onValueChange = viewModel::onConfirm,
                label = stringResource(R.string.label_confirm_password), errorRes = state.confirmError,
                keyboardType = KeyboardType.Password, isPassword = true,
            )
            Text(stringResource(R.string.label_peran), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.peran == "peserta",
                    onClick = { viewModel.onPeran("peserta") },
                    label = { Text(stringResource(R.string.role_peserta)) },
                )
                FilterChip(
                    selected = state.peran == "panitia",
                    onClick = { viewModel.onPeran("panitia") },
                    label = { Text(stringResource(R.string.role_panitia)) },
                )
            }
            if (state.peran == "panitia") {
                FormField(
                    value = state.kode, onValueChange = viewModel::onKode,
                    label = stringResource(R.string.label_kode_panitia), errorRes = state.kodeError,
                    isPassword = true,
                )
            }
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            }
            Button(
                onClick = viewModel::submit,
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                if (state.loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.action_register))
                }
            }
            TextButton(onClick = onNavigateLogin) { Text(stringResource(R.string.link_to_login)) }
        }
    }
}
