package com.example.minishop.catalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.minishop.R
import com.example.minishop.model.Product
import com.google.android.material.button.MaterialButton

class ProductAdapter(
    private var items: List<Product> = emptyList(),
    private val onProductClick: (Product) -> Unit = {},
    private val onAddToCartClick: (Product) -> Unit = {}
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    fun submitList(newItems: List<Product>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvCategory: TextView? = itemView.findViewById(R.id.tvCategory)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val btnAddToCart: MaterialButton? = itemView.findViewById(R.id.btnAddToCart)

        fun bind(product: Product) {
            val context = itemView.context
            val currencySymbol = context.getString(R.string.currency_symbol)

            tvTitle.text = product.title
            tvCategory?.apply {
                isVisible = product.category.isNotBlank()
                text = product.category
            }
            tvPrice.text = context.getString(R.string.cart_price_format, currencySymbol, product.price)
            ivThumbnail.load(product.thumbnail) {
                crossfade(true)
                placeholder(R.drawable.ic_product_placeholder)
                error(R.drawable.ic_product_placeholder)
            }

            itemView.setOnClickListener { onProductClick(product) }
            btnAddToCart?.setOnClickListener { onAddToCartClick(product) }
        }
    }
}
