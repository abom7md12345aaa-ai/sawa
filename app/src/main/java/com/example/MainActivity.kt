package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.AppLanguage
import com.example.data.AppRole
import com.example.data.CatalogSeedData
import com.example.data.UiState
import com.example.data.t
import com.example.firebase.configureAppCheck
import com.example.ui.components.SawaBrandLogoMark
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrderHistoryScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ServicesPortalsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.SawaSpaceTheme
import com.example.viewmodel.ShopPulseViewModel

const val ROUTE_HOME = "home"
const val ROUTE_STORE = "store"
const val ROUTE_SERVICES = "services"
const val ROUTE_AI = "ai_assistant"
const val ROUTE_CART = "cart"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_COMPARE = "compare"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ADMIN = "admin"
const val ROUTE_AUTH = "auth"
const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}"
const val ROUTE_CHECKOUT = "checkout"
const val ROUTE_ORDER_CONFIRMATION = "order_confirmation"
const val ROUTE_ORDER_HISTORY = "order_history"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // MUST remain the first initialization call for Firebase AI Logic App Check
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val viewModel: ShopPulseViewModel = viewModel()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            SawaSpaceTheme(language = language, themeMode = themeMode) {
                SawaSpaceApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestinationItem(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
private fun SawaSpaceApp(viewModel: ShopPulseViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val role by viewModel.role.collectAsStateWithLifecycle()
    val adminUnlocked by viewModel.adminUnlocked.collectAsStateWithLifecycle()
    val b2bUnlocked by viewModel.b2bUnlocked.collectAsStateWithLifecycle()
    val activeMerchantCode by viewModel.activeMerchantCode.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val compareIds by viewModel.compareProductIds.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()
    val wishlistItems by viewModel.wishlistItems.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val latestOrder by viewModel.latestPlacedOrder.collectAsStateWithLifecycle()
    val checkoutBusy by viewModel.checkoutBusy.collectAsStateWithLifecycle()
    val tickets by viewModel.maintenanceTickets.collectAsStateWithLifecycle()
    val quotes by viewModel.quoteRequests.collectAsStateWithLifecycle()
    val merchants by viewModel.merchantApplications.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiStreaming by viewModel.aiStreaming.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val sqlDatabaseStats by viewModel.sqlDatabaseStats.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()

    var activeServiceTab by remember { mutableStateOf("solutions") }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val allProducts = (productsState as? UiState.Success)?.data ?: CatalogSeedData.defaultProducts

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val primaryNavItems = remember(role, adminUnlocked, cartCount) {
        listOf(
            NavDestinationItem(ROUTE_HOME, "الرئيسية", "Home", Icons.Filled.Home),
            NavDestinationItem(ROUTE_STORE, "المتجر", "Store", Icons.Filled.Storefront),
            if (adminUnlocked && role == AppRole.ADMIN) {
                NavDestinationItem(ROUTE_ADMIN, "الإدارة", "Admin", Icons.Filled.AdminPanelSettings)
            } else {
                NavDestinationItem(ROUTE_SERVICES, "الخدمات", "Portals", Icons.Filled.Hub)
            },
            NavDestinationItem(ROUTE_CART, "السلة", "Cart", Icons.Filled.ShoppingCart, badgeCount = cartCount),
            NavDestinationItem(ROUTE_SETTINGS, "الإعدادات", "Settings", Icons.Filled.Settings)
        )
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                SawaTopHeader(
                    language = language,
                    role = role,
                    compareCount = compareIds.size,
                    signedIn = authState.signedIn,
                    onOpenSettings = { navigateTopLevel(ROUTE_SETTINGS) },
                    onOpenAi = { navigateTopLevel(ROUTE_AI) },
                    onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                    onOpenProfile = { navigateTopLevel(ROUTE_PROFILE) },
                    onLogoClick = { navigateTopLevel(ROUTE_HOME) }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                        primaryNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    if (item.badgeCount > 0) {
                                        BadgedBox(badge = { Badge { Text(item.badgeCount.toString()) } }) {
                                            Icon(item.icon, contentDescription = item.labelEn)
                                        }
                                    } else {
                                        Icon(item.icon, contentDescription = item.labelEn)
                                    }
                                },
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.AR) item.labelAr else item.labelEn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        primaryNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    if (item.badgeCount > 0) {
                                        BadgedBox(badge = { Badge { Text(item.badgeCount.toString()) } }) {
                                            Icon(item.icon, contentDescription = item.labelEn)
                                        }
                                    } else {
                                        Icon(item.icon, contentDescription = item.labelEn)
                                    }
                                },
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.AR) item.labelAr else item.labelEn,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                products = allProducts,
                                role = role,
                                wishlistIds = wishlistIds,
                                compareIds = compareIds,
                                onOpenStoreCategory = { catId ->
                                    viewModel.selectCategory(catId)
                                    navigateTopLevel(ROUTE_STORE)
                                },
                                onOpenOffers = {
                                    viewModel.selectOffersOnly(true)
                                    navigateTopLevel(ROUTE_STORE)
                                },
                                onOpenServiceTab = { tab ->
                                    activeServiceTab = tab
                                    navigateTopLevel(ROUTE_SERVICES)
                                },
                                onOpenAiAssistant = { navigateTopLevel(ROUTE_AI) },
                                onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                                onProductClick = { id -> navController.navigate("product_detail/$id") },
                                onToggleWishlist = { viewModel.toggleWishlist(it) },
                                onToggleCompare = { viewModel.toggleCompare(it) },
                                onAddToCart = { viewModel.addToCart(it, 1L) }
                            )
                        }

                        composable(ROUTE_STORE) {
                            SearchScreen(
                                allProducts = allProducts,
                                filteredProducts = filteredProducts,
                                filter = searchFilter,
                                searchHistory = searchHistory,
                                role = role,
                                wishlistIds = wishlistIds,
                                compareIds = compareIds,
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onSubmitSearch = { viewModel.submitSearchQuery(it) },
                                onSelectRecentSearch = { viewModel.selectRecentSearch(it) },
                                onDeleteSearchHistoryItem = { viewModel.deleteSearchHistoryItem(it) },
                                onClearSearchHistory = { viewModel.clearSearchHistory() },
                                onCategorySelect = { cat, sub -> viewModel.selectCategory(cat, sub) },
                                onOffersToggle = { viewModel.selectOffersOnly(it) },
                                onInStockToggle = { viewModel.toggleInStockOnly(it) },
                                onBrandSelect = { viewModel.updateBrandFilter(it) },
                                onPriceRangeChange = { min, max -> viewModel.updatePriceRange(min, max) },
                                onSortSelect = { viewModel.updateSortOption(it) },
                                onResetFilters = { viewModel.resetFilters() },
                                onProductClick = { id -> navController.navigate("product_detail/$id") },
                                onToggleWishlist = { viewModel.toggleWishlist(it) },
                                onToggleCompare = { viewModel.toggleCompare(it) },
                                onAddToCart = { viewModel.addToCart(it, 1L) }
                            )
                        }

                        composable(ROUTE_SERVICES) {
                            ServicesPortalsScreen(
                                selectedTab = activeServiceTab,
                                onSelectTab = { activeServiceTab = it },
                                role = role,
                                b2bUnlocked = b2bUnlocked,
                                activeMerchantCode = activeMerchantCode,
                                onSwitchToB2b = { viewModel.setRole(AppRole.MERCHANT) },
                                onUnlockB2bWithCode = { viewModel.unlockB2bWithCode(it) },
                                onLockB2b = { viewModel.lockB2bSession() },
                                products = allProducts,
                                tickets = tickets,
                                onLookupTicket = { num, ph -> viewModel.lookupTicket(num, ph) },
                                onSubmitTicket = { n, p, d, sn, iss, cb ->
                                    viewModel.submitMaintenanceTicket(n, p, d, sn, iss, cb)
                                },
                                onSubmitQuote = { c, ct, p, s, dt ->
                                    viewModel.submitQuoteRequest(c, ct, p, s, dt)
                                },
                                onSubmitMerchant = { b, o, p, e, cr ->
                                    viewModel.submitMerchantApplication(b, o, p, e, cr)
                                }
                            )
                        }

                        composable(ROUTE_AI) {
                            AiAssistantScreen(
                                messages = aiMessages,
                                catalog = allProducts,
                                role = role,
                                isStreaming = aiStreaming,
                                onSendMessage = { prompt, imgs -> viewModel.sendAiMessage(prompt, imgs) },
                                onClearChat = { viewModel.clearAiChat() },
                                onProductClick = { id -> navController.navigate("product_detail/$id") }
                            )
                        }

                        composable(ROUTE_CART) {
                            CartScreen(
                                cartItems = cartItems,
                                role = role,
                                onUpdateQuantity = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                                onRemoveItem = { viewModel.removeCartItem(it) },
                                onProductClick = { id -> navController.navigate("product_detail/$id") },
                                onProceedToCheckout = { navController.navigate(ROUTE_CHECKOUT) },
                                onBrowseStore = { navigateTopLevel(ROUTE_STORE) }
                            )
                        }

                        composable(ROUTE_COMPARE) {
                            CompareScreen(
                                allProducts = allProducts,
                                compareIds = compareIds,
                                role = role,
                                onBack = { navController.popBackStack() },
                                onRemoveCompare = { viewModel.toggleCompare(it) },
                                onClearCompare = { viewModel.clearCompare() },
                                onLoadSampleCompare = {
                                    allProducts.take(3).forEach { prod ->
                                        if (prod.id !in compareIds) viewModel.toggleCompare(prod.id)
                                    }
                                },
                                onAddToCart = { viewModel.addToCart(it, 1L) },
                                onProductClick = { id -> navController.navigate("product_detail/$id") }
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                authState = authState,
                                userProfile = userProfile,
                                role = role,
                                orders = orders,
                                wishlistItems = wishlistItems,
                                compareCount = compareIds.size,
                                tickets = tickets,
                                quotes = quotes,
                                onSignInClick = { navController.navigate(ROUTE_AUTH) },
                                onSignOutClick = {
                                    signOutUser(credentialManager, scope) {
                                        viewModel.showSnackbar(
                                            if (language == AppLanguage.AR) "تم تسجيل الخروج — أنت الآن في وضع الزائر"
                                            else "Signed out — Guest Mode active"
                                        )
                                    }
                                },
                                onSaveAddress = { n, a, c, p, ph ->
                                    viewModel.updateShippingDefaults(n, a, c, p, ph)
                                },
                                onOpenOrderHistory = { navController.navigate(ROUTE_ORDER_HISTORY) },
                                onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                                onOpenAdmin = { navigateTopLevel(ROUTE_ADMIN) },
                                onOpenServiceTab = { tab ->
                                    activeServiceTab = tab
                                    navigateTopLevel(ROUTE_SERVICES)
                                },
                                onProductClick = { id -> navController.navigate("product_detail/$id") }
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                language = language,
                                themeMode = themeMode,
                                role = role,
                                adminUnlocked = adminUnlocked,
                                b2bUnlocked = b2bUnlocked,
                                activeMerchantCode = activeMerchantCode,
                                authState = authState,
                                sqlStats = sqlDatabaseStats,
                                onSelectThemeMode = { viewModel.setThemeMode(it) },
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onSwitchToCustomer = { viewModel.setRole(AppRole.CUSTOMER) },
                                onSwitchToB2b = { viewModel.setRole(AppRole.MERCHANT) },
                                onUnlockB2bWithCode = { viewModel.unlockB2bWithCode(it) },
                                onLockB2b = { viewModel.lockB2bSession() },
                                onUnlockAdminWithPin = { viewModel.unlockAdminWithPin(it) },
                                onUpdateAdminPin = { currentPin, newPin ->
                                    viewModel.updateAdminPin(currentPin, newPin)
                                },
                                onLockAdmin = { viewModel.lockAdminSession() },
                                onOpenAdminDashboard = {
                                    viewModel.setRole(AppRole.ADMIN)
                                    navigateTopLevel(ROUTE_ADMIN)
                                },
                                onOpenB2bRegistration = {
                                    activeServiceTab = "b2b"
                                    navigateTopLevel(ROUTE_SERVICES)
                                },
                                onOpenProfile = { navigateTopLevel(ROUTE_PROFILE) }
                            )
                        }

                        composable(ROUTE_ADMIN) {
                            if (adminUnlocked) {
                                AdminDashboardScreen(
                                    products = allProducts,
                                    orders = orders,
                                    tickets = tickets,
                                    quotes = quotes,
                                    merchants = merchants,
                                    b2bUnlocked = b2bUnlocked,
                                    onToggleDeviceB2bAccess = { viewModel.setB2bAccessFromAdmin(it) },
                                    onLockAdmin = {
                                        viewModel.lockAdminSession()
                                        navigateTopLevel(ROUTE_HOME)
                                    },
                                    onUpdateInventory = { id, r, w, s -> viewModel.updateProductInventory(id, r, w, s) },
                                    onAddProduct = { ar, en, br, cat, r, w, s, war ->
                                        viewModel.addNewProduct(ar, en, br, cat, r, w, s, war)
                                    },
                                    onUpdateOrderStatus = { order, st -> viewModel.updateOrderStatus(order, st) },
                                    onUpdateTicket = { tk, st, tech, notes, cost ->
                                        viewModel.updateMaintenanceTicket(tk, st, tech, notes, cost)
                                    },
                                    onApproveMerchant = { viewModel.approveMerchant(it) },
                                    onRejectMerchant = { viewModel.rejectMerchant(it) },
                                    onRespondQuote = { rfq, st, amt -> viewModel.respondToQuoteRequest(rfq, st, amt) }
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(44.dp)
                                            )
                                            Text(
                                                text = t("بوابة الإدارة مقفلة برمز PIN", "Management Portal is PIN Locked"),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = t(
                                                    "للوصول إلى لوحة تحكم الإدارة، افتح الإعدادات وأدخل رمز الدخول السري PIN.",
                                                    "Open Settings and enter the secret Management PIN to unlock Staff Admin."
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Button(
                                                onClick = { navigateTopLevel(ROUTE_SETTINGS) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.testTag("admin_locked_go_settings_btn")
                                            ) {
                                                Text(t("الذهاب إلى الإعدادات", "Go to Settings"), fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        composable(ROUTE_AUTH) {
                            AuthScreen(
                                isSigningIn = isSigningIn,
                                errorMessage = authError,
                                onGoogleSignInClick = {
                                    isSigningIn = true
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            navController.popBackStack()
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authError = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            isSigningIn = false
                                        }
                                    )
                                },
                                onContinueAsGuest = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { entry ->
                            val productId = entry.arguments?.getString("productId").orEmpty()
                            val product = viewModel.findProductById(productId)
                            ProductDetailScreen(
                                product = product,
                                role = role,
                                isWishlisted = productId in wishlistIds,
                                isCompared = productId in compareIds,
                                onBack = { navController.popBackStack() },
                                onToggleWishlist = { viewModel.toggleWishlist(it) },
                                onToggleCompare = { viewModel.toggleCompare(it) },
                                onAddToCart = { prod, qty -> viewModel.addToCart(prod, qty) },
                                onSubmitBulkQuote = { c, ct, p, s, dt ->
                                    viewModel.submitQuoteRequest(c, ct, p, s, dt)
                                },
                                onAskAi = { prod ->
                                    val q = if (language == AppLanguage.AR) {
                                        "أعطني تفاصيل وتوصيات حول ${prod.nameAr} وما يناسبه من ملحقات."
                                    } else {
                                        "Tell me more about ${prod.nameEn} and compatible accessories."
                                    }
                                    viewModel.sendAiMessage(q, emptyList())
                                    navigateTopLevel(ROUTE_AI)
                                }
                            )
                        }

                        composable(ROUTE_CHECKOUT) {
                            CheckoutScreen(
                                cartItems = cartItems,
                                userProfile = userProfile,
                                role = role,
                                isBusy = checkoutBusy,
                                onBack = { navController.popBackStack() },
                                onPlaceOrder = { name, addr, city, post, phone, pay ->
                                    viewModel.placeOrder(name, addr, city, post, phone, pay) {
                                        navController.navigate(ROUTE_ORDER_CONFIRMATION) {
                                            popUpTo(ROUTE_CART) { inclusive = false }
                                        }
                                    }
                                }
                            )
                        }

                        composable(ROUTE_ORDER_CONFIRMATION) {
                            OrderConfirmationScreen(
                                order = latestOrder,
                                onViewOrders = { navController.navigate(ROUTE_ORDER_HISTORY) },
                                onContinueShopping = { navigateTopLevel(ROUTE_HOME) }
                            )
                        }

                        composable(ROUTE_ORDER_HISTORY) {
                            OrderHistoryScreen(
                                orders = orders,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SawaTopHeader(
    language: AppLanguage,
    role: AppRole,
    compareCount: Int,
    signedIn: Boolean,
    onOpenSettings: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogoClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Logo + Bilingual Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.clickable(onClick = onLogoClick)
                ) {
                    SawaBrandLogoMark(size = 34.dp)
                    Column {
                        Text(
                            text = t("فضاء سوا", "SAWA Space"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (language == AppLanguage.AR) "SAWA Space" else "فضاء سوا",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Controls: Active Portal Badge (B2B/Admin only -> opens Settings), SAWA AI, Compare, Account
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (role != AppRole.CUSTOMER) {
                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(10.dp),
                            color = when (role) {
                                AppRole.MERCHANT -> SawaCircuitGreen.copy(alpha = 0.25f)
                                AppRole.ADMIN -> MaterialTheme.colorScheme.primaryContainer
                                AppRole.CUSTOMER -> MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.testTag("active_portal_badge")
                        ) {
                            Text(
                                text = role.label(language),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // SAWA AI Assistant Quick Access
                    IconButton(
                        onClick = onOpenAi,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_ai_btn")
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = t("مساعد سوا الذكي", "SAWA AI"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Compare Icon with Badge
                    IconButton(
                        onClick = onOpenCompare,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_compare_btn")
                    ) {
                        if (compareCount > 0) {
                            BadgedBox(badge = { Badge { Text(compareCount.toString()) } }) {
                                Icon(Icons.Filled.CompareArrows, contentDescription = t("المقارنة", "Compare"), modifier = Modifier.size(20.dp))
                            }
                        } else {
                            Icon(Icons.Filled.CompareArrows, contentDescription = t("المقارنة", "Compare"), modifier = Modifier.size(20.dp))
                        }
                    }

                    // Account / Profile Icon
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("header_profile_btn")
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = t("حسابي", "Account"),
                            tint = if (signedIn) SawaCircuitGreen else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
