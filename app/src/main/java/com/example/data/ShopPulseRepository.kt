package com.example.data

import android.content.Context
import android.util.Log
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
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.random.Random

private const val TAG = "SawaSpaceRepo"

class ShopPulseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createConfiguredFirestore(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        fun createConfiguredFirestore(databaseId: String): FirebaseFirestore {
            val instance = FirebaseFirestore.getInstance(databaseId)
            try {
                instance.firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(persistentCacheSettings {})
                }
            } catch (e: IllegalStateException) {
                Log.d(TAG, "Firestore persistent cache settings already active.")
            }
            return instance
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    // --- Bilingual Products Catalog ---

    fun observeProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        val path = "products"
        emitAll(
            db.collection("products")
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
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun seedCatalogIfEmpty(): Result<Unit> {
        val path = "products"
        return try {
            val uid = requireUserId()
            val existingSnap = db.collection("products")
                .whereEqualTo("active", true)
                .limit(1)
                .get()
                .await()
            if (!existingSnap.isEmpty) {
                return Result.success(Unit)
            }
            val batch = db.batch()
            for (product in CatalogSeedData.defaultProducts) {
                val docRef = db.collection("products").document(product.id)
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
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProductInventory(
        productId: String,
        retailPrice: Double,
        wholesalePrice: Double,
        stockQuantity: Long
    ): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            val safeRetail = retailPrice.coerceIn(1.0, 100000.0)
            val safeWholesale = wholesalePrice.coerceIn(1.0, safeRetail)
            val safeStock = stockQuantity.coerceIn(0L, 100000L)
            db.collection("products").document(productId).update(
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

    // --- User Profile ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        photoUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "SAWA Member" }.take(100)
            val safeEmail = email.trim().ifBlank { "member@sawaspace.app" }.take(150)
            val safePhoto = photoUrl?.trim()?.takeIf { it.isNotBlank() }?.take(500)
            if (!snap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserShippingDefaults(
        displayName: String,
        address: String,
        city: String,
        postalCode: String,
        phone: String
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val cleanName = displayName.trim().ifBlank { "SAWA Member" }.take(100)
            val cleanAddress = address.trim().take(200)
            val cleanCity = city.trim().take(80)
            val cleanPostal = postalCode.trim().take(24)
            val cleanPhone = phone.trim().take(30)

            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "defaultAddress" to cleanAddress,
                        "defaultCity" to cleanCity,
                        "defaultPostalCode" to cleanPostal,
                        "defaultPhone" to cleanPhone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val user = auth.currentUser
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to (user?.email?.takeIf { it.length >= 3 } ?: "member@sawaspace.app"),
                    "photoUrl" to user?.photoUrl?.toString()?.take(500),
                    "defaultAddress" to cleanAddress,
                    "defaultCity" to cleanCity,
                    "defaultPostalCode" to cleanPostal,
                    "defaultPhone" to cleanPhone,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Shopping Cart ---

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/cart"
        emitAll(
            db.collection("users").document(uid).collection("cart")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CartItem::class.java,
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
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addToCart(product: Product, quantityDelta: Long = 1L): Result<Unit> {
        var path = "users/unauthenticated/cart"
        return try {
            val uid = requireUserId()
            val sanitizedKey = product.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val docRef = db.collection("users").document(uid).collection("cart").document(sanitizedKey)
            path = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val currentQty = existingSnap.getLong("quantity") ?: 1L
                val nextQty = (currentQty + quantityDelta).coerceIn(1L, 999L)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty,
                        "unitPrice" to product.price,
                        "wholesalePrice" to product.wholesalePrice.coerceAtLeast(1.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "productNameAr" to product.nameAr.ifBlank { product.nameEn }.take(140),
                    "productNameEn" to product.nameEn.ifBlank { product.nameAr }.take(140),
                    "brand" to product.brand.ifBlank { "SAWA" }.take(60),
                    "category" to product.category.take(40),
                    "imageKey" to product.imageKey.ifBlank { "laptop_pro" }.take(64),
                    "unitPrice" to product.price.coerceAtLeast(1.0),
                    "wholesalePrice" to product.wholesalePrice.coerceAtLeast(1.0),
                    "quantity" to quantityDelta.coerceIn(1L, 999L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        var path = "users/unauthenticated/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            path = docRef.path
            if (newQuantity <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1L, 999L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(cartItemId: String): Result<Unit> {
        var path = "users/unauthenticated/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Wishlist ---

    fun observeWishlist(userId: String): Flow<List<WishlistItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/wishlist"
        emitAll(
            db.collection("users").document(uid).collection("wishlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WishlistItem::class.java,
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
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleWishlist(product: Product, currentlyWishlisted: Boolean): Result<Boolean> {
        var path = "users/unauthenticated/wishlist/${product.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("wishlist").document(product.id)
            path = docRef.path
            if (currentlyWishlisted) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "productId" to product.id,
                    "productNameAr" to product.nameAr.ifBlank { product.nameEn }.take(140),
                    "productNameEn" to product.nameEn.ifBlank { product.nameAr }.take(140),
                    "brand" to product.brand.ifBlank { "SAWA" }.take(60),
                    "category" to product.category.take(40),
                    "imageKey" to product.imageKey.ifBlank { "laptop_pro" }.take(64),
                    "unitPrice" to product.price.coerceAtLeast(1.0),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Orders ---

    fun observeOrders(userId: String): Flow<List<Order>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Order::class.java,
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
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun placeOrder(
        cartItems: List<CartItem>,
        role: AppRole,
        shippingName: String,
        shippingAddress: String,
        shippingCity: String,
        shippingPostalCode: String,
        shippingPhone: String,
        paymentMethod: String
    ): Result<Order> {
        var path = "users/unauthenticated/orders"
        return try {
            val uid = requireUserId()
            require(cartItems.isNotEmpty()) { "Your cart is empty." }

            val cleanName = shippingName.trim().take(100)
            val cleanAddress = shippingAddress.trim().take(200)
            val cleanCity = shippingCity.trim().take(80)
            val cleanPostal = shippingPostalCode.trim().ifBlank { "00000" }.take(24)
            val cleanPhone = shippingPhone.trim().take(30)
            val cleanPayment = paymentMethod.trim().take(80)

            val subtotal = roundCents(cartItems.sumOf { it.activeUnitPrice(role) * it.quantity })
            val shippingCost = if (subtotal >= 250.0) 0.0 else 15.0
            val taxAmount = roundCents(subtotal * 0.05)
            val totalAmount = roundCents(subtotal + shippingCost + taxAmount)
            val itemCount = cartItems.sumOf { it.quantity }.coerceIn(1L, 5000L)

            val summaryLines = cartItems.take(30).map { item ->
                val price = item.activeUnitPrice(role)
                val lineTotal = String.format(Locale.US, "%.2f", price * item.quantity)
                "${item.productNameAr} (${item.productNameEn}) ×${item.quantity} — $$lineTotal".take(220)
            }

            val orderNumber = "SW-2026-${Random.nextInt(1000, 9999)}"
            val trackingCode = "TRK-SAWA-${Random.nextInt(1000, 9999)}"
            val orderDocRef = db.collection("users").document(uid).collection("orders").document()
            path = orderDocRef.path

            val orderPayload = mapOf(
                "userId" to uid,
                "orderNumber" to orderNumber,
                "trackingCode" to trackingCode,
                "status" to OrderStatus.CONFIRMED.raw,
                "itemsSummary" to summaryLines,
                "itemCount" to itemCount,
                "subtotal" to subtotal,
                "shippingCost" to shippingCost,
                "taxAmount" to taxAmount,
                "totalAmount" to totalAmount,
                "shippingName" to cleanName,
                "shippingAddress" to cleanAddress,
                "shippingCity" to cleanCity,
                "shippingPostalCode" to cleanPostal,
                "shippingPhone" to cleanPhone,
                "paymentMethod" to cleanPayment,
                "b2bOrder" to (role == AppRole.MERCHANT),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(orderDocRef, orderPayload)
            for (item in cartItems) {
                if (item.id.isNotBlank()) {
                    val cartRef = db.collection("users").document(uid).collection("cart").document(item.id)
                    batch.delete(cartRef)
                }
            }
            batch.commit().await()

            updateUserShippingDefaults(cleanName, cleanAddress, cleanCity, cleanPostal, cleanPhone)

            Result.success(
                Order(
                    id = orderDocRef.id,
                    userId = uid,
                    orderNumber = orderNumber,
                    trackingCode = trackingCode,
                    status = OrderStatus.CONFIRMED.raw,
                    itemsSummary = summaryLines,
                    itemCount = itemCount,
                    subtotal = subtotal,
                    shippingCost = shippingCost,
                    taxAmount = taxAmount,
                    totalAmount = totalAmount,
                    shippingName = cleanName,
                    shippingAddress = cleanAddress,
                    shippingCity = cleanCity,
                    shippingPostalCode = cleanPostal,
                    shippingPhone = cleanPhone,
                    paymentMethod = cleanPayment,
                    b2bOrder = (role == AppRole.MERCHANT)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): Result<Unit> {
        var path = "users/unauthenticated/orders/$orderId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("orders").document(orderId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus.raw,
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

    // --- Maintenance Tickets ---

    fun observeMaintenanceTickets(userId: String): Flow<List<MaintenanceTicket>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/maintenance_tickets"
        emitAll(
            db.collection("users").document(uid).collection("maintenance_tickets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MaintenanceTicket::class.java,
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
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitMaintenanceTicket(
        customerName: String,
        phone: String,
        deviceType: String,
        serialNumber: String,
        issue: String
    ): Result<MaintenanceTicket> {
        var path = "users/unauthenticated/maintenance_tickets"
        return try {
            val uid = requireUserId()
            val ticketNumber = "SW-${Random.nextInt(1003, 9999)}"
            val docRef = db.collection("users").document(uid).collection("maintenance_tickets").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "ticketNumber" to ticketNumber,
                "customerName" to customerName.trim().take(100),
                "phone" to phone.trim().take(30),
                "deviceType" to deviceType.trim().take(100),
                "serialNumber" to serialNumber.trim().take(80),
                "issue" to issue.trim().take(600),
                "stage" to RepairStage.RECEIVED.raw,
                "technicianName" to "فريق صيانة سوا / SAWA Lab",
                "technicianNotes" to "تم تسجيل الطلب في النظام وبانتظار الفحص.",
                "estimatedCost" to 0.0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                MaintenanceTicket(
                    id = docRef.id,
                    userId = uid,
                    ticketNumber = ticketNumber,
                    customerName = customerName.trim(),
                    phone = phone.trim(),
                    deviceType = deviceType.trim(),
                    serialNumber = serialNumber.trim(),
                    issue = issue.trim(),
                    stage = RepairStage.RECEIVED.raw,
                    technicianName = "فريق صيانة سوا / SAWA Lab",
                    technicianNotes = "تم تسجيل الطلب في النظام وبانتظار الفحص.",
                    estimatedCost = 0.0
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMaintenanceTicket(
        ticketId: String,
        stage: RepairStage,
        technicianName: String,
        technicianNotes: String,
        estimatedCost: Double
    ): Result<Unit> {
        var path = "users/unauthenticated/maintenance_tickets/$ticketId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("maintenance_tickets").document(ticketId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "stage" to stage.raw,
                    "technicianName" to technicianName.trim().take(80),
                    "technicianNotes" to technicianNotes.trim().take(600),
                    "estimatedCost" to estimatedCost.coerceIn(0.0, 100000.0),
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

    // --- Quote Requests (RFQs & Al-Mizan Demos) ---

    fun observeQuoteRequests(userId: String): Flow<List<QuoteRequest>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/quote_requests"
        emitAll(
            db.collection("users").document(uid).collection("quote_requests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuoteRequest::class.java,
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
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitQuoteRequest(
        companyName: String,
        contactName: String,
        phone: String,
        serviceType: String,
        details: String
    ): Result<QuoteRequest> {
        var path = "users/unauthenticated/quote_requests"
        return try {
            val uid = requireUserId()
            val refCode = "RFQ-2026-${Random.nextInt(200, 999)}"
            val docRef = db.collection("users").document(uid).collection("quote_requests").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "referenceCode" to refCode,
                "companyName" to companyName.trim().take(120),
                "contactName" to contactName.trim().take(100),
                "phone" to phone.trim().take(30),
                "serviceType" to serviceType.trim().take(100),
                "details" to details.trim().take(1000),
                "status" to QuoteStatus.PENDING.raw,
                "quotedAmount" to 0.0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                QuoteRequest(
                    id = docRef.id,
                    userId = uid,
                    referenceCode = refCode,
                    companyName = companyName.trim(),
                    contactName = contactName.trim(),
                    phone = phone.trim(),
                    serviceType = serviceType.trim(),
                    details = details.trim(),
                    status = QuoteStatus.PENDING.raw,
                    quotedAmount = 0.0
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToQuoteRequest(
        quoteId: String,
        status: QuoteStatus,
        quotedAmount: Double
    ): Result<Unit> {
        var path = "users/unauthenticated/quote_requests/$quoteId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("quote_requests").document(quoteId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.raw,
                    "quotedAmount" to quotedAmount.coerceIn(0.0, 5000000.0),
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

    private fun roundCents(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
