package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Repository responsible for fetching, observing, and adding [Product] documents
 * in Firebase Firestore using the configured named database (`R.string.firestore_database_id`).
 */
class ProductRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        ShopPulseRepository.createConfiguredFirestore(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val COLLECTION_PRODUCTS = "products"
        private val VALID_CATEGORIES = setOf(
            "computers", "mobiles", "printers", "pos",
            "monitors", "solar", "cctv", "networking"
        )
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore products.")
    }

    /**
     * Real-time stream of active [Product] documents from Firestore.
     */
    fun observeProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_PRODUCTS)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Product::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, COLLECTION_PRODUCTS)
                    }
                    throw error
                }
        )
    }

    /**
     * Fetches all active [Product] documents once from Firestore.
     */
    suspend fun fetchProducts(): Result<List<Product>> {
        return try {
            requireUserId()
            val snapshot = db.collection(COLLECTION_PRODUCTS)
                .whereEqualTo("active", true)
                .get()
                .await()
            val products = snapshot.toObjects(
                Product::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(products)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, COLLECTION_PRODUCTS)
            Result.failure(e)
        }
    }

    /**
     * Fetches active [Product] documents filtered by a specific SAWA Space [category].
     */
    suspend fun fetchProductsByCategory(category: String): Result<List<Product>> {
        val safeCategory = category.trim().lowercase()
        val path = "$COLLECTION_PRODUCTS?category=$safeCategory"
        return try {
            requireUserId()
            require(safeCategory in VALID_CATEGORIES) { "Unsupported category: $safeCategory" }
            val snapshot = db.collection(COLLECTION_PRODUCTS)
                .whereEqualTo("active", true)
                .whereEqualTo("category", safeCategory)
                .get()
                .await()
            val products = snapshot.toObjects(
                Product::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(products)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    /**
     * Adds a new [Product] document to Firestore with full schema parity and server timestamps.
     * Returns the persisted [Product] with its assigned Firestore document ID.
     */
    suspend fun addProduct(product: Product): Result<Product> {
        var path = COLLECTION_PRODUCTS
        return try {
            val uid = requireUserId()
            val docRef = if (product.id.isNotBlank() && product.id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                db.collection(COLLECTION_PRODUCTS).document(product.id.take(120))
            } else {
                db.collection(COLLECTION_PRODUCTS).document()
            }
            path = docRef.path

            val safeCategory = product.category.trim().lowercase().takeIf { it in VALID_CATEGORIES } ?: "computers"
            val safePrice = product.price.coerceIn(1.0, 100000.0)
            val safeOriginal = product.originalPrice.takeIf { it >= safePrice }?.coerceAtMost(100000.0) ?: safePrice
            val safeWholesale = product.wholesalePrice.takeIf { it > 0.0 }?.coerceIn(1.0, safePrice)
                ?: (safePrice * 0.85).coerceAtLeast(1.0)
            val safeStockQty = if (product.stockStatus) {
                product.stockQuantity.coerceIn(1L, 100000L)
            } else {
                0L
            }
            val safeNameEn = product.nameEn.trim().ifBlank { product.nameAr.trim() }.ifBlank { "SAWA Product" }.padEnd(2, ' ').take(140)
            val safeNameAr = product.nameAr.trim().ifBlank { safeNameEn }.padEnd(2, ' ').take(140)
            val safeDescEn = product.descriptionEn.trim().ifBlank { "Available at SAWA Space Computers & Telecom." }.let {
                if (it.length < 5) "$it — SAWA" else it
            }.take(1000)
            val safeDescAr = product.descriptionAr.trim().ifBlank { "متوفر لدى فضاء سوا للكمبيوتر والاتصالات." }.let {
                if (it.length < 5) "$it — سوا" else it
            }.take(1000)
            val safeSku = product.sku.trim().ifBlank { "SW-${Random.nextInt(1000, 9999)}" }.take(40)
            val safeBrand = product.brand.trim().ifBlank { "SAWA" }.take(60)
            val safeSubAr = product.subcategoryAr.trim().ifBlank { "إصدار حديث" }.take(80)
            val safeSubEn = product.subcategoryEn.trim().ifBlank { "New Arrival" }.take(80)
            val safeImageKey = product.imageKey.trim().ifBlank { defaultImageKeyForCategory(safeCategory) }.take(64)
            val safeImageUrl = product.imageUrl.trim().take(500)

            val payload = mapOf(
                "createdBy" to uid,
                "sku" to safeSku,
                "nameAr" to safeNameAr,
                "nameEn" to safeNameEn,
                "descriptionAr" to safeDescAr,
                "descriptionEn" to safeDescEn,
                "brand" to safeBrand,
                "category" to safeCategory,
                "subcategoryAr" to safeSubAr,
                "subcategoryEn" to safeSubEn,
                "price" to safePrice,
                "originalPrice" to safeOriginal,
                "wholesalePrice" to safeWholesale,
                "stockQuantity" to safeStockQty,
                "stockStatus" to product.stockStatus,
                "warrantyMonths" to product.warrantyMonths.coerceIn(0L, 120L),
                "rating" to product.rating.coerceIn(0.0, 5.0),
                "reviewCount" to product.reviewCount.coerceIn(0L, 1000000L),
                "imageKey" to safeImageKey,
                "imageUrl" to safeImageUrl,
                "specsAr" to product.specsAr,
                "specsEn" to product.specsEn,
                "tags" to product.tags.take(20),
                "offerActive" to product.offerActive,
                "featured" to product.featured,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            docRef.set(payload).await()

            Result.success(
                product.copy(
                    id = docRef.id,
                    createdBy = uid,
                    sku = safeSku,
                    nameAr = safeNameAr,
                    nameEn = safeNameEn,
                    descriptionAr = safeDescAr,
                    descriptionEn = safeDescEn,
                    brand = safeBrand,
                    category = safeCategory,
                    subcategoryAr = safeSubAr,
                    subcategoryEn = safeSubEn,
                    price = safePrice,
                    originalPrice = safeOriginal,
                    wholesalePrice = safeWholesale,
                    stockQuantity = safeStockQty,
                    stockStatus = product.stockStatus,
                    imageKey = safeImageKey,
                    imageUrl = safeImageUrl,
                    active = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Updates pricing and stock availability for an existing [Product] document.
     */
    suspend fun updateProductInventory(
        productId: String,
        retailPrice: Double,
        wholesalePrice: Double,
        stockQuantity: Long
    ): Result<Unit> {
        val path = "$COLLECTION_PRODUCTS/$productId"
        return try {
            requireUserId()
            require(productId.isNotBlank())
            val safeRetail = retailPrice.coerceIn(1.0, 100000.0)
            val safeWholesale = wholesalePrice.coerceIn(1.0, safeRetail)
            val safeStock = stockQuantity.coerceIn(0L, 100000L)
            db.collection(COLLECTION_PRODUCTS).document(productId).update(
                mapOf(
                    "price" to safeRetail,
                    "originalPrice" to safeRetail,
                    "wholesalePrice" to safeWholesale,
                    "stockQuantity" to safeStock,
                    "stockStatus" to (safeStock > 0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Seeds default SAWA Space bilingual catalog products if the collection is empty.
     */
    suspend fun seedCatalogIfEmpty(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val existing = db.collection(COLLECTION_PRODUCTS)
                .whereEqualTo("active", true)
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) {
                return Result.success(Unit)
            }
            val batch = db.batch()
            for (product in CatalogSeedData.defaultProducts) {
                val docRef = db.collection(COLLECTION_PRODUCTS).document(product.id)
                val payload = mapOf(
                    "createdBy" to uid,
                    "sku" to product.sku,
                    "nameAr" to product.nameAr,
                    "nameEn" to product.nameEn,
                    "descriptionAr" to product.descriptionAr,
                    "descriptionEn" to product.descriptionEn,
                    "brand" to product.brand,
                    "category" to product.category,
                    "subcategoryAr" to product.subcategoryAr,
                    "subcategoryEn" to product.subcategoryEn,
                    "price" to product.price,
                    "originalPrice" to product.originalPrice,
                    "wholesalePrice" to product.wholesalePrice,
                    "stockQuantity" to product.stockQuantity,
                    "stockStatus" to product.stockStatus,
                    "warrantyMonths" to product.warrantyMonths,
                    "rating" to product.rating,
                    "reviewCount" to product.reviewCount,
                    "imageKey" to product.imageKey,
                    "imageUrl" to product.imageUrl,
                    "specsAr" to product.specsAr,
                    "specsEn" to product.specsEn,
                    "tags" to product.tags,
                    "offerActive" to product.offerActive,
                    "featured" to product.featured,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, COLLECTION_PRODUCTS)
            Result.failure(e)
        }
    }

    private fun defaultImageKeyForCategory(category: String): String = when (category) {
        "computers" -> "laptop_pro"
        "mobiles" -> "smartphone_flagship"
        "printers" -> "printer_laser"
        "pos" -> "pos_terminal"
        "monitors" -> "monitor_4k"
        "solar" -> "solar_inverter"
        "cctv" -> "cctv_kit"
        else -> "router_wifi6"
    }
}
