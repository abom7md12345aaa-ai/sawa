package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.LocalAppLanguage
import com.example.data.MaintenanceTicket
import com.example.data.Product
import com.example.data.RepairStage
import com.example.data.t
import com.example.ui.components.CircuitHeroCard
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.SawaTechBlue
import java.util.Locale

@Composable
fun ServicesPortalsScreen(
    selectedTab: String,
    onSelectTab: (String) -> Unit,
    role: AppRole,
    b2bUnlocked: Boolean,
    activeMerchantCode: String,
    onSwitchToB2b: () -> Unit,
    onUnlockB2bWithCode: (String) -> Boolean,
    onLockB2b: () -> Unit,
    products: List<Product>,
    tickets: List<MaintenanceTicket>,
    onLookupTicket: (String, String) -> MaintenanceTicket?,
    onSubmitTicket: (String, String, String, String, String, (MaintenanceTicket) -> Unit) -> Unit,
    onSubmitQuote: (String, String, String, String, String) -> Unit,
    onSubmitMerchant: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabDefs = listOf(
        Triple("solutions", t("الحلول المتكاملة", "Solutions"), Icons.Filled.Hub),
        Triple("b2b", t("سوا B2B", "SAWA B2B"), Icons.Filled.BusinessCenter),
        Triple("maintenance", t("الصيانة والتتبع", "Maintenance"), Icons.Filled.Build),
        Triple("almizan", t("برنامج الميزان", "Al-Mizan"), Icons.Filled.AccountBalance),
        Triple("about", t("من نحن", "About Us"), Icons.Filled.Info)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("services_portals_screen")
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabDefs) { (id, label, icon) ->
                FilterChip(
                    selected = selectedTab == id,
                    onClick = { onSelectTab(id) },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("service_tab_$id")
                )
            }
        }

        when (selectedTab) {
            "b2b" -> B2bMerchantPortal(
                role = role,
                b2bUnlocked = b2bUnlocked,
                activeMerchantCode = activeMerchantCode,
                products = products,
                onSwitchToB2b = onSwitchToB2b,
                onUnlockB2bWithCode = onUnlockB2bWithCode,
                onLockB2b = onLockB2b,
                onSubmitMerchant = onSubmitMerchant,
                onSubmitBulkOrder = onSubmitQuote
            )
            "maintenance" -> MaintenancePortal(
                tickets = tickets,
                onLookupTicket = onLookupTicket,
                onSubmitTicket = onSubmitTicket
            )
            "almizan" -> AlMizanPortal(onSubmitDemoRequest = onSubmitQuote)
            "about" -> AboutContactPortal(onSubmitInquiry = onSubmitQuote)
            else -> IntegratedSolutionsPortal(onSubmitRfq = onSubmitQuote)
        }
    }
}

private data class SolutionShowcase(
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val icon: ImageVector
)

@Composable
private fun IntegratedSolutionsPortal(
    onSubmitRfq: (String, String, String, String, String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val solutions = listOf(
        SolutionShowcase(
            "تجهيز الشركات والمكاتب", "Corporate IT Setup",
            "شبكات متكاملة، سيرفرات، أجهزة كمبيوتر، وطابعات مركزية بعقود صيانة سنوية.",
            "Turnkey office networks, servers, workstations, and enterprise printers with SLA support.",
            Icons.Filled.BusinessCenter
        ),
        SolutionShowcase(
            "تجميعات PC مخصصة", "Custom PC Builds",
            "تجميعات احترافية للهندسة، الذكاء الاصطناعي، المونتاج، والألعاب بأعلى أداء وتبريد.",
            "Tailored high-performance workstations for CAD, AI, video production, and gaming.",
            Icons.Filled.Computer
        ),
        SolutionShowcase(
            "حلول المتاجر ونقاط البيع POS", "POS & Retail Systems",
            "أنظمة كاشير، قارئات باركود، طابعات فواتير، وربط مباشر مع برنامج الميزان.",
            "Complete cashier terminals, barcode scanners, receipt printers, and Al-Mizan integration.",
            Icons.Filled.PointOfSale
        ),
        SolutionShowcase(
            "أنظمة المراقبة والأمان CCTV", "CCTV & Security",
            "كاميرات IP ذكية 4K، تسجيل سحابي ومحلي، وبصمة دوام وتحكم بالأبواب.",
            "4K ColorVu IP cameras, PoE NVR recording, and biometric access control.",
            Icons.Filled.Security
        ),
        SolutionShowcase(
            "منظومات الطاقة الشمسية", "Solar Energy Projects",
            "تصميم وتركيب منظومات هجينة وبطاريات ليثيوم للمنازل والشركات والمصانع.",
            "Hybrid inverter and LiFePO4 battery engineering for homes, offices, and factories.",
            Icons.Filled.SolarPower
        )
    )

    var company by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedService by remember { mutableStateOf(solutions.first().titleAr) }
    var details by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CircuitHeroCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = t("بوابة الحلول المتكاملة للمشاريع", "SAWA Integrated Project Solutions"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = t(
                            "من دراسة الموقع وحتى التركيب والتدريب والدعم الفني المستمر.",
                            "From site engineering to installation, training, and ongoing SLA maintenance."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        items(solutions) { item ->
            val title = if (lang.code == "AR") item.titleAr else item.titleEn
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedService = title },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(
                    1.dp,
                    if (selectedService == title) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (lang.code == "AR") item.descAr else item.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Interactive RFQ Form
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
                    Text(
                        text = t("اطلب عرض سعر لمشروعك (RFQ)", "Request a Project Quote (RFQ)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = selectedService,
                        onValueChange = { selectedService = it },
                        label = { Text(t("نوع الحل / المشروع", "Solution Type")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text(t("اسم الشركة / المؤسسة", "Company / Organization")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("rfq_company_input")
                    )
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text(t("اسم الشخص المسؤول", "Contact Person")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(t("رقم الهاتف", "Phone Number")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("rfq_phone_input")
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text(t("تفاصيل المشروع والكميات المطلوبة", "Project Scope & Quantities")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (company.isNotBlank() && phone.isNotBlank()) {
                                onSubmitRfq(company, contact.ifBlank { company }, phone, selectedService, details)
                                company = ""
                                contact = ""
                                phone = ""
                                details = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("rfq_submit_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("إرسال طلب عرض السعر", "Submit Quote Request"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun B2bMerchantPortal(
    role: AppRole,
    b2bUnlocked: Boolean,
    activeMerchantCode: String,
    products: List<Product>,
    onSwitchToB2b: () -> Unit,
    onUnlockB2bWithCode: (String) -> Boolean,
    onLockB2b: () -> Unit,
    onSubmitMerchant: (String, String, String, String, String) -> Unit,
    onSubmitBulkOrder: (String, String, String, String, String) -> Unit
) {
    val lang = LocalAppLanguage.current
    var businessName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var commercialReg by remember { mutableStateOf("") }

    var merchantCodeInput by remember { mutableStateOf("") }
    var merchantCodeError by remember { mutableStateOf<String?>(null) }
    var bulkNotes by remember { mutableStateOf("") }

    val canAccessWholesale = b2bUnlocked || role == AppRole.MERCHANT || role == AppRole.ADMIN

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CircuitHeroCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (canAccessWholesale) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = SawaCircuitGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = t("بوابة سوا لتجارة الجملة (B2B)", "SAWA B2B Wholesale Portal"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (canAccessWholesale) {
                            t(
                                "بوابة تجارة الجملة مفعّلة (${activeMerchantCode.ifBlank { "معتمد" }}). يمكنك عرض أسعار الجملة وإرسال طلبات التوريد.",
                                "B2B Wholesale access unlocked (${activeMerchantCode.ifBlank { "Approved" }}). View wholesale tiers & submit bulk orders."
                            )
                        } else {
                            t(
                                "هذه البوابة مقفلة ومعزولة عن عملاء التجزئة. أدخل كود التاجر المعتمد أو اطلب التفعيل من الإدارة.",
                                "This portal is locked and separated from retail customers. Enter an approved Merchant Code or request Admin activation."
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (canAccessWholesale) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (role != AppRole.MERCHANT) {
                                Button(
                                    onClick = onSwitchToB2b,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SawaCircuitGreen,
                                        contentColor = Color(0xFF0A1F00)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("toggle_b2b_mode_btn")
                                ) {
                                    Text(
                                        text = t("تفعيل أسعار الجملة بالمتجر", "Activate B2B Pricing"),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (b2bUnlocked) {
                                OutlinedButton(
                                    onClick = onLockB2b,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("portal_lock_b2b_btn")
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(t("قفل الجملة", "Lock B2B"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (canAccessWholesale) {
            // Wholesale Tiered Pricing Preview Table (ONLY visible when B2B is unlocked or Admin)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = t("شرائح أسعار الجملة (مقارنة حية)", "Live Wholesale Tier Matrix"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        products.take(5).forEachIndexed { idx, prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.displayName(lang), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("SKU: ${prod.sku}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = t("جملة: $${prod.wholesalePrice.toInt()}", "B2B: $${prod.wholesalePrice.toInt()}"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SawaTechBlue
                                    )
                                    Text(
                                        text = t("تجزئة: $${prod.price.toInt()}", "Retail: $${prod.price.toInt()}"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (idx < 4) HorizontalDivider()
                        }
                    }
                }
            }

            // Bulk Order Quick Request
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = t("طلب توريد كمية سريع (Bulk Order)", "Quick Bulk Order Matrix"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = bulkNotes,
                            onValueChange = { bulkNotes = it },
                            label = { Text(t("مثال: 10x Dell XPS 15 + 5x SAWA POS", "e.g. 10x Dell XPS 15 + 5x SAWA POS")) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = {
                                if (bulkNotes.isNotBlank()) {
                                    onSubmitBulkOrder(
                                        businessName.ifBlank { "B2B Partner" },
                                        ownerName.ifBlank { "Procurement" },
                                        phone.ifBlank { "0912345678" },
                                        "B2B Bulk Order",
                                        bulkNotes
                                    )
                                    bulkNotes = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(t("إرسال طلب التوريد بالجملة", "Submit Bulk Order Request"))
                        }
                    }
                }
            }
        } else {
            // Locked B2B Gate Card — wholesale prices strictly hidden from retail customers
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("b2b_locked_gate_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = t("فتح أسعار الجملة بكود التاجر المعتمد", "Unlock Wholesale Tiers with Merchant Code"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = t(
                                "أسعار الجملة مخفية عن واجهة العميل العادي. أدخل كود التاجر المعتمد (أو رقم السجل التجاري المعتمد من الإدارة)، أو اطلب تفعيل الجهاز من لوحة الإدارة.",
                                "Wholesale prices are hidden from regular customers. Enter your approved Merchant Code (or Admin-approved CR number), or ask Staff Admin to activate B2B."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = merchantCodeInput,
                            onValueChange = { merchantCodeInput = it; merchantCodeError = null },
                            label = { Text(t("كود التاجر المعتمد", "Approved Merchant Code")) },
                            placeholder = { Text("SAWA-B2B-2026") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("b2b_portal_code_input")
                        )
                        Text(
                            text = t(
                                "أكواد تجريبية: SAWA-B2B-2026 أو CR-19822",
                                "Demo codes: SAWA-B2B-2026 or CR-19822"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        merchantCodeError?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                        Button(
                            onClick = {
                                if (onUnlockB2bWithCode(merchantCodeInput)) {
                                    merchantCodeInput = ""
                                    merchantCodeError = null
                                } else {
                                    merchantCodeError = if (lang.code == "AR") {
                                        "الكود غير صحيح أو لم يتم اعتماده بعد من الإدارة."
                                    } else {
                                        "Invalid or unapproved merchant code."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SawaCircuitGreen,
                                contentColor = Color(0xFF0A1F00)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("b2b_portal_unlock_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("تفعيل بوابة تجارة الجملة", "Unlock B2B Wholesale"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Merchant Registration Form
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = t("تسجيل حساب تاجر جديد", "Register as a SAWA B2B Merchant"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text(t("اسم المتجر / الشركة", "Business Name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("merchant_business_input")
                    )
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text(t("اسم المالك / المفوض", "Owner / Representative")) },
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
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(t("البريد الإلكتروني", "Business Email")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = commercialReg,
                        onValueChange = { commercialReg = it },
                        label = { Text(t("رقم السجل التجاري", "Commercial Registration #")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (businessName.isNotBlank() && phone.isNotBlank()) {
                                onSubmitMerchant(businessName, ownerName.ifBlank { businessName }, phone, email, commercialReg)
                                businessName = ""
                                ownerName = ""
                                phone = ""
                                email = ""
                                commercialReg = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("merchant_submit_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("تقديم طلب اعتماد تاجر B2B", "Submit Merchant Application"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MaintenancePortal(
    tickets: List<MaintenanceTicket>,
    onLookupTicket: (String, String) -> MaintenanceTicket?,
    onSubmitTicket: (String, String, String, String, String, (MaintenanceTicket) -> Unit) -> Unit
) {
    val lang = LocalAppLanguage.current
    var searchTicketId by remember { mutableStateOf("SW-1001") }
    var searchPhone by remember { mutableStateOf("0912345678") }
    var hasSearched by remember { mutableStateOf(true) }

    // Live-synced lookup: observes `tickets` directly so Staff Admin updates reflect immediately!
    val trackedTicket = remember(tickets, searchTicketId, searchPhone, hasSearched) {
        if (!hasSearched) null else onLookupTicket(searchTicketId, searchPhone)
    }

    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var deviceType by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var issue by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Repair Status Tracker
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = t("تتبع حالة جهازك في الصيانة مباشرة", "Interactive Live Repair Status Tracker"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = t(
                            "جرّب البحث بالتذكرة التجريبية SW-1001 أو SW-1002 (يتم التحديث فورياً من لوحة الإدارة).",
                            "Try sample ticket SW-1001 or SW-1002 (updates live from Staff Admin)."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchTicketId,
                            onValueChange = { searchTicketId = it; hasSearched = true },
                            label = { Text(t("رقم التذكرة", "Ticket ID")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("tracker_ticket_input")
                        )
                        OutlinedTextField(
                            value = searchPhone,
                            onValueChange = { searchPhone = it; hasSearched = true },
                            label = { Text(t("رقم الهاتف", "Phone")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("tracker_phone_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { hasSearched = true },
                            modifier = Modifier.testTag("tracker_search_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("تتبع الآن", "Track"))
                        }
                        OutlinedButton(
                            onClick = {
                                searchTicketId = "SW-1001"
                                searchPhone = "0912345678"
                                hasSearched = true
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("SW-1001") }
                        OutlinedButton(
                            onClick = {
                                searchTicketId = "SW-1002"
                                searchPhone = "0944556677"
                                hasSearched = true
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("SW-1002") }
                    }

                    if (trackedTicket != null) {
                        val currentStage = RepairStage.fromRaw(trackedTicket.stage)
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${trackedTicket.ticketNumber} • ${trackedTicket.deviceType}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${trackedTicket.customerName} | SN: ${trackedTicket.serialNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = SawaCircuitGreen.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = currentStage.label(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // 5-Stage Visual Progress Stepper
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RepairStage.entries.forEach { stage ->
                                val completed = stage.stepIndex <= currentStage.stepIndex
                                val isCurrent = stage == currentStage
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (completed) SawaCircuitGreen else MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (completed) {
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0A1F00),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${stage.stepIndex + 1}. ${stage.label(lang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (completed) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = t("الفني المسؤول: ${trackedTicket.technicianName}", "Assigned Technician: ${trackedTicket.technicianName}"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = trackedTicket.technicianNotes,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (trackedTicket.estimatedCost > 0.0) {
                                    Text(
                                        text = t(
                                            "التكلفة التقديرية: $${String.format(Locale.US, "%.2f", trackedTicket.estimatedCost)}",
                                            "Estimated Cost: $${String.format(Locale.US, "%.2f", trackedTicket.estimatedCost)}"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    } else if (hasSearched) {
                        Text(
                            text = t("لم يتم العثور على تذكرة مطابقة — تأكد من الرقم والهاتف.", "No matching repair ticket found."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // 2. Submit New Repair Ticket Form
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = t("فتح تذكرة صيانة جديدة", "Submit a New Repair Ticket"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text(t("اسم العميل", "Customer Name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("repair_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(t("رقم الهاتف", "Phone Number")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("repair_phone_input")
                    )
                    OutlinedTextField(
                        value = deviceType,
                        onValueChange = { deviceType = it },
                        label = { Text(t("نوع وموديل الجهاز (لابتوب، طابعة، إنفرتر...)", "Device Type & Model")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("repair_device_input")
                    )
                    OutlinedTextField(
                        value = serialNumber,
                        onValueChange = { serialNumber = it },
                        label = { Text(t("الرقم التسلسلي (Serial Number)", "Serial Number")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = issue,
                        onValueChange = { issue = it },
                        label = { Text(t("وصف العطل", "Issue Description")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("repair_issue_input")
                    )
                    Button(
                        onClick = {
                            if (customerName.isNotBlank() && phone.isNotBlank() && deviceType.isNotBlank()) {
                                onSubmitTicket(customerName, phone, deviceType, serialNumber.ifBlank { "N/A" }, issue) { created ->
                                    searchTicketId = created.ticketNumber
                                    searchPhone = created.phone
                                    hasSearched = true
                                }
                                customerName = ""
                                phone = ""
                                deviceType = ""
                                serialNumber = ""
                                issue = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("repair_submit_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("تسجيل تذكرة الصيانة وتتبعها", "Create & Track Repair Ticket"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AlMizanPortal(
    onSubmitDemoRequest: (String, String, String, String, String) -> Unit
) {
    val lang = LocalAppLanguage.current
    var expandedFaq by remember { mutableStateOf(-1) }
    var company by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var edition by remember { mutableStateOf("Al-Mizan Pro") }

    val editions = listOf(
        Triple(
            t("الميزان لايت (Lite)", "Al-Mizan Lite"),
            "$190",
            t("مثالي للمتاجر الصغيرة: فواتير، باركود، جرد، وصندوق يومي.", "Ideal for small shops: POS billing, barcode, inventory, and cashbox.")
        ),
        Triple(
            t("الميزان برو (Pro)", "Al-Mizan Pro"),
            "$450",
            t("للشركات التجارية: محاسبة متكاملة، عملات متعددة، نقاط بيع متعددة، وتقارير أرباح.", "For growing businesses: Full accounting, multi-currency, multi-POS, and P&L analytics.")
        ),
        Triple(
            t("الميزان إنتربرايز سحابي", "Al-Mizan Enterprise Cloud"),
            "$890",
            t("للفروع والمصانع: ربط فروع لحظي، تصنيع، رواتب وبصمة ZKTeco، ونسخ احتياطي سحابي.", "Multi-branch cloud sync, manufacturing, ZKTeco payroll integration, and automated backups.")
        )
    )

    val faqs = listOf(
        Pair(
            t("هل يتوافق برنامج الميزان مع أجهزة نقاط البيع والباركود؟", "Does Al-Mizan work with SAWA POS & Barcode scanners?"),
            t("نعم، يتوافق 100% مع جميع أجهزة POS وطابعات الفواتير وقارئات الباركود وأجهزة البصمة.", "Yes, 100% plug-and-play with SAWA POS terminals, receipt printers, scanners, and ZKTeco biometrics.")
        ),
        Pair(
            t("هل يشمل الاشتراك تدريباً ودعماً فنياً؟", "Are training and technical support included?"),
            t("نعم، نقدم جلسات تدريب حضورية وعن بُعد مع دعم فني مباشر وتحديثات مستمرة.", "Yes, onsite and remote onboarding training plus direct technical support are included.")
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CircuitHeroCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = t("برنامج الميزان المحاسبي والمستودعات", "Al-Mizan Accounting & ERP Software"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = t(
                            "الحل المحاسبي الأوثق لإدارة المتاجر، المستودعات، الفروع، والربط المباشر مع نقاط البيع.",
                            "The trusted accounting & inventory suite for retail chains, warehouses, and multi-branch enterprises."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        item {
            Text(
                text = t("مقارنة الإصدارات والباقات", "Editions Comparison & Pricing"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(editions) { (name, price, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { edition = name },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(
                    1.dp,
                    if (edition == name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(price, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // FAQ Accordion
        item {
            Text(
                text = t("الأسئلة الشائعة والتدريب", "FAQ & Training Support"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(faqs.indices.toList()) { idx ->
            val (q, a) = faqs[idx]
            val open = expandedFaq == idx
            Card(
                modifier = Modifier.fillMaxWidth().clickable { expandedFaq = if (open) -1 else idx },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(q, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }
                    AnimatedVisibility(visible = open) {
                        Text(
                            text = a,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        // Request a Demo Form
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = t("احجز عرضاً تجريبياً مجانياً (Request a Demo)", "Request a Live Al-Mizan Demo"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = edition,
                        onValueChange = { edition = it },
                        label = { Text(t("الإصدار المطلوب", "Selected Edition")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text(t("اسم النشاط التجاري / الشركة", "Business / Company Name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("almizan_company_input")
                    )
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text(t("اسمك الكامل", "Your Name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(t("رقم الهاتف / واتساب", "Phone / WhatsApp")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (company.isNotBlank() && phone.isNotBlank()) {
                                onSubmitDemoRequest(
                                    company,
                                    contact.ifBlank { company },
                                    phone,
                                    "Al-Mizan Demo ($edition)",
                                    if (lang.code == "AR") "طلب عرض تجريبي وتدريب لإصدار $edition" else "Requested live demo & onboarding for $edition"
                                )
                                company = ""
                                contact = ""
                                phone = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("almizan_demo_submit_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("حجز العرض التجريبي الآن", "Book Free Demo"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AboutContactPortal(
    onSubmitInquiry: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CircuitHeroCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = t("شركة سوا للكمبيوتر والاتصالات", "SAWA Computers & Telecom"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = t(
                            "خبرة رائدة في توريد الحواسيب، الأنظمة المحاسبية، حلول الطاقة الشمسية، وكاميرات المراقبة مع مركز صيانة معتمد.",
                            "Leading regional provider of computing hardware, POS & Al-Mizan software, solar power, CCTV, and certified repair labs."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            t("المعرض الرئيسي ومركز الصيانة: دمشق — شارع بغداد، برج سوا للتقنية", "HQ Showroom & Repair Lab: Damascus — Baghdad St., SAWA Tech Tower"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            t("خدمة العملاء والمبيعات B2B: +963 11 223 4455 • السبت–الخميس 9ص–7م", "Support & B2B Desk: +963 11 223 4455 • Sat–Thu 9AM–7PM"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = SawaCircuitGreen)
                        Text(
                            t("سياسة الضمان: كفالة حقيقية من 12 إلى 60 شهراً واستبدال خلال 7 أيام.", "Warranty Policy: Genuine 12–60 month warranty & 7-day replacement guarantee."),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(t("تواصل معنا مباشرة", "Send Us a Message"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                        label = { Text(t("الهاتف", "Phone")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(t("رسالتك", "Message")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.isNotBlank()) {
                                onSubmitInquiry(name, name, phone, "General Inquiry", message)
                                name = ""
                                phone = ""
                                message = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("إرسال الرسالة", "Send Inquiry"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
