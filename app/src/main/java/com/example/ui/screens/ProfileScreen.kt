package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.LocalAppLanguage
import com.example.data.MaintenanceTicket
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.QuoteRequest
import com.example.data.QuoteStatus
import com.example.data.RepairStage
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.example.data.t
import com.example.viewmodel.AuthUiState
import java.util.Locale

@Composable
fun ProfileScreen(
    authState: AuthUiState,
    userProfile: UserProfile?,
    role: AppRole,
    orders: List<Order>,
    wishlistItems: List<WishlistItem>,
    compareCount: Int,
    tickets: List<MaintenanceTicket>,
    quotes: List<QuoteRequest>,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onSaveAddress: (String, String, String, String, String) -> Unit,
    onOpenOrderHistory: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenServiceTab: (String) -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        t("الملف والعنوان", "Profile & Address"),
        t("طلباتي (${orders.size})", "Orders (${orders.size})"),
        t("المفضلة (${wishlistItems.size})", "Wishlist (${wishlistItems.size})"),
        t("الصيانة و RFQs", "Tickets & RFQs")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account Header Card (Optional Google Sign-In)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (authState.signedIn) authState.displayName
                                    else t("وضع الزائر (حساب قوقل اختياري)", "Guest Mode (Google Sign-In Optional)"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (authState.signedIn) authState.email
                                    else t("سجّل دخولك لمزامنة السلة والطلبات سحابياً", "Sign in optionally to sync cart & orders to Cloud"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (authState.signedIn) {
                            OutlinedButton(
                                onClick = onSignOutClick,
                                modifier = Modifier.weight(1f).testTag("profile_sign_out_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(t("تسجيل الخروج", "Sign Out"))
                            }
                        } else {
                            Button(
                                onClick = onSignInClick,
                                modifier = Modifier.weight(1f).testTag("profile_sign_in_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(t("تسجيل الدخول بقوقل", "Sign in with Google"))
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenCompare,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("المقارنة ($compareCount)", "Compare ($compareCount)"))
                        }
                    }

                    if (role == AppRole.ADMIN) {
                        Button(
                            onClick = onOpenAdmin,
                            modifier = Modifier.fillMaxWidth().testTag("profile_open_admin_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(t("فتح لوحة تحكم الموظفين والإدارة", "Open Staff Admin Dashboard"))
                        }
                    }
                }
            }
        }

        // Dashboard Tab Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.indices.toList()) { idx ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(tabs[idx]) },
                        modifier = Modifier.testTag("profile_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    var name by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
                    var address by remember(userProfile) { mutableStateOf(userProfile?.defaultAddress ?: "") }
                    var city by remember(userProfile) { mutableStateOf(userProfile?.defaultCity ?: "") }
                    var postal by remember(userProfile) { mutableStateOf(userProfile?.defaultPostalCode ?: "") }
                    var phone by remember(userProfile) { mutableStateOf(userProfile?.defaultPhone ?: "") }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = t("العنوان الافتراضي المحفوظ", "Saved Shipping Address"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text(t("الاسم", "Name")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text(t("رقم الهاتف", "Phone")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text(t("العنوان", "Address")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = { Text(t("المدينة", "City")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = postal,
                                    onValueChange = { postal = it },
                                    label = { Text(t("الرمز", "Postal")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.7f)
                                )
                            }
                            Button(
                                onClick = { onSaveAddress(name, address, city, postal, phone) },
                                modifier = Modifier.fillMaxWidth().testTag("save_address_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(t("حفظ العنوان", "Save Address"))
                            }
                        }
                    }
                }
            }

            1 -> {
                if (orders.isEmpty()) {
                    item {
                        Text(t("لا توجد طلبات مسجلة", "No orders yet"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(orders, key = { it.orderNumber }) { order ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenOrderHistory() },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(order.orderNumber, fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(order.trackingCode, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "$${String.format(Locale.US, "%.2f", order.totalAmount)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        OrderStatus.fromRaw(order.status).label(lang),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (wishlistItems.isEmpty()) {
                    item {
                        Text(
                            t("قائمة المفضلة فارغة — اضغط على القلب في أي منتج لحفظه هنا.", "Your wishlist is empty."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(wishlistItems, key = { it.productId }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onProductClick(item.productId) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(item.displayName(lang), fontWeight = FontWeight.SemiBold)
                                        Text(item.brand, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(
                                    "$${String.format(Locale.US, "%.0f", item.unitPrice)}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(t("تذاكر الصيانة", "My Maintenance Tickets"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { onOpenServiceTab("maintenance") }) {
                                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t("تتبع / فتح تذكرة", "Track / New"))
                            }
                        }
                        tickets.forEach { ticket ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(ticket.ticketNumber, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(RepairStage.fromRaw(ticket.stage).label(lang), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Text(ticket.deviceType, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text(ticket.technicianNotes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(t("طلبات عروض الأسعار RFQs", "My Quote Requests (RFQs)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { onOpenServiceTab("solutions") }) {
                                Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t("طلب جديد", "New RFQ"))
                            }
                        }
                        quotes.forEach { rfq ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(rfq.referenceCode, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(QuoteStatus.fromRaw(rfq.status).label(lang), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Text("${rfq.companyName} — ${rfq.serviceType}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    if (rfq.quotedAmount > 0.0) {
                                        Text(
                                            t("العرض المالي: $${rfq.quotedAmount.toInt()}", "Quoted Amount: $${rfq.quotedAmount.toInt()}"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
