package com.example.minishop.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minishop.data.CatalogRepository
import com.example.minishop.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CatalogUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val errorMessage: String? = null
)

class CatalogViewModel(
    private val repository: CatalogRepository = CatalogRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState(isLoading = true))
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = CatalogUiState(isLoading = true)
            try {
                val items = repository.getProducts()
                _uiState.value = CatalogUiState(products = items)
            } catch (e: Exception) {
                _uiState.value = CatalogUiState(errorMessage = e.message ?: "Gagal muat produk")
            }
        }
    }

    fun search(query: String) {
        if (query.isBlank()) {
            loadProducts()
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val items = repository.searchProducts(query.trim())
                _uiState.value = CatalogUiState(products = items)
            } catch (e: Exception) {
                _uiState.value = CatalogUiState(errorMessage = e.message ?: "Carian gagal")
            }
        }
    }
}