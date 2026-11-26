package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.CartItem
import com.example.data.MaintenanceTicket
import com.example.data.MerchantApplication
import com.example.data.Order
import com.example.data.Product
import com.example.data.QuoteRequest
import com.example.data.WishlistItem
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

class SqlTypeConverters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        val array = JSONArray()
        value.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { index -> array.optString(index, "") }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>): String {
        val obj = JSONObject()
        value.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    @TypeConverter
    fun toStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = linkedMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optString(key, "")
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val price: Double,
    val stockStatus: Boolean,
    val category: String,
    val imageUrl: String,
    val createdBy: String,
    val sku: String,
    val brand: String,
    val subcategoryAr: String,
    val subcategoryEn: String,
    val originalPrice: Double,
    val wholesalePrice: Double,
    val stockQuantity: Long,
    val warrantyMonths: Long,
    val rating: Double,
    val reviewCount: Long,
    val imageKey: String,
    val specsAr: Map<String, String>,
    val specsEn: Map<String, String>,
    val tags: List<String>,
    val offerActive: Boolean,
    val featured: Boolean,
    val active: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val productNameAr: String,
    val productNameEn: String,
    val brand: String,
    val category: String,
    val imageKey: String,
    val unitPrice: Double,
    val wholesalePrice: Double,
    val quantity: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val productNameAr: String,
    val productNameEn: String,
    val brand: String,
    val category: String,
    val imageKey: String,
    val unitPrice: Double,
    val createdAtMillis: Long
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderNumber: String,
    val id: String,
    val userId: String,
    val trackingCode: String,
    val status: String,
    val itemsSummary: List<String>,
    val itemCount: Long,
    val subtotal: Double,
    val shippingCost: Double,
    val taxAmount: Double,
    val totalAmount: Double,
    val shippingName: String,
    val shippingAddress: String,
    val shippingCity: String,
    val shippingPostalCode: String,
    val shippingPhone: String,
    val paymentMethod: String,
    val b2bOrder: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "maintenance_tickets")
data class MaintenanceTicketEntity(
    @PrimaryKey val ticketNumber: String,
    val id: String,
    val userId: String,
    val customerName: String,
    val phone: String,
    val deviceType: String,
    val serialNumber: String,
    val issue: String,
    val stage: String,
    val technicianName: String,
    val technicianNotes: String,
    val estimatedCost: Double,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "quote_requests")
data class QuoteRequestEntity(
    @PrimaryKey val referenceCode: String,
    val id: String,
    val userId: String,
    val companyName: String,
    val contactName: String,
    val phone: String,
    val serviceType: String,
    val details: String,
    val status: String,
    val quotedAmount: Double,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "merchant_applications")
data class MerchantApplicationEntity(
    @PrimaryKey val id: String,
    val businessName: String,
    val ownerName: String,
    val phone: String,
    val email: String,
    val commercialReg: String,
    val approved: Boolean,
    val rejected: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val normalizedQuery: String,
    val query: String,
    val searchedAtMillis: Long
)

// --- Domain <-> SQLite Entity Mappers ---

fun Product.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): ProductEntity = ProductEntity(
    id = id,
    nameEn = nameEn,
    nameAr = nameAr,
    descriptionEn = descriptionEn,
    descriptionAr = descriptionAr,
    price = price,
    stockStatus = stockStatus,
    category = category,
    imageUrl = imageUrl,
    createdBy = createdBy,
    sku = sku,
    brand = brand,
    subcategoryAr = subcategoryAr,
    subcategoryEn = subcategoryEn,
    originalPrice = originalPrice,
    wholesalePrice = wholesalePrice,
    stockQuantity = stockQuantity,
    warrantyMonths = warrantyMonths,
    rating = rating,
    reviewCount = reviewCount,
    imageKey = imageKey,
    specsAr = specsAr,
    specsEn = specsEn,
    tags = tags,
    offerActive = offerActive,
    featured = featured,
    active = active,
    createdAtMillis = createdAt?.toDate()?.time ?: nowMillis,
    updatedAtMillis = updatedAt?.toDate()?.time ?: nowMillis
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    nameEn = nameEn,
    nameAr = nameAr,
    descriptionEn = descriptionEn,
    descriptionAr = descriptionAr,
    price = price,
    stockStatus = stockStatus,
    category = category,
    imageUrl = imageUrl,
    createdBy = createdBy,
    sku = sku,
    brand = brand,
    subcategoryAr = subcategoryAr,
    subcategoryEn = subcategoryEn,
    originalPrice = originalPrice,
    wholesalePrice = wholesalePrice,
    stockQuantity = stockQuantity,
    warrantyMonths = warrantyMonths,
    rating = rating,
    reviewCount = reviewCount,
    imageKey = imageKey,
    specsAr = specsAr,
    specsEn = specsEn,
    tags = tags,
    offerActive = offerActive,
    featured = featured,
    active = active,
    createdAt = Timestamp(Date(createdAtMillis)),
    updatedAt = Timestamp(Date(updatedAtMillis))
)

fun CartItem.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): CartItemEntity = CartItemEntity(
    id = id.ifBlank { productId },
    userId = userId.ifBlank { "guest" },
    productId = productId,
    productNameAr = productNameAr,
    productNameEn = productNameEn,
    brand = brand,
    category = category,
    imageKey = imageKey,
    unitPrice = unitPrice,
    wholesalePrice = wholesalePrice,
    quantity = quantity,
    updatedAtMillis = updatedAt?.toDate()?.time ?: nowMillis
)

fun CartItemEntity.toDomain(): CartItem = CartItem(
    id = id,
    userId = userId,
    productId = productId,
    productNameAr = productNameAr,
    productNameEn = productNameEn,
    brand = brand,
    category = category,
    imageKey = imageKey,
    unitPrice = unitPrice,
    wholesalePrice = wholesalePrice,
    quantity = quantity,
    createdAt = Timestamp(Date(updatedAtMillis)),
    updatedAt = Timestamp(Date(updatedAtMillis))
)

fun WishlistItem.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): WishlistItemEntity = WishlistItemEntity(
    id = id.ifBlank { productId },
    userId = userId.ifBlank { "guest" },
    productId = productId,
    productNameAr = productNameAr,
    productNameEn = productNameEn,
    brand = brand,
    category = category,
    imageKey = imageKey,
    unitPrice = unitPrice,
    createdAtMillis = createdAt?.toDate()?.time ?: nowMillis
)

fun WishlistItemEntity.toDomain(): WishlistItem = WishlistItem(
    id = id,
    userId = userId,
    productId = productId,
    productNameAr = productNameAr,
    productNameEn = productNameEn,
    brand = brand,
    category = category,
    imageKey = imageKey,
    unitPrice = unitPrice,
    createdAt = Timestamp(Date(createdAtMillis))
)

fun Order.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): OrderEntity = OrderEntity(
    orderNumber = orderNumber,
    id = id.ifBlank { orderNumber },
    userId = userId.ifBlank { "guest" },
    trackingCode = trackingCode,
    status = status,
    itemsSummary = itemsSummary,
    itemCount = itemCount,
    subtotal = subtotal,
    shippingCost = shippingCost,
    taxAmount = taxAmount,
    totalAmount = totalAmount,
    shippingName = shippingName,
    shippingAddress = shippingAddress,
    shippingCity = shippingCity,
    shippingPostalCode = shippingPostalCode,
    shippingPhone = shippingPhone,
    paymentMethod = paymentMethod,
    b2bOrder = b2bOrder,
    createdAtMillis = createdAt?.toDate()?.time ?: nowMillis,
    updatedAtMillis = updatedAt?.toDate()?.time ?: nowMillis
)

fun OrderEntity.toDomain(): Order = Order(
    id = id,
    userId = userId,
    orderNumber = orderNumber,
    trackingCode = trackingCode,
    status = status,
    itemsSummary = itemsSummary,
    itemCount = itemCount,
    subtotal = subtotal,
    shippingCost = shippingCost,
    taxAmount = taxAmount,
    totalAmount = totalAmount,
    shippingName = shippingName,
    shippingAddress = shippingAddress,
    shippingCity = shippingCity,
    shippingPostalCode = shippingPostalCode,
    shippingPhone = shippingPhone,
    paymentMethod = paymentMethod,
    b2bOrder = b2bOrder,
    createdAt = Timestamp(Date(createdAtMillis)),
    updatedAt = Timestamp(Date(updatedAtMillis))
)

fun MaintenanceTicket.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): MaintenanceTicketEntity =
    MaintenanceTicketEntity(
        ticketNumber = ticketNumber,
        id = id.ifBlank { ticketNumber },
        userId = userId.ifBlank { "guest" },
        customerName = customerName,
        phone = phone,
        deviceType = deviceType,
        serialNumber = serialNumber,
        issue = issue,
        stage = stage,
        technicianName = technicianName,
        technicianNotes = technicianNotes,
        estimatedCost = estimatedCost,
        createdAtMillis = createdAt?.toDate()?.time ?: nowMillis,
        updatedAtMillis = updatedAt?.toDate()?.time ?: nowMillis
    )

fun MaintenanceTicketEntity.toDomain(): MaintenanceTicket = MaintenanceTicket(
    id = id,
    userId = userId,
    ticketNumber = ticketNumber,
    customerName = customerName,
    phone = phone,
    deviceType = deviceType,
    serialNumber = serialNumber,
    issue = issue,
    stage = stage,
    technicianName = technicianName,
    technicianNotes = technicianNotes,
    estimatedCost = estimatedCost,
    createdAt = Timestamp(Date(createdAtMillis)),
    updatedAt = Timestamp(Date(updatedAtMillis))
)

fun QuoteRequest.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): QuoteRequestEntity = QuoteRequestEntity(
    referenceCode = referenceCode,
    id = id.ifBlank { referenceCode },
    userId = userId.ifBlank { "guest" },
    companyName = companyName,
    contactName = contactName,
    phone = phone,
    serviceType = serviceType,
    details = details,
    status = status,
    quotedAmount = quotedAmount,
    createdAtMillis = createdAt?.toDate()?.time ?: nowMillis,
    updatedAtMillis = updatedAt?.toDate()?.time ?: nowMillis
)

fun QuoteRequestEntity.toDomain(): QuoteRequest = QuoteRequest(
    id = id,
    userId = userId,
    referenceCode = referenceCode,
    companyName = companyName,
    contactName = contactName,
    phone = phone,
    serviceType = serviceType,
    details = details,
    status = status,
    quotedAmount = quotedAmount,
    createdAt = Timestamp(Date(createdAtMillis)),
    updatedAt = Timestamp(Date(updatedAtMillis))
)

fun MerchantApplication.toSqlEntity(nowMillis: Long = System.currentTimeMillis()): MerchantApplicationEntity =
    MerchantApplicationEntity(
        id = id,
        businessName = businessName,
        ownerName = ownerName,
        phone = phone,
        email = email,
        commercialReg = commercialReg,
        approved = approved,
        rejected = rejected,
        updatedAtMillis = nowMillis
    )

fun MerchantApplicationEntity.toDomain(): MerchantApplication = MerchantApplication(
    id = id,
    businessName = businessName,
    ownerName = ownerName,
    phone = phone,
    email = email,
    commercialReg = commercialReg,
    approved = approved,
    rejected = rejected
)
