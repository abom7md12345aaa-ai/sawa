package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogSeedData
import com.example.data.LocalAppLanguage
import com.example.data.MaintenanceTicket
import com.example.data.MerchantApplication
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Product
import com.example.data.QuoteRequest
import com.example.data.QuoteStatus
import com.example.data.RepairStage
import com.example.data.t
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.SawaTechBlue
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    products: List<Product>,
    orders: List<Order>,
    tickets: List<MaintenanceTicket>,
    quotes: List<QuoteRequest>,
    merchants: List<MerchantApplication>,
    b2bUnlocked: Boolean,
    onToggleDeviceB2bAccess: (Boolean) -> Unit,
    onLockAdmin: () -> Unit,
    onUpdateInventory: (String, Double, Double, Long) -> Unit,
    onAddProduct: (String, String, String, String, Double, Double, Long, Long) -> Unit,
    onUpdateOrderStatus: (Order, OrderStatus) -> Unit,
    onUpdateTicket: (MaintenanceTicket, RepairStage, String, String, Double) -> Unit,
    onApproveMerchant: (String) -> Unit,
    onRejectMerchant: (String) -> Unit,
    onRespondQuote: (QuoteRequest, QuoteStatus, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    var selectedSection by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingTicket by remember { mutableStateOf<MaintenanceTicket?>(null) }
    var respondingQuote by remember { mutableStateOf<QuoteRequest?>(null) }

    val sections = listOf(
        Pair(t("نظرة عامة KPIs", "Overview KPIs"), Icons.Filled.Dashboard),
        Pair(t("المخزون (${products.size})", "Inventory (${products.size})"), Icons.Filled.Inventory),
        Pair(t("الطلبات (${orders.size})", "Orders (${orders.size})"), Icons.Filled.ReceiptLong),
        Pair(t("الصيانة (${tickets.size})", "Tickets (${tickets.size})"), Icons.Filled.Build),
        Pair(t("B2B و RFQs", "B2B & RFQs"), Icons.Filled.BusinessCenter)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen")
    ) {
        // Admin Header Strip
        Surface(color = SawaTechBlue, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SawaCircuitGreen)
                Text(
                    text = t("لوحة تحكم الإدارة (Admin)", "Staff Admin Dashboard"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onLockAdmin,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("admin_header_lock_btn")
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(t("قفل", "Lock"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections.indices.toList()) { idx ->
                FilterChip(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    leadingIcon = { Icon(sections[idx].second, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(sections[idx].first) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedSection) {
                // 1. Overview KPIs
                0 -> {
                    val totalSales = orders.sumOf { it.totalAmount }
                    val activeOrders = orders.count { it.status != OrderStatus.DELIVERED.raw && it.status != OrderStatus.CANCELLED.raw }
                    val openTickets = tickets.count { it.stage != RepairStage.READY.raw }
                    val pendingQuotes = quotes.count { it.status == QuoteStatus.PENDING.raw }
                    val lowStock = products.filter { it.stockQuantity <= 10L }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(
                                title = t("إجمالي المبيعات", "Total Sales"),
                                value = "$${String.format(Locale.US, "%.0f", totalSales)}",
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = t("الطلبات النشطة", "Active Orders"),
                                value = activeOrders.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(
                                title = t("تذاكر الصيانة المفتوحة", "Open Repair Tickets"),
                                value = openTickets.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = t("عروض B2B قيد الانتظار", "Pending B2B Quotes"),
                                value = pendingQuotes.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                    Text(
                                        text = t("تنبيهات المخزون المنخفض (${lowStock.size})", "Low Stock Alerts (${lowStock.size})"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                lowStock.forEach { prod ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(prod.displayName(lang), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Text(
                                            text = t("متبقي ${prod.stockQuantity}", "${prod.stockQuantity} left"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Products & Inventory
                1 -> {
                    item {
                        Button(
                            onClick = { showAddProductDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("admin_add_product_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(t("إضافة منتج جديد للكتالوج", "Add New Product"))
                        }
                    }
                    items(products, key = { it.id }) { prod ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.displayName(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${prod.sku} • ${t("مخزون", "Stock")}: ${prod.stockQuantity}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (prod.stockQuantity <= 10L) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = t(
                                            "تجزئة: $${prod.price.toInt()} | جملة B2B: $${prod.wholesalePrice.toInt()}",
                                            "Retail: $${prod.price.toInt()} | B2B: $${prod.wholesalePrice.toInt()}"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                IconButton(
                                    onClick = { editingProduct = prod },
                                    modifier = Modifier.testTag("admin_edit_prod_${prod.id}")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = t("تعديل", "Edit"))
                                }
                            }
                        }
                    }
                }

                // 3. Orders Management
                2 -> {
                    items(orders, key = { it.orderNumber }) { order ->
                        val current = OrderStatus.fromRaw(order.status)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(order.orderNumber, fontWeight = FontWeight.Bold)
                                        Text("${order.shippingName} • ${order.trackingCode}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(
                                        "$${String.format(Locale.US, "%.2f", order.totalAmount)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(OrderStatus.entries) { st ->
                                        FilterChip(
                                            selected = st == current,
                                            onClick = { onUpdateOrderStatus(order, st) },
                                            label = { Text(st.label(lang), style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Maintenance Tickets (Live-synced with Customer Tracker!)
                3 -> {
                    items(tickets, key = { it.ticketNumber }) { ticket ->
                        val stage = RepairStage.fromRaw(ticket.stage)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${ticket.ticketNumber} — ${ticket.deviceType}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("${ticket.customerName} (${ticket.phone})", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { editingTicket = ticket },
                                        modifier = Modifier.testTag("admin_edit_ticket_${ticket.ticketNumber}")
                                    ) {
                                        Text(t("تحديث", "Edit"))
                                    }
                                }
                                Text(
                                    text = "${t("الفني", "Tech")}: ${ticket.technicianName} • ${t("التكلفة", "Est")}: $${ticket.estimatedCost.toInt()}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(RepairStage.entries) { st ->
                                        FilterChip(
                                            selected = st == stage,
                                            onClick = {
                                                onUpdateTicket(
                                                    ticket,
                                                    st,
                                                    ticket.technicianName,
                                                    ticket.technicianNotes,
                                                    ticket.estimatedCost
                                                )
                                            },
                                            label = { Text(st.label(lang), style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("admin_ticket_${ticket.ticketNumber}_${st.raw}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. B2B Merchants & RFQs
                else -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = t("تفعيل بوابة تجارة الجملة (B2B) على هذا الجهاز", "Activate B2B Wholesale Portal on Device"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = t(
                                            "يسمح بالتبديل إلى بوابة تجارة الجملة وإظهار أسعار الجملة مباشرة من الإعدادات دون الحاجة لكود تاجر.",
                                            "Directly unlocks B2B Wholesale access and pricing in Settings without requiring a merchant code."
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Switch(
                                    checked = b2bUnlocked,
                                    onCheckedChange = onToggleDeviceB2bAccess,
                                    modifier = Modifier.testTag("admin_b2b_device_switch")
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = t("طلبات اعتماد التجار (B2B Merchants)", "B2B Merchant Applications"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(merchants, key = { it.id }) { m ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(m.businessName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(
                                        text = when {
                                            m.approved -> t("معتمد ✓", "Approved ✓")
                                            m.rejected -> t("مرفوض", "Rejected")
                                            else -> t("قيد المراجعة", "Pending")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (m.approved) SawaCircuitGreen else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text("${m.ownerName} • ${m.phone} • CR: ${m.commercialReg}", style = MaterialTheme.typography.labelSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onApproveMerchant(m.id) },
                                        enabled = !m.approved,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("approve_merchant_${m.id}")
                                    ) { Text(t("اعتماد", "Approve")) }
                                    OutlinedButton(
                                        onClick = { onRejectMerchant(m.id) },
                                        enabled = !m.rejected,
                                        shape = RoundedCornerShape(10.dp)
                                    ) { Text(t("رفض", "Reject")) }
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = t("طلبات عروض الأسعار والعروض التجريبية (RFQs)", "Quote Requests & Demos (RFQs)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(quotes, key = { it.referenceCode }) { rfq ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rfq.referenceCode} • ${rfq.companyName}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(QuoteStatus.fromRaw(rfq.status).label(lang), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(rfq.serviceType, style = MaterialTheme.typography.labelMedium)
                                Text(rfq.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (rfq.quotedAmount > 0.0) t("العرض: $${rfq.quotedAmount.toInt()}", "Quoted: $${rfq.quotedAmount.toInt()}") else t("بانتظار التسعير", "Awaiting quote"),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Button(
                                        onClick = { respondingQuote = rfq },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(t("تسعير / رد", "Respond"))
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

    // Edit Inventory Dialog
    editingProduct?.let { prod ->
        var retailStr by remember(prod.id) { mutableStateOf(prod.price.toInt().toString()) }
        var b2bStr by remember(prod.id) { mutableStateOf(prod.wholesalePrice.toInt().toString()) }
        var stockStr by remember(prod.id) { mutableStateOf(prod.stockQuantity.toString()) }

        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text(t("تعديل السعر والمخزون", "Edit Pricing & Stock")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(prod.displayName(lang), fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = retailStr, onValueChange = { retailStr = it }, label = { Text(t("سعر التجزئة ($)", "Retail Price ($)")) }, singleLine = true)
                    OutlinedTextField(value = b2bStr, onValueChange = { b2bStr = it }, label = { Text(t("سعر الجملة B2B ($)", "B2B Wholesale ($)")) }, singleLine = true)
                    OutlinedTextField(value = stockStr, onValueChange = { stockStr = it }, label = { Text(t("الكمية بالمخزون", "Stock Quantity")) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val r = retailStr.toDoubleOrNull() ?: prod.price
                    val w = b2bStr.toDoubleOrNull() ?: prod.wholesalePrice
                    val s = stockStr.toLongOrNull() ?: prod.stockQuantity
                    onUpdateInventory(prod.id, r, w, s)
                    editingProduct = null
                }) { Text(t("حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { editingProduct = null }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    // Add Product Dialog
    if (showAddProductDialog) {
        var nameAr by remember { mutableStateOf("") }
        var nameEn by remember { mutableStateOf("") }
        var brand by remember { mutableStateOf("SAWA") }
        var category by remember { mutableStateOf("computers") }
        var retailStr by remember { mutableStateOf("499") }
        var b2bStr by remember { mutableStateOf("429") }
        var stockStr by remember { mutableStateOf("15") }

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text(t("إضافة منتج جديد", "Add New Product")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text(t("الاسم بالعربية", "Arabic Name")) }, singleLine = true)
                    OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text(t("الاسم بالإنجليزية", "English Name")) }, singleLine = true)
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text(t("الماركة", "Brand")) }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CatalogSeedData.departments) { dept ->
                            FilterChip(
                                selected = category == dept.id,
                                onClick = { category = dept.id },
                                label = { Text(dept.name(lang), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = retailStr, onValueChange = { retailStr = it }, label = { Text("Retail $") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = b2bStr, onValueChange = { b2bStr = it }, label = { Text("B2B $") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = stockStr, onValueChange = { stockStr = it }, label = { Text("Qty") }, singleLine = true, modifier = Modifier.weight(0.8f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nameAr.isNotBlank() || nameEn.isNotBlank()) {
                        onAddProduct(
                            nameAr.ifBlank { nameEn },
                            nameEn.ifBlank { nameAr },
                            brand,
                            category,
                            retailStr.toDoubleOrNull() ?: 100.0,
                            b2bStr.toDoubleOrNull() ?: 85.0,
                            stockStr.toLongOrNull() ?: 10L,
                            12L
                        )
                        showAddProductDialog = false
                    }
                }) { Text(t("إضافة", "Add")) }
            },
            dismissButton = { TextButton(onClick = { showAddProductDialog = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    // Edit Maintenance Ticket Dialog
    editingTicket?.let { ticket ->
        var tech by remember(ticket.ticketNumber) { mutableStateOf(ticket.technicianName) }
        var notes by remember(ticket.ticketNumber) { mutableStateOf(ticket.technicianNotes) }
        var costStr by remember(ticket.ticketNumber) { mutableStateOf(ticket.estimatedCost.toInt().toString()) }
        var stage by remember(ticket.ticketNumber) { mutableStateOf(RepairStage.fromRaw(ticket.stage)) }

        AlertDialog(
            onDismissRequest = { editingTicket = null },
            title = { Text("${t("تحديث تذكرة", "Update Ticket")} ${ticket.ticketNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tech, onValueChange = { tech = it }, label = { Text(t("الفني المسؤول", "Technician")) }, singleLine = true)
                    OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text(t("التكلفة ($)", "Cost ($)")) }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(t("ملاحظات الصيانة", "Technician Notes")) }, minLines = 2)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RepairStage.entries) { st ->
                            FilterChip(selected = st == stage, onClick = { stage = st }, label = { Text(st.label(lang), style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateTicket(ticket, stage, tech, notes, costStr.toDoubleOrNull() ?: ticket.estimatedCost)
                    editingTicket = null
                }) { Text(t("تحديث وحفظ", "Update Live")) }
            },
            dismissButton = { TextButton(onClick = { editingTicket = null }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    // Respond to Quote Request Dialog
    respondingQuote?.let { rfq ->
        var amountStr by remember(rfq.referenceCode) { mutableStateOf(if (rfq.quotedAmount > 0) rfq.quotedAmount.toInt().toString() else "1250") }
        var status by remember(rfq.referenceCode) { mutableStateOf(QuoteStatus.QUOTED) }

        AlertDialog(
            onDismissRequest = { respondingQuote = null },
            title = { Text("${t("الرد على العرض", "Respond to RFQ")} ${rfq.referenceCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(rfq.companyName, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text(t("السعر المقترح ($)", "Quoted Amount ($)")) }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(QuoteStatus.QUOTED, QuoteStatus.APPROVED, QuoteStatus.REJECTED).forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label(lang), style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRespondQuote(rfq, status, amountStr.toDoubleOrNull() ?: 0.0)
                    respondingQuote = null
                }) { Text(t("إرسال الرد", "Send Quote")) }
            },
            dismissButton = { TextButton(onClick = { respondingQuote = null }) { Text(t("إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
