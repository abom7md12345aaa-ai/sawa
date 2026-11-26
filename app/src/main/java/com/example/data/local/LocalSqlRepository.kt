package com.example.data.local

import android.content.Context
import com.example.data.CartItem
import com.example.data.CatalogSeedData
import com.example.data.MaintenanceTicket
import com.example.data.MerchantApplication
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Product
import com.example.data.QuoteRequest
import com.example.data.QuoteStatus
import com.example.data.RepairStage
import com.example.data.WishlistItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Locale

data class SqlDatabaseStats(
    val databaseName: String = SawaSqlDatabase.DB_NAME,
    val productsCount: Int = 0,
    val cartCount: Int = 0,
    val wishlistCount: Int = 0,
    val ordersCount: Int = 0,
    val ticketsCount: Int = 0,
    val quotesCount: Int = 0,
    val merchantsCount: Int = 0
) {
    val totalRecords: Int
        get() = productsCount + cartCount + wishlistCount + ordersCount + ticketsCount + quotesCount + merchantsCount
}

/**
 * Repository Pattern abstraction over SAWA Space's Room SQLite database (`sawa_space.db`).
 * Provides reactive Flow streams and suspend CRUD operations off the main thread.
 */
class LocalSqlRepository(context: Context) {

    private val db = SawaSqlDatabase.getInstance(context)
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val wishlistDao = db.wishlistDao()
    private val orderDao = db.orderDao()
    private val ticketDao = db.maintenanceTicketDao()
    private val quoteDao = db.quoteRequestDao()
    private val merchantDao = db.merchantDao()
    private val searchHistoryDao = db.searchHistoryDao()

    val products: Flow<List<Product>> = productDao.observeAllProducts()
        .map { entities -> entities.map { it.toDomain() } }

    val cartItems: Flow<List<CartItem>> = cartDao.observeCartItems()
        .map { entities -> entities.map { it.toDomain() } }

    val wishlistItems: Flow<List<WishlistItem>> = wishlistDao.observeWishlistItems()
        .map { entities -> entities.map { it.toDomain() } }

    val orders: Flow<List<Order>> = orderDao.observeOrders()
        .map { entities -> entities.map { it.toDomain() } }

    val maintenanceTickets: Flow<List<MaintenanceTicket>> = ticketDao.observeTickets()
        .map { entities -> entities.map { it.toDomain() } }

    val quoteRequests: Flow<List<QuoteRequest>> = quoteDao.observeQuotes()
        .map { entities -> entities.map { it.toDomain() } }

    val merchantApplications: Flow<List<MerchantApplication>> = merchantDao.observeMerchants()
        .map { entities -> entities.map { it.toDomain() } }

    val searchHistory: Flow<List<SearchHistoryEntity>> = searchHistoryDao.observeRecentQueries(12)

    val databaseStats: Flow<SqlDatabaseStats> = combine(
        combine(products, cartItems, wishlistItems) { p, c, w -> Triple(p.size, c.size, w.size) },
        combine(orders, maintenanceTickets, quoteRequests, merchantApplications) { o, t, q, m ->
            listOf(o.size, t.size, q.size, m.size)
        }
    ) { (pCount, cCount, wCount), rest ->
        SqlDatabaseStats(
            databaseName = SawaSqlDatabase.DB_NAME,
            productsCount = pCount,
            cartCount = cCount,
            wishlistCount = wCount,
            ordersCount = rest[0],
            ticketsCount = rest[1],
            quotesCount = rest[2],
            merchantsCount = rest[3]
        )
    }

    suspend fun seedInitialDataIfEmpty() {
        val now = System.currentTimeMillis()
        if (productDao.countProducts() == 0) {
            productDao.upsertProducts(
                CatalogSeedData.defaultProducts.mapIndexed { idx, prod ->
                    prod.toSqlEntity(now - idx * 1000L)
                }
            )
        }
        if (orderDao.countOrders() == 0) {
            orderDao.upsertOrders(
                CatalogSeedData.sampleOrders.mapIndexed { idx, order ->
                    order.toSqlEntity(now - idx * 1000L)
                }
            )
        }
        if (ticketDao.countTickets() == 0) {
            ticketDao.upsertTickets(
                CatalogSeedData.sampleTickets.mapIndexed { idx, ticket ->
                    ticket.toSqlEntity(now - idx * 1000L)
                }
            )
        }
        if (quoteDao.countQuotes() == 0) {
            quoteDao.upsertQuotes(
                CatalogSeedData.sampleQuotes.mapIndexed { idx, quote ->
                    quote.toSqlEntity(now - idx * 1000L)
                }
            )
        }
        if (merchantDao.countMerchants() == 0) {
            merchantDao.upsertMerchants(
                CatalogSeedData.sampleMerchants.mapIndexed { idx, merchant ->
                    merchant.toSqlEntity(now - idx * 1000L)
                }
            )
        }
    }

    // --- Products ---
    suspend fun cacheProducts(products: List<Product>) {
        if (products.isEmpty()) return
        val now = System.currentTimeMillis()
        productDao.upsertProducts(products.map { it.toSqlEntity(now) })
    }

    suspend fun upsertProduct(product: Product) {
        productDao.upsertProduct(product.toSqlEntity())
    }

    suspend fun updateProductInventory(
        productId: String,
        retailPrice: Double,
        wholesalePrice: Double,
        stockQuantity: Long
    ) {
        productDao.updateInventory(
            productId = productId,
            retailPrice = retailPrice,
            wholesalePrice = wholesalePrice,
            stockQuantity = stockQuantity,
            inStock = stockQuantity > 0L,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    // --- Cart ---
    suspend fun addToCart(product: Product, quantity: Long) {
        val existing = cartDao.findByProductId(product.id)
        val now = System.currentTimeMillis()
        if (existing != null) {
            val nextQty = (existing.quantity + quantity).coerceIn(1L, 999L)
            cartDao.updateQuantity(existing.id, nextQty, now)
        } else {
            cartDao.upsertCartItem(
                CartItemEntity(
                    id = product.id,
                    userId = "guest",
                    productId = product.id,
                    productNameAr = product.nameAr,
                    productNameEn = product.nameEn,
                    brand = product.brand,
                    category = product.category,
                    imageKey = product.imageKey,
                    unitPrice = product.price,
                    wholesalePrice = product.wholesalePrice,
                    quantity = quantity.coerceIn(1L, 999L),
                    updatedAtMillis = now
                )
            )
        }
    }

    suspend fun updateCartQuantity(itemId: String, newQuantity: Long) {
        if (newQuantity <= 0L) {
            cartDao.deleteById(itemId)
        } else {
            cartDao.updateQuantity(itemId, newQuantity.coerceIn(1L, 999L), System.currentTimeMillis())
        }
    }

    suspend fun removeCartItem(itemId: String) {
        cartDao.deleteById(itemId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // --- Wishlist ---
    suspend fun toggleWishlist(product: Product, currentlyWishlisted: Boolean) {
        if (currentlyWishlisted) {
            wishlistDao.deleteByProductId(product.id)
        } else {
            wishlistDao.upsertWishlistItem(
                WishlistItemEntity(
                    id = product.id,
                    userId = "guest",
                    productId = product.id,
                    productNameAr = product.nameAr,
                    productNameEn = product.nameEn,
                    brand = product.brand,
                    category = product.category,
                    imageKey = product.imageKey,
                    unitPrice = product.price,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearWishlist() {
        wishlistDao.clearWishlist()
    }

    // --- Orders ---
    suspend fun saveOrder(order: Order) {
        orderDao.upsertOrder(order.toSqlEntity())
    }

    suspend fun updateOrderStatus(orderNumber: String, status: OrderStatus) {
        orderDao.updateStatus(orderNumber, status.raw, System.currentTimeMillis())
    }

    // --- Maintenance Tickets ---
    suspend fun saveTicket(ticket: MaintenanceTicket) {
        ticketDao.upsertTicket(ticket.toSqlEntity())
    }

    suspend fun updateTicket(
        ticketNumber: String,
        stage: RepairStage,
        technicianName: String,
        technicianNotes: String,
        estimatedCost: Double
    ) {
        ticketDao.updateTicket(
            ticketNumber = ticketNumber,
            stage = stage.raw,
            technicianName = technicianName,
            technicianNotes = technicianNotes,
            estimatedCost = estimatedCost,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    // --- Quote Requests ---
    suspend fun saveQuote(quote: QuoteRequest) {
        quoteDao.upsertQuote(quote.toSqlEntity())
    }

    suspend fun respondToQuote(referenceCode: String, status: QuoteStatus, quotedAmount: Double) {
        quoteDao.respondToQuote(referenceCode, status.raw, quotedAmount, System.currentTimeMillis())
    }

    // --- B2B Merchants ---
    suspend fun saveMerchant(merchant: MerchantApplication) {
        merchantDao.upsertMerchant(merchant.toSqlEntity())
    }

    suspend fun updateMerchantDecision(id: String, approved: Boolean, rejected: Boolean) {
        merchantDao.updateMerchantDecision(id, approved, rejected, System.currentTimeMillis())
    }

    // --- Search History ---
    suspend fun saveSearchQuery(rawQuery: String) {
        val trimmed = rawQuery.trim()
        if (trimmed.length < 2) return
        val normalized = trimmed.lowercase(Locale.ROOT)
        searchHistoryDao.upsertQuery(
            SearchHistoryEntity(
                normalizedQuery = normalized,
                query = trimmed,
                searchedAtMillis = System.currentTimeMillis()
            )
        )
        searchHistoryDao.pruneOldEntries(maxItems = 15)
    }

    suspend fun deleteSearchQuery(normalizedQuery: String) {
        searchHistoryDao.deleteQuery(normalizedQuery)
    }

    suspend fun clearSearchHistory() {
        searchHistoryDao.clearAll()
    }
}
