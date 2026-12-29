package com.example.minishop.data

import com.example.minishop.data.local.CartItemEntity
import com.example.minishop.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCartItems(): Flow<List<CartItemEntity>>
    fun observeBadgeCount(): Flow<Int>
    fun observeCheckedSubtotal(): Flow<Double>

    suspend fun addToCart(product: Product)
    suspend fun setQuantity(productId: Int, quantity: Int)
    suspend fun setChecked(productId: Int, isChecked: Boolean)
    suspend fun removeItem(productId: Int)
}
