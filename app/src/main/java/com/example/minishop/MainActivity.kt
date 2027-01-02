package com.example.minishop

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.minishop.catalog.CatalogViewModel
import com.example.minishop.catalog.ProductAdapter
import com.example.minishop.data.CartRepositoryImpl
import com.example.minishop.data.local.ShopDatabase
import com.example.minishop.ui.about.AboutActivity
import com.example.minishop.ui.cart.CartActivity
import com.example.minishop.ui.detail.ProductDetailActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val viewModel: CatalogViewModel by viewModels()
    private lateinit var cartRepository: CartRepositoryImpl

    private var renderedCategories: List<String> = emptyList()
    private var isUpdatingSearchText = false
    private var isUpdatingChips = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        cartRepository = CartRepositoryImpl(ShopDatabase.getInstance(applicationContext).cartDao())

        val mainRoot = findViewById<View>(R.id.mainRoot)
        val toolbarCatalog = findViewById<MaterialToolbar>(R.id.toolbarCatalog)
        val btnAboutContainer = findViewById<View>(R.id.btnAboutContainer)
        val btnCartContainer = findViewById<View>(R.id.btnCartContainer)
        val tvCartBadge = findViewById<TextView>(R.id.tvCartBadge)
        val etSearch = findViewById<TextInputEditText>(R.id.etSearch)
        val chipGroupCategories = findViewById<ChipGroup>(R.id.chipGroupCategories)
        val rvProducts = findViewById<RecyclerView>(R.id.rvProducts)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val tvEmptyCatalog = findViewById<TextView>(R.id.tvEmptyCatalog)
        val tvError = findViewById<TextView>(R.id.tvError)

        val toolbarInitialTop = toolbarCatalog.paddingTop
        val rvInitialBottom = rvProducts.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(mainRoot) { root, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.setPadding(systemBars.left, 0, systemBars.right, 0)
            toolbarCatalog.setPadding(
                toolbarCatalog.paddingLeft,
                toolbarInitialTop + systemBars.top,
                toolbarCatalog.paddingRight,
                toolbarCatalog.paddingBottom
            )
            rvProducts.setPadding(
                rvProducts.paddingLeft,
                rvProducts.paddingTop,
                rvProducts.paddingRight,
                rvInitialBottom + systemBars.bottom
            )
            insets
        }

        btnAboutContainer.setOnClickListener {
            startActivity(AboutActivity.newIntent(this))
        }

        btnCartContainer.setOnClickListener {
            startActivity(CartActivity.newIntent(this))
        }

        etSearch.doAfterTextChanged { editable ->
            if (isUpdatingSearchText) return@doAfterTextChanged
            viewModel.search(editable?.toString().orEmpty(), debounceMs = 350L)
        }

        etSearch.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search(v.text?.toString().orEmpty(), debounceMs = 0L)
                hideKeyboard(v)
                true
            } else {
                false
            }
        }

        populateCategoryChips(
            chipGroup = chipGroupCategories,
            categories = emptyList(),
            selectedCategory = null,
            etSearch = etSearch
        )

        val adapter = ProductAdapter(
            onProductClick = { product ->
                startActivity(ProductDetailActivity.newIntent(this, product))
            },
            onAddToCartClick = { product ->
                lifecycleScope.launch {
                    cartRepository.addToCart(product)
                    Snackbar.make(
                        mainRoot,
                        getString(R.string.cart_added_feedback, product.title),
                        Snackbar.LENGTH_SHORT
                    )
                        .setAction(R.string.cart_action_view_cart) {
                            startActivity(CartActivity.newIntent(this@MainActivity))
                        }
                        .show()
                }
            }
        )
        rvProducts.layoutManager = LinearLayoutManager(this)
        rvProducts.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        progressBar.isVisible = state.isLoading
                        tvError.isVisible = state.errorMessage != null
                        tvError.text = state.errorMessage ?: ""
                        tvEmptyCatalog.isVisible = !state.isLoading &&
                            state.errorMessage == null &&
                            state.products.isEmpty()

                        adapter.submitList(state.products)

                        if (state.categories != renderedCategories) {
                            renderedCategories = state.categories
                            populateCategoryChips(
                                chipGroup = chipGroupCategories,
                                categories = state.categories,
                                selectedCategory = state.selectedCategory,
                                etSearch = etSearch
                            )
                        } else {
                            syncSelectedCategoryChip(chipGroupCategories, state.selectedCategory)
                        }
                    }
                }
                launch {
                    cartRepository.observeBadgeCount().collect { count ->
                        tvCartBadge.isVisible = count > 0
                        tvCartBadge.text = if (count > 99) "99+" else count.toString()
                    }
                }
            }
        }
    }

    private fun populateCategoryChips(
        chipGroup: ChipGroup,
        categories: List<String>,
        selectedCategory: String?,
        etSearch: TextInputEditText
    ) {
        isUpdatingChips = true
        chipGroup.removeAllViews()

        val allChip = createCategoryChip(
            label = getString(R.string.category_all),
            slug = null,
            checked = selectedCategory == null
        )
        chipGroup.addView(allChip)

        categories.forEach { slug ->
            val chip = createCategoryChip(
                label = formatCategoryLabel(slug),
                slug = slug,
                checked = slug == selectedCategory
            )
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (isUpdatingChips) return@setOnCheckedStateChangeListener
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val selectedChip = group.findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            val categorySlug = selectedChip.tag as? String

            if (!etSearch.text.isNullOrEmpty()) {
                isUpdatingSearchText = true
                etSearch.setText("")
                isUpdatingSearchText = false
            }
            hideKeyboard(etSearch)
            viewModel.selectCategory(categorySlug)
        }
        isUpdatingChips = false
    }

    private fun createCategoryChip(label: String, slug: String?, checked: Boolean): Chip {
        return Chip(this).apply {
            id = View.generateViewId()
            text = label
            tag = slug
            isCheckable = true
            isChecked = checked
            isCheckedIconVisible = false
        }
    }

    private fun syncSelectedCategoryChip(chipGroup: ChipGroup, selectedCategory: String?) {
        isUpdatingChips = true
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as? Chip ?: continue
            val chipSlug = chip.tag as? String
            if (chipSlug == selectedCategory && !chip.isChecked) {
                chip.isChecked = true
                break
            }
        }
        isUpdatingChips = false
    }

    private fun formatCategoryLabel(slug: String): String {
        return slug.split("-")
            .joinToString(" ") { word ->
                word.replaceFirstChar { ch ->
                    if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
                }
            }
    }

    private fun hideKeyboard(view: View) {
        val imm = getSystemService(InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
