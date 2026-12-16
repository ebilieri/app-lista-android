package com.listaapp.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.listaapp.domain.model.Lista
import com.listaapp.ui.components.ConfirmDialog
import com.listaapp.ui.components.EmptyStateView
import com.listaapp.ui.components.InputBottomSheet
import com.listaapp.ui.util.ResultadoExportacao
import com.listaapp.ui.util.WhatsAppExporter
import com.listaapp.ui.util.formatarDataAmigavel
import com.listaapp.ui.viewmodel.ListaViewModel
import com.listaapp.ui.viewmodel.OrdenacaoLista
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ListaViewModel,
    onListaClick: (Long) -> Unit,
    onAbrirSobre: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCriarSheet by remember { mutableStateOf(false) }
    var showMenuPrincipal by remember { mutableStateOf(false) }
    var listaParaRenomear by remember { mutableStateOf<Lista?>(null) }
    var listaParaExcluir by remember { mutableStateOf<Lista?>(null) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val listState = rememberLazyListState()
    val fabExpanded by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 40
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current

    fun exportarLista(lista: Lista) {
        viewModel.carregarItensParaExportacao(lista) { listaAtualizada, pendentes, concluidos ->
            val resultado = WhatsAppExporter.exportarParaWhatsApp(
                context = context,
                lista = listaAtualizada,
                pendentes = pendentes,
                concluidos = concluidos
            )
            when (resultado) {
                ResultadoExportacao.ABRIU_WHATSAPP -> Unit
                ResultadoExportacao.ABRIU_COMPARTILHAMENTO_PADRAO -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("WhatsApp não instalado. Abrindo opções de compartilhamento.")
                    }
                }
                ResultadoExportacao.ERRO -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Não foi possível exportar a lista.")
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Minhas Listas",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { showMenuPrincipal = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Menu"
                            )
                        }
                        DropdownMenu(
                            expanded = showMenuPrincipal,
                            onDismissRequest = { showMenuPrincipal = false },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sobre o sistema") },
                                onClick = {
                                    showMenuPrincipal = false
                                    onAbrirSobre()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            if (!uiState.isLoading && uiState.listas.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showCriarSheet = true },
                    expanded = fabExpanded,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Criar lista"
                        )
                    },
                    text = {
                        Text(
                            text = "Nova lista",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                }
            }

            uiState.listas.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Rounded.Spa,
                    title = "Organize seu dia com calma",
                    subtitle = "Crie sua primeira lista para acompanhar tarefas, compras ou ideias importantes.",
                    actionLabel = "Criar primeira lista",
                    actionIcon = Icons.Rounded.Add,
                    onActionClick = { showCriarSheet = true },
                    modifier = Modifier.padding(paddingValues)
                )
            }

            else -> {
                val totalPendentes = remember(uiState.listas) {
                    uiState.listas.sumOf { it.itensPendentes }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(paddingValues),
                    contentPadding = PaddingValues(
                        start = paddingValues.calculateStartPadding(layoutDirection) + 16.dp,
                        top = paddingValues.calculateTopPadding() + 4.dp,
                        end = paddingValues.calculateEndPadding(layoutDirection) + 16.dp,
                        bottom = paddingValues.calculateBottomPadding() + 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "home_header") {
                        HomeResumoEOrdenacao(
                            totalListas = uiState.listas.size,
                            totalPendentes = totalPendentes,
                            ordenacaoAtual = uiState.ordenacao,
                            onOrdenacaoChange = { viewModel.alterarOrdenacao(it) }
                        )
                    }

                    items(uiState.listas, key = { it.id }) { lista ->
                        ListaCard(
                            lista = lista,
                            onClick = { onListaClick(lista.id) },
                            onExportar = { exportarLista(lista) },
                            onRenomear = { listaParaRenomear = lista },
                            onExcluir = { listaParaExcluir = lista },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    if (showCriarSheet) {
        InputBottomSheet(
            title = "Nova lista",
            label = "Nome da lista",
            placeholder = "Ex.: Mercado, Trabalho, Casa...",
            confirmText = "Criar lista",
            icon = Icons.Rounded.Checklist,
            onConfirm = { nome ->
                viewModel.criarLista(nome)
                showCriarSheet = false
            },
            onDismiss = { showCriarSheet = false }
        )
    }

    listaParaRenomear?.let { lista ->
        InputBottomSheet(
            title = "Renomear lista",
            label = "Novo nome",
            initialValue = lista.nome,
            confirmText = "Salvar",
            icon = Icons.Rounded.Edit,
            onConfirm = { novoNome ->
                viewModel.renomearLista(lista, novoNome)
                listaParaRenomear = null
            },
            onDismiss = { listaParaRenomear = null }
        )
    }

    listaParaExcluir?.let { lista ->
        ConfirmDialog(
            title = "Excluir lista?",
            message = "A lista \"${lista.nome}\" e todas as tarefas dela serão removidas permanentemente.",
            onConfirm = {
                viewModel.excluirLista(lista.id)
                listaParaExcluir = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Lista \"${lista.nome}\" excluída")
                }
            },
            onDismiss = { listaParaExcluir = null }
        )
    }
}

@Composable
private fun HomeResumoEOrdenacao(
    totalListas: Int,
    totalPendentes: Int,
    ordenacaoAtual: OrdenacaoLista,
    onOrdenacaoChange: (OrdenacaoLista) -> Unit
) {
    val listasTexto = if (totalListas == 1) "1 lista" else "$totalListas listas"
    val pendentesTexto = when (totalPendentes) {
        0 -> "tudo em dia"
        1 -> "1 tarefa pendente"
        else -> "$totalPendentes tarefas pendentes"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "$listasTexto · $pendentesTexto",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SortFilterChip(
                selected = ordenacaoAtual == OrdenacaoLista.DATA,
                label = "Recentes",
                icon = Icons.Rounded.Schedule,
                onClick = { onOrdenacaoChange(OrdenacaoLista.DATA) }
            )
            SortFilterChip(
                selected = ordenacaoAtual == OrdenacaoLista.NOME,
                label = "A–Z",
                icon = Icons.Rounded.SortByAlpha,
                onClick = { onOrdenacaoChange(OrdenacaoLista.NOME) }
            )
        }
    }
}

@Composable
private fun SortFilterChip(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListaCard(
    lista: Lista,
    onClick: () -> Unit,
    onExportar: () -> Unit,
    onRenomear: () -> Unit,
    onExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(20.dp)
    val dataFormatada = remember(lista.dataCriacao) { lista.dataCriacao.formatarDataAmigavel() }
    val progressoAnimado by animateFloatAsState(
        targetValue = lista.progresso,
        animationSpec = tween(durationMillis = 350),
        label = "progressoLista"
    )

    val resumoItens = when {
        lista.totalItens == 0 -> "Sem tarefas ainda"
        lista.todasConcluidas -> "Todas concluídas"
        else -> "${lista.itensConcluidos} de ${lista.totalItens} concluídas"
    }

    val badgeBg = if (lista.todasConcluidas) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
    }
    val badgeTint = if (lista.todasConcluidas) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMenu = true }
            ),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, end = 6.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (lista.todasConcluidas) {
                            Icons.Rounded.TaskAlt
                        } else {
                            Icons.Rounded.Checklist
                        },
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lista.nome,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$resumoItens · $dataFormatada",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lista.todasConcluidas) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Opções da lista ${lista.nome}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        DropdownMenuItem(
                            text = { Text("Exportar para WhatsApp") },
                            onClick = {
                                showMenu = false
                                onExportar()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Renomear") },
                            onClick = {
                                showMenu = false
                                onRenomear()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Excluir",
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                showMenu = false
                                onExcluir()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            }

            if (lista.totalItens > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progressoAnimado },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp)
                        .height(5.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainer,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
        }
    }
}
