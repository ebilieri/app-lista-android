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
import kotlinx.coroutines.launch

data class DetalhesListaUiState(
    val lista: Lista? = null,
    val itens: List<ItemLista> = emptyList(),
    val isLoading: Boolean = true
)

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
                _uiState.value = _uiState.value.copy(lista = lista)
            }
        }
    }

    private fun observarItens() {
        viewModelScope.launch {
            itemRepository.getByListaId(listaId).collect { itens ->
                _uiState.value = _uiState.value.copy(
                    itens = itens,
                    isLoading = false
                )
            }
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

    fun toggleConcluido(item: ItemLista) {
        viewModelScope.launch {
            itemRepository.toggleConcluido(item.id, !item.concluido)
        }
    }

    fun reordenarItens(itens: List<ItemLista>) {
        viewModelScope.launch {
            itens.forEachIndexed { index, item ->
                itemRepository.updateOrdem(item.id, index)
            }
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
