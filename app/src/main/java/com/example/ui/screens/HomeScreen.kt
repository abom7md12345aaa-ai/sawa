package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.CatalogSeedData
import com.example.data.LocalAppLanguage
import com.example.data.Product
import com.example.data.t
import com.example.ui.components.CircuitHeroCard
import com.example.ui.components.ProductGridCard
import com.example.ui.components.departmentIcon
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.SawaTechBlue

private data class QuickPortalItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun HomeScreen(
    products: List<Product>,
    role: AppRole,
    wishlistIds: Set<String>,
    compareIds: List<String>,
    onOpenStoreCategory: (String) -> Unit,
    onOpenOffers: () -> Unit,
    onOpenServiceTab: (String) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenCompare: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onToggleCompare: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val offerProducts = products.filter { it.offerActive }.take(8)
    val featuredProducts = products.filter { it.featured }.ifEmpty { products.take(6) }

    val portals = listOf(
        QuickPortalItem(
            id = "solutions",
            titleAr = "الحلول المتكاملة",
            titleEn = "Integrated Solutions",
            subtitleAr = "شركات، POS، طاقة، كاميرات",
            subtitleEn = "Corporate, POS, Solar, CCTV",
            icon = Icons.Filled.Hub,
            accent = SawaTechBlue
        ),
        QuickPortalItem(
            id = "b2b",
            titleAr = "سوا للأعمال B2B",
            titleEn = "SAWA B2B Portal",
            subtitleAr = "أسعار جملة وطلبات كميات",
            subtitleEn = "Wholesale tiers & bulk orders",
            icon = Icons.Filled.BusinessCenter,
            accent = Color(0xFF0E7490)
        ),
        QuickPortalItem(
            id = "maintenance",
            titleAr = "الصيانة والتتبع",
            titleEn = "Repair & Tracker",
            subtitleAr = "تتبع تذكرتك SW-1001",
            subtitleEn = "Track ticket SW-1001 live",
            icon = Icons.Filled.Build,
            accent = SawaCircuitGreen
        ),
        QuickPortalItem(
            id = "almizan",
            titleAr = "برنامج الميزان",
            titleEn = "Al-Mizan Software",
            subtitleAr = "المحاسبة والمستودعات",
            subtitleEn = "Accounting & ERP editions",
            icon = Icons.Filled.AccountBalance,
            accent = Color(0xFF7C3AED)
        ),
        QuickPortalItem(
            id = "offers",
            titleAr = "العروض والباقات",
            titleEn = "Offers & Deals",
            subtitleAr = "خصومات تصل إلى 20%",
            subtitleEn = "Save up to 20% today",
            icon = Icons.Filled.LocalOffer,
            accent = Color(0xFFEA580C)
        ),
        QuickPortalItem(
            id = "about",
            titleAr = "من نحن والفروع",
            titleEn = "About & Contact",
            subtitleAr = "شركة سوا للكمبيوتر والاتصالات",
            subtitleEn = "SAWA branches & support",
            icon = Icons.Filled.Info,
            accent = Color(0xFF334155)
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Circuit-Board Hero Banner
        item {
            CircuitHeroCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(
                        color = SawaCircuitGreen,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (role == AppRole.MERCHANT) {
                                t("بوابة التجار B2B — أسعار الجملة مفعّلة", "B2B Merchant Mode — Wholesale Unlocked")
                            } else {
                                t("شركة سوا للكمبيوتر والاتصالات", "SAWA Computers & Telecom")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0A1F00),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = t(
                            "فضاء سوا للتقنية والحلول المتكاملة",
                            "SAWA Space for Tech & Integrated Solutions"
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = t(
                            "8 أقسام تقنية متكاملة، أسعار جملة للتجار، تتبع فوري للصيانة، وبرنامج الميزان المحاسبي في منصة واحدة.",
                            "8 tech departments, B2B wholesale tiers, live repair tracking, and Al-Mizan accounting software in one unified platform."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onOpenStoreCategory("all") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SawaCircuitGreen,
                                contentColor = Color(0xFF0B2200)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_browse_store_btn")
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("تصفح المتجر", "Shop Store"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenAiAssistant,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_ai_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("مساعد سوا AI", "SAWA AI"))
                        }
                    }
                }
            }
        }

        // 2. Quick Access Portals (Solutions, B2B, Maintenance, Al-Mizan, Offers, About)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t("بوابات وخدمات فضاء سوا", "SAWA Space Portals & Services"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (compareIds.isNotEmpty()) {
                        TextButton(onClick = onOpenCompare) {
                            Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(t("مقارنة (${compareIds.size})", "Compare (${compareIds.size})"))
                        }
                    }
                }

                portals.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("portal_card_${item.id}")
                                    .clickable {
                                        if (item.id == "offers") onOpenOffers()
                                        else onOpenServiceTab(item.id)
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = item.accent.copy(alpha = 0.14f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = item.accent,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang.code == "AR") item.titleAr else item.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (lang.code == "AR") item.subtitleAr else item.subtitleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Eight Core E-Commerce Departments
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t("أقسام المتجر الثمانية", "8 Core Departments"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onOpenStoreCategory("all") }) {
                        Text(t("عرض الكل", "View All"))
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CatalogSeedData.departments, key = { it.id }) { dept ->
                        Card(
                            modifier = Modifier
                                .width(138.dp)
                                .testTag("dept_card_${dept.id}")
                                .clickable { onOpenStoreCategory(dept.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = departmentIcon(dept.iconKey),
                                            contentDescription = dept.name(lang),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = dept.name(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Hot Offers Carousel
        if (offerProducts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t("أقوى عروض فضاء سوا", "Hot SAWA Offers & Deals"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onOpenOffers) {
                            Text(t("كل العروض", "All Offers"))
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(offerProducts, key = { it.id }) { product ->
                            ProductGridCard(
                                product = product,
                                role = role,
                                isWishlisted = product.id in wishlistIds,
                                isCompared = product.id in compareIds,
                                onClick = { onProductClick(product.id) },
                                onToggleWishlist = { onToggleWishlist(product) },
                                onToggleCompare = { onToggleCompare(product.id) },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.width(196.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Featured Products Grid
        item {
            Text(
                text = t("أجهزة مختارة لك", "Featured Hardware"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(featuredProducts.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { product ->
                    ProductGridCard(
                        product = product,
                        role = role,
                        isWishlisted = product.id in wishlistIds,
                        isCompared = product.id in compareIds,
                        onClick = { onProductClick(product.id) },
                        onToggleWishlist = { onToggleWishlist(product) },
                        onToggleCompare = { onToggleCompare(product.id) },
                        onAddToCart = { onAddToCart(product) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
