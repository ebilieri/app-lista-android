package com.listaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.listaapp.data.repository.ListaRepository
import com.listaapp.domain.model.Lista
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class OrdenacaoLista {
    DATA, NOME
}

data class ListasUiState(
    val listas: List<Lista> = emptyList(),
    val ordenacao: OrdenacaoLista = OrdenacaoLista.DATA,
    val isLoading: Boolean = true
)

class ListaViewModel(private val repository: ListaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ListasUiState())
    val uiState: StateFlow<ListasUiState> = _uiState.asStateFlow()

    init {
        observarListas()
    }

    private fun observarListas() {
        viewModelScope.launch {
            val flow = when (_uiState.value.ordenacao) {
                OrdenacaoLista.DATA -> repository.getAllOrderByData()
                OrdenacaoLista.NOME -> repository.getAllOrderByNome()
            }
            flow.collect { listas ->
                _uiState.value = _uiState.value.copy(
                    listas = listas,
                    isLoading = false
                )
            }
        }
    }

    fun alterarOrdenacao(ordenacao: OrdenacaoLista) {
        _uiState.value = _uiState.value.copy(ordenacao = ordenacao, isLoading = true)
        observarListas()
    }

    fun criarLista(nome: String) {
        viewModelScope.launch {
            repository.insert(Lista(nome = nome.trim()))
        }
    }

    fun renomearLista(lista: Lista, novoNome: String) {
        viewModelScope.launch {
            repository.update(lista.copy(nome = novoNome.trim()))
        }
    }

    fun excluirLista(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    class Factory(private val repository: ListaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ListaViewModel(repository) as T
        }
    }
}
