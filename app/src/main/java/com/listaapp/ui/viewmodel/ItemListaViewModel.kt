package com.listaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import com.listaapp.domain.model.ItemLista
import com.listaapp.domain.model.Lista
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

enum class OrdenacaoItem {
    MANUAL,
    NOME_ASC,
    RECENTES
}

data class DetalhesListaUiState(
    val lista: Lista? = null,
    val itens: List<ItemLista> = emptyList(),
    val ordenacao: OrdenacaoItem = OrdenacaoItem.MANUAL,
    val isLoading: Boolean = true
) {
    val pendentesOrdenados: List<ItemLista>
        get() = itens.filter { !it.concluido }.ordenarPor(ordenacao)

    val concluidosOrdenados: List<ItemLista>
        get() = itens.filter { it.concluido }.ordenarPor(ordenacao)
}

private fun List<ItemLista>.ordenarPor(ordenacao: OrdenacaoItem): List<ItemLista> {
    return when (ordenacao) {
        OrdenacaoItem.MANUAL -> sortedBy { it.ordem }
        OrdenacaoItem.NOME_ASC -> {
            val collator = Collator.getInstance(Locale.forLanguageTag("pt-BR")).apply {
                strength = Collator.PRIMARY
            }
            sortedWith { a, b -> collator.compare(a.descricao.trim(), b.descricao.trim()) }
        }
        OrdenacaoItem.RECENTES -> sortedByDescending { it.dataCriacao }
    }
}

class ItemListaViewModel(
    private val listaId: Long,
    private val listaRepository: ListaRepository,
    private val itemRepository: ItemListaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalhesListaUiState())
    val uiState: StateFlow<DetalhesListaUiState> = _uiState.asStateFlow()

    init {
        observarLista()
        observarItens()
    }

    private fun observarLista() {
        viewModelScope.launch {
            listaRepository.getById(listaId).collect { lista ->
                _uiState.update { it.copy(lista = lista) }
            }
        }
    }

    private fun observarItens() {
        viewModelScope.launch {
            itemRepository.getByListaId(listaId).collect { itens ->
                _uiState.update {
                    it.copy(
                        itens = itens,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun alterarOrdenacao(ordenacao: OrdenacaoItem) {
        _uiState.update { state ->
            if (state.ordenacao == ordenacao) state else state.copy(ordenacao = ordenacao)
        }
    }

    fun adicionarItem(descricao: String) {
        viewModelScope.launch {
            itemRepository.insert(
                ItemLista(
                    listaId = listaId,
                    descricao = descricao.trim()
                )
            )
        }
    }

    fun editarItem(item: ItemLista, novaDescricao: String) {
        viewModelScope.launch {
            itemRepository.update(item.copy(descricao = novaDescricao.trim()))
        }
    }

    fun removerItem(id: Long) {
        viewModelScope.launch {
            itemRepository.deleteById(id)
        }
    }

    fun restaurarItem(item: ItemLista) {
        viewModelScope.launch {
            itemRepository.restore(item)
        }
    }

    fun toggleConcluido(item: ItemLista) {
        viewModelScope.launch {
            itemRepository.toggleConcluido(item.id, !item.concluido)
        }
    }

    fun reordenarItens(pendentesOrdenados: List<ItemLista>) {
        val concluidos = _uiState.value.itens
            .filter { it.concluido }
            .sortedBy { it.ordem }
        val todosComNovaOrdem = (pendentesOrdenados + concluidos).mapIndexed { index, item ->
            item.copy(ordem = index)
        }
        _uiState.update { it.copy(itens = todosComNovaOrdem) }
        viewModelScope.launch {
            itemRepository.updateOrdens(todosComNovaOrdem.map { it.id to it.ordem })
        }
    }

    fun moverItem(item: ItemLista, deslocamento: Int) {
        val pendentes = _uiState.value.itens
            .filter { !it.concluido }
            .sortedBy { it.ordem }
            .toMutableList()
        val indiceAtual = pendentes.indexOfFirst { it.id == item.id }
        val novoIndice = indiceAtual + deslocamento
        if (indiceAtual == -1 || novoIndice !in pendentes.indices) return

        val movido = pendentes.removeAt(indiceAtual)
        pendentes.add(novoIndice, movido)
        reordenarItens(pendentes)
    }

    fun carregarDadosParaExportacao(
        onPronto: (lista: Lista, pendentes: List<ItemLista>, concluidos: List<ItemLista>) -> Unit
    ) {
        viewModelScope.launch {
            val stateAtual = _uiState.value
            val lista = stateAtual.lista ?: listaRepository.getByIdOnce(listaId) ?: return@launch
            val itensDb = itemRepository.getByListaIdOnce(listaId)
            val itens = itensDb.ifEmpty { stateAtual.itens }
            val ordenacao = stateAtual.ordenacao
            val pendentes = itens.filter { !it.concluido }.ordenarPor(ordenacao)
            val concluidos = itens.filter { it.concluido }.ordenarPor(ordenacao)
            onPronto(lista, pendentes, concluidos)
        }
    }

    class Factory(
        private val listaId: Long,
        private val listaRepository: ListaRepository,
        private val itemRepository: ItemListaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ItemListaViewModel(listaId, listaRepository, itemRepository) as T
        }
    }
}
