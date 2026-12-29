package com.example.minishop.data

import com.example.minishop.model.Product
import com.example.minishop.network.RetrofitClient

class CatalogRepository {
    private val api = RetrofitClient.api

    suspend fun getProducts(limit: Int = 30, skip: Int = 0): List<Product> {
        return api.getProducts(limit = limit, skip = skip).products
    }

    suspend fun searchProducts(query: String): List<Product> {
        return api.searchProducts(query).products
    }

    suspend fun getProductById(id: Int): Product {
        return api.getProductById(id)
    }

    suspend fun getCategories(): List<String> {
        return api.getCategoryList()
    }

    suspend fun getProductsByCategory(category: String): List<Product> {
        return api.getProductsByCategory(category).products
    }
}