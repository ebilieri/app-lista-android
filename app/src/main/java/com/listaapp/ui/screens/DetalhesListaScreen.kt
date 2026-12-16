package com.listaapp.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationAdd
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.SwapVert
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.listaapp.domain.model.ItemLista
import com.listaapp.domain.model.OrdenacaoItem
import com.listaapp.notifications.NotificationHelper
import com.listaapp.ui.components.AgendamentoBottomSheet
import com.listaapp.ui.components.ConfirmDialog
import com.listaapp.ui.components.EmptyStateView
import com.listaapp.ui.components.InputBottomSheet
import com.listaapp.ui.components.rememberReorderableDragState
import com.listaapp.ui.util.ResultadoExportacao
import com.listaapp.ui.util.WhatsAppExporter
import com.listaapp.ui.util.formatarAgendamento
import com.listaapp.ui.viewmodel.ItemListaViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalhesListaScreen(
    viewModel: ItemListaViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAdicionarSheet by remember { mutableStateOf(false) }
    var showAgendamentoSheet by remember { mutableStateOf(false) }
    var agendamentoAguardandoPermissao by remember { mutableStateOf<String?>(null) }
    var itemParaEditar by remember { mutableStateOf<ItemLista?>(null) }
    var itemParaExcluir by remember { mutableStateOf<ItemLista?>(null) }
    var mostrarConcluidos by remember { mutableStateOf(true) }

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

    val permissaoNotificacaoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedida ->
        val horario = agendamentoAguardandoPermissao
        agendamentoAguardandoPermissao = null
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            if (concedida) {
                val msg = if (horario != null) {
                    "Lembrete agendado para $horario."
                } else {
                    "Lembrete agendado."
                }
                snackbarHostState.showSnackbar(msg)
            } else {
                snackbarHostState.showSnackbar(
                    "Horário salvo. Ative as notificações nas configurações para receber o aviso."
                )
            }
        }
    }

    fun salvarAgendamentoComPermissao(dataHora: LocalDateTime) {
        viewModel.agendarExecucao(dataHora)
        val horarioTexto = dataHora.formatarAgendamento()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            agendamentoAguardandoPermissao = horarioTexto
            permissaoNotificacaoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                if (NotificationHelper.hasNotificationPermission(context)) {
                    snackbarHostState.showSnackbar("Lembrete agendado para $horarioTexto.")
                } else {
                    snackbarHostState.showSnackbar(
                        "Horário salvo. Ative as notificações nas configurações para receber o aviso."
                    )
                }
            }
        }
    }

    val pendentesOrdenados = remember(uiState.itens, uiState.ordenacao) {
        uiState.pendentesOrdenados
    }
    val concluidosOrdenados = remember(uiState.itens, uiState.ordenacao) {
        uiState.concluidosOrdenados
    }

    val dragState = rememberReorderableDragState(
        items = pendentesOrdenados,
        listState = listState,
        keySelector = { it.id },
        onCommit = { novaOrdem -> viewModel.reordenarItens(novaOrdem) }
    )
    val modoReordenacaoManual = uiState.ordenacao == OrdenacaoItem.MANUAL
    val pendentesExibidos = if (modoReordenacaoManual) {
        dragState.displayItems ?: pendentesOrdenados
    } else {
        pendentesOrdenados
    }

    fun exibirAvisoDuplicado() {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Esta tarefa já existe nesta lista.")
        }
    }

    fun excluirComDesfazer(item: ItemLista) {
        viewModel.removerItem(item.id)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val resultado = snackbarHostState.showSnackbar(
                message = "Tarefa excluída",
                actionLabel = "Desfazer",
                duration = SnackbarDuration.Short
            )
            if (resultado == SnackbarResult.ActionPerformed) {
                viewModel.restaurarItem(
                    item = item,
                    onDuplicado = { exibirAvisoDuplicado() }
                )
            }
        }
    }

    fun exportarListaAtual() {
        viewModel.carregarDadosParaExportacao { lista, pendentes, concluidos ->
            val resultado = WhatsAppExporter.exportarParaWhatsApp(
                context = context,
                lista = lista,
                pendentes = pendentes,
                concluidos = concluidos
            )
            when (resultado) {
                ResultadoExportacao.ABRIU_WHATSAPP -> Unit
                ResultadoExportacao.ABRIU_COMPARTILHAMENTO_PADRAO -> {
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar("WhatsApp não instalado. Abrindo opções de compartilhamento.")
                    }
                }
                ResultadoExportacao.ERRO -> {
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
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
            MediumTopAppBar(
                title = {
                    Text(
                        text = uiState.lista?.nome ?: "Lista",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    val listaAtual = uiState.lista
                    if (!uiState.isLoading && listaAtual != null) {
                        val temLembreteAtivo = listaAtual.dataExecucao != null &&
                            !listaAtual.notificacaoEnviada &&
                            listaAtual.dataExecucao.isAfter(LocalDateTime.now())
                        IconButton(onClick = { showAgendamentoSheet = true }) {
                            Icon(
                                imageVector = if (temLembreteAtivo) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Rounded.NotificationAdd
                                },
                                contentDescription = if (listaAtual.dataExecucao != null) {
                                    "Alterar agendamento da lista"
                                } else {
                                    "Agendar execução da lista"
                                }
                            )
                        }
                        IconButton(onClick = { exportarListaAtual() }) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Exportar lista para WhatsApp"
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            if (!uiState.isLoading && uiState.itens.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAdicionarSheet = true },
                    expanded = fabExpanded,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Adicionar tarefa"
                        )
                    },
                    text = {
                        Text(
                            text = "Nova tarefa",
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

            uiState.itens.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    if (uiState.lista != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            AgendamentoListaBanner(
                                dataExecucao = uiState.lista?.dataExecucao,
                                notificacaoEnviada = uiState.lista?.notificacaoEnviada == true,
                                onClick = { showAgendamentoSheet = true }
                            )
                        }
                    }
                    EmptyStateView(
                        icon = Icons.Rounded.TaskAlt,
                        title = "Lista pronta para começar",
                        subtitle = "Adicione tarefas para acompanhar seu progresso de forma simples e leve.",
                        actionLabel = "Adicionar primeira tarefa",
                        actionIcon = Icons.Rounded.Add,
                        onActionClick = { showAdicionarSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(paddingValues),
                    contentPadding = PaddingValues(
                        start = paddingValues.calculateStartPadding(layoutDirection) + 16.dp,
                        top = paddingValues.calculateTopPadding() + 8.dp,
                        end = paddingValues.calculateEndPadding(layoutDirection) + 16.dp,
                        bottom = paddingValues.calculateBottomPadding() + 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "progresso_card") {
                        ProgressoListaCard(
                            concluidos = concluidosOrdenados.size,
                            total = uiState.itens.size
                        )
                    }

                    if (uiState.lista != null) {
                        item(key = "agendamento_banner") {
                            AgendamentoListaBanner(
                                dataExecucao = uiState.lista?.dataExecucao,
                                notificacaoEnviada = uiState.lista?.notificacaoEnviada == true,
                                onClick = { showAgendamentoSheet = true }
                            )
                        }
                    }

                    if (uiState.itens.size > 1) {
                        item(key = "ordenacao_itens") {
                            OrdenacaoItensRow(
                                ordenacaoAtual = uiState.ordenacao,
                                onOrdenacaoChange = { novaOrdenacao ->
                                    dragState.finishAndClearPending()
                                    viewModel.alterarOrdenacao(novaOrdenacao)
                                }
                            )
                        }
                    }

                    if (pendentesExibidos.isNotEmpty()) {
                        itemsIndexed(
                            items = pendentesExibidos,
                            key = { _, item -> item.id }
                        ) { index, item ->
                            val isDragging = dragState.draggingItemId == item.id
                            val podeReordenar = modoReordenacaoManual && pendentesExibidos.size > 1
                            val itemModifier = if (isDragging) {
                                Modifier
                                    .zIndex(1f)
                                    .graphicsLayer {
                                        translationY = dragState.draggingItemOffsetY
                                    }
                            } else {
                                Modifier.animateItem()
                            }

                            SwipeableItemCard(
                                item = item,
                                isDragging = isDragging,
                                swipeEnabled = dragState.draggingItemId == null,
                                showDragHandle = podeReordenar,
                                canMoveUp = podeReordenar && index > 0,
                                canMoveDown = podeReordenar && index < pendentesExibidos.lastIndex,
                                onToggle = { viewModel.toggleConcluido(item) },
                                onEditar = { itemParaEditar = item },
                                onPedirExclusao = { itemParaExcluir = item },
                                onSwipeExcluir = { excluirComDesfazer(item) },
                                onMoverParaCima = {
                                    dragState.finishAndClearPending()
                                    viewModel.moverItem(item, -1)
                                },
                                onMoverParaBaixo = {
                                    dragState.finishAndClearPending()
                                    viewModel.moverItem(item, 1)
                                },
                                onDragStart = { dragState.onDragStart(item.id) },
                                onDrag = { deltaY -> dragState.onDrag(deltaY) },
                                onDragEnd = { dragState.onDragEnd() },
                                onDragCancel = { dragState.onDragCancel() },
                                onDragInterrupted = { dragState.onDragInterruptedForItem(item.id) },
                                modifier = itemModifier
                            )
                        }
                    }

                    if (concluidosOrdenados.isNotEmpty()) {
                        item(key = "secao_concluidos") {
                            SecaoConcluidosHeader(
                                quantidade = concluidosOrdenados.size,
                                expandido = mostrarConcluidos,
                                onToggle = { mostrarConcluidos = !mostrarConcluidos },
                                modifier = Modifier.padding(
                                    top = if (pendentesExibidos.isNotEmpty()) 12.dp else 4.dp
                                )
                            )
                        }

                        if (mostrarConcluidos) {
                            itemsIndexed(
                                items = concluidosOrdenados,
                                key = { _, item -> item.id }
                            ) { _, item ->
                                SwipeableItemCard(
                                    item = item,
                                    isDragging = false,
                                    swipeEnabled = dragState.draggingItemId == null,
                                    showDragHandle = false,
                                    canMoveUp = false,
                                    canMoveDown = false,
                                    onToggle = { viewModel.toggleConcluido(item) },
                                    onEditar = { itemParaEditar = item },
                                    onPedirExclusao = { itemParaExcluir = item },
                                    onSwipeExcluir = { excluirComDesfazer(item) },
                                    onMoverParaCima = {},
                                    onMoverParaBaixo = {},
                                    onDragStart = {},
                                    onDrag = {},
                                    onDragEnd = {},
                                    onDragCancel = {},
                                    onDragInterrupted = {},
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdicionarSheet) {
        InputBottomSheet(
            title = "Nova tarefa",
            label = "O que precisa ser feito?",
            placeholder = "Ex.: Comprar café, enviar relatório...",
            confirmText = "Adicionar",
            icon = Icons.Rounded.Add,
            validator = { texto -> uiState.validarDescricaoItem(texto) },
            onConfirm = { descricao ->
                viewModel.adicionarItem(
                    descricao = descricao,
                    onDuplicado = { exibirAvisoDuplicado() }
                )
                showAdicionarSheet = false
            },
            onDismiss = { showAdicionarSheet = false }
        )
    }

    itemParaEditar?.let { item ->
        InputBottomSheet(
            title = "Editar tarefa",
            label = "Descrição",
            initialValue = item.descricao,
            confirmText = "Salvar",
            icon = Icons.Rounded.Edit,
            validator = { texto -> uiState.validarDescricaoItem(texto, ignorarItemId = item.id) },
            onConfirm = { novaDescricao ->
                viewModel.editarItem(
                    item = item,
                    novaDescricao = novaDescricao,
                    onDuplicado = { exibirAvisoDuplicado() }
                )
                itemParaEditar = null
            },
            onDismiss = { itemParaEditar = null }
        )
    }

    if (showAgendamentoSheet) {
        val listaAtual = uiState.lista
        if (listaAtual != null) {
            AgendamentoBottomSheet(
                nomeLista = listaAtual.nome,
                initialDataExecucao = listaAtual.dataExecucao,
                onConfirm = { dataHora ->
                    salvarAgendamentoComPermissao(dataHora)
                    showAgendamentoSheet = false
                },
                onRemove = if (listaAtual.dataExecucao != null) {
                    {
                        viewModel.removerAgendamento()
                        showAgendamentoSheet = false
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar("Agendamento removido.")
                        }
                    }
                } else {
                    null
                },
                onDismiss = { showAgendamentoSheet = false }
            )
        }
    }

    itemParaExcluir?.let { item ->
        ConfirmDialog(
            title = "Excluir tarefa?",
            message = "Deseja remover \"${item.descricao}\" desta lista?",
            onConfirm = {
                excluirComDesfazer(item)
                itemParaExcluir = null
            },
            onDismiss = { itemParaExcluir = null }
        )
    }
}

@Composable
private fun AgendamentoListaBanner(
    dataExecucao: LocalDateTime?,
    notificacaoEnviada: Boolean,
    onClick: () -> Unit
) {
    val textoHorario = remember(dataExecucao) { dataExecucao?.formatarAgendamento() }
    val lembreteAtivo = dataExecucao != null && !notificacaoEnviada && dataExecucao.isAfter(LocalDateTime.now())

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (lembreteAtivo) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (lembreteAtivo) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = when {
                    dataExecucao == null -> Icons.Rounded.NotificationAdd
                    lembreteAtivo -> Icons.Rounded.NotificationsActive
                    else -> Icons.Rounded.NotificationsNone
                },
                contentDescription = null,
                tint = if (lembreteAtivo) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = when {
                    textoHorario == null -> "Definir lembrete de execução"
                    notificacaoEnviada -> "Lembrete enviado · $textoHorario"
                    else -> "Lembrete agendado · $textoHorario"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (lembreteAtivo) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (dataExecucao != null) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Alterar lembrete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = "Agendar",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun OrdenacaoItensRow(
    ordenacaoAtual: OrdenacaoItem,
    onOrdenacaoChange: (OrdenacaoItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ItemSortChip(
            selected = ordenacaoAtual == OrdenacaoItem.MANUAL,
            label = "Manual",
            icon = Icons.Rounded.SwapVert,
            onClick = { onOrdenacaoChange(OrdenacaoItem.MANUAL) }
        )
        ItemSortChip(
            selected = ordenacaoAtual == OrdenacaoItem.NOME_ASC,
            label = "A–Z",
            icon = Icons.Rounded.SortByAlpha,
            onClick = { onOrdenacaoChange(OrdenacaoItem.NOME_ASC) }
        )
        ItemSortChip(
            selected = ordenacaoAtual == OrdenacaoItem.RECENTES,
            label = "Recentes",
            icon = Icons.Rounded.Schedule,
            onClick = { onOrdenacaoChange(OrdenacaoItem.RECENTES) }
        )
    }
}

@Composable
private fun ItemSortChip(
    selected: Boolean,
    label: String,
    icon: ImageVector,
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

@Composable
private fun ProgressoListaCard(
    concluidos: Int,
    total: Int
) {
    val tudoConcluido = total > 0 && concluidos == total
    val fracao = if (total == 0) 0f else concluidos.toFloat() / total.toFloat()
    val progressoAnimado by animateFloatAsState(
        targetValue = fracao,
        animationSpec = tween(durationMillis = 400),
        label = "progressoDetalhes"
    )
    val porcentagem = (progressoAnimado * 100).roundToInt()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (tudoConcluido) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = if (tudoConcluido) "Tudo concluído!" else "Seu progresso",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "$concluidos/$total · $porcentagem%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progressoAnimado },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
        }
    }
}

@Composable
private fun SecaoConcluidosHeader(
    quantidade: Int,
    expandido: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotacao by animateFloatAsState(
        targetValue = if (expandido) 180f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "setaConcluidos"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Concluídas ($quantidade)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = if (expandido) "Recolher concluídas" else "Expandir concluídas",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(20.dp)
                .rotate(rotacao)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableItemCard(
    item: ItemLista,
    isDragging: Boolean,
    swipeEnabled: Boolean,
    showDragHandle: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: () -> Unit,
    onEditar: () -> Unit,
    onPedirExclusao: () -> Unit,
    onSwipeExcluir: () -> Unit,
    onMoverParaCima: () -> Unit,
    onMoverParaBaixo: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onDragInterrupted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState()
    val cardShape = RoundedCornerShape(18.dp)

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        gesturesEnabled = swipeEnabled,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        onDismiss = { direction ->
            if (direction == SwipeToDismissBoxValue.EndToStart) {
                onSwipeExcluir()
            }
        },
        backgroundContent = {
            if (!isDragging) {
                val isSwiping = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart ||
                    dismissState.currentValue == SwipeToDismissBoxValue.EndToStart
                val bgColor by animateColorAsState(
                    targetValue = if (isSwiping) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    },
                    label = "swipeBg"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(cardShape)
                        .background(bgColor)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Excluir tarefa",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        content = {
            ItemCard(
                item = item,
                shape = cardShape,
                isDragging = isDragging,
                showDragHandle = showDragHandle,
                canMoveUp = canMoveUp,
                canMoveDown = canMoveDown,
                onToggle = onToggle,
                onEditar = onEditar,
                onExcluir = onPedirExclusao,
                onMoverParaCima = onMoverParaCima,
                onMoverParaBaixo = onMoverParaBaixo,
                onDragStart = onDragStart,
                onDrag = onDrag,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel,
                onDragInterrupted = onDragInterrupted
            )
        }
    )
}

@Composable
private fun ItemCard(
    item: ItemLista,
    shape: RoundedCornerShape,
    isDragging: Boolean,
    showDragHandle: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit,
    onMoverParaCima: () -> Unit,
    onMoverParaBaixo: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onDragInterrupted: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnDrag by rememberUpdatedState(onDrag)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    val latestOnDragCancel by rememberUpdatedState(onDragCancel)
    val latestOnDragInterrupted by rememberUpdatedState(onDragInterrupted)

    val cardScale by animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "dragScale"
    )
    val cardElevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 0.dp,
        animationSpec = tween(durationMillis = 160),
        label = "dragElevation"
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            isDragging -> MaterialTheme.colorScheme.surfaceContainerLow
            item.concluido -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(durationMillis = 220),
        label = "itemCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isDragging -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            item.concluido -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "itemCardBorder"
    )
    val textColor by animateColorAsState(
        targetValue = if (item.concluido) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 250),
        label = "itemTextColor"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            },
        shape = shape,
        color = containerColor,
        shadowElevation = cardElevation,
        border = BorderStroke(if (isDragging) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .toggleable(
                        value = item.concluido,
                        role = Role.Checkbox,
                        onValueChange = { onToggle() }
                    )
                    .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularCheckIndicator(checked = item.concluido)

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = item.descricao,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (item.concluido) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    color = textColor,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showDragHandle) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .pointerInput(item.id) {
                            try {
                                detectDragGestures(
                                    onDragStart = { latestOnDragStart() },
                                    onDragEnd = { latestOnDragEnd() },
                                    onDragCancel = { latestOnDragCancel() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        latestOnDrag(dragAmount.y)
                                    }
                                )
                            } finally {
                                latestOnDragInterrupted()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Arrastar para reordenar ${item.descricao}",
                        tint = if (isDragging) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(modifier = Modifier.padding(end = 4.dp)) {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opções da tarefa ${item.descricao}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    if (canMoveUp) {
                        DropdownMenuItem(
                            text = { Text("Mover para cima") },
                            onClick = {
                                showMenu = false
                                onMoverParaCima()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    if (canMoveDown) {
                        DropdownMenuItem(
                            text = { Text("Mover para baixo") },
                            onClick = {
                                showMenu = false
                                onMoverParaBaixo()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        onClick = {
                            showMenu = false
                            onEditar()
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
    }
}

@Composable
private fun CircularCheckIndicator(checked: Boolean) {
    val fillColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "checkFill"
    )
    val strokeColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(durationMillis = 200),
        label = "checkStroke"
    )

    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(fillColor)
            .border(width = 2.dp, color = strokeColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = scaleIn(tween(180)) + fadeIn(tween(150)),
            exit = scaleOut(tween(150)) + fadeOut(tween(120))
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
