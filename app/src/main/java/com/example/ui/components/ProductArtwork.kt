package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppRole
import com.example.data.LocalAppLanguage
import com.example.data.Product
import com.example.data.t
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.SawaTechBlue
import com.example.ui.theme.SawaTechBlueDeep
import com.example.ui.theme.StarGold
import java.util.Locale

@Composable
fun SawaBrandLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.sawa_brand_logo),
            contentDescription = t("شعار فضاء سوا", "SAWA Space logo"),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        )
    }
}

@Composable
fun CircuitHeroCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(SawaTechBlueDeep, SawaTechBlue, Color(0xFF1E6BB8))
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val traceColor = Color.White.copy(alpha = 0.09f)
            val accentTrace = SawaCircuitGreen.copy(alpha = 0.28f)
            val stroke = 2.2f

            // Subtle circuit-board trace lines and nodes
            drawLine(traceColor, Offset(0f, h * 0.25f), Offset(w * 0.28f, h * 0.25f), stroke, StrokeCap.Round)
            drawLine(traceColor, Offset(w * 0.28f, h * 0.25f), Offset(w * 0.36f, h * 0.42f), stroke, StrokeCap.Round)
            drawCircle(accentTrace, radius = 6f, center = Offset(w * 0.36f, h * 0.42f))

            drawLine(accentTrace, Offset(w * 0.65f, 0f), Offset(w * 0.65f, h * 0.22f), stroke, StrokeCap.Round)
            drawLine(accentTrace, Offset(w * 0.65f, h * 0.22f), Offset(w * 0.85f, h * 0.22f), stroke, StrokeCap.Round)
            drawCircle(accentTrace, radius = 7f, center = Offset(w * 0.85f, h * 0.22f))

            drawLine(traceColor, Offset(w * 0.72f, h), Offset(w * 0.72f, h * 0.68f), stroke, StrokeCap.Round)
            drawLine(traceColor, Offset(w * 0.72f, h * 0.68f), Offset(w * 0.92f, h * 0.55f), stroke, StrokeCap.Round)
            drawCircle(Color.White.copy(alpha = 0.20f), radius = 6f, center = Offset(w * 0.92f, h * 0.55f))

            drawLine(traceColor, Offset(w * 0.08f, h * 0.82f), Offset(w * 0.32f, h * 0.82f), stroke, StrokeCap.Round)
            drawCircle(accentTrace, radius = 5f, center = Offset(w * 0.32f, h * 0.82f))
        }
        content()
    }
}

fun departmentIcon(iconKey: String): ImageVector = when (iconKey) {
    "computers" -> Icons.Filled.LaptopMac
    "mobiles" -> Icons.Filled.PhoneAndroid
    "printers" -> Icons.Filled.Print
    "pos" -> Icons.Filled.PointOfSale
    "monitors" -> Icons.Filled.Monitor
    "solar" -> Icons.Filled.SolarPower
    "cctv" -> Icons.Filled.Videocam
    "networking" -> Icons.Filled.Router
    else -> Icons.Filled.Computer
}

private data class ArtworkStyle(
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val accent: Color
)

private fun artworkForKey(imageKey: String, category: String): ArtworkStyle = when (imageKey) {
    "laptop_pro" -> ArtworkStyle(Icons.Filled.LaptopMac, Color(0xFF0E3A6D), Color(0xFF1F69BA), SawaCircuitGreen)
    "desktop_pc" -> ArtworkStyle(Icons.Filled.DesktopWindows, Color(0xFF12274A), Color(0xFF28559A), Color(0xFF38BDF8))
    "laptop_business" -> ArtworkStyle(Icons.Filled.Computer, Color(0xFF1E3A5F), Color(0xFF336699), SawaCircuitGreen)
    "smartphone_flagship" -> ArtworkStyle(Icons.Filled.PhoneAndroid, Color(0xFF172554), Color(0xFF2563EB), Color(0xFF93C5FD))
    "tablet_pro" -> ArtworkStyle(Icons.Filled.TabletMac, Color(0xFF0F2942), Color(0xFF1D4ED8), Color(0xFF60A5FA))
    "powerbank_fast" -> ArtworkStyle(Icons.Filled.BatteryChargingFull, Color(0xFF14532D), Color(0xFF15803D), SawaCircuitGreen)
    "printer_laser", "printer_tank", "printer_label" -> ArtworkStyle(Icons.Filled.Print, Color(0xFF1E293B), Color(0xFF3B82F6), Color(0xFF93C5FD))
    "pos_terminal" -> ArtworkStyle(Icons.Filled.PointOfSale, Color(0xFF0B3568), Color(0xFF15549A), SawaCircuitGreen)
    "biometric_face" -> ArtworkStyle(Icons.Filled.Fingerprint, Color(0xFF064E3B), Color(0xFF0D9488), SawaCircuitGreen)
    "barcode_scanner" -> ArtworkStyle(Icons.Filled.QrCodeScanner, Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFF7DD3FC))
    "monitor_4k", "monitor_gaming" -> ArtworkStyle(Icons.Filled.Monitor, Color(0xFF111827), Color(0xFF1D4ED8), SawaCircuitGreen)
    "projector_hd" -> ArtworkStyle(Icons.Filled.Videocam, Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFFA5B4FC))
    "solar_inverter" -> ArtworkStyle(Icons.Filled.SolarPower, Color(0xFF14532D), Color(0xFF65A30D), Color(0xFFFDE047))
    "solar_battery" -> ArtworkStyle(Icons.Filled.BatteryChargingFull, Color(0xFF1B4332), Color(0xFF2D6A4F), SawaCircuitGreen)
    "solar_panel" -> ArtworkStyle(Icons.Filled.WbSunny, Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFFFACC15))
    "cctv_kit", "cctv_cam" -> ArtworkStyle(Icons.Filled.Security, Color(0xFF0F172A), Color(0xFF1E40AF), SawaCircuitGreen)
    "storage_hdd" -> ArtworkStyle(Icons.Filled.Storage, Color(0xFF3B0764), Color(0xFF6D28D9), Color(0xFFD8B4FE))
    "router_wifi6" -> ArtworkStyle(Icons.Filled.Router, Color(0xFF0F2B46), Color(0xFF15549A), SawaCircuitGreen)
    "ups_backup" -> ArtworkStyle(Icons.Filled.Power, Color(0xFF1E293B), Color(0xFF475569), Color(0xFFF59E0B))
    "keyboard_combo" -> ArtworkStyle(Icons.Filled.Keyboard, Color(0xFF111827), Color(0xFF334155), SawaCircuitGreen)
    else -> ArtworkStyle(departmentIcon(category), SawaTechBlueDeep, SawaTechBlue, SawaCircuitGreen)
}

@Composable
fun ProductArtworkBanner(
    imageKey: String,
    category: String,
    badgeText: String? = null,
    modifier: Modifier = Modifier,
    iconSize: Dp = 44.dp
) {
    val style = artworkForKey(imageKey, category)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(style.startColor, style.endColor))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val line = Color.White.copy(alpha = 0.08f)
            drawLine(line, Offset(0f, size.height * 0.2f), Offset(size.width * 0.4f, size.height * 0.2f), 2f)
            drawCircle(style.accent.copy(alpha = 0.35f), 5f, Offset(size.width * 0.4f, size.height * 0.2f))
            drawLine(line, Offset(size.width * 0.6f, size.height * 0.8f), Offset(size.width, size.height * 0.8f), 2f)
            drawCircle(style.accent.copy(alpha = 0.35f), 5f, Offset(size.width * 0.6f, size.height * 0.8f))
        }
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.14f),
            modifier = Modifier.size(iconSize + 24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                color = style.accent,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A1F00),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun ProductGridCard(
    product: Product,
    role: AppRole,
    isWishlisted: Boolean,
    isCompared: Boolean,
    onClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    onToggleCompare: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val effectivePrice = product.effectivePrice(role)
    val discountPct = if (product.originalPrice > effectivePrice) {
        (((product.originalPrice - effectivePrice) / product.originalPrice) * 100).toInt()
    } else 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                ProductArtworkBanner(
                    imageKey = product.imageKey,
                    category = product.category,
                    badgeText = when {
                        role == AppRole.MERCHANT -> t("سعر جملة B2B", "B2B Wholesale")
                        product.offerActive && discountPct > 0 -> "-$discountPct%"
                        else -> null
                    },
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 38.dp
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isCompared) SawaCircuitGreen else Color.Black.copy(alpha = 0.35f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        IconButton(
                            onClick = onToggleCompare,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("compare_btn_${product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CompareArrows,
                                contentDescription = t("مقارنة المنتج", "Compare product"),
                                tint = if (isCompared) Color(0xFF0A1F00) else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.35f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        IconButton(
                            onClick = onToggleWishlist,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("wishlist_btn_${product.id}")
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = t("المفضلة", "Wishlist"),
                                tint = if (isWishlisted) Color(0xFFF43F5E) else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", product.rating),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = product.displayName(lang),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(40.dp)
            )

            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = SawaCircuitGreen,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = t("ضمان ${product.warrantyMonths} شهر", "${product.warrantyMonths}m warranty"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "$${String.format(Locale.US, "%.0f", effectivePrice)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (role == AppRole.MERCHANT && product.price > effectivePrice) {
                        Text(
                            text = t("تجزئة: $${product.price.toInt()}", "Retail: $${product.price.toInt()}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    } else if (product.originalPrice > effectivePrice) {
                        Text(
                            text = "$${product.originalPrice.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                Button(
                    onClick = onAddToCart,
                    enabled = product.stockStatus && product.stockQuantity > 0L,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("quick_add_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = t("أضف للسلة", "Add to cart"),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
