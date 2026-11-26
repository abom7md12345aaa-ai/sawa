package com.example.data

import android.graphics.Bitmap
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class SortOption(val labelAr: String, val labelEn: String) {
    FEATURED("المميزة", "Featured"),
    PRICE_LOW_HIGH("السعر: الأقل أولاً", "Price: Low to High"),
    PRICE_HIGH_LOW("السعر: الأعلى أولاً", "Price: High to Low"),
    TOP_RATED("الأعلى تقييماً", "Top Rated");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn
}

enum class OrderStatus(val raw: String, val labelAr: String, val labelEn: String) {
    CONFIRMED("CONFIRMED", "تم التأكيد", "Confirmed"),
    PROCESSING("PROCESSING", "قيد التجهيز", "Processing"),
    SHIPPED("SHIPPED", "تم الشحن", "Shipped"),
    DELIVERED("DELIVERED", "تم التسليم", "Delivered"),
    CANCELLED("CANCELLED", "ملغى", "Cancelled");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.raw == raw } ?: CONFIRMED
    }
}

enum class RepairStage(val raw: String, val stepIndex: Int, val labelAr: String, val labelEn: String) {
    RECEIVED("RECEIVED", 0, "تم الاستلام", "Received"),
    INSPECTING("INSPECTING", 1, "قيد الفحص", "Inspecting"),
    WAITING_PARTS("WAITING_PARTS", 2, "بانتظار القطع", "Waiting Parts"),
    REPAIRED("REPAIRED", 3, "تم الإصلاح", "Repaired"),
    READY("READY", 4, "جاهز للتسليم", "Ready");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn

    companion object {
        fun fromRaw(raw: String): RepairStage =
            entries.firstOrNull { it.raw == raw } ?: RECEIVED
    }
}

enum class QuoteStatus(val raw: String, val labelAr: String, val labelEn: String) {
    PENDING("PENDING", "قيد المراجعة", "Pending"),
    QUOTED("QUOTED", "تم التسعير", "Quoted"),
    APPROVED("APPROVED", "معتمد", "Approved"),
    REJECTED("REJECTED", "مرفوض", "Rejected");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn

    companion object {
        fun fromRaw(raw: String): QuoteStatus =
            entries.firstOrNull { it.raw == raw } ?: PENDING
    }
}

data class StoreDepartment(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val subcategoriesAr: List<String>,
    val subcategoriesEn: List<String>,
    val iconKey: String
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.AR) nameAr else nameEn
    fun subcategories(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.AR) subcategoriesAr else subcategoriesEn
}

/**
 * Firestore-ready bilingual Product model for SAWA Space (فضاء سوا).
 * Core properties: id, nameEn, nameAr, descriptionEn, descriptionAr, price,
 * stockStatus, category, and imageUrl — with additional SAWA catalog metadata defaults.
 */
@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameAr: String = "",
    val descriptionEn: String = "",
    val descriptionAr: String = "",
    val price: Double = 0.0,
    val stockStatus: Boolean = true,
    val category: String = "computers",
    val imageUrl: String = "",
    val createdBy: String = "",
    val sku: String = "",
    val brand: String = "",
    val subcategoryAr: String = "",
    val subcategoryEn: String = "",
    val originalPrice: Double = 0.0,
    val wholesalePrice: Double = 0.0,
    val stockQuantity: Long = 0L,
    val warrantyMonths: Long = 12L,
    val rating: Double = 0.0,
    val reviewCount: Long = 0L,
    val imageKey: String = "",
    val specsAr: Map<String, String> = emptyMap(),
    val specsEn: Map<String, String> = emptyMap(),
    val tags: List<String> = emptyList(),
    val offerActive: Boolean = false,
    val featured: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.AR) nameAr.ifBlank { nameEn } else nameEn.ifBlank { nameAr }

    fun displayDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.AR) descriptionAr.ifBlank { descriptionEn } else descriptionEn.ifBlank { descriptionAr }

    fun displaySubcategory(lang: AppLanguage): String =
        if (lang == AppLanguage.AR) subcategoryAr.ifBlank { subcategoryEn } else subcategoryEn.ifBlank { subcategoryAr }

    fun displaySpecs(lang: AppLanguage): Map<String, String> =
        if (lang == AppLanguage.AR) specsAr.ifEmpty { specsEn } else specsEn.ifEmpty { specsAr }

    fun effectivePrice(role: AppRole): Double =
        if (role == AppRole.MERCHANT && wholesalePrice > 0.0) wholesalePrice else price
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val defaultAddress: String? = null,
    val defaultCity: String? = null,
    val defaultPostalCode: String? = null,
    val defaultPhone: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productNameAr: String = "",
    val productNameEn: String = "",
    val brand: String = "",
    val category: String = "",
    val imageKey: String = "",
    val unitPrice: Double = 0.0,
    val wholesalePrice: Double = 0.0,
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.AR) productNameAr.ifBlank { productNameEn } else productNameEn.ifBlank { productNameAr }

    fun activeUnitPrice(role: AppRole): Double =
        if (role == AppRole.MERCHANT && wholesalePrice > 0.0) wholesalePrice else unitPrice
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productNameAr: String = "",
    val productNameEn: String = "",
    val brand: String = "",
    val category: String = "",
    val imageKey: String = "",
    val unitPrice: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.AR) productNameAr.ifBlank { productNameEn } else productNameEn.ifBlank { productNameAr }
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val trackingCode: String = "",
    val status: String = "CONFIRMED",
    val itemsSummary: List<String> = emptyList(),
    val itemCount: Long = 0L,
    val subtotal: Double = 0.0,
    val shippingCost: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val shippingName: String = "",
    val shippingAddress: String = "",
    val shippingCity: String = "",
    val shippingPostalCode: String = "",
    val shippingPhone: String = "",
    val paymentMethod: String = "",
    val b2bOrder: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MaintenanceTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ticketNumber: String = "",
    val customerName: String = "",
    val phone: String = "",
    val deviceType: String = "",
    val serialNumber: String = "",
    val issue: String = "",
    val stage: String = "RECEIVED",
    val technicianName: String = "",
    val technicianNotes: String = "",
    val estimatedCost: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuoteRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referenceCode: String = "",
    val companyName: String = "",
    val contactName: String = "",
    val phone: String = "",
    val serviceType: String = "",
    val details: String = "",
    val status: String = "PENDING",
    val quotedAmount: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MerchantApplication(
    val id: String,
    val businessName: String,
    val ownerName: String,
    val phone: String,
    val email: String,
    val commercialReg: String,
    val approved: Boolean = false,
    val rejected: Boolean = false
)

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val attachedImages: List<Bitmap> = emptyList(),
    val recommendedProductIds: List<String> = emptyList(),
    val streaming: Boolean = false,
    val error: Boolean = false
)
