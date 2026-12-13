package com.example.a0230_turnamenku.ui.pertandingan

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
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
import com.example.a0230_turnamenku.ui.components.DateField
import com.example.a0230_turnamenku.ui.components.DropdownField
import com.example.a0230_turnamenku.ui.components.FormField
import com.example.a0230_turnamenku.ui.components.FormScaffold
import com.example.a0230_turnamenku.ui.components.TimeField

@Composable
fun PertandinganFormScreen(
    onBack: () -> Unit,
    viewModel: PertandinganFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
    // Galat memuat hanya ditampilkan penuh bila data awal belum berhasil dimuat
    val loadError = if (!state.loaded) state.error else null
    val timOptions = state.tim.map { it.id to it.nama }
    val namaA = state.tim.firstOrNull { it.id == state.timAId }?.nama
    val namaB = state.tim.firstOrNull { it.id == state.timBId }?.nama

    FormScaffold(
        title = stringResource(if (editId == null) R.string.title_pertandingan_add else R.string.title_pertandingan_edit),
        onBack = onBack,
        loading = state.loading,
        loadError = loadError,
        onRetry = viewModel::load,
        saving = state.saving,
        saveError = if (loadError == null) state.error else null,
        onSave = viewModel::save,
    ) {
        DropdownField(
            label = stringResource(R.string.label_tim_a),
            selectedText = namaA ?: "",
            options = timOptions,
            onSelect = viewModel::onTimA,
            errorRes = state.timAError,
        )
        DropdownField(
            label = stringResource(R.string.label_tim_b),
            selectedText = namaB ?: "",
            options = timOptions,
            onSelect = viewModel::onTimB,
            errorRes = state.timBError,
        )
        DateField(
            value = state.tanggal, onValueChange = viewModel::onTanggal,
            label = stringResource(R.string.label_tanggal_main), errorRes = state.tanggalError,
        )
        TimeField(
            value = state.jam, onValueChange = viewModel::onJam,
            label = stringResource(R.string.label_jam_main), errorRes = state.jamError,
        )
        FormField(
            value = state.lokasi, onValueChange = viewModel::onLokasi,
            label = stringResource(R.string.label_lokasi_opsional), errorRes = state.lokasiError,
        )
        FormField(
            value = state.putaran, onValueChange = viewModel::onPutaran,
            label = stringResource(R.string.label_putaran), errorRes = state.putaranError,
            keyboardType = KeyboardType.Number,
        )
        Text(stringResource(R.string.label_status), modifier = Modifier.padding(top = 8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PERTANDINGAN_STATUS.forEach { s ->
                FilterChip(
                    selected = state.status == s,
                    onClick = { viewModel.onStatus(s) },
                    label = { Text(statusPertandinganLabel(s)) },
                )
            }
        }
        // Skor hanya diisi saat pertandingan selesai (REQ-PTD-3)
        if (state.status == "selesai") {
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormField(
                    value = state.skorA, onValueChange = viewModel::onSkorA,
                    label = stringResource(R.string.label_skor, namaA ?: stringResource(R.string.label_tim_a)),
                    errorRes = state.skorAError, keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                )
                FormField(
                    value = state.skorB, onValueChange = viewModel::onSkorB,
                    label = stringResource(R.string.label_skor, namaB ?: stringResource(R.string.label_tim_b)),
                    errorRes = state.skorBError, keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
