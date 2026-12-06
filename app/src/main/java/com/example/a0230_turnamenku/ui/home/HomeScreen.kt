package com.example.a0230_turnamenku.ui.home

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
import com.example.a0230_turnamenku.ui.components.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0230_turnamenku.R
import com.example.a0230_turnamenku.data.local.Session
import com.example.a0230_turnamenku.data.remote.TurnamenItem
import com.example.a0230_turnamenku.ui.AppViewModelProvider
import com.example.a0230_turnamenku.ui.components.EmptyBox
import com.example.a0230_turnamenku.ui.components.ErrorBox
import com.example.a0230_turnamenku.ui.components.LoadingBox
import com.example.a0230_turnamenku.ui.components.MainBottomBar
import com.example.a0230_turnamenku.ui.components.MainTab
import com.example.a0230_turnamenku.ui.components.SearchField
import com.example.a0230_turnamenku.ui.components.formatTanggal
import com.example.a0230_turnamenku.ui.components.statusLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    session: Session,
    onOpenTurnamen: (Int) -> Unit,
    onAddTurnamen: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Muat ulang setiap layar tampil (mis. setelah menambah atau menghapus turnamen) - REQ-TRN-8
    LifecycleResumeEffect(Unit) {
        viewModel.reload()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_home)) }) },
        bottomBar = { MainBottomBar(MainTab.HOME, onHome = {}, onProfile = onOpenProfile) },
        floatingActionButton = {
            if (session.isPanitia) {
                FloatingActionButton(onClick = onAddTurnamen) {
                    Icon(AppIcons.Add, contentDescription = stringResource(R.string.cd_add))
                }
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            SearchField(
                value = state.query,
                onValueChange = viewModel::onQuery,
                placeholder = stringResource(R.string.search_turnamen),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.status == null,
                    onClick = { viewModel.onStatus(null) },
                    label = { Text(stringResource(R.string.filter_all)) },
                )
                listOf("akan_datang", "berlangsung", "selesai").forEach { s ->
                    FilterChip(
                        selected = state.status == s,
                        onClick = { viewModel.onStatus(s) },
                        label = { Text(statusLabel(s)) },
                    )
                }
            }
            when {
                state.loading -> LoadingBox()
                state.error != null && state.items.isEmpty() ->
                    ErrorBox(state.error.orEmpty(), onRetry = viewModel::reload)
                else -> PullToRefreshBox(
                    isRefreshing = state.refreshing,
                    onRefresh = viewModel::reload,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.items.isEmpty()) {
                            item { EmptyBox(stringResource(R.string.empty_turnamen), Modifier.fillParentMaxSize()) }
                        }
                        items(state.items, key = { it.id }) { t ->
                            TurnamenCard(t, onClick = { onOpenTurnamen(t.id) })
                        }
                        if (state.items.isNotEmpty() && state.items.size < state.total) {
                            item {
                                Button(
                                    onClick = viewModel::loadMore,
                                    enabled = !state.loadingMore,
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text(stringResource(R.string.load_more)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TurnamenCard(t: TurnamenItem, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(t.nama, style = MaterialTheme.typography.titleMedium)
            Text("${t.cabang} • ${t.lokasi}", style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.date_range, formatTanggal(t.tanggalMulai), formatTanggal(t.tanggalSelesai)),
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    statusLabel(t.status),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(R.string.by_panitia, t.panitiaNama),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
