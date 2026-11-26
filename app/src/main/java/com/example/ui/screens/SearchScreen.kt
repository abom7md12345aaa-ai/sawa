package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.CatalogSeedData
import com.example.data.LocalAppLanguage
import com.example.data.Product
import com.example.data.SortOption
import com.example.data.local.SearchHistoryEntity
import com.example.data.t
import com.example.ui.components.ProductGridCard
import com.example.ui.components.departmentIcon
import com.example.viewmodel.SearchFilterState

@Composable
fun SearchScreen(
    allProducts: List<Product>,
    filteredProducts: List<Product>,
    filter: SearchFilterState,
    searchHistory: List<SearchHistoryEntity>,
    role: AppRole,
    wishlistIds: Set<String>,
    compareIds: List<String>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onSelectRecentSearch: (String) -> Unit,
    onDeleteSearchHistoryItem: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onCategorySelect: (String, String) -> Unit,
    onOffersToggle: (Boolean) -> Unit,
    onInStockToggle: (Boolean) -> Unit,
    onBrandSelect: (String) -> Unit,
    onPriceRangeChange: (Float, Float) -> Unit,
    onSortSelect: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onToggleCompare: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var showAdvancedFilters by remember { mutableStateOf(false) }

    val selectedDept = CatalogSeedData.departments.firstOrNull { it.id == filter.categoryId }
    val brands = remember(allProducts) {
        listOf("all") + allProducts.map { it.brand }.distinct().sorted()
    }
    val autocompleteMatches = remember(filter.query, allProducts) {
        val q = filter.query.trim()
        if (q.length < 2) emptyList()
        else allProducts.filter {
            it.nameAr.contains(q, ignoreCase = true) ||
                it.nameEn.contains(q, ignoreCase = true) ||
                it.brand.contains(q, ignoreCase = true)
        }.take(4)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 720.dp) 3 else 2

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("store_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search Bar + Autocomplete
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = filter.query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("store_search_input"),
                        placeholder = {
                            Text(t("ابحث بالاسم، الماركة، أو رمز SKU...", "Search by name, brand, or SKU..."))
                        },
                        leadingIcon = {
                            IconButton(
                                onClick = {
                                    if (filter.query.isNotBlank()) {
                                        onSubmitSearch(filter.query)
                                        keyboardController?.hide()
                                    }
                                },
                                modifier = Modifier.testTag("store_search_submit_btn")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = t("بحث", "Search"))
                            }
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (filter.query.isNotEmpty()) {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(Icons.Filled.Close, contentDescription = t("مسح", "Clear"))
                                    }
                                }
                                IconButton(
                                    onClick = { showAdvancedFilters = !showAdvancedFilters },
                                    modifier = Modifier.testTag("toggle_filters_btn")
                                ) {
                                    Icon(
                                        Icons.Filled.FilterList,
                                        contentDescription = t("فلاتر متقدمة", "Advanced filters"),
                                        tint = if (showAdvancedFilters) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                onSubmitSearch(filter.query)
                                keyboardController?.hide()
                            }
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (autocompleteMatches.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column {
                                autocompleteMatches.forEach { prod ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (filter.query.isNotBlank()) {
                                                    onSubmitSearch(filter.query)
                                                }
                                                keyboardController?.hide()
                                                onProductClick(prod.id)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = prod.displayName(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "$${prod.effectivePrice(role).toInt()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Recent Search History (Room SQLite)
                    if (searchHistory.isNotEmpty()) {
                        val visibleHistory = remember(searchHistory, filter.query) {
                            val q = filter.query.trim()
                            if (q.isBlank()) searchHistory
                            else searchHistory.filter { it.query.contains(q, ignoreCase = true) }
                                .ifEmpty { searchHistory }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recent_searches_section"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = t("عمليات البحث الأخيرة", "Recent Searches"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = onClearSearchHistory,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("clear_search_history_btn")
                                ) {
                                    Text(
                                        text = t("مسح السجل", "Clear All"),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(visibleHistory, key = { it.normalizedQuery }) { entry ->
                                    InputChip(
                                        selected = filter.query.trim().equals(entry.query, ignoreCase = true),
                                        onClick = {
                                            onSelectRecentSearch(entry.query)
                                            keyboardController?.hide()
                                        },
                                        label = {
                                            Text(
                                                text = entry.query,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.History,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = t("حذف من السجل", "Remove from history"),
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { onDeleteSearchHistoryItem(entry.normalizedQuery) }
                                                    .testTag("delete_history_${entry.normalizedQuery}")
                                            )
                                        },
                                        modifier = Modifier.testTag("recent_search_chip_${entry.normalizedQuery}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Multi-Level Mega-Menu (Departments -> Subcategories)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filter.categoryId == "all" && !filter.offersOnly,
                                onClick = { onCategorySelect("all", "") },
                                label = { Text(t("كل الأقسام", "All Depts")) },
                                modifier = Modifier.testTag("mega_dept_all")
                            )
                        }
                        item {
                            FilterChip(
                                selected = filter.offersOnly,
                                onClick = { onOffersToggle(!filter.offersOnly) },
                                label = { Text(t("العروض", "Offers")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag("mega_dept_offers")
                            )
                        }
                        items(CatalogSeedData.departments, key = { it.id }) { dept ->
                            FilterChip(
                                selected = filter.categoryId == dept.id,
                                onClick = { onCategorySelect(dept.id, "") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = departmentIcon(dept.iconKey),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(dept.name(lang)) },
                                modifier = Modifier.testTag("mega_dept_${dept.id}")
                            )
                        }
                    }

                    // Level 2 Subcategories for selected department
                    if (selectedDept != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = filter.subcategory.isBlank(),
                                        onClick = { onCategorySelect(selectedDept.id, "") },
                                        label = { Text(t("الكل في القسم", "All in Dept")) }
                                    )
                                }
                                items(selectedDept.subcategories(lang)) { sub ->
                                    FilterChip(
                                        selected = filter.subcategory.equals(sub, ignoreCase = true),
                                        onClick = { onCategorySelect(selectedDept.id, sub) },
                                        label = { Text(sub) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Expandable Multi-Facet Filter Panel
            item {
                AnimatedVisibility(visible = showAdvancedFilters) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t("تصفية وترتيب المنتجات", "Filter & Sort Products"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = onResetFilters) {
                                    Text(t("إعادة تعيين", "Reset"))
                                }
                            }

                            // Availability + Sort
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = filter.inStockOnly,
                                        onClick = { onInStockToggle(!filter.inStockOnly) },
                                        label = { Text(t("المتوفر فقط", "In Stock Only")) }
                                    )
                                }
                                items(SortOption.entries) { opt ->
                                    FilterChip(
                                        selected = filter.sortOption == opt,
                                        onClick = { onSortSelect(opt) },
                                        label = { Text(opt.label(lang)) }
                                    )
                                }
                            }

                            // Brand chips
                            Text(
                                text = t("العلامة التجارية", "Brand"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(brands) { brand ->
                                    FilterChip(
                                        selected = filter.brand == brand,
                                        onClick = { onBrandSelect(brand) },
                                        label = {
                                            Text(if (brand == "all") t("كل الماركات", "All Brands") else brand)
                                        }
                                    )
                                }
                            }

                            // Price range slider
                            Text(
                                text = t(
                                    "نطاق السعر: $${filter.minPrice.toInt()} - $${filter.maxPrice.toInt()}",
                                    "Price Range: $${filter.minPrice.toInt()} – $${filter.maxPrice.toInt()}"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            RangeSlider(
                                value = filter.minPrice..filter.maxPrice,
                                onValueChange = { range ->
                                    onPriceRangeChange(range.start, range.endInclusive)
                                },
                                valueRange = 0f..2000f
                            )
                        }
                    }
                }
            }

            // Results count header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t(
                            "النتائج: ${filteredProducts.size} منتج",
                            "Showing ${filteredProducts.size} products"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (role == AppRole.MERCHANT) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = t("تسعيرة الجملة B2B", "B2B Wholesale Active"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = t("لا توجد منتجات مطابقة للبحث", "No matching products found"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = onResetFilters) {
                                Text(t("مسح جميع الفلاتر", "Clear all filters"))
                            }
                        }
                    }
                }
            } else {
                items(filteredProducts.chunked(columns)) { rowProducts ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowProducts.forEach { product ->
                            ProductGridCard(
                                product = product,
                                role = role,
                                isWishlisted = product.id in wishlistIds,
                                isCompared = product.id in compareIds,
                                onClick = {
                                    if (filter.query.isNotBlank()) {
                                        onSubmitSearch(filter.query)
                                    }
                                    onProductClick(product.id)
                                },
                                onToggleWishlist = { onToggleWishlist(product) },
                                onToggleCompare = { onToggleCompare(product.id) },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowProducts.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
