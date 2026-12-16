package com.listaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import com.listaapp.domain.model.ItemLista
import com.listaapp.domain.model.Lista
import com.listaapp.domain.model.ordenarPor
import com.listaapp.notifications.ListaReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

enum class OrdenacaoLista {
    DATA, NOME
}

data class ListasUiState(
    val listas: List<Lista> = emptyList(),
    val ordenacao: OrdenacaoLista = OrdenacaoLista.DATA,
    val isLoading: Boolean = true
)

class ListaViewModel(
    private val repository: ListaRepository,
    private val itemRepository: ItemListaRepository,
    private val reminderScheduler: ListaReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListasUiState())
    val uiState: StateFlow<ListasUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observarListas()
    }

    private fun observarListas() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            val flow = when (_uiState.value.ordenacao) {
                OrdenacaoLista.DATA -> repository.getAllOrderByData()
                OrdenacaoLista.NOME -> repository.getAllOrderByNome()
            }
            flow.collect { listas ->
                _uiState.update {
                    it.copy(
                        listas = listas,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun alterarOrdenacao(ordenacao: OrdenacaoLista) {
        if (_uiState.value.ordenacao == ordenacao) return
        _uiState.update { it.copy(ordenacao = ordenacao) }
        observarListas()
    }

    fun criarLista(nome: String, dataExecucao: LocalDateTime? = null) {
        val dataNormalizada = dataExecucao?.withSecond(0)?.withNano(0)
        viewModelScope.launch {
            val novoId = repository.insert(
                Lista(
                    nome = nome.trim(),
                    dataExecucao = dataNormalizada,
                    notificacaoEnviada = false
                )
            )
            if (dataNormalizada != null && novoId > 0L) {
                reminderScheduler.schedule(novoId, dataNormalizada)
            }
        }
    }

    fun renomearLista(lista: Lista, novoNome: String) {
        viewModelScope.launch {
            repository.update(lista.copy(nome = novoNome.trim()))
        }
    }

    fun excluirLista(id: Long) {
        viewModelScope.launch {
            reminderScheduler.cancel(id)
            repository.deleteById(id)
        }
    }

    fun agendarExecucao(listaId: Long, dataExecucao: LocalDateTime) {
        val dataNormalizada = dataExecucao.withSecond(0).withNano(0)
        viewModelScope.launch {
            repository.updateAgendamento(
                id = listaId,
                dataExecucao = dataNormalizada,
                notificacaoEnviada = false
            )
            reminderScheduler.schedule(listaId, dataNormalizada)
        }
    }

    fun removerAgendamento(listaId: Long) {
        viewModelScope.launch {
            reminderScheduler.cancel(listaId)
            repository.updateAgendamento(
                id = listaId,
                dataExecucao = null,
                notificacaoEnviada = false
            )
        }
    }

    fun carregarItensParaExportacao(
        lista: Lista,
        onPronto: (listaAtualizada: Lista, pendentes: List<ItemLista>, concluidos: List<ItemLista>) -> Unit
    ) {
        viewModelScope.launch {
            val listaAtualizada = repository.getByIdOnce(lista.id) ?: lista
            val itens = itemRepository.getByListaIdOnce(lista.id)
            val ordenacao = listaAtualizada.ordenacao
            val pendentes = itens.filter { !it.concluido }.ordenarPor(ordenacao)
            val concluidos = itens.filter { it.concluido }.ordenarPor(ordenacao)
            onPronto(listaAtualizada, pendentes, concluidos)
        }
    }

    class Factory(
        private val repository: ListaRepository,
        private val itemRepository: ItemListaRepository,
        private val reminderScheduler: ListaReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ListaViewModel(repository, itemRepository, reminderScheduler) as T
        }
    }
}
