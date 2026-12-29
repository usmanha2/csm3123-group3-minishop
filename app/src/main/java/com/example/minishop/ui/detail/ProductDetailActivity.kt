package com.example.minishop.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.minishop.R
import com.example.minishop.data.CartRepositoryImpl
import com.example.minishop.data.local.ShopDatabase
import com.example.minishop.model.Product
import com.example.minishop.ui.cart.CartActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var cartRepository: CartRepositoryImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_product_detail)

        cartRepository = CartRepositoryImpl(ShopDatabase.getInstance(applicationContext).cartDao())

        val product = Product(
            id = intent.getIntExtra(EXTRA_ID, 0),
            title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
            description = intent.getStringExtra(EXTRA_DESCRIPTION).orEmpty(),
            price = intent.getDoubleExtra(EXTRA_PRICE, 0.0),
            category = intent.getStringExtra(EXTRA_CATEGORY).orEmpty(),
            thumbnail = intent.getStringExtra(EXTRA_THUMBNAIL).orEmpty()
        )

        val detailRoot = findViewById<View>(R.id.detailRoot)
        val toolbarDetail = findViewById<MaterialToolbar>(R.id.toolbarDetail)
        val detailBottomContent = findViewById<View>(R.id.detailBottomContent)
        val btnDetailCartContainer = findViewById<View>(R.id.btnDetailCartContainer)
        val tvDetailCartBadge = findViewById<TextView>(R.id.tvDetailCartBadge)
        val ivDetailThumbnail = findViewById<ImageView>(R.id.ivDetailThumbnail)
        val tvDetailCategory = findViewById<TextView>(R.id.tvDetailCategory)
        val tvDetailTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvDetailPrice = findViewById<TextView>(R.id.tvDetailPrice)
        val tvDetailDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val btnDetailAddToCart = findViewById<MaterialButton>(R.id.btnDetailAddToCart)

        val toolbarInitialTop = toolbarDetail.paddingTop
        val bottomInitialPadding = detailBottomContent.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(detailRoot) { root, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.setPadding(systemBars.left, 0, systemBars.right, 0)
            toolbarDetail.setPadding(
                toolbarDetail.paddingLeft,
                toolbarInitialTop + systemBars.top,
                toolbarDetail.paddingRight,
                toolbarDetail.paddingBottom
            )
            detailBottomContent.setPadding(
                detailBottomContent.paddingLeft,
                detailBottomContent.paddingTop,
                detailBottomContent.paddingRight,
                bottomInitialPadding + systemBars.bottom
            )
            insets
        }

        toolbarDetail.setNavigationOnClickListener { finish() }
        btnDetailCartContainer.setOnClickListener {
            startActivity(CartActivity.newIntent(this))
        }

        val currencySymbol = getString(R.string.currency_symbol)
        tvDetailCategory.isVisible = product.category.isNotBlank()
        tvDetailCategory.text = product.category
        tvDetailTitle.text = product.title
        tvDetailPrice.text = getString(R.string.cart_price_format, currencySymbol, product.price)
        tvDetailDescription.text = product.description
        ivDetailThumbnail.load(product.thumbnail) {
            crossfade(true)
            placeholder(R.drawable.ic_product_placeholder)
            error(R.drawable.ic_product_placeholder)
        }

        btnDetailAddToCart.setOnClickListener {
            lifecycleScope.launch {
                cartRepository.addToCart(product)
                Snackbar.make(
                    detailRoot,
                    getString(R.string.cart_added_feedback, product.title),
                    Snackbar.LENGTH_SHORT
                )
                    .setAnchorView(R.id.cardDetailBottomBar)
                    .setAction(R.string.cart_action_view_cart) {
                        startActivity(CartActivity.newIntent(this@ProductDetailActivity))
                    }
                    .show()
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                cartRepository.observeBadgeCount().collect { count ->
                    tvDetailCartBadge.isVisible = count > 0
                    tvDetailCartBadge.text = if (count > 99) "99+" else count.toString()
                }
            }
        }
    }

    companion object {
        private const val EXTRA_ID = "extra_product_id"
        private const val EXTRA_TITLE = "extra_product_title"
        private const val EXTRA_DESCRIPTION = "extra_product_description"
        private const val EXTRA_PRICE = "extra_product_price"
        private const val EXTRA_CATEGORY = "extra_product_category"
        private const val EXTRA_THUMBNAIL = "extra_product_thumbnail"

        fun newIntent(context: Context, product: Product): Intent {
            return Intent(context, ProductDetailActivity::class.java).apply {
                putExtra(EXTRA_ID, product.id)
                putExtra(EXTRA_TITLE, product.title)
                putExtra(EXTRA_DESCRIPTION, product.description)
                putExtra(EXTRA_PRICE, product.price)
                putExtra(EXTRA_CATEGORY, product.category)
                putExtra(EXTRA_THUMBNAIL, product.thumbnail)
            }
        }
    }
}
