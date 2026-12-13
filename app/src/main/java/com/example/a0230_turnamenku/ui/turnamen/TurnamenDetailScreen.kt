package com.example.a0230_turnamenku.ui.turnamen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import com.example.a0230_turnamenku.ui.components.AppIcons
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.local.Session
import com.example.a0230_turnamenku.data.remote.PertandinganItem
import com.example.a0230_turnamenku.data.remote.TimItem
import com.example.a0230_turnamenku.data.remote.TurnamenDetail
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.ConfirmDeleteDialog
import com.example.a0230_turnamenku.ui.components.EmptyBox
import com.example.a0230_turnamenku.ui.components.ErrorBox
import com.example.a0230_turnamenku.ui.components.LoadingBox
import com.example.a0230_turnamenku.ui.components.SearchField
import com.example.a0230_turnamenku.ui.components.UiState
import com.example.a0230_turnamenku.ui.components.formatTanggal
import com.example.a0230_turnamenku.ui.components.statusLabel
import com.example.a0230_turnamenku.ui.pertandingan.PertandinganTab

private const val TAB_PERTANDINGAN = 1
private const val TAB_TIM = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TurnamenDetailScreen(
    session: Session,
    onBack: () -> Unit,
    onEdit: (turnamenId: Int) -> Unit,
    onOpenTim: (timId: Int) -> Unit,
    onAddTim: (turnamenId: Int) -> Unit,
    onAddPertandingan: (turnamenId: Int) -> Unit,
    onEditPertandingan: (turnamenId: Int, pertandinganId: Int) -> Unit,
    viewModel: TurnamenDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showDelete by remember { mutableStateOf(false) }
    var ptdToDelete by remember { mutableStateOf<PertandinganItem?>(null) }
    val deletedText = stringResource(R.string.msg_deleted)

    LifecycleResumeEffect(Unit) {
        viewModel.reload()
        onPauseOrDispose { }
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            Toast.makeText(context, deletedText, Toast.LENGTH_SHORT).show()
            onBack()
        }
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val detail = (state.detail as? UiState.Success)?.data
    // Hanya Panitia pemilik yang melihat tombol tambah, ubah, dan hapus (REQ-ROLE-1, REQ-ROLE-3)
    val isOwner = detail != null && session.isPanitia && detail.panitiaId == session.userId

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.nama ?: stringResource(R.string.title_turnamen_detail)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if (isOwner && detail != null) {
                        IconButton(onClick = { onEdit(detail.id) }) {
                            Icon(AppIcons.Edit, contentDescription = stringResource(R.string.cd_edit))
                        }
                        IconButton(onClick = { showDelete = true }) {
                            Icon(AppIcons.Delete, contentDescription = stringResource(R.string.cd_delete))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (isOwner && (tab == TAB_TIM || tab == TAB_PERTANDINGAN) && detail != null) {
                FloatingActionButton(onClick = {
                    if (tab == TAB_TIM) onAddTim(detail.id) else onAddPertandingan(detail.id)
                }) {
                    Icon(AppIcons.Add, contentDescription = stringResource(R.string.cd_add))
                }
            }
        },
    ) { padding ->
        when (val d = state.detail) {
            UiState.Loading -> LoadingBox(Modifier.padding(padding))
            is UiState.Error -> ErrorBox(d.message, onRetry = viewModel::reload, modifier = Modifier.padding(padding))
            is UiState.Success -> Column(Modifier.padding(padding)) {
                InfoCard(d.data)
                val tabs = listOf(
                    R.string.tab_klasemen, R.string.tab_pertandingan, R.string.tab_tim, R.string.tab_pengumuman,
                )
                ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                    tabs.forEachIndexed { i, res ->
                        Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(res)) })
                    }
                }
                if (tab == TAB_PERTANDINGAN) {
                    PertandinganTab(
                        query = state.ptdQuery,
                        onQuery = viewModel::onPtdQuery,
                        status = state.ptdStatus,
                        onStatus = viewModel::onPtdStatus,
                        data = state.pertandingan,
                        isOwner = isOwner,
                        onRetry = viewModel::reload,
                        onEdit = { p -> onEditPertandingan(d.data.id, p.id) },
                        onDelete = { p -> ptdToDelete = p },
                    )
                } else if (tab == TAB_TIM) {
                    TimTab(
                        query = state.timQuery,
                        onQuery = viewModel::onTimQuery,
                        tim = state.tim,
                        onRetry = viewModel::reload,
                        onOpenTim = onOpenTim,
                    )
                } else {
                    // Klasemen dan Pengumuman dikerjakan pada pertemuan 14
                    EmptyBox(stringResource(R.string.coming_soon))
                }
            }
        }
    }

    ptdToDelete?.let { p ->
        ConfirmDeleteDialog(
            text = stringResource(R.string.dialog_delete_pertandingan, p.timANama, p.timBNama),
            onConfirm = {
                ptdToDelete = null
                viewModel.deletePertandingan(p.id)
            },
            onDismiss = { ptdToDelete = null },
        )
    }

    if (showDelete && detail != null) {
        ConfirmDeleteDialog(
            text = stringResource(R.string.dialog_delete_turnamen, detail.nama),
            onConfirm = {
                showDelete = false
                viewModel.deleteTurnamen()
            },
            onDismiss = { showDelete = false },
        )
    }
}

@Composable
private fun InfoCard(d: TurnamenDetail) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${d.cabang} • ${d.lokasi}", style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.date_range, formatTanggal(d.tanggalMulai), formatTanggal(d.tanggalSelesai)),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(statusLabel(d.status), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.info_jumlah, d.jumlahTim, d.jumlahPertandingan), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                stringResource(R.string.by_panitia, d.panitiaNama),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!d.deskripsi.isNullOrBlank()) {
                Text(d.deskripsi, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun TimTab(
    query: String,
    onQuery: (String) -> Unit,
    tim: UiState<List<TimItem>>,
    onRetry: () -> Unit,
    onOpenTim: (Int) -> Unit,
) {
    Column {
        SearchField(
            value = query,
            onValueChange = onQuery,
            placeholder = stringResource(R.string.search_tim),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        when (tim) {
            UiState.Loading -> LoadingBox()
            is UiState.Error -> ErrorBox(tim.message, onRetry)
            is UiState.Success ->
                if (tim.data.isEmpty()) {
                    EmptyBox(stringResource(R.string.empty_tim))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(tim.data, key = { it.id }) { t -> TimRow(t, onClick = { onOpenTim(t.id) }) }
                    }
                }
        }
    }
}

@Composable
private fun TimRow(t: TimItem, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Tanpa logo ditampilkan lingkaran berisi singkatan tim (REQ-TIM-7)
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(t.singkatan, style = MaterialTheme.typography.labelMedium)
            }
            Column(Modifier.weight(1f)) {
                Text(t.nama, style = MaterialTheme.typography.titleMedium)
                Text(t.asalInstansi, style = MaterialTheme.typography.bodySmall)
            }
            Text(stringResource(R.string.player_count, t.jumlahPemain), style = MaterialTheme.typography.bodySmall)
        }
    }
}
