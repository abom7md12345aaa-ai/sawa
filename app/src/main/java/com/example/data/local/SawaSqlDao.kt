package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE active = 1 ORDER BY featured DESC, updatedAtMillis DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query(
        "UPDATE products SET price = :retailPrice, wholesalePrice = :wholesalePrice, " +
            "stockQuantity = :stockQuantity, stockStatus = :inStock, updatedAtMillis = :updatedAtMillis " +
            "WHERE id = :productId"
    )
    suspend fun updateInventory(
        productId: String,
        retailPrice: Double,
        wholesalePrice: Double,
        stockQuantity: Long,
        inStock: Boolean,
        updatedAtMillis: Long
    )
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY updatedAtMillis DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun findByProductId(productId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity, updatedAtMillis = :updatedAtMillis WHERE id = :itemId")
    suspend fun updateQuantity(itemId: String, quantity: Long, updatedAtMillis: Long)

    @Query("DELETE FROM cart_items WHERE id = :itemId")
    suspend fun deleteById(itemId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist_items ORDER BY createdAtMillis DESC")
    fun observeWishlistItems(): Flow<List<WishlistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlistItem(item: WishlistItemEntity)

    @Query("DELETE FROM wishlist_items WHERE productId = :productId")
    suspend fun deleteByProductId(productId: String)

    @Query("DELETE FROM wishlist_items")
    suspend fun clearWishlist()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(orders: List<OrderEntity>)

    @Query("UPDATE orders SET status = :status, updatedAtMillis = :updatedAtMillis WHERE orderNumber = :orderNumber")
    suspend fun updateStatus(orderNumber: String, status: String, updatedAtMillis: Long)
}

@Dao
interface MaintenanceTicketDao {
    @Query("SELECT * FROM maintenance_tickets ORDER BY updatedAtMillis DESC")
    fun observeTickets(): Flow<List<MaintenanceTicketEntity>>

    @Query("SELECT COUNT(*) FROM maintenance_tickets")
    suspend fun countTickets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(ticket: MaintenanceTicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTickets(tickets: List<MaintenanceTicketEntity>)

    @Query(
        "UPDATE maintenance_tickets SET stage = :stage, technicianName = :technicianName, " +
            "technicianNotes = :technicianNotes, estimatedCost = :estimatedCost, " +
            "updatedAtMillis = :updatedAtMillis WHERE ticketNumber = :ticketNumber"
    )
    suspend fun updateTicket(
        ticketNumber: String,
        stage: String,
        technicianName: String,
        technicianNotes: String,
        estimatedCost: Double,
        updatedAtMillis: Long
    )
}

@Dao
interface QuoteRequestDao {
    @Query("SELECT * FROM quote_requests ORDER BY createdAtMillis DESC")
    fun observeQuotes(): Flow<List<QuoteRequestEntity>>

    @Query("SELECT COUNT(*) FROM quote_requests")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuote(quote: QuoteRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuotes(quotes: List<QuoteRequestEntity>)

    @Query(
        "UPDATE quote_requests SET status = :status, quotedAmount = :quotedAmount, " +
            "updatedAtMillis = :updatedAtMillis WHERE referenceCode = :referenceCode"
    )
    suspend fun respondToQuote(
        referenceCode: String,
        status: String,
        quotedAmount: Double,
        updatedAtMillis: Long
    )
}

@Dao
interface MerchantDao {
    @Query("SELECT * FROM merchant_applications ORDER BY updatedAtMillis DESC")
    fun observeMerchants(): Flow<List<MerchantApplicationEntity>>

    @Query("SELECT COUNT(*) FROM merchant_applications")
    suspend fun countMerchants(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMerchant(merchant: MerchantApplicationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMerchants(merchants: List<MerchantApplicationEntity>)

    @Query(
        "UPDATE merchant_applications SET approved = :approved, rejected = :rejected, " +
            "updatedAtMillis = :updatedAtMillis WHERE id = :id"
    )
    suspend fun updateMerchantDecision(id: String, approved: Boolean, rejected: Boolean, updatedAtMillis: Long)
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY searchedAtMillis DESC LIMIT :limit")
    fun observeRecentQueries(limit: Int = 12): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuery(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE normalizedQuery = :normalizedQuery")
    suspend fun deleteQuery(normalizedQuery: String)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()

    @Query(
        "DELETE FROM search_history WHERE normalizedQuery NOT IN " +
            "(SELECT normalizedQuery FROM search_history ORDER BY searchedAtMillis DESC LIMIT :maxItems)"
    )
    suspend fun pruneOldEntries(maxItems: Int = 15)
}
