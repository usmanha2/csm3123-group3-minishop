package com.example.minishop.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.minishop.R
import com.example.minishop.data.local.CartItemEntity
import com.google.android.material.button.MaterialButton

class CartAdapter(
    private val onIncreaseClick: (CartItemEntity) -> Unit,
    private val onDecreaseClick: (CartItemEntity) -> Unit,
    private val onRemoveClick: (CartItemEntity) -> Unit
) : ListAdapter<CartItemEntity, CartAdapter.CartViewHolder>(CartDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivCartItemImage: ImageView = itemView.findViewById(R.id.ivCartItemImage)
        private val tvCartItemTitle: TextView = itemView.findViewById(R.id.tvCartItemTitle)
        private val tvCartItemPrice: TextView = itemView.findViewById(R.id.tvCartItemPrice)
        private val tvCartItemSubtotal: TextView = itemView.findViewById(R.id.tvCartItemSubtotal)
        private val tvCartItemQuantity: TextView = itemView.findViewById(R.id.tvCartItemQuantity)
        private val btnDecreaseQty: MaterialButton = itemView.findViewById(R.id.btnDecreaseQty)
        private val btnIncreaseQty: MaterialButton = itemView.findViewById(R.id.btnIncreaseQty)
        private val btnRemoveItem: MaterialButton = itemView.findViewById(R.id.btnRemoveItem)

        fun bind(item: CartItemEntity) {
            val context = itemView.context
            val currencySymbol = context.getString(R.string.currency_symbol)
            val lineSubtotal = item.price * item.quantity

            tvCartItemTitle.text = item.title
            tvCartItemPrice.text = context.getString(
                R.string.cart_item_unit_price,
                currencySymbol,
                item.price
            )
            tvCartItemSubtotal.text = context.getString(
                R.string.cart_price_format,
                currencySymbol,
                lineSubtotal
            )
            tvCartItemQuantity.text = item.quantity.toString()

            ivCartItemImage.load(item.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_product_placeholder)
                error(R.drawable.ic_product_placeholder)
            }

            btnIncreaseQty.setOnClickListener { onIncreaseClick(item) }
            btnDecreaseQty.setOnClickListener { onDecreaseClick(item) }
            btnRemoveItem.setOnClickListener { onRemoveClick(item) }
        }
    }

    private object CartDiffCallback : DiffUtil.ItemCallback<CartItemEntity>() {
        override fun areItemsTheSame(oldItem: CartItemEntity, newItem: CartItemEntity): Boolean {
            return oldItem.productId == newItem.productId
        }

        override fun areContentsTheSame(oldItem: CartItemEntity, newItem: CartItemEntity): Boolean {
            return oldItem == newItem
        }
    }
}
