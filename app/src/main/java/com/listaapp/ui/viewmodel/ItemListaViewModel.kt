package com.listaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.listaapp.data.repository.ItemListaRepository
import com.listaapp.data.repository.ListaRepository
import com.listaapp.domain.model.ItemLista
import com.listaapp.domain.model.Lista
import com.listaapp.domain.model.OrdenacaoItem
import com.listaapp.domain.model.normalizarDescricaoItem
import com.listaapp.domain.model.ordenarPor
import com.listaapp.notifications.ListaReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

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

    fun validarDescricaoItem(descricao: String, ignorarItemId: Long? = null): String? {
        val normalizada = descricao.normalizarDescricaoItem()
        if (normalizada.isEmpty()) return null
        val duplicado = itens.firstOrNull { item ->
            item.id != ignorarItemId &&
                item.descricao.normalizarDescricaoItem() == normalizada
        } ?: return null
        return if (duplicado.concluido) {
            "Esta tarefa já existe nas concluídas."
        } else {
            "Esta tarefa já existe nesta lista."
        }
    }
}

class ItemListaViewModel(
    private val listaId: Long,
    private val listaRepository: ListaRepository,
    private val itemRepository: ItemListaRepository,
    private val reminderScheduler: ListaReminderScheduler,
    private val persistenciaScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalhesListaUiState())
    val uiState: StateFlow<DetalhesListaUiState> = _uiState.asStateFlow()

    private val ordenacaoMutex = Mutex()
    private val reorderMutex = Mutex()
    private val pendingOrdenacaoUpdates = AtomicInteger(0)
    private val pendingReorderUpdates = AtomicInteger(0)
    private val ultimaOrdenacaoPendente = AtomicReference<OrdenacaoItem?>(null)
    private val ultimasOrdensPendentes = AtomicReference<List<Pair<Long, Int>>?>(null)

    @Volatile
    private var listaCarregada = false

    @Volatile
    private var itensCarregados = false

    init {
        observarLista()
        observarItens()
    }

    private fun observarLista() {
        viewModelScope.launch {
            listaRepository.getById(listaId).collect { lista ->
                listaCarregada = true
                _uiState.update { state ->
                    val ordenacaoAtualizada = if (pendingOrdenacaoUpdates.get() > 0) {
                        state.ordenacao
                    } else {
                        lista?.ordenacao ?: state.ordenacao
                    }
                    state.copy(
                        lista = lista?.copy(ordenacao = ordenacaoAtualizada),
                        ordenacao = ordenacaoAtualizada,
                        isLoading = !(listaCarregada && itensCarregados)
                    )
                }
            }
        }
    }

    private fun observarItens() {
        viewModelScope.launch {
            itemRepository.getByListaId(listaId).collect { itensDb ->
                itensCarregados = true
                _uiState.update { state ->
                    val preservarOrdemOtimista = pendingReorderUpdates.get() > 0 &&
                        mesmoConteudoSemOrdem(state.itens, itensDb)
                    state.copy(
                        itens = if (preservarOrdemOtimista) state.itens else itensDb,
                        isLoading = !(listaCarregada && itensCarregados)
                    )
                }
            }
        }
    }

    fun alterarOrdenacao(ordenacao: OrdenacaoItem) {
        if (_uiState.value.ordenacao == ordenacao) return
        _uiState.update { state ->
            state.copy(
                ordenacao = ordenacao,
                lista = state.lista?.copy(ordenacao = ordenacao)
            )
        }
        ultimaOrdenacaoPendente.set(ordenacao)
        pendingOrdenacaoUpdates.incrementAndGet()
        persistenciaScope.launch {
            try {
                ordenacaoMutex.withLock {
                    while (true) {
                        val proximaOrdenacao = ultimaOrdenacaoPendente.getAndSet(null) ?: break
                        listaRepository.updateOrdenacao(listaId, proximaOrdenacao)
                    }
                }
            } finally {
                pendingOrdenacaoUpdates.decrementAndGet()
            }
        }
    }

    fun agendarExecucao(dataExecucao: LocalDateTime) {
        val dataNormalizada = dataExecucao.withSecond(0).withNano(0)
        _uiState.update { state ->
            state.copy(
                lista = state.lista?.copy(
                    dataExecucao = dataNormalizada,
                    notificacaoEnviada = false
                )
            )
        }
        persistenciaScope.launch {
            listaRepository.updateAgendamento(
                id = listaId,
                dataExecucao = dataNormalizada,
                notificacaoEnviada = false
            )
            reminderScheduler.schedule(listaId, dataNormalizada)
        }
    }

    fun removerAgendamento() {
        _uiState.update { state ->
            state.copy(
                lista = state.lista?.copy(
                    dataExecucao = null,
                    notificacaoEnviada = false
                )
            )
        }
        persistenciaScope.launch {
            reminderScheduler.cancel(listaId)
            listaRepository.updateAgendamento(
                id = listaId,
                dataExecucao = null,
                notificacaoEnviada = false
            )
        }
    }

    fun validarDescricaoItem(descricao: String, ignorarItemId: Long? = null): String? {
        return _uiState.value.validarDescricaoItem(descricao, ignorarItemId)
    }

    fun adicionarItem(
        descricao: String,
        onDuplicado: () -> Unit = {}
    ) {
        val descricaoLimpa = descricao.trim()
        if (descricaoLimpa.isEmpty()) return
        if (validarDescricaoItem(descricaoLimpa) != null) {
            onDuplicado()
            return
        }
        viewModelScope.launch {
            val inseridoId = itemRepository.insert(
                ItemLista(
                    listaId = listaId,
                    descricao = descricaoLimpa
                )
            )
            if (inseridoId == null) {
                onDuplicado()
            }
        }
    }

    fun editarItem(
        item: ItemLista,
        novaDescricao: String,
        onDuplicado: () -> Unit = {}
    ) {
        val descricaoLimpa = novaDescricao.trim()
        if (descricaoLimpa.isEmpty()) return
        if (validarDescricaoItem(descricaoLimpa, ignorarItemId = item.id) != null) {
            onDuplicado()
            return
        }
        viewModelScope.launch {
            val atualizado = itemRepository.update(item.copy(descricao = descricaoLimpa))
            if (!atualizado) {
                onDuplicado()
            }
        }
    }

    fun removerItem(id: Long) {
        viewModelScope.launch {
            itemRepository.deleteById(id)
        }
    }

    fun restaurarItem(
        item: ItemLista,
        onDuplicado: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val restauradoId = itemRepository.restore(item)
            if (restauradoId == null) {
                onDuplicado()
            }
        }
    }

    fun toggleConcluido(item: ItemLista) {
        viewModelScope.launch {
            itemRepository.toggleConcluido(item.id, !item.concluido)
        }
    }

    fun reordenarItens(pendentesOrdenados: List<ItemLista>) {
        val itensAtuais = _uiState.value.itens
        val idsReordenados = pendentesOrdenados.mapTo(HashSet()) { it.id }
        val pendentesRestantes = itensAtuais
            .filter { !it.concluido && it.id !in idsReordenados }
            .ordenarPor(OrdenacaoItem.MANUAL)
        val concluidos = itensAtuais
            .filter { it.concluido }
            .ordenarPor(OrdenacaoItem.MANUAL)
        val todosComNovaOrdem = (pendentesOrdenados + pendentesRestantes + concluidos)
            .mapIndexed { index, item -> item.copy(ordem = index) }

        val ordensParaSalvar = todosComNovaOrdem.map { it.id to it.ordem }
        _uiState.update { it.copy(itens = todosComNovaOrdem) }
        ultimasOrdensPendentes.set(ordensParaSalvar)
        pendingReorderUpdates.incrementAndGet()
        persistenciaScope.launch {
            try {
                reorderMutex.withLock {
                    while (true) {
                        val proximasOrdens = ultimasOrdensPendentes.getAndSet(null) ?: break
                        itemRepository.updateOrdens(proximasOrdens)
                    }
                }
            } finally {
                pendingReorderUpdates.decrementAndGet()
            }
        }
    }

    fun moverItem(item: ItemLista, deslocamento: Int) {
        val pendentes = _uiState.value.itens
            .filter { !it.concluido }
            .ordenarPor(OrdenacaoItem.MANUAL)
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

    private fun mesmoConteudoSemOrdem(a: List<ItemLista>, b: List<ItemLista>): Boolean {
        if (a.size != b.size) return false
        val mapaB = b.associateBy { it.id }
        return a.all { itemA ->
            val itemB = mapaB[itemA.id] ?: return@all false
            itemA.descricao == itemB.descricao && itemA.concluido == itemB.concluido
        }
    }

    class Factory(
        private val listaId: Long,
        private val listaRepository: ListaRepository,
        private val itemRepository: ItemListaRepository,
        private val reminderScheduler: ListaReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ItemListaViewModel(
                listaId = listaId,
                listaRepository = listaRepository,
                itemRepository = itemRepository,
                reminderScheduler = reminderScheduler
            ) as T
        }
    }
}
