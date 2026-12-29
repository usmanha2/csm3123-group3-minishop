package com.example.minishop.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minishop.data.CatalogRepository
import com.example.minishop.model.Product
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class CatalogViewModel(
    private val repository: CatalogRepository = CatalogRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState(isLoading = true))
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private var productLoadJob: Job? = null

    init {
        loadCategories()
        loadProducts()
    }

    fun loadCategories() {
        viewModelScope.launch {
            try {
                val categoryList = repository.getCategories()
                _uiState.update { it.copy(categories = categoryList) }
            } catch (_: Exception) {
                // Keep catalog usable even if categories fail to load
            }
        }
    }

    fun loadProducts() {
        productLoadJob?.cancel()
        productLoadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    selectedCategory = null,
                    searchQuery = "",
                    errorMessage = null
                )
            }
            try {
                val items = repository.getProducts()
                _uiState.update { it.copy(isLoading = false, products = items, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Failed to load products")
                }
            }
        }
    }

    fun selectCategory(category: String?) {
        if (category == null) {
            loadProducts()
            return
        }
        productLoadJob?.cancel()
        productLoadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    selectedCategory = category,
                    searchQuery = "",
                    errorMessage = null
                )
            }
            try {
                val items = repository.getProductsByCategory(category)
                _uiState.update { it.copy(isLoading = false, products = items, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Failed to load category")
                }
            }
        }
    }

    fun search(query: String, debounceMs: Long = 0L) {
        val trimmed = query.trim()
        if (trimmed == _uiState.value.searchQuery && trimmed.isNotEmpty()) return

        if (trimmed.isEmpty()) {
            val currentCategory = _uiState.value.selectedCategory
            if (currentCategory != null) {
                selectCategory(currentCategory)
            } else if (_uiState.value.searchQuery.isNotEmpty()) {
                loadProducts()
            }
            return
        }

        productLoadJob?.cancel()
        productLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) {
                delay(debounceMs)
            }
            _uiState.update {
                it.copy(
                    isLoading = true,
                    selectedCategory = null,
                    searchQuery = trimmed,
                    errorMessage = null
                )
            }
            try {
                val items = repository.searchProducts(trimmed)
                _uiState.update { it.copy(isLoading = false, products = items, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Search failed")
                }
            }
        }
    }
}
