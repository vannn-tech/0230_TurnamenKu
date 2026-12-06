package com.example.a0230_turnamenku.ui.turnamen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.DateField
import com.example.a0230_turnamenku.ui.components.FormField
import com.example.a0230_turnamenku.ui.components.FormScaffold
import com.example.a0230_turnamenku.ui.components.statusLabel

@Composable
fun TurnamenFormScreen(
    onBack: () -> Unit,
    viewModel: TurnamenFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
        title = stringResource(if (editId == null) R.string.title_turnamen_add else R.string.title_turnamen_edit),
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
            label = stringResource(R.string.label_turnamen_nama), errorRes = state.namaError,
        )
        FormField(
            value = state.cabang, onValueChange = viewModel::onCabang,
            label = stringResource(R.string.label_cabang), errorRes = state.cabangError,
        )
        FormField(
            value = state.lokasi, onValueChange = viewModel::onLokasi,
            label = stringResource(R.string.label_lokasi), errorRes = state.lokasiError,
        )
        DateField(
            value = state.tanggalMulai, onValueChange = viewModel::onMulai,
            label = stringResource(R.string.label_tanggal_mulai), errorRes = state.mulaiError,
        )
        DateField(
            value = state.tanggalSelesai, onValueChange = viewModel::onSelesai,
            label = stringResource(R.string.label_tanggal_selesai), errorRes = state.selesaiError,
        )
        FormField(
            value = state.deskripsi, onValueChange = viewModel::onDeskripsi,
            label = stringResource(R.string.label_deskripsi), singleLine = false, minLines = 3,
        )
        Text(stringResource(R.string.label_status), style = MaterialTheme.typography.labelLarge)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("akan_datang", "berlangsung", "selesai").forEach { s ->
                FilterChip(
                    selected = state.status == s,
                    onClick = { viewModel.onStatus(s) },
                    label = { Text(statusLabel(s)) },
                )
            }
        }
    }
}
