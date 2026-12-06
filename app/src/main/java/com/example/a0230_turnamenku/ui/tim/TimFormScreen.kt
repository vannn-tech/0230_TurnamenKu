package com.example.a0230_turnamenku.ui.tim

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.FormField
import com.example.a0230_turnamenku.ui.components.FormScaffold

@Composable
fun TimFormScreen(
    onBack: () -> Unit,
    viewModel: TimFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val savedText = stringResource(R.string.msg_saved)
    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(context, savedText, Toast.LENGTH_SHORT).show()
            onBack()
        }
    }
    val editId = viewModel.editId
    val loadError = if (editId != null && state.nama.isBlank()) state.error else null

    FormScaffold(
        title = stringResource(if (editId == null) R.string.title_tim_add else R.string.title_tim_edit),
        onBack = onBack,
        loading = state.loading,
        loadError = loadError,
        onRetry = { if (editId != null) viewModel.loadExisting(editId) },
        saving = state.saving,
        saveError = if (loadError == null) state.error else null,
        onSave = viewModel::save,
    ) {
        FormField(
            value = state.nama, onValueChange = viewModel::onNama,
            label = stringResource(R.string.label_tim_nama), errorRes = state.namaError,
        )
        FormField(
            value = state.singkatan, onValueChange = viewModel::onSingkatan,
            label = stringResource(R.string.label_singkatan), errorRes = state.singkatanError,
        )
        FormField(
            value = state.asalInstansi, onValueChange = viewModel::onInstansi,
            label = stringResource(R.string.label_asal_instansi), errorRes = state.instansiError,
        )
        FormField(
            value = state.namaManajer, onValueChange = viewModel::onManajer,
            label = stringResource(R.string.label_nama_manajer), errorRes = state.manajerError,
        )
        FormField(
            value = state.kontak, onValueChange = viewModel::onKontak,
            label = stringResource(R.string.label_kontak), errorRes = state.kontakError,
            keyboardType = KeyboardType.Phone,
        )
    }
}
