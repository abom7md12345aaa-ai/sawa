package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.LocalAppLanguage
import com.example.data.Product
import com.example.data.t
import com.example.ui.components.ProductArtworkBanner
import java.util.Locale

@Composable
fun CompareScreen(
    allProducts: List<Product>,
    compareIds: List<String>,
    role: AppRole,
    onBack: () -> Unit,
    onRemoveCompare: (String) -> Unit,
    onClearCompare: () -> Unit,
    onLoadSampleCompare: () -> Unit,
    onAddToCart: (Product) -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    val compared = compareIds.mapNotNull { id -> allProducts.firstOrNull { it.id == id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("compare_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("compare_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("رجوع", "Back"))
                }
                Text(
                    text = t("مقارنة المنتجات (${compared.size}/4)", "Compare Products (${compared.size}/4)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (compared.isNotEmpty()) {
                TextButton(onClick = onClearCompare) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(t("مسح الكل", "Clear"))
                }
            }
        }

        if (compared.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = t("لم تقم باختيار منتجات للمقارنة بعد", "No products selected for comparison"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = t(
                        "اضغط على أيقونة المقارنة في أي بطاقة منتج لمقارنة حتى 4 أجهزة جنباً إلى جنب.",
                        "Tap the compare icon on any product card to compare up to 4 devices side-by-side."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onLoadSampleCompare,
                        modifier = Modifier.testTag("load_sample_compare_btn")
                    ) {
                        Text(t("مقارنة سريعة (3 أجهزة)", "Quick Demo Compare"))
                    }
                    OutlinedButton(onClick = onBack) {
                        Text(t("تصفح المتجر", "Browse Store"))
                    }
                }
            }
        } else {
            val allSpecKeys = compared.flatMap { it.displaySpecs(lang).keys }.distinct()
            val hScroll = rememberScrollState()

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(hScroll),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        compared.forEach { product ->
                            Card(
                                modifier = Modifier.width(210.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = product.brand,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { onRemoveCompare(product.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = t("إزالة", "Remove"), modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    ProductArtworkBanner(
                                        imageKey = product.imageKey,
                                        category = product.category,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(96.dp),
                                        iconSize = 34.dp
                                    )

                                    Text(
                                        text = product.displayName(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.height(40.dp)
                                    )

                                    HorizontalDivider()

                                    CompareRow(
                                        label = t("سعر التجزئة", "Retail"),
                                        value = "$${String.format(Locale.US, "%.0f", product.price)}"
                                    )
                                    if (role == AppRole.MERCHANT || role == AppRole.ADMIN) {
                                        CompareRow(
                                            label = t("سعر الجملة B2B", "B2B Wholesale"),
                                            value = "$${String.format(Locale.US, "%.0f", product.wholesalePrice)}"
                                        )
                                    }
                                    CompareRow(
                                        label = t("الضمان", "Warranty"),
                                        value = t("${product.warrantyMonths} شهر", "${product.warrantyMonths}m")
                                    )
                                    CompareRow(
                                        label = t("المخزون", "Stock"),
                                        value = if (product.stockStatus) t("${product.stockQuantity} متوفر", "${product.stockQuantity} left")
                                        else t("غير متوفر", "Out")
                                    )
                                    CompareRow(
                                        label = t("التقييم", "Rating"),
                                        value = "★ ${String.format(Locale.US, "%.1f", product.rating)}"
                                    )

                                    HorizontalDivider()

                                    val specs = product.displaySpecs(lang)
                                    allSpecKeys.forEach { key ->
                                        CompareRow(label = key, value = specs[key] ?: "—")
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = { onAddToCart(product) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(t("أضف للسلة", "Add to Cart"))
                                    }
                                    TextButton(
                                        onClick = { onProductClick(product.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(t("التفاصيل", "View Details"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
