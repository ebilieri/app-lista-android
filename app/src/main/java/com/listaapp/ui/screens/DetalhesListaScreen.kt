package com.listaapp.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.listaapp.domain.model.ItemLista
import com.listaapp.ui.components.ConfirmDialog
import com.listaapp.ui.components.TextInputDialog
import com.listaapp.ui.viewmodel.ItemListaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalhesListaScreen(
    viewModel: ItemListaViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAdicionarDialog by remember { mutableStateOf(false) }
    var itemParaEditar by remember { mutableStateOf<ItemLista?>(null) }
    var itemParaExcluir by remember { mutableStateOf<ItemLista?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        uiState.lista?.nome ?: "Lista",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdicionarDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Adicionar item",
                    tint = MaterialTheme.colorScheme.onPrimary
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
                    CircularProgressIndicator()
                }
            }
            uiState.itens.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.padding(bottom = 8.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Lista vazia",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Toque no + para adicionar um item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Itens não concluídos primeiro
                    val (concluidos, pendentes) = uiState.itens.partition { it.concluido }

                    items(pendentes, key = { it.id }) { item ->
                        ItemCard(
                            item = item,
                            onToggle = { viewModel.toggleConcluido(item) },
                            onEditar = { itemParaEditar = item },
                            onExcluir = { itemParaExcluir = item }
                        )
                    }

                    if (concluidos.isNotEmpty() && pendentes.isNotEmpty()) {
                        item {
                            Text(
                                text = "Concluídos (${concluidos.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                            )
                        }
                    }

                    items(concluidos, key = { it.id }) { item ->
                        ItemCard(
                            item = item,
                            onToggle = { viewModel.toggleConcluido(item) },
                            onEditar = { itemParaEditar = item },
                            onExcluir = { itemParaExcluir = item }
                        )
                    }
                }
            }
        }
    }

    // Dialog adicionar item
    if (showAdicionarDialog) {
        TextInputDialog(
            title = "Novo Item",
            label = "Descrição",
            confirmText = "Adicionar",
            onConfirm = { descricao ->
                viewModel.adicionarItem(descricao)
                showAdicionarDialog = false
            },
            onDismiss = { showAdicionarDialog = false }
        )
    }

    // Dialog editar item
    itemParaEditar?.let { item ->
        TextInputDialog(
            title = "Editar Item",
            label = "Descrição",
            initialValue = item.descricao,
            onConfirm = { novaDescricao ->
                viewModel.editarItem(item, novaDescricao)
                itemParaEditar = null
            },
            onDismiss = { itemParaEditar = null }
        )
    }

    // Dialog confirmar exclusão
    itemParaExcluir?.let { item ->
        ConfirmDialog(
            title = "Excluir Item",
            message = "Tem certeza que deseja excluir \"${item.descricao}\"?",
            onConfirm = {
                viewModel.removerItem(item.id)
                itemParaExcluir = null
            },
            onDismiss = { itemParaExcluir = null }
        )
    }
}

@Composable
private fun ItemCard(
    item: ItemLista,
    onToggle: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (item.concluido) 0.6f else 1f,
        label = "alpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.concluido,
                onCheckedChange = { onToggle() }
            )
            Text(
                text = item.descricao,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (item.concluido) TextDecoration.LineThrough else TextDecoration.None
                ),
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Opções"
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        onClick = {
                            showMenu = false
                            onEditar()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Excluir") },
                        onClick = {
                            showMenu = false
                            onExcluir()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        }
                    )
                }
            }
        }
    }
}
