package com.example.a0230_turnamenku.ui.pertandingan

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.remote.PertandinganItem
import com.example.a0230_turnamenku.ui.components.AppIcons
import com.example.a0230_turnamenku.ui.components.EmptyBox
import com.example.a0230_turnamenku.ui.components.ErrorBox
import com.example.a0230_turnamenku.ui.components.LoadingBox
import com.example.a0230_turnamenku.ui.components.SearchField
import com.example.a0230_turnamenku.ui.components.UiState
import com.example.a0230_turnamenku.ui.components.formatTanggal

/** Status pertandingan yang tersedia (REQ-PTD-1). */
val PERTANDINGAN_STATUS = listOf("terjadwal", "selesai", "ditunda")

@Composable
fun statusPertandinganLabel(status: String): String = when (status) {
    "terjadwal" -> stringResource(R.string.status_terjadwal)
    "selesai" -> stringResource(R.string.status_selesai)
    "ditunda" -> stringResource(R.string.status_ditunda)
    else -> status
}

/** Mengubah "yyyy-MM-dd HH:mm" menjadi "dd MMM yyyy, HH:mm". */
fun formatJadwal(jadwal: String): String {
    val parts = jadwal.split(" ")
    return if (parts.size == 2) "${formatTanggal(parts[0])}, ${parts[1]}" else jadwal
}

/** Isi tab Pertandingan pada Detail Turnamen: pencarian, filter status, dan daftar (REQ-PTD-4, REQ-PTD-7). */
@Composable
fun PertandinganTab(
    query: String,
    onQuery: (String) -> Unit,
    status: String?,
    onStatus: (String?) -> Unit,
    data: UiState<List<PertandinganItem>>,
    isOwner: Boolean,
    onRetry: () -> Unit,
    onEdit: (PertandinganItem) -> Unit,
    onDelete: (PertandinganItem) -> Unit,
) {
    Column {
        SearchField(
            value = query,
            onValueChange = onQuery,
            placeholder = stringResource(R.string.search_pertandingan),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = status == null,
                onClick = { onStatus(null) },
                label = { Text(stringResource(R.string.filter_all)) },
            )
            PERTANDINGAN_STATUS.forEach { s ->
                FilterChip(
                    selected = status == s,
                    onClick = { onStatus(s) },
                    label = { Text(statusPertandinganLabel(s)) },
                )
            }
        }
        when (data) {
            UiState.Loading -> LoadingBox()
            is UiState.Error -> ErrorBox(data.message, onRetry)
            is UiState.Success ->
                if (data.data.isEmpty()) {
                    EmptyBox(stringResource(R.string.empty_pertandingan))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(data.data, key = { it.id }) { p ->
                            PertandinganRow(p, isOwner, onEdit = { onEdit(p) }, onDelete = { onDelete(p) })
                        }
                    }
                }
        }
    }
}

@Composable
private fun PertandinganRow(p: PertandinganItem, isOwner: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    p.timANama,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
                // Skor tampil hanya bila pertandingan selesai (REQ-PTD-4)
                val skor = if (p.status == "selesai" && p.skorA != null && p.skorB != null) {
                    "${p.skorA} - ${p.skorB}"
                } else {
                    stringResource(R.string.versus)
                }
                Text(
                    skor,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                Text(p.timBNama, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
            Text(
                "${formatJadwal(p.jadwal)} • ${stringResource(R.string.putaran_n, p.putaran)}",
                style = MaterialTheme.typography.bodySmall,
            )
            if (!p.lokasi.isNullOrBlank()) {
                Text(p.lokasi, style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    statusPertandinganLabel(p.status),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                // Hanya Panitia pemilik yang dapat mengubah skor atau menghapus (REQ-ROLE-3)
                if (isOwner) {
                    IconButton(onClick = onEdit) {
                        Icon(AppIcons.Edit, contentDescription = stringResource(R.string.cd_edit))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(AppIcons.Delete, contentDescription = stringResource(R.string.cd_delete))
                    }
                }
            }
        }
    }
}
