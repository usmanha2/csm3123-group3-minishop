package com.example.minishop.ui.cart

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.minishop.R
import com.example.minishop.data.CartRepositoryImpl
import com.example.minishop.data.local.ShopDatabase
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class CartActivity : AppCompatActivity() {

    private val viewModel: CartViewModel by viewModels {
        val dao = ShopDatabase.getInstance(applicationContext).cartDao()
        CartViewModel.Factory(CartRepositoryImpl(dao))
    }

    private lateinit var cartRoot: View
    private lateinit var toolbarCart: MaterialToolbar
    private lateinit var rvCartItems: RecyclerView
    private lateinit var layoutEmptyCart: LinearLayout
    private lateinit var btnContinueShopping: MaterialButton
    private lateinit var orderSummaryContent: View
    private lateinit var tvTotalItemsCount: TextView
    private lateinit var tvSubtotalAmount: TextView
    private lateinit var tvGrandTotalAmount: TextView
    private lateinit var btnCheckout: MaterialButton

    private lateinit var cartAdapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart)

        bindViews()
        applyEdgeToEdgeInsets()
        setupToolbar()
        setupRecyclerView()
        setupActions()
        observeCartState()
    }

    private fun bindViews() {
        cartRoot = findViewById(R.id.cartRoot)
        toolbarCart = findViewById(R.id.toolbarCart)
        rvCartItems = findViewById(R.id.rvCartItems)
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart)
        btnContinueShopping = findViewById(R.id.btnContinueShopping)
        orderSummaryContent = findViewById(R.id.orderSummaryContent)
        tvTotalItemsCount = findViewById(R.id.tvTotalItemsCount)
        tvSubtotalAmount = findViewById(R.id.tvSubtotalAmount)
        tvGrandTotalAmount = findViewById(R.id.tvGrandTotalAmount)
        btnCheckout = findViewById(R.id.btnCheckout)
    }

    private fun applyEdgeToEdgeInsets() {
        val toolbarInitialTop = toolbarCart.paddingTop
        val summaryInitialBottom = orderSummaryContent.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(cartRoot) { root, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.setPadding(systemBars.left, 0, systemBars.right, 0)
            toolbarCart.setPadding(
                toolbarCart.paddingLeft,
                toolbarInitialTop + systemBars.top,
                toolbarCart.paddingRight,
                toolbarCart.paddingBottom
            )
            orderSummaryContent.setPadding(
                orderSummaryContent.paddingLeft,
                orderSummaryContent.paddingTop,
                orderSummaryContent.paddingRight,
                summaryInitialBottom + systemBars.bottom
            )
            insets
        }
    }

    private fun setupToolbar() {
        toolbarCart.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onIncreaseClick = { item -> viewModel.increaseQuantity(item) },
            onDecreaseClick = { item ->
                viewModel.decreaseQuantity(item)
                if (item.quantity <= 1) {
                    Snackbar.make(
                        cartRoot,
                        getString(R.string.cart_item_removed, item.title),
                        Snackbar.LENGTH_SHORT
                    )
                        .setAnchorView(R.id.layoutOrderSummary)
                        .show()
                }
            },
            onRemoveClick = { item ->
                viewModel.removeItem(item.productId)
                Snackbar.make(
                    cartRoot,
                    getString(R.string.cart_item_removed, item.title),
                    Snackbar.LENGTH_SHORT
                )
                    .setAnchorView(R.id.layoutOrderSummary)
                    .show()
            }
        )
        rvCartItems.layoutManager = LinearLayoutManager(this)
        rvCartItems.adapter = cartAdapter
    }

    private fun setupActions() {
        btnContinueShopping.setOnClickListener {
            finish()
        }

        btnCheckout.setOnClickListener {
            showCheckoutConfirmationDialog()
        }
    }

    private fun observeCartState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.cartItems.collect { items ->
                        cartAdapter.submitList(items)
                        val isEmpty = items.isEmpty()
                        rvCartItems.isVisible = !isEmpty
                        layoutEmptyCart.isVisible = isEmpty
                        btnCheckout.isEnabled = !isEmpty
                    }
                }
                launch {
                    viewModel.totalItemsCount.collect { count ->
                        tvTotalItemsCount.text = formatItemCount(count)
                    }
                }
                launch {
                    viewModel.subtotal.collect { subtotal ->
                        val formatted = formatPrice(subtotal)
                        tvSubtotalAmount.text = formatted
                        tvGrandTotalAmount.text = formatted
                    }
                }
            }
        }
    }

    private fun showCheckoutConfirmationDialog() {
        val totalCount = viewModel.totalItemsCount.value
        val grandTotal = viewModel.subtotal.value
        if (totalCount <= 0) return

        val formattedItems = formatItemCount(totalCount)
        val formattedTotal = formatPrice(grandTotal)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.cart_checkout_dialog_title)
            .setMessage(getString(R.string.cart_checkout_dialog_message, formattedItems, formattedTotal))
            .setNegativeButton(R.string.cart_checkout_cancel, null)
            .setPositiveButton(R.string.cart_checkout_confirm) { _, _ ->
                viewModel.clearCart()
                Snackbar.make(cartRoot, R.string.cart_order_placed, Snackbar.LENGTH_LONG)
                    .setAnchorView(R.id.layoutOrderSummary)
                    .show()
            }
            .show()
    }

    private fun formatItemCount(count: Int): String {
        return if (count == 1) {
            getString(R.string.cart_item_count_single)
        } else {
            getString(R.string.cart_items_count, count)
        }
    }

    private fun formatPrice(amount: Double): String {
        val currencySymbol = getString(R.string.currency_symbol)
        return getString(R.string.cart_price_format, currencySymbol, amount)
    }

    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, CartActivity::class.java)
        }
    }
}
