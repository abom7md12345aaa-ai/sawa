package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.CatalogSeedData
import com.example.data.LocalAppLanguage
import com.example.data.Product
import com.example.data.t
import com.example.ui.components.ProductArtworkBanner
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.StarGold
import java.util.Locale

@Composable
fun ProductDetailScreen(
    product: Product?,
    role: AppRole,
    isWishlisted: Boolean,
    isCompared: Boolean,
    onBack: () -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onToggleCompare: (String) -> Unit,
    onAddToCart: (Product, Long) -> Unit,
    onSubmitBulkQuote: (companyName: String, contactName: String, phone: String, serviceType: String, details: String) -> Unit,
    onAskAi: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current

    if (product == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(t("المنتج غير موجود", "Product not found"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text(t("عودة", "Go Back")) }
        }
        return
    }

    var quantity by remember(product.id) { mutableLongStateOf(1L) }
    var showBulkQuoteDialog by remember { mutableStateOf(false) }

    val effectivePrice = product.effectivePrice(role)
    val specs = product.displaySpecs(lang)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("product_detail_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top action row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("رجوع", "Back"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onToggleCompare(product.id) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("detail_compare_btn")
                    ) {
                        Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isCompared) t("بالمقارنة", "Compared") else t("مقارنة", "Compare"))
                    }
                    IconButton(
                        onClick = { onToggleWishlist(product) },
                        modifier = Modifier.testTag("detail_wishlist_btn")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = t("المفضلة", "Wishlist"),
                            tint = if (isWishlisted) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Artwork hero
        item {
            ProductArtworkBanner(
                imageKey = product.imageKey,
                category = product.category,
                badgeText = if (role == AppRole.MERCHANT) {
                    t("سعر التاجر B2B", "B2B Wholesale Price")
                } else if (product.offerActive) {
                    t("عرض خاص", "Special Offer")
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                iconSize = 68.dp
            )
        }

        // Header info + badges
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${product.brand} • ${CatalogSeedData.departmentName(product.category, lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "SKU: ${product.sku}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = product.displayName(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = SawaCircuitGreen, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = t("ضمان ${product.warrantyMonths} شهر", "${product.warrantyMonths}-Month Warranty"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = if (product.stockStatus && product.stockQuantity > 0) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (product.stockStatus && product.stockQuantity > 0) {
                                    t("متوفر (${product.stockQuantity})", "In Stock (${product.stockQuantity})")
                                } else {
                                    t("نفد المخزون", "Out of Stock")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.1f", product.rating)} (${product.reviewCount})",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Pricing Card (Retail + B2B Wholesale)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (role == AppRole.MERCHANT) t("سعر الجملة للتجار (B2B)", "B2B Wholesale Price")
                            else t("سعر التجزئة", "Retail Price"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", effectivePrice)}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (product.originalPrice > effectivePrice) {
                                Text(
                                    text = "$${String.format(Locale.US, "%.0f", product.originalPrice)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                        if (role == AppRole.ADMIN && product.wholesalePrice > 0.0) {
                            Text(
                                text = t(
                                    "سعر الجملة للتجار المعتمدين: $${product.wholesalePrice.toInt()}",
                                    "B2B Merchant Tier: $${product.wholesalePrice.toInt()}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Quantity Stepper
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (quantity > 1L) quantity-- },
                            modifier = Modifier.testTag("detail_qty_minus")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = t("إنقاص", "Decrease"))
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = { if (quantity < product.stockQuantity.coerceAtLeast(1L)) quantity++ },
                            modifier = Modifier.testTag("detail_qty_plus")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = t("زيادة", "Increase"))
                        }
                    }
                }
            }
        }

        // Description
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = t("الوصف التفصيلي", "Overview"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = product.displayDescription(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Technical Specifications Table
        if (specs.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = t("المواصفات التقنية", "Technical Specifications"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        specs.entries.forEachIndexed { index, (k, v) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = k,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = v,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (index < specs.size - 1) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }

        // Action CTAs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onAddToCart(product, quantity) },
                    enabled = product.stockStatus && product.stockQuantity > 0L,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_add_to_cart_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = t(
                            "أضف إلى السلة — $${String.format(Locale.US, "%.2f", effectivePrice * quantity)}",
                            "Add to Cart — $${String.format(Locale.US, "%.2f", effectivePrice * quantity)}"
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showBulkQuoteDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detail_bulk_quote_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t("طلب عرض كمية", "Bulk Quote"))
                    }
                    Button(
                        onClick = { onAskAi(product) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detail_ask_ai_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t("اسأل الذكاء AI", "Ask SAWA AI"))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showBulkQuoteDialog) {
        var company by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var qtyNotes by remember { mutableStateOf("10x ${product.nameEn}") }

        AlertDialog(
            onDismissRequest = { showBulkQuoteDialog = false },
            title = { Text(t("طلب عرض سعر كمية (B2B)", "Request Bulk Quote (RFQ)")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = product.displayName(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text(t("اسم الشركة / المؤسسة", "Company Name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text(t("اسم المسؤول", "Contact Person")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(t("رقم الهاتف", "Phone Number")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qtyNotes,
                        onValueChange = { qtyNotes = it },
                        label = { Text(t("الكمية والملاحظات", "Quantity & Notes")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (company.isNotBlank() && phone.isNotBlank()) {
                            onSubmitBulkQuote(
                                company,
                                contact.ifBlank { company },
                                phone,
                                "Bulk Product Quote (${product.sku})",
                                qtyNotes
                            )
                            showBulkQuoteDialog = false
                        }
                    }
                ) {
                    Text(t("إرسال الطلب", "Submit RFQ"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkQuoteDialog = false }) {
                    Text(t("إلغاء", "Cancel"))
                }
            }
        )
    }
}
