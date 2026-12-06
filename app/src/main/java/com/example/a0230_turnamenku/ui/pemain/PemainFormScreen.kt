package com.example.a0230_turnamenku.ui.pemain

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.FormField
import com.example.a0230_turnamenku.ui.components.FormScaffold

@Composable
fun PemainFormScreen(
    onBack: () -> Unit,
    viewModel: PemainFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
        title = stringResource(if (editId == null) R.string.title_pemain_add else R.string.title_pemain_edit),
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
            label = stringResource(R.string.label_pemain_nama), errorRes = state.namaError,
        )
        FormField(
            value = state.nomor, onValueChange = viewModel::onNomor,
            label = stringResource(R.string.label_nomor_punggung), errorRes = state.nomorError,
            keyboardType = KeyboardType.Number,
        )
        FormField(
            value = state.posisi, onValueChange = viewModel::onPosisi,
            label = stringResource(R.string.label_posisi), errorRes = state.posisiError,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Switch(checked = state.aktif, onCheckedChange = viewModel::onAktif)
            Text(stringResource(R.string.label_aktif))
        }
    }
}
