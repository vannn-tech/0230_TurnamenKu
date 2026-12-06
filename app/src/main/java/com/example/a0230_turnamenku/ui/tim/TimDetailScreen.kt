package com.example.a0230_turnamenku.ui.tim

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.a0230_turnamenku.ui.components.AppIcons
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.a0230_turnamenku.data.remote.PemainDto
import com.example.a0230_turnamenku.data.remote.TimDetail
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.ConfirmDeleteDialog
import com.example.a0230_turnamenku.ui.components.EmptyBox
import com.example.a0230_turnamenku.ui.components.ErrorBox
import com.example.a0230_turnamenku.ui.components.LoadingBox
import com.example.a0230_turnamenku.ui.components.SearchField
import com.example.a0230_turnamenku.ui.components.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimDetailScreen(
    session: Session,
    onBack: () -> Unit,
    onEditTim: (turnamenId: Int, timId: Int) -> Unit,
    onAddPemain: (timId: Int) -> Unit,
    onEditPemain: (timId: Int, pemainId: Int) -> Unit,
    viewModel: TimDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var showDeleteTim by remember { mutableStateOf(false) }
    var pemainToDelete by remember { mutableStateOf<PemainDto?>(null) }
    val deletedText = stringResource(R.string.msg_deleted)

    LifecycleResumeEffect(Unit) {
        viewModel.reload()
        onPauseOrDispose { }
    }
    LaunchedEffect(state.timDeleted) {
        if (state.timDeleted) {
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

    val tim = (state.tim as? UiState.Success)?.data
    val isOwner = tim != null && session.isPanitia && state.ownerId == session.userId

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tim?.nama ?: stringResource(R.string.title_tim_detail)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if (isOwner && tim != null) {
                        IconButton(onClick = { onEditTim(tim.turnamenId, tim.id) }) {
                            Icon(AppIcons.Edit, contentDescription = stringResource(R.string.cd_edit))
                        }
                        IconButton(onClick = { showDeleteTim = true }) {
                            Icon(AppIcons.Delete, contentDescription = stringResource(R.string.cd_delete))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (isOwner && tim != null) {
                FloatingActionButton(onClick = { onAddPemain(tim.id) }) {
                    Icon(AppIcons.Add, contentDescription = stringResource(R.string.cd_add))
                }
            }
        },
    ) { padding ->
        when (val t = state.tim) {
            UiState.Loading -> LoadingBox(Modifier.padding(padding))
            is UiState.Error -> ErrorBox(t.message, onRetry = viewModel::reload, modifier = Modifier.padding(padding))
            is UiState.Success -> Column(Modifier.padding(padding)) {
                TimInfo(t.data)
                SearchField(
                    value = state.query,
                    onValueChange = viewModel::onQuery,
                    placeholder = stringResource(R.string.search_pemain),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                when (val p = state.pemain) {
                    UiState.Loading -> LoadingBox()
                    is UiState.Error -> ErrorBox(p.message, onRetry = viewModel::reload)
                    is UiState.Success ->
                        if (p.data.isEmpty()) {
                            EmptyBox(stringResource(R.string.empty_pemain))
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(p.data, key = { it.id }) { pemain ->
                                    PemainRow(
                                        pemain = pemain,
                                        canEdit = isOwner,
                                        onEdit = { onEditPemain(pemain.timId, pemain.id) },
                                        onDelete = { pemainToDelete = pemain },
                                    )
                                }
                            }
                        }
                }
            }
        }
    }

    if (showDeleteTim && tim != null) {
        ConfirmDeleteDialog(
            text = stringResource(R.string.dialog_delete_tim, tim.nama),
            onConfirm = {
                showDeleteTim = false
                viewModel.deleteTim()
            },
            onDismiss = { showDeleteTim = false },
        )
    }
    pemainToDelete?.let { target ->
        ConfirmDeleteDialog(
            text = stringResource(R.string.dialog_delete_pemain, target.nama),
            onConfirm = {
                pemainToDelete = null
                viewModel.deletePemain(target.id)
            },
            onDismiss = { pemainToDelete = null },
        )
    }
}

@Composable
private fun TimInfo(t: TimDetail) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${t.singkatan} • ${t.asalInstansi}", style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.manager_info, t.namaManajer), style = MaterialTheme.typography.bodyMedium)
            if (!t.kontak.isNullOrBlank()) {
                Text(t.kontak, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                stringResource(R.string.player_count, t.pemain.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PemainRow(pemain: PemainDto, canEdit: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("#${pemain.nomorPunggung}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(end = 12.dp))
            Column(Modifier.weight(1f)) {
                Text(pemain.nama, style = MaterialTheme.typography.titleSmall)
                val detail = listOfNotNull(
                    pemain.posisi?.takeIf { it.isNotBlank() },
                    if (!pemain.aktif) stringResource(R.string.badge_tidak_aktif) else null,
                ).joinToString(" • ")
                if (detail.isNotEmpty()) Text(detail, style = MaterialTheme.typography.bodySmall)
            }
            if (canEdit) {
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
