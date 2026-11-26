package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AppLanguage
import com.example.data.AppRole
import com.example.data.AppThemeMode
import com.example.data.CartItem
import com.example.data.CatalogSeedData
import com.example.data.GeminiShoppingAssistant
import com.example.data.MaintenanceTicket
import com.example.data.MerchantApplication
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Product
import com.example.data.ProductRepository
import com.example.data.QuoteRequest
import com.example.data.QuoteStatus
import com.example.data.RepairStage
import com.example.data.ShopPulseRepository
import com.example.data.SortOption
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.example.data.bi
import com.example.data.local.LocalSqlRepository
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SqlDatabaseStats
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong
import kotlin.random.Random

private const val TAG = "SawaSpaceVM"

data class AuthUiState(
    val signedIn: Boolean = false,
    val userId: String? = null,
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null
)

data class SearchFilterState(
    val query: String = "",
    val categoryId: String = "all",
    val subcategory: String = "",
    val brand: String = "all",
    val inStockOnly: Boolean = false,
    val offersOnly: Boolean = false,
    val minPrice: Float = 0f,
    val maxPrice: Float = 2000f,
    val sortOption: SortOption = SortOption.FEATURED
)

class ShopPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("sawa_space_prefs", Context.MODE_PRIVATE)

    private val repository = ShopPulseRepository(application.applicationContext)
    private val productRepository = ProductRepository(application.applicationContext)
    private val localSqlRepository = LocalSqlRepository(application.applicationContext)
    private val geminiAssistant = GeminiShoppingAssistant()
    private val auth: FirebaseAuth = Firebase.auth

    val sqlDatabaseStats: StateFlow<SqlDatabaseStats> = localSqlRepository.databaseStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SqlDatabaseStats())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = localSqlRepository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _language = MutableStateFlow(
        AppLanguage.entries.firstOrNull { it.code == prefs.getString("app_language", "AR") } ?: AppLanguage.AR
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(
        AppThemeMode.entries.firstOrNull { it.name == prefs.getString("app_theme_mode", AppThemeMode.SYSTEM.name) }
            ?: AppThemeMode.SYSTEM
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _b2bUnlocked = MutableStateFlow(prefs.getBoolean("b2b_unlocked", false))
    val b2bUnlocked: StateFlow<Boolean> = _b2bUnlocked.asStateFlow()

    private val _activeMerchantCode = MutableStateFlow(prefs.getString("active_merchant_code", "") ?: "")
    val activeMerchantCode: StateFlow<String> = _activeMerchantCode.asStateFlow()

    private val _role = MutableStateFlow(AppRole.CUSTOMER)
    val role: StateFlow<AppRole> = _role.asStateFlow()

    private val _authState = MutableStateFlow(currentAuthState(auth.currentUser))
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    // Local / guest & demo-ready state
    private val _localProducts = MutableStateFlow(CatalogSeedData.defaultProducts)
    private val _firestoreProducts = MutableStateFlow<List<Product>?>(null)

    private val _localCart = MutableStateFlow<List<CartItem>>(emptyList())
    private val _firestoreCart = MutableStateFlow<List<CartItem>?>(null)

    private val _localWishlist = MutableStateFlow<List<WishlistItem>>(emptyList())
    private val _firestoreWishlist = MutableStateFlow<List<WishlistItem>?>(null)

    private val _localOrders = MutableStateFlow(CatalogSeedData.sampleOrders)
    private val _firestoreOrders = MutableStateFlow<List<Order>?>(null)

    private val _localTickets = MutableStateFlow(CatalogSeedData.sampleTickets)
    private val _firestoreTickets = MutableStateFlow<List<MaintenanceTicket>?>(null)

    private val _localQuotes = MutableStateFlow(CatalogSeedData.sampleQuotes)
    private val _firestoreQuotes = MutableStateFlow<List<QuoteRequest>?>(null)

    private val _merchantApplications = MutableStateFlow(CatalogSeedData.sampleMerchants)
    val merchantApplications: StateFlow<List<MerchantApplication>> = _merchantApplications.asStateFlow()

    private val _localProfile = MutableStateFlow(
        UserProfile(
            id = "guest",
            userId = "guest",
            displayName = "زائر فضاء سوا / SAWA Guest",
            email = "guest@sawaspace.app",
            defaultAddress = "شارع بغداد، بناء التقنية الطابق 2",
            defaultCity = "دمشق / Damascus",
            defaultPostalCode = "11011",
            defaultPhone = "0912345678"
        )
    )
    private val _firestoreProfile = MutableStateFlow<UserProfile?>(null)

    val userProfile: StateFlow<UserProfile?> = combine(
        _authState,
        _firestoreProfile,
        _localProfile
    ) { authUi, fsProfile, local ->
        if (authUi.signedIn) fsProfile ?: local.copy(
            displayName = authUi.displayName,
            email = authUi.email,
            photoUrl = authUi.photoUrl
        ) else local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _localProfile.value)

    private val _productsLoading = MutableStateFlow(false)
    val productsState: StateFlow<UiState<List<Product>>> = combine(
        _authState,
        _firestoreProducts,
        _localProducts,
        _productsLoading
    ) { authUi, fsProducts, local, loading ->
        when {
            authUi.signedIn && fsProducts != null && fsProducts.isNotEmpty() -> UiState.Success(fsProducts)
            authUi.signedIn && loading -> UiState.Loading
            else -> UiState.Success(local)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Success(CatalogSeedData.defaultProducts))

    val cartItems: StateFlow<List<CartItem>> = combine(
        _authState,
        _firestoreCart,
        _localCart
    ) { authUi, fsCart, local ->
        if (authUi.signedIn) fsCart.orEmpty() else local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartCount: StateFlow<Int> = cartItems
        .combine(_language) { list, _ -> list.sumOf { it.quantity.toInt() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val wishlistItems: StateFlow<List<WishlistItem>> = combine(
        _authState,
        _firestoreWishlist,
        _localWishlist
    ) { authUi, fsWish, local ->
        if (authUi.signedIn) fsWish.orEmpty() else local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<Set<String>> = wishlistItems
        .combine(_language) { list, _ -> list.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val orders: StateFlow<List<Order>> = combine(
        _authState,
        _firestoreOrders,
        _localOrders
    ) { authUi, fsOrders, local ->
        val merged = if (authUi.signedIn) {
            (fsOrders.orEmpty() + local).distinctBy { it.orderNumber }
        } else {
            local
        }
        merged.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogSeedData.sampleOrders)

    val maintenanceTickets: StateFlow<List<MaintenanceTicket>> = combine(
        _authState,
        _firestoreTickets,
        _localTickets
    ) { authUi, fsTickets, local ->
        val combined = if (authUi.signedIn) {
            val fsMap = fsTickets.orEmpty().associateBy { it.ticketNumber }
            val result = mutableListOf<MaintenanceTicket>()
            result.addAll(fsTickets.orEmpty())
            local.forEach { sample ->
                if (sample.ticketNumber !in fsMap) result.add(sample)
            }
            result
        } else {
            local
        }
        combined.sortedByDescending { it.updatedAt?.seconds ?: 0L }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogSeedData.sampleTickets)

    val quoteRequests: StateFlow<List<QuoteRequest>> = combine(
        _authState,
        _firestoreQuotes,
        _localQuotes
    ) { authUi, fsQuotes, local ->
        val combined = if (authUi.signedIn) {
            val fsMap = fsQuotes.orEmpty().associateBy { it.referenceCode }
            val result = mutableListOf<QuoteRequest>()
            result.addAll(fsQuotes.orEmpty())
            local.forEach { sample ->
                if (sample.referenceCode !in fsMap) result.add(sample)
            }
            result
        } else {
            local
        }
        combined.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogSeedData.sampleQuotes)

    private val _searchFilter = MutableStateFlow(SearchFilterState())
    val searchFilter: StateFlow<SearchFilterState> = _searchFilter.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        productsState,
        _searchFilter,
        _role
    ) { state, filter, activeRole ->
        val list = (state as? UiState.Success)?.data ?: _localProducts.value
        val q = filter.query.trim().lowercase(Locale.ROOT)
        list.filter { p ->
            val matchesQuery = q.isBlank() ||
                p.nameAr.lowercase(Locale.ROOT).contains(q) ||
                p.nameEn.lowercase(Locale.ROOT).contains(q) ||
                p.brand.lowercase(Locale.ROOT).contains(q) ||
                p.sku.lowercase(Locale.ROOT).contains(q) ||
                p.descriptionAr.lowercase(Locale.ROOT).contains(q) ||
                p.descriptionEn.lowercase(Locale.ROOT).contains(q) ||
                p.tags.any { it.lowercase(Locale.ROOT).contains(q) }
            val matchesCategory = filter.categoryId == "all" || p.category == filter.categoryId
            val matchesSub = filter.subcategory.isBlank() ||
                p.subcategoryAr.equals(filter.subcategory, ignoreCase = true) ||
                p.subcategoryEn.equals(filter.subcategory, ignoreCase = true)
            val matchesBrand = filter.brand == "all" || p.brand.equals(filter.brand, ignoreCase = true)
            val matchesStock = !filter.inStockOnly || (p.stockStatus && p.stockQuantity > 0L)
            val matchesOffer = !filter.offersOnly || p.offerActive
            val effective = p.effectivePrice(activeRole)
            val matchesPrice = effective >= filter.minPrice && effective <= filter.maxPrice
            matchesQuery && matchesCategory && matchesSub && matchesBrand && matchesStock && matchesOffer && matchesPrice
        }.let { filtered ->
            when (filter.sortOption) {
                SortOption.FEATURED -> filtered.sortedWith(
                    compareByDescending<Product> { it.featured }
                        .thenByDescending { it.offerActive }
                        .thenByDescending { it.rating }
                )
                SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.effectivePrice(activeRole) }
                SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.effectivePrice(activeRole) }
                SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogSeedData.defaultProducts)

    private val _compareProductIds = MutableStateFlow<List<String>>(emptyList())
    val compareProductIds: StateFlow<List<String>> = _compareProductIds.asStateFlow()

    private val _latestPlacedOrder = MutableStateFlow<Order?>(null)
    val latestPlacedOrder: StateFlow<Order?> = _latestPlacedOrder.asStateFlow()

    private val _checkoutBusy = MutableStateFlow(false)
    val checkoutBusy: StateFlow<Boolean> = _checkoutBusy.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome_sawa",
                fromUser = false,
                text = "أهلاً بك في فضاء سوا الذكي! اسألني عن اللابتوبات، تجميعات PC، أنظمة POS، الطاقة الشمسية، الكاميرات، أو برنامج الميزان المحاسبي، ويمكنك إرفاق صورة لأي جهاز لمساعدتك فوراً.\n\nWelcome to SAWA Space AI! Ask me about laptops, custom PCs, POS terminals, solar kits, CCTV, or Al-Mizan Software — or attach a photo for instant recommendations."
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiStreaming = MutableStateFlow(false)
    val aiStreaming: StateFlow<Boolean> = _aiStreaming.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var listenerJobs: MutableList<Job> = mutableListOf()
    private var aiJob: Job? = null

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _authState.value = currentAuthState(user)
        if (user != null) {
            startFirestoreSync(user)
        } else {
            stopFirestoreSync()
        }
    }

    init {
        viewModelScope.launch {
            localSqlRepository.seedInitialDataIfEmpty()
        }
        observeLocalSqlDatabase()
        auth.addAuthStateListener(authListener)
        auth.currentUser?.let { startFirestoreSync(it) }
    }

    private fun observeLocalSqlDatabase() {
        viewModelScope.launch {
            localSqlRepository.products.collect { list ->
                if (list.isNotEmpty()) _localProducts.value = list
            }
        }
        viewModelScope.launch {
            localSqlRepository.cartItems.collect { list ->
                _localCart.value = list
            }
        }
        viewModelScope.launch {
            localSqlRepository.wishlistItems.collect { list ->
                _localWishlist.value = list
            }
        }
        viewModelScope.launch {
            localSqlRepository.orders.collect { list ->
                if (list.isNotEmpty()) _localOrders.value = list
            }
        }
        viewModelScope.launch {
            localSqlRepository.maintenanceTickets.collect { list ->
                if (list.isNotEmpty()) _localTickets.value = list
            }
        }
        viewModelScope.launch {
            localSqlRepository.quoteRequests.collect { list ->
                if (list.isNotEmpty()) _localQuotes.value = list
            }
        }
        viewModelScope.launch {
            localSqlRepository.merchantApplications.collect { list ->
                if (list.isNotEmpty()) _merchantApplications.value = list
            }
        }
    }

    private fun currentAuthState(user: FirebaseUser?): AuthUiState =
        if (user != null) {
            AuthUiState(
                signedIn = true,
                userId = user.uid,
                displayName = user.displayName ?: "SAWA Member",
                email = user.email ?: "",
                photoUrl = user.photoUrl?.toString()
            )
        } else {
            AuthUiState(signedIn = false)
        }

    private fun startFirestoreSync(user: FirebaseUser) {
        stopFirestoreSync()
        val uid = user.uid
        _productsLoading.value = true

        listenerJobs += viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = user.displayName ?: "SAWA Member",
                email = user.email ?: "member@sawaspace.app",
                photoUrl = user.photoUrl?.toString()
            )
            productRepository.seedCatalogIfEmpty()
            // Merge any guest cart/wishlist items into Firestore on sign-in
            val guestCartSnapshot = _localCart.value
            if (guestCartSnapshot.isNotEmpty()) {
                val allProducts = _localProducts.value.associateBy { it.id }
                guestCartSnapshot.forEach { item ->
                    val prod = allProducts[item.productId]
                    if (prod != null) {
                        repository.addToCart(prod, item.quantity)
                    }
                }
                localSqlRepository.clearCart()
            }
            val guestWishSnapshot = _localWishlist.value
            if (guestWishSnapshot.isNotEmpty()) {
                val allProducts = _localProducts.value.associateBy { it.id }
                guestWishSnapshot.forEach { item ->
                    allProducts[item.productId]?.let { prod ->
                        repository.toggleWishlist(prod, currentlyWishlisted = false)
                    }
                }
                localSqlRepository.clearWishlist()
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                productRepository.observeProducts().collect { list ->
                    _productsLoading.value = false
                    if (list.isNotEmpty()) {
                        _firestoreProducts.value = list
                        _localProducts.value = list
                        localSqlRepository.cacheProducts(list)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _productsLoading.value = false
                Log.w(TAG, "observeProducts fallback to local catalog: ${e.message}")
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                repository.observeUserProfile(uid).collect { profile ->
                    _firestoreProfile.value = profile
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "observeUserProfile error: ${e.message}")
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                repository.observeCart(uid).collect { list ->
                    _firestoreCart.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "observeCart error: ${e.message}")
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                repository.observeWishlist(uid).collect { list ->
                    _firestoreWishlist.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "observeWishlist error: ${e.message}")
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                repository.observeOrders(uid).collect { list ->
                    _firestoreOrders.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "observeOrders error: ${e.message}")
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                repository.observeMaintenanceTickets(uid).collect { list ->
                    _firestoreTickets.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "observeMaintenanceTickets error: ${e.message}")
            }
        }

        listenerJobs += viewModelScope.launch {
            try {
                repository.observeQuoteRequests(uid).collect { list ->
                    _firestoreQuotes.value = list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "observeQuoteRequests error: ${e.message}")
            }
        }
    }

    private fun stopFirestoreSync() {
        listenerJobs.forEach { it.cancel() }
        listenerJobs.clear()
        _firestoreProducts.value = null
        _firestoreCart.value = null
        _firestoreWishlist.value = null
        _firestoreOrders.value = null
        _firestoreTickets.value = null
        _firestoreQuotes.value = null
        _firestoreProfile.value = null
        _productsLoading.value = false
    }

    // --- Language, Theme & Locked Portal Separation (Customer / B2B / Management) ---

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        setLanguage(next)
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        prefs.edit().putString("app_language", lang.code).apply()
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("app_theme_mode", mode.name).apply()
        val lang = _language.value
        val msg = when (mode) {
            AppThemeMode.LIGHT -> bi(lang, "تم تفعيل الوضع الفاتح", "Light mode enabled")
            AppThemeMode.DARK -> bi(lang, "تم تفعيل الوضع الداكن", "Dark mode enabled")
            AppThemeMode.SYSTEM -> bi(lang, "تم تفعيل المظهر التلقائي حسب النظام", "System default theme enabled")
        }
        showSnackbar(msg)
    }

    fun setRole(newRole: AppRole) {
        val lang = _language.value
        when (newRole) {
            AppRole.CUSTOMER -> {
                _role.value = AppRole.CUSTOMER
                showSnackbar(bi(lang, "أنت الآن في بوابة العميل (أسعار التجزئة)", "Switched to Customer Portal (Retail pricing)"))
            }
            AppRole.MERCHANT -> {
                if (_b2bUnlocked.value || _adminUnlocked.value) {
                    _role.value = AppRole.MERCHANT
                    showSnackbar(bi(lang, "تم التبديل إلى بوابة تجارة الجملة B2B", "Switched to B2B Wholesale Portal"))
                } else {
                    showSnackbar(
                        bi(
                            lang,
                            "بوابة تجارة الجملة مقفلة — يرجى إدخال كود تاجر معتمد أو التفعيل من الإدارة",
                            "B2B Wholesale Portal is locked — enter an approved merchant code or activate from Admin"
                        )
                    )
                }
            }
            AppRole.ADMIN -> {
                if (_adminUnlocked.value) {
                    _role.value = AppRole.ADMIN
                    showSnackbar(bi(lang, "تم التبديل إلى بوابة الإدارة والموظفين", "Switched to Management Portal"))
                } else {
                    showSnackbar(
                        bi(
                            lang,
                            "بوابة الإدارة مقفلة — يرجى إدخال رمز PIN السري من الإعدادات",
                            "Management Portal is locked — enter the secret Admin PIN in Settings"
                        )
                    )
                }
            }
        }
    }

    private fun currentAdminPin(): String = prefs.getString("admin_pin", "2026") ?: "2026"

    fun unlockAdminWithPin(pin: String): Boolean {
        val lang = _language.value
        return if (pin.trim() == currentAdminPin()) {
            _adminUnlocked.value = true
            _role.value = AppRole.ADMIN
            showSnackbar(bi(lang, "تم فتح بوابة الإدارة بنجاح", "Management Portal unlocked"))
            true
        } else {
            false
        }
    }

    fun updateAdminPin(currentPin: String, newPin: String): Boolean {
        val lang = _language.value
        val cleanNew = newPin.trim()
        if (currentPin.trim() != currentAdminPin()) return false
        if (cleanNew.length !in 4..8 || !cleanNew.all { it.isDigit() }) return false
        prefs.edit().putString("admin_pin", cleanNew).apply()
        showSnackbar(bi(lang, "تم تحديث رمز PIN للإدارة بنجاح", "Admin PIN updated successfully"))
        return true
    }

    fun lockAdminSession() {
        val lang = _language.value
        _adminUnlocked.value = false
        if (_role.value == AppRole.ADMIN) {
            _role.value = AppRole.CUSTOMER
        }
        showSnackbar(bi(lang, "تم قفل بوابة الإدارة والعودة لوضع العميل", "Management Portal locked — returned to Customer mode"))
    }

    fun unlockB2bWithCode(code: String): Boolean {
        val lang = _language.value
        val normalized = code.trim().uppercase(Locale.ROOT)
        if (normalized.isBlank()) return false

        val approvedCodes = _merchantApplications.value
            .filter { it.approved && it.commercialReg.isNotBlank() }
            .map { it.commercialReg.trim().uppercase(Locale.ROOT) }
            .toSet()

        val isValid = normalized == "SAWA-B2B-2026" || normalized == "B2B2026" || normalized in approvedCodes
        if (isValid) {
            _b2bUnlocked.value = true
            _activeMerchantCode.value = normalized
            _role.value = AppRole.MERCHANT
            prefs.edit()
                .putBoolean("b2b_unlocked", true)
                .putString("active_merchant_code", normalized)
                .apply()
            showSnackbar(
                bi(
                    lang,
                    "تم فتح بوابة تجارة الجملة B2B بنجاح ($normalized)",
                    "B2B Wholesale Portal unlocked ($normalized)"
                )
            )
            return true
        }
        return false
    }

    fun setB2bAccessFromAdmin(enabled: Boolean) {
        val lang = _language.value
        if (!_adminUnlocked.value) return
        _b2bUnlocked.value = enabled
        val code = if (enabled) "ADMIN-APPROVED" else ""
        _activeMerchantCode.value = code
        prefs.edit()
            .putBoolean("b2b_unlocked", enabled)
            .putString("active_merchant_code", code)
            .apply()
        if (!enabled && _role.value == AppRole.MERCHANT) {
            _role.value = AppRole.CUSTOMER
        }
        showSnackbar(
            if (enabled) bi(lang, "تم تفعيل بوابة تجارة الجملة لهذا الجهاز من الإدارة", "B2B Wholesale access activated by Admin")
            else bi(lang, "تم قفل بوابة تجارة الجملة لهذا الجهاز", "B2B Wholesale access locked by Admin")
        )
    }

    fun lockB2bSession() {
        val lang = _language.value
        _b2bUnlocked.value = false
        _activeMerchantCode.value = ""
        prefs.edit()
            .putBoolean("b2b_unlocked", false)
            .remove("active_merchant_code")
            .apply()
        if (_role.value == AppRole.MERCHANT) {
            _role.value = AppRole.CUSTOMER
        }
        showSnackbar(bi(lang, "تم قفل بوابة تجارة الجملة والعودة لوضع العميل", "B2B Portal locked — returned to Customer mode"))
    }

    // --- Search & Catalog Filters ---

    fun updateSearchQuery(query: String) {
        _searchFilter.update { it.copy(query = query) }
    }

    fun submitSearchQuery(query: String) {
        val trimmed = query.trim()
        _searchFilter.update { it.copy(query = trimmed) }
        if (trimmed.length >= 2) {
            viewModelScope.launch {
                localSqlRepository.saveSearchQuery(trimmed)
            }
        }
    }

    fun selectRecentSearch(query: String) {
        submitSearchQuery(query)
    }

    fun deleteSearchHistoryItem(normalizedQuery: String) {
        viewModelScope.launch {
            localSqlRepository.deleteSearchQuery(normalizedQuery)
        }
    }

    fun clearSearchHistory() {
        val lang = _language.value
        viewModelScope.launch {
            localSqlRepository.clearSearchHistory()
        }
        showSnackbar(bi(lang, "تم مسح سجل البحث", "Search history cleared"))
    }

    fun selectCategory(categoryId: String, subcategory: String = "") {
        _searchFilter.update {
            it.copy(
                categoryId = categoryId,
                subcategory = subcategory,
                offersOnly = false
            )
        }
    }

    fun selectOffersOnly(enabled: Boolean) {
        _searchFilter.update {
            it.copy(
                offersOnly = enabled,
                categoryId = if (enabled) "all" else it.categoryId,
                subcategory = if (enabled) "" else it.subcategory
            )
        }
    }

    fun updateBrandFilter(brand: String) {
        _searchFilter.update { it.copy(brand = brand) }
    }

    fun toggleInStockOnly(enabled: Boolean) {
        _searchFilter.update { it.copy(inStockOnly = enabled) }
    }

    fun updatePriceRange(minPrice: Float, maxPrice: Float) {
        _searchFilter.update { it.copy(minPrice = minPrice, maxPrice = maxPrice) }
    }

    fun updateSortOption(option: SortOption) {
        _searchFilter.update { it.copy(sortOption = option) }
    }

    fun resetFilters() {
        _searchFilter.value = SearchFilterState()
    }

    fun findProductById(productId: String): Product? {
        val current = (productsState.value as? UiState.Success)?.data ?: _localProducts.value
        return current.firstOrNull { it.id == productId }
            ?: CatalogSeedData.defaultProducts.firstOrNull { it.id == productId }
    }

    // --- Product Comparison (Up to 4 items) ---

    fun toggleCompare(productId: String) {
        val lang = _language.value
        val current = _compareProductIds.value
        if (productId in current) {
            _compareProductIds.value = current - productId
            showSnackbar(bi(lang, "تمت الإزالة من المقارنة", "Removed from comparison"))
        } else if (current.size >= 4) {
            showSnackbar(bi(lang, "يمكنك مقارنة 4 منتجات كحد أقصى", "You can compare up to 4 products at once"))
        } else {
            _compareProductIds.value = current + productId
            showSnackbar(bi(lang, "تمت الإضافة للمقارنة (${current.size + 1}/4)", "Added to compare (${current.size + 1}/4)"))
        }
    }

    fun clearCompare() {
        _compareProductIds.value = emptyList()
    }

    // --- Cart & Wishlist ---

    fun addToCart(product: Product, quantity: Long = 1L) {
        val lang = _language.value
        if (!product.stockStatus || product.stockQuantity <= 0L) {
            showSnackbar(bi(lang, "المنتج غير متوفر حالياً في المخزون", "This product is currently out of stock"))
            return
        }
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                val res = repository.addToCart(product, quantity)
                if (res.isSuccess) {
                    showSnackbar(bi(lang, "تمت إضافة ${product.nameAr} إلى السلة", "Added ${product.nameEn} to cart"))
                } else {
                    showSnackbar(bi(lang, "تعذر الإضافة للسلة، حاول مجدداً", "Could not update cart. Please retry."))
                }
            }
        } else {
            viewModelScope.launch {
                localSqlRepository.addToCart(product, quantity)
            }
            showSnackbar(bi(lang, "تمت إضافة ${product.nameAr} إلى السلة", "Added ${product.nameEn} to cart"))
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Long) {
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                repository.updateCartQuantity(cartItemId, newQuantity)
            }
        } else {
            viewModelScope.launch {
                localSqlRepository.updateCartQuantity(cartItemId, newQuantity)
            }
        }
    }

    fun removeCartItem(cartItemId: String) {
        if (_authState.value.signedIn) {
            viewModelScope.launch { repository.removeCartItem(cartItemId) }
        } else {
            viewModelScope.launch { localSqlRepository.removeCartItem(cartItemId) }
        }
    }

    fun toggleWishlist(product: Product) {
        val lang = _language.value
        val alreadySaved = product.id in wishlistIds.value
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                val res = repository.toggleWishlist(product, alreadySaved)
                if (res.isSuccess) {
                    showSnackbar(
                        if (alreadySaved) bi(lang, "تمت الإزالة من المفضلة", "Removed from wishlist")
                        else bi(lang, "تم الحفظ في المفضلة", "Saved to wishlist")
                    )
                }
            }
        } else {
            viewModelScope.launch {
                localSqlRepository.toggleWishlist(product, alreadySaved)
            }
            showSnackbar(
                if (alreadySaved) bi(lang, "تمت الإزالة من المفضلة", "Removed from wishlist")
                else bi(lang, "تم الحفظ في المفضلة", "Saved to wishlist")
            )
        }
    }

    // --- Checkout & Orders ---

    fun placeOrder(
        shippingName: String,
        shippingAddress: String,
        shippingCity: String,
        shippingPostalCode: String,
        shippingPhone: String,
        paymentMethod: String,
        onSuccess: (Order) -> Unit
    ) {
        val items = cartItems.value
        val activeRole = _role.value
        val lang = _language.value
        if (items.isEmpty()) {
            showSnackbar(bi(lang, "السلة فارغة", "Your cart is empty"))
            return
        }
        _checkoutBusy.value = true
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                val result = repository.placeOrder(
                    cartItems = items,
                    role = activeRole,
                    shippingName = shippingName,
                    shippingAddress = shippingAddress,
                    shippingCity = shippingCity,
                    shippingPostalCode = shippingPostalCode,
                    shippingPhone = shippingPhone,
                    paymentMethod = paymentMethod
                )
                _checkoutBusy.value = false
                result.onSuccess { order ->
                    localSqlRepository.saveOrder(order)
                    _latestPlacedOrder.value = order
                    onSuccess(order)
                }.onFailure {
                    showSnackbar(bi(lang, "تعذر إتمام الطلب، حاول مرة أخرى", "Failed to place order. Please retry."))
                }
            }
        } else {
            val subtotal = ((items.sumOf { it.activeUnitPrice(activeRole) * it.quantity }) * 100.0).roundToLong() / 100.0
            val shippingCost = if (subtotal >= 250.0) 0.0 else 15.0
            val tax = ((subtotal * 0.05) * 100.0).roundToLong() / 100.0
            val total = ((subtotal + shippingCost + tax) * 100.0).roundToLong() / 100.0
            val order = Order(
                id = "order_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                orderNumber = "SW-2026-${Random.nextInt(1000, 9999)}",
                trackingCode = "TRK-SAWA-${Random.nextInt(1000, 9999)}",
                status = OrderStatus.CONFIRMED.raw,
                itemsSummary = items.map { item ->
                    val p = item.activeUnitPrice(activeRole)
                    val lineTotal = String.format(Locale.US, "%.2f", p * item.quantity)
                    "${item.productNameAr} (${item.productNameEn}) ×${item.quantity} — $$lineTotal"
                },
                itemCount = items.sumOf { it.quantity },
                subtotal = subtotal,
                shippingCost = shippingCost,
                taxAmount = tax,
                totalAmount = total,
                shippingName = shippingName.trim(),
                shippingAddress = shippingAddress.trim(),
                shippingCity = shippingCity.trim(),
                shippingPostalCode = shippingPostalCode.trim().ifBlank { "00000" },
                shippingPhone = shippingPhone.trim(),
                paymentMethod = paymentMethod.trim(),
                b2bOrder = activeRole == AppRole.MERCHANT,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            viewModelScope.launch {
                localSqlRepository.saveOrder(order)
                localSqlRepository.clearCart()
            }
            _localOrders.update { listOf(order) + it }
            _localCart.value = emptyList()
            _localProfile.update {
                it.copy(
                    displayName = shippingName.trim().ifBlank { it.displayName },
                    defaultAddress = shippingAddress.trim(),
                    defaultCity = shippingCity.trim(),
                    defaultPostalCode = shippingPostalCode.trim(),
                    defaultPhone = shippingPhone.trim()
                )
            }
            _latestPlacedOrder.value = order
            _checkoutBusy.value = false
            onSuccess(order)
        }
    }

    fun updateShippingDefaults(
        displayName: String,
        address: String,
        city: String,
        postalCode: String,
        phone: String
    ) {
        val lang = _language.value
        _localProfile.update {
            it.copy(
                displayName = displayName.trim().ifBlank { it.displayName },
                defaultAddress = address.trim(),
                defaultCity = city.trim(),
                defaultPostalCode = postalCode.trim(),
                defaultPhone = phone.trim()
            )
        }
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                repository.updateUserShippingDefaults(displayName, address, city, postalCode, phone)
            }
        }
        showSnackbar(bi(lang, "تم حفظ بيانات العنوان بنجاح", "Shipping address saved"))
    }

    // --- Maintenance & Live Repair Tracker ---

    fun submitMaintenanceTicket(
        customerName: String,
        phone: String,
        deviceType: String,
        serialNumber: String,
        issue: String,
        onSubmitted: (MaintenanceTicket) -> Unit = {}
    ) {
        val lang = _language.value
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                val res = repository.submitMaintenanceTicket(customerName, phone, deviceType, serialNumber, issue)
                res.onSuccess { ticket ->
                    showSnackbar(
                        bi(lang, "تم فتح تذكرة الصيانة ${ticket.ticketNumber}", "Repair ticket ${ticket.ticketNumber} created")
                    )
                    onSubmitted(ticket)
                }.onFailure {
                    showSnackbar(bi(lang, "تعذر إرسال التذكرة", "Failed to submit repair ticket"))
                }
            }
        } else {
            val ticket = MaintenanceTicket(
                id = "ticket_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                ticketNumber = "SW-${Random.nextInt(1003, 9999)}",
                customerName = customerName.trim(),
                phone = phone.trim(),
                deviceType = deviceType.trim(),
                serialNumber = serialNumber.trim(),
                issue = issue.trim(),
                stage = RepairStage.RECEIVED.raw,
                technicianName = "فريق صيانة سوا / SAWA Lab",
                technicianNotes = bi(lang, "تم الاستلام وتسجيل الجهاز للفحص الأولي.", "Device received and queued for diagnostics."),
                estimatedCost = 0.0,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            viewModelScope.launch {
                localSqlRepository.saveTicket(ticket)
            }
            _localTickets.update { listOf(ticket) + it }
            showSnackbar(
                bi(lang, "تم فتح تذكرة الصيانة ${ticket.ticketNumber}", "Repair ticket ${ticket.ticketNumber} created")
            )
            onSubmitted(ticket)
        }
    }

    fun updateMaintenanceTicket(
        ticket: MaintenanceTicket,
        stage: RepairStage,
        technicianName: String,
        technicianNotes: String,
        estimatedCost: Double
    ) {
        val lang = _language.value
        val updated = ticket.copy(
            stage = stage.raw,
            technicianName = technicianName.trim(),
            technicianNotes = technicianNotes.trim(),
            estimatedCost = estimatedCost.coerceAtLeast(0.0),
            updatedAt = Timestamp.now()
        )
        // Always persist to SQLite & local state so live tracker reflects immediately
        viewModelScope.launch {
            localSqlRepository.saveTicket(updated)
        }
        _localTickets.update { list ->
            if (list.any { it.ticketNumber == ticket.ticketNumber }) {
                list.map { if (it.ticketNumber == ticket.ticketNumber) updated else it }
            } else list
        }
        if (_authState.value.signedIn && ticket.userId == _authState.value.userId && ticket.id.isNotBlank()) {
            viewModelScope.launch {
                repository.updateMaintenanceTicket(ticket.id, stage, technicianName, technicianNotes, estimatedCost)
            }
        }
        showSnackbar(
            bi(
                lang,
                "تم تحديث حالة التذكرة ${ticket.ticketNumber} إلى: ${stage.labelAr}",
                "Ticket ${ticket.ticketNumber} updated to: ${stage.labelEn}"
            )
        )
    }

    fun lookupTicket(ticketNumber: String, phone: String): MaintenanceTicket? {
        val cleanId = ticketNumber.trim().uppercase(Locale.ROOT)
        val cleanPhone = phone.trim()
        if (cleanId.isBlank()) return null
        return maintenanceTickets.value.firstOrNull { ticket ->
            ticket.ticketNumber.equals(cleanId, ignoreCase = true) &&
                (cleanPhone.isBlank() || ticket.phone.contains(cleanPhone, ignoreCase = true))
        }
    }

    // --- RFQs, Al-Mizan Demos & B2B Merchants ---

    fun submitQuoteRequest(
        companyName: String,
        contactName: String,
        phone: String,
        serviceType: String,
        details: String,
        onSubmitted: (QuoteRequest) -> Unit = {}
    ) {
        val lang = _language.value
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                val res = repository.submitQuoteRequest(companyName, contactName, phone, serviceType, details)
                res.onSuccess { rfq ->
                    showSnackbar(
                        bi(lang, "تم استلام الطلب برقم مرجعي ${rfq.referenceCode}", "Request submitted: ${rfq.referenceCode}")
                    )
                    onSubmitted(rfq)
                }.onFailure {
                    showSnackbar(bi(lang, "تعذر إرسال الطلب", "Could not submit request"))
                }
            }
        } else {
            val rfq = QuoteRequest(
                id = "rfq_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                referenceCode = "RFQ-2026-${Random.nextInt(200, 999)}",
                companyName = companyName.trim(),
                contactName = contactName.trim(),
                phone = phone.trim(),
                serviceType = serviceType.trim(),
                details = details.trim(),
                status = QuoteStatus.PENDING.raw,
                quotedAmount = 0.0,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            viewModelScope.launch {
                localSqlRepository.saveQuote(rfq)
            }
            _localQuotes.update { listOf(rfq) + it }
            showSnackbar(
                bi(lang, "تم استلام الطلب برقم مرجعي ${rfq.referenceCode}", "Request submitted: ${rfq.referenceCode}")
            )
            onSubmitted(rfq)
        }
    }

    fun respondToQuoteRequest(quote: QuoteRequest, status: QuoteStatus, quotedAmount: Double) {
        val lang = _language.value
        val updated = quote.copy(
            status = status.raw,
            quotedAmount = quotedAmount.coerceAtLeast(0.0),
            updatedAt = Timestamp.now()
        )
        viewModelScope.launch {
            localSqlRepository.saveQuote(updated)
        }
        _localQuotes.update { list ->
            list.map { if (it.referenceCode == quote.referenceCode) updated else it }
        }
        if (_authState.value.signedIn && quote.userId == _authState.value.userId && quote.id.isNotBlank()) {
            viewModelScope.launch {
                repository.respondToQuoteRequest(quote.id, status, quotedAmount)
            }
        }
        showSnackbar(
            bi(lang, "تم تحديث عرض السعر ${quote.referenceCode}", "Quote ${quote.referenceCode} updated")
        )
    }

    fun submitMerchantApplication(
        businessName: String,
        ownerName: String,
        phone: String,
        email: String,
        commercialReg: String
    ) {
        val lang = _language.value
        val app = MerchantApplication(
            id = "merch_${UUID.randomUUID().toString().take(6)}",
            businessName = businessName.trim(),
            ownerName = ownerName.trim(),
            phone = phone.trim(),
            email = email.trim(),
            commercialReg = commercialReg.trim(),
            approved = false,
            rejected = false
        )
        viewModelScope.launch {
            localSqlRepository.saveMerchant(app)
        }
        _merchantApplications.update { listOf(app) + it }
        showSnackbar(
            bi(
                lang,
                "تم إرسال طلب تسجيل التاجر بنجاح — يمكنك اعتماده من لوحة الإدارة",
                "B2B merchant application submitted — reviewable in Staff Admin"
            )
        )
    }

    fun approveMerchant(id: String) {
        val lang = _language.value
        val target = _merchantApplications.value.firstOrNull { it.id == id }
        viewModelScope.launch {
            localSqlRepository.updateMerchantDecision(id, approved = true, rejected = false)
        }
        _merchantApplications.update { list ->
            list.map { if (it.id == id) it.copy(approved = true, rejected = false) else it }
        }
        val codeHint = target?.commercialReg?.takeIf { it.isNotBlank() } ?: "SAWA-B2B-2026"
        showSnackbar(
            bi(
                lang,
                "تم اعتماد التاجر — كود فتح بوابة الجملة: $codeHint",
                "Merchant approved — B2B unlock code: $codeHint"
            )
        )
    }

    fun rejectMerchant(id: String) {
        val lang = _language.value
        viewModelScope.launch {
            localSqlRepository.updateMerchantDecision(id, approved = false, rejected = true)
        }
        _merchantApplications.update { list ->
            list.map { if (it.id == id) it.copy(approved = false, rejected = true) else it }
        }
        showSnackbar(bi(lang, "تم رفض طلب التاجر", "Merchant application rejected"))
    }

    // --- Admin: Inventory & Orders Management ---

    fun updateProductInventory(
        productId: String,
        retailPrice: Double,
        wholesalePrice: Double,
        stockQuantity: Long
    ) {
        val lang = _language.value
        val safeRetail = retailPrice.coerceIn(1.0, 100000.0)
        val safeWholesale = wholesalePrice.coerceIn(1.0, safeRetail)
        val safeStock = stockQuantity.coerceIn(0L, 100000L)
        viewModelScope.launch {
            localSqlRepository.updateProductInventory(productId, safeRetail, safeWholesale, safeStock)
        }
        _localProducts.update { list ->
            list.map {
                if (it.id == productId) {
                    it.copy(
                        price = safeRetail,
                        wholesalePrice = safeWholesale,
                        stockQuantity = safeStock,
                        stockStatus = safeStock > 0L
                    )
                } else it
            }
        }
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                productRepository.updateProductInventory(productId, safeRetail, safeWholesale, safeStock)
            }
        }
        showSnackbar(bi(lang, "تم تحديث سعر ومخزون المنتج", "Product inventory & pricing updated"))
    }

    fun addNewProduct(
        nameAr: String,
        nameEn: String,
        brand: String,
        category: String,
        retailPrice: Double,
        wholesalePrice: Double,
        stockQuantity: Long,
        warrantyMonths: Long
    ) {
        val lang = _language.value
        val safeRetail = retailPrice.coerceAtLeast(1.0)
        val safeWholesale = wholesalePrice.coerceIn(1.0, safeRetail)
        val newProduct = Product(
            id = "prod_custom_${UUID.randomUUID().toString().take(6)}",
            nameEn = nameEn.trim().ifBlank { nameAr.trim() },
            nameAr = nameAr.trim(),
            descriptionEn = "Added via SAWA Space Staff Admin with $warrantyMonths-month warranty.",
            descriptionAr = "منتج مضاف من لوحة تحكم فضاء سوا بضمان معتمد $warrantyMonths شهر.",
            price = safeRetail,
            stockStatus = stockQuantity > 0L,
            category = category,
            imageUrl = "",
            sku = "SW-NEW-${Random.nextInt(100, 999)}",
            brand = brand.trim().ifBlank { "SAWA" },
            subcategoryAr = "إصدار حديث",
            subcategoryEn = "New Arrival",
            originalPrice = safeRetail,
            wholesalePrice = safeWholesale,
            stockQuantity = stockQuantity.coerceAtLeast(0L),
            warrantyMonths = warrantyMonths.coerceAtLeast(1L),
            rating = 4.8,
            reviewCount = 1L,
            imageKey = when (category) {
                "computers" -> "laptop_pro"
                "mobiles" -> "smartphone_flagship"
                "printers" -> "printer_laser"
                "pos" -> "pos_terminal"
                "monitors" -> "monitor_4k"
                "solar" -> "solar_inverter"
                "cctv" -> "cctv_kit"
                else -> "router_wifi6"
            },
            specsAr = mapOf("الضمان" to "$warrantyMonths شهر", "الحالة" to "جديد أصلي"),
            specsEn = mapOf("Warranty" to "$warrantyMonths Months", "Condition" to "Brand New"),
            offerActive = false,
            featured = true,
            active = true
        )
        viewModelScope.launch {
            localSqlRepository.upsertProduct(newProduct)
        }
        _localProducts.update { listOf(newProduct) + it }
        if (_authState.value.signedIn) {
            viewModelScope.launch {
                productRepository.addProduct(newProduct)
            }
        }
        showSnackbar(bi(lang, "تمت إضافة المنتج إلى المتجر", "New product added to store catalog"))
    }

    fun updateOrderStatus(order: Order, newStatus: OrderStatus) {
        val lang = _language.value
        viewModelScope.launch {
            localSqlRepository.updateOrderStatus(order.orderNumber, newStatus)
        }
        _localOrders.update { list ->
            list.map {
                if (it.orderNumber == order.orderNumber) it.copy(status = newStatus.raw, updatedAt = Timestamp.now())
                else it
            }
        }
        if (_authState.value.signedIn && order.userId == _authState.value.userId && order.id.isNotBlank()) {
            viewModelScope.launch {
                repository.updateOrderStatus(order.id, newStatus)
            }
        }
        showSnackbar(
            bi(
                lang,
                "تم تحديث الطلب ${order.orderNumber} إلى ${newStatus.labelAr}",
                "Order ${order.orderNumber} updated to ${newStatus.labelEn}"
            )
        )
    }

    // --- Gemini AI Shopping Assistant ---

    fun sendAiMessage(prompt: String, attachedImages: List<Bitmap> = emptyList()) {
        if (_aiStreaming.value) return
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank() && attachedImages.isEmpty()) return

        val lang = _language.value
        val activeRole = _role.value
        val userMsg = AiChatMessage(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            fromUser = true,
            text = cleanPrompt.ifBlank {
                bi(lang, "ما هي أفضل الأجهزة المتوافقة مع هذه الصورة؟", "What matching hardware do you recommend for this photo?")
            },
            attachedImages = attachedImages
        )
        val assistantMsgId = "a_${UUID.randomUUID().toString().take(8)}"
        val placeholder = AiChatMessage(
            id = assistantMsgId,
            fromUser = false,
            text = "",
            streaming = true
        )

        val historyBefore = _aiMessages.value
        _aiMessages.value = historyBefore + userMsg + placeholder
        _aiStreaming.value = true

        val catalog = (productsState.value as? UiState.Success)?.data ?: _localProducts.value

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            try {
                geminiAssistant.streamAdvice(
                    userPrompt = cleanPrompt,
                    language = lang,
                    role = activeRole,
                    catalog = catalog,
                    cartItems = cartItems.value,
                    conversationHistory = historyBefore,
                    attachedImages = attachedImages
                ).collect { update ->
                    _aiMessages.update { msgs ->
                        msgs.map {
                            if (it.id == assistantMsgId) {
                                it.copy(
                                    text = update.accumulatedText,
                                    recommendedProductIds = update.recommendedIds,
                                    streaming = true
                                )
                            } else it
                        }
                    }
                }
                _aiMessages.update { msgs ->
                    msgs.map { if (it.id == assistantMsgId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini streaming failed", e)
                val errText = bi(
                    lang,
                    "عذراً، تعذر الاتصال بمساعد الذكاء الاصطناعي حالياً (${e.localizedMessage ?: "خطأ شبكة"}). يرجى المحاولة مجدداً.",
                    "Unable to reach SAWA AI right now (${e.localizedMessage ?: "network error"}). Please try again."
                )
                _aiMessages.update { msgs ->
                    msgs.map {
                        if (it.id == assistantMsgId) it.copy(text = errText, streaming = false, error = true)
                        else it
                    }
                }
            } finally {
                _aiStreaming.value = false
            }
        }
    }

    fun clearAiChat() {
        aiJob?.cancel()
        _aiStreaming.value = false
        _aiMessages.value = _aiMessages.value.take(1)
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        stopFirestoreSync()
        aiJob?.cancel()
    }
}
