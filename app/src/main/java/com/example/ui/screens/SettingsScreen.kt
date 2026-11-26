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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppRole
import com.example.data.AppThemeMode
import com.example.data.local.SqlDatabaseStats
import com.example.data.t
import com.example.ui.components.CircuitHeroCard
import com.example.ui.components.SawaBrandLogoMark
import com.example.ui.theme.SawaCircuitGreen
import com.example.ui.theme.SawaTechBlue
import com.example.viewmodel.AuthUiState

@Composable
fun SettingsScreen(
    language: AppLanguage,
    themeMode: AppThemeMode,
    role: AppRole,
    adminUnlocked: Boolean,
    b2bUnlocked: Boolean,
    activeMerchantCode: String,
    authState: AuthUiState,
    sqlStats: SqlDatabaseStats,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSwitchToCustomer: () -> Unit,
    onSwitchToB2b: () -> Unit,
    onUnlockB2bWithCode: (String) -> Boolean,
    onLockB2b: () -> Unit,
    onUnlockAdminWithPin: (String) -> Boolean,
    onUpdateAdminPin: (String, String) -> Boolean,
    onLockAdmin: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenB2bRegistration: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showB2bUnlockDialog by remember { mutableStateOf(false) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Settings Hero Banner
        item {
            CircuitHeroCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SawaBrandLogoMark(size = 52.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t("إعدادات فضاء سوا", "SAWA Space Settings"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = SawaCircuitGreen,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${t("الوضع النشط:", "Active:")} ${role.label(language)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0A1F00),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Appearance Section (Light / Dark / System)
        item {
            SettingsSectionCard(
                title = t("المظهر والسمة", "Appearance & Theme"),
                subtitle = t(
                    "اختر بين الوضع الفاتح، الوضع الداكن، أو التبديل التلقائي حسب النظام.",
                    "Choose Light, Dark, or Automatic System theme."
                ),
                icon = Icons.Filled.DarkMode
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeModeOptionCard(
                        title = t("فاتح", "Light"),
                        icon = Icons.Filled.LightMode,
                        selected = themeMode == AppThemeMode.LIGHT,
                        onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_light")
                    )
                    ThemeModeOptionCard(
                        title = t("داكن", "Dark"),
                        icon = Icons.Filled.DarkMode,
                        selected = themeMode == AppThemeMode.DARK,
                        onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_dark")
                    )
                    ThemeModeOptionCard(
                        title = t("تلقائي", "System"),
                        icon = Icons.Filled.BrightnessAuto,
                        selected = themeMode == AppThemeMode.SYSTEM,
                        onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_system")
                    )
                }
            }
        }

        // 3. Language Section (Arabic RTL / English LTR)
        item {
            SettingsSectionCard(
                title = t("اللغة واتجاه الواجهة", "Language & Layout Direction"),
                subtitle = t(
                    "تبديل فوري لكامل التطبيق بين العربية (RTL) والإنجليزية (LTR).",
                    "Switch all UI text, catalog, and layout direction between Arabic (RTL) and English (LTR)."
                ),
                icon = Icons.Filled.Language
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.AR) "العربية (الافتراضية • RTL)" else "English (LTR)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = t("فعّل المفتاح للتبديل إلى الإنجليزية", "Toggle switch to switch to Arabic"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = language == AppLanguage.EN,
                        onCheckedChange = { isEn ->
                            onSelectLanguage(if (isEn) AppLanguage.EN else AppLanguage.AR)
                        },
                        modifier = Modifier.testTag("settings_language_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageChipButton(
                        label = "العربية (AR)",
                        selected = language == AppLanguage.AR,
                        onClick = { onSelectLanguage(AppLanguage.AR) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_option_ar")
                    )
                    LanguageChipButton(
                        label = "English (EN)",
                        selected = language == AppLanguage.EN,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_option_en")
                    )
                }
            }
        }

        // 4. Separated & Locked Portals Section (Customer vs B2B Wholesale vs Management)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = t("بوابات التطبيق المنفصلة والمحمية", "Separated & Locked Portals"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = t(
                        "كل بوابة معزولة ومقفلة عن الأخرى: العميل يرى أسعار التجزئة فقط، تجارة الجملة تتطلب كود تاجر معتمد أو تفعيل الإدارة، والإدارة مقفلة برمز PIN سري.",
                        "Each workspace is strictly isolated: Customers see retail only, B2B Wholesale requires an approved merchant code or Admin activation, and Management is locked by a secret PIN."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4A. Customer Portal Card (Open / Retail Only)
        item {
            PortalAccessCard(
                title = t("1. بوابة العميل (التجزئة)", "1. Customer Portal (Retail)"),
                description = t(
                    "تسوق التجزئة، العروض، الصيانة، وبرنامج الميزان مع إخفاء أسعار الجملة ولوحة الإدارة.",
                    "Everyday retail shopping, offers, repair tracking, and Al-Mizan — wholesale & admin hidden."
                ),
                icon = Icons.Filled.Storefront,
                accentColor = SawaTechBlue,
                isActive = role == AppRole.CUSTOMER,
                isLocked = false,
                statusBadge = if (role == AppRole.CUSTOMER) t("نشط حالياً", "Active") else t("متاح", "Open"),
                modifier = Modifier.testTag("portal_card_customer")
            ) {
                if (role != AppRole.CUSTOMER) {
                    Button(
                        onClick = onSwitchToCustomer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("switch_to_customer_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(t("العودة إلى بوابة العميل", "Switch to Customer Portal"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4B. B2B Wholesale Portal Card (Locked behind Merchant Code or Admin Approval)
        item {
            PortalAccessCard(
                title = t("2. بوابة تجارة الجملة (B2B)", "2. B2B Wholesale Portal"),
                description = if (b2bUnlocked) {
                    t(
                        "مفتوحة ومفعّلة (${activeMerchantCode.ifBlank { "معتمد" }}) — أسعار الجملة وطلبات التوريد متاحة.",
                        "Unlocked (${activeMerchantCode.ifBlank { "Approved" }}) — wholesale pricing tiers & bulk orders active."
                    )
                } else {
                    t(
                        "مقفلة ومعزولة عن العملاء. تتطلب إدخال كود تاجر معتمد أو تفعيلها مباشرة من لوحة الإدارة.",
                        "Locked and separated from retail customers. Requires an approved Merchant Code or Admin activation."
                    )
                },
                icon = Icons.Filled.BusinessCenter,
                accentColor = SawaCircuitGreen,
                isActive = role == AppRole.MERCHANT,
                isLocked = !b2bUnlocked,
                statusBadge = when {
                    role == AppRole.MERCHANT -> t("نشط • مفتوح", "Active • Unlocked")
                    b2bUnlocked -> t("مفتوح", "Unlocked")
                    else -> t("مقفلة", "Locked")
                },
                modifier = Modifier.testTag("portal_card_b2b")
            ) {
                if (b2bUnlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (role != AppRole.MERCHANT) {
                            Button(
                                onClick = onSwitchToB2b,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("switch_to_b2b_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(t("دخول تجارة الجملة", "Enter B2B"), fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = onLockB2b,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lock_b2b_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("قفل بوابة الجملة", "Lock B2B"))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showB2bUnlockDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unlock_b2b_code_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SawaCircuitGreen,
                                contentColor = Color(0xFF0A1F00)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("إدخال كود التاجر المعتمد", "Enter Approved Merchant Code"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenB2bRegistration,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(t("تقديم طلب اعتماد تاجر جديد", "Apply for B2B Merchant Account"))
                        }
                    }
                }
            }
        }

        // 4C. Management / Staff Admin Portal Card (Locked behind Secret PIN)
        item {
            PortalAccessCard(
                title = t("3. بوابة الإدارة والموظفين", "3. Management & Staff Admin"),
                description = if (adminUnlocked) {
                    t(
                        "جلسة الإدارة مفتوحة — يمكنك إدارة المخزون والطلبات وتذاكر الصيانة وتفعيل التجار.",
                        "Admin session unlocked — manage inventory, orders, repair tickets, and B2B approvals."
                    )
                } else {
                    t(
                        "معزولة ومقفلة تماماً برمز دخول سري PIN لحماية بيانات الإدارة والمخزون.",
                        "Strictly isolated and protected by a secret Admin PIN to safeguard staff controls."
                    )
                },
                icon = Icons.Filled.AdminPanelSettings,
                accentColor = MaterialTheme.colorScheme.tertiary,
                isActive = role == AppRole.ADMIN,
                isLocked = !adminUnlocked,
                statusBadge = when {
                    role == AppRole.ADMIN -> t("نشط • مفتوح", "Active • Unlocked")
                    adminUnlocked -> t("مفتوح", "Unlocked")
                    else -> t("مقفلة بـ PIN", "PIN Locked")
                },
                modifier = Modifier.testTag("portal_card_admin")
            ) {
                if (adminUnlocked) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenAdminDashboard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_admin_dashboard_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t("فتح لوحة تحكم الإدارة", "Open Management Dashboard"), fontWeight = FontWeight.Bold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showChangePinDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("change_admin_pin_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(t("تغيير رمز PIN", "Change PIN"))
                            }
                            OutlinedButton(
                                onClick = onLockAdmin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lock_admin_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t("قفل الإدارة", "Lock Admin"))
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { showAdminPinDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unlock_admin_pin_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t("فتح بوابة الإدارة برمز PIN", "Unlock Management with PIN"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 5. Local SQLite (Room) Database Status Card
        item {
            SettingsSectionCard(
                title = t("قاعدة البيانات المحلية SQLite (Room)", "Local SQL Database (Room SQLite)"),
                subtitle = t(
                    "ملف القاعدة: ${sqlStats.databaseName} • حفظ فوري للبيانات محلياً بدون إنترنت",
                    "Database: ${sqlStats.databaseName} • Persistent local SQL tables"
                ),
                icon = Icons.Filled.Storage
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SqlStatChip(
                        label = t("المنتجات", "Products"),
                        count = sqlStats.productsCount,
                        modifier = Modifier.weight(1f)
                    )
                    SqlStatChip(
                        label = t("الطلبات", "Orders"),
                        count = sqlStats.ordersCount,
                        modifier = Modifier.weight(1f)
                    )
                    SqlStatChip(
                        label = t("السلة", "Cart"),
                        count = sqlStats.cartCount,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SqlStatChip(
                        label = t("الصيانة", "Tickets"),
                        count = sqlStats.ticketsCount,
                        modifier = Modifier.weight(1f)
                    )
                    SqlStatChip(
                        label = t("العروض RFQs", "RFQs"),
                        count = sqlStats.quotesCount,
                        modifier = Modifier.weight(1f)
                    )
                    SqlStatChip(
                        label = t("التجار B2B", "B2B"),
                        count = sqlStats.merchantsCount,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Account Shortcut Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenProfile),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (authState.signedIn) authState.displayName
                            else t("الحساب والمزامنة السحابية (اختياري)", "Account & Cloud Sync (Optional)"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (authState.signedIn) authState.email
                            else t("إدارة حساب Google، العناوين، والطلبات", "Manage Google Sign-In, saved addresses & orders"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Dialog: Unlock B2B Wholesale Portal via Approved Merchant Code
    if (showB2bUnlockDialog) {
        var codeInput by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showB2bUnlockDialog = false },
            icon = { Icon(Icons.Filled.BusinessCenter, contentDescription = null, tint = SawaCircuitGreen) },
            title = { Text(t("فتح بوابة تجارة الجملة (B2B)", "Unlock B2B Wholesale Portal")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = t(
                            "أدخل كود التاجر المعتمد أو رقم السجل التجاري المعتمد من الإدارة لإظهار أسعار الجملة.",
                            "Enter your approved SAWA Merchant Code or Admin-approved CR number to unlock wholesale pricing."
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it; errorText = null },
                        label = { Text(t("كود التاجر المعتمد", "Merchant Code")) },
                        placeholder = { Text("SAWA-B2B-2026") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("b2b_code_input")
                    )
                    Text(
                        text = t(
                            "كود تجريبي للاختبار: SAWA-B2B-2026 أو CR-19822",
                            "Demo codes: SAWA-B2B-2026 or CR-19822"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    errorText?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUnlockB2bWithCode(codeInput)) {
                            showB2bUnlockDialog = false
                        } else {
                            errorText = "الكود غير صحيح أو غير معتمد بعد / Invalid or unapproved merchant code."
                        }
                    },
                    modifier = Modifier.testTag("b2b_code_confirm_btn")
                ) {
                    Text(t("تفعيل", "Unlock"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showB2bUnlockDialog = false }) {
                    Text(t("إلغاء", "Cancel"))
                }
            }
        )
    }

    // Dialog: Unlock Management / Admin Portal via Secret PIN
    if (showAdminPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(t("رمز دخول الإدارة السري (PIN)", "Management Secret PIN")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = t(
                            "أدخل رمز PIN الخاص بموظفي الإدارة لفتح لوحة التحكم.",
                            "Enter the Staff Management PIN to unlock the Admin Dashboard."
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 8) { pinInput = it; pinError = null } },
                        label = { Text(t("رمز PIN", "Admin PIN")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )
                    Text(
                        text = t("الرمز الافتراضي للتجربة: 2026", "Default demo PIN: 2026"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    pinError?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUnlockAdminWithPin(pinInput)) {
                            showAdminPinDialog = false
                            onOpenAdminDashboard()
                        } else {
                            pinError = "رمز PIN غير صحيح / Incorrect PIN."
                        }
                    },
                    modifier = Modifier.testTag("admin_pin_confirm_btn")
                ) {
                    Text(t("دخول الإدارة", "Unlock Admin"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminPinDialog = false }) {
                    Text(t("إلغاء", "Cancel"))
                }
            }
        )
    }

    // Dialog: Change Admin PIN (only available once Admin is unlocked)
    if (showChangePinDialog) {
        var oldPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var changeErr by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text(t("تغيير رمز PIN للإدارة", "Change Management PIN")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { oldPin = it; changeErr = null },
                        label = { Text(t("الرمز الحالي", "Current PIN")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 8) { newPin = it; changeErr = null } },
                        label = { Text(t("الرمز الجديد (4-8 أرقام)", "New PIN (4-8 digits)")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    changeErr?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUpdateAdminPin(oldPin, newPin)) {
                            showChangePinDialog = false
                        } else {
                            changeErr = "تحقق من الرمز الحالي وأدخل 4 إلى 8 أرقام / Verify current PIN & enter 4–8 digits."
                        }
                    }
                ) { Text(t("حفظ", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) { Text(t("إلغاء", "Cancel")) }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

@Composable
private fun ThemeModeOptionCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LanguageChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PortalAccessCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    isActive: Boolean,
    isLocked: Boolean,
    statusBadge: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) accentColor else MaterialTheme.colorScheme.outlineVariant
        )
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.16f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                        }
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        isActive -> accentColor.copy(alpha = 0.2f)
                        isLocked -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isActive -> Icons.Filled.CheckCircle
                                isLocked -> Icons.Filled.Lock
                                else -> Icons.Filled.LockOpen
                            },
                            contentDescription = null,
                            tint = when {
                                isActive -> accentColor
                                isLocked -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = statusBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            actions()
        }
    }
}

@Composable
private fun SqlStatChip(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
