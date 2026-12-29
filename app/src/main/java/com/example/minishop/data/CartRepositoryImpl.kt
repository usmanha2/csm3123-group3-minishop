package com.example.minishop.data

import com.example.minishop.data.local.CartDao
import com.example.minishop.data.local.CartItemEntity
import com.example.minishop.model.Product
import kotlinx.coroutines.flow.Flow

class CartRepositoryImpl(
    private val cartDao: CartDao
) : CartRepository {

    override fun observeCartItems(): Flow<List<CartItemEntity>> =
        cartDao.observeCartItems()

    override fun observeBadgeCount(): Flow<Int> =
        cartDao.observeTotalQuantity()

    override fun observeCheckedSubtotal(): Flow<Double> =
        cartDao.observeCheckedSubtotal()

    override suspend fun addToCart(product: Product) {
        val existing = cartDao.getByProductId(product.id)
        if (existing == null) {
            cartDao.upsert(
                CartItemEntity(
                    productId = product.id,
                    title = product.title,
                    price = product.price,
                    thumbnail = product.thumbnail,
                    quantity = 1,
                    isChecked = true
                )
            )
        } else {
            cartDao.updateQuantity(product.id, existing.quantity + 1)
        }
    }

    override suspend fun setQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteByProductId(productId)
        } else {
            cartDao.updateQuantity(productId, quantity)
        }
    }

    override suspend fun setChecked(productId: Int, isChecked: Boolean) {
        cartDao.updateChecked(productId, isChecked)
    }

    override suspend fun removeItem(productId: Int) {
        cartDao.deleteByProductId(productId)
    }
}
