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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.CartItem
import com.example.data.Order
import com.example.data.UserProfile
import com.example.data.t
import com.example.ui.theme.SawaCircuitGreen
import java.util.Locale

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    userProfile: UserProfile?,
    role: AppRole,
    isBusy: Boolean,
    onBack: () -> Unit,
    onPlaceOrder: (
        name: String,
        address: String,
        city: String,
        postalCode: String,
        phone: String,
        paymentMethod: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var fullName by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
    var address by remember(userProfile) { mutableStateOf(userProfile?.defaultAddress ?: "") }
    var city by remember(userProfile) { mutableStateOf(userProfile?.defaultCity ?: "") }
    var postalCode by remember(userProfile) { mutableStateOf(userProfile?.defaultPostalCode ?: "11011") }
    var phone by remember(userProfile) { mutableStateOf(userProfile?.defaultPhone ?: "") }
    var deliveryOption by remember { mutableStateOf("EXPRESS") }
    var paymentMethod by remember { mutableStateOf("CASH_ON_DELIVERY") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val subtotal = cartItems.sumOf { it.activeUnitPrice(role) * it.quantity }
    val shipping = if (subtotal >= 250.0 || deliveryOption == "PICKUP") 0.0 else 15.0
    val tax = subtotal * 0.05
    val total = subtotal + shipping + tax

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("checkout_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("رجوع", "Back"))
                }
                Text(
                    text = t("إتمام الطلب والشحن", "Checkout & Delivery"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Address Card
        item {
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
                        text = t("1. عنوان الاستلام والتواصل", "1. Shipping & Contact Details"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(t("الاسم الكامل / اسم الشركة", "Full Name / Company")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(t("رقم الهاتف", "Phone Number")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(t("العنوان التفصيلي", "Street Address")) },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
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
                            value = postalCode,
                            onValueChange = { postalCode = it },
                            label = { Text(t("الرمز البريدي", "Postal")) },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }
            }
        }

        // Delivery Method
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = t("2. طريقة التسليم", "2. Delivery Option"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = deliveryOption == "EXPRESS",
                            onClick = { deliveryOption = "EXPRESS" },
                            label = { Text(t("توصيل سريع", "Express Courier")) }
                        )
                        FilterChip(
                            selected = deliveryOption == "PICKUP",
                            onClick = { deliveryOption = "PICKUP" },
                            label = { Text(t("استلام من معرض سوا", "SAWA Branch Pickup")) }
                        )
                    }
                }
            }
        }

        // Payment Method
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = t("3. طريقة الدفع", "3. Payment Method"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paymentMethod == "CASH_ON_DELIVERY",
                            onClick = { paymentMethod = "CASH_ON_DELIVERY" },
                            label = { Text(t("عند الاستلام", "Cash on Delivery")) }
                        )
                        FilterChip(
                            selected = paymentMethod == "BANK_TRANSFER",
                            onClick = { paymentMethod = "BANK_TRANSFER" },
                            label = { Text(t("تحويل بنكي", "Bank Transfer")) }
                        )
                        if (role == AppRole.MERCHANT) {
                            FilterChip(
                                selected = paymentMethod == "B2B_INVOICE",
                                onClick = { paymentMethod = "B2B_INVOICE" },
                                label = { Text(t("فاتورة آجل B2B", "B2B Net-30")) }
                            )
                        }
                    }
                }
            }
        }

        // Summary + Submit
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t("المجموع الفرعي", "Subtotal"))
                        Text("$${String.format(Locale.US, "%.2f", subtotal)}", fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t("الشحن", "Shipping"))
                        Text(if (shipping == 0.0) t("مجاني", "FREE") else "$$shipping")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t("الضريبة (5%)", "Tax (5%)"))
                        Text("$${String.format(Locale.US, "%.2f", tax)}")
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t("الإجمالي", "Total"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", total)}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    validationError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            if (fullName.isBlank() || address.isBlank() || city.isBlank() || phone.isBlank()) {
                                validationError = "يرجى تعبئة الاسم، الهاتف، العنوان والمدينة / Please complete name, phone, address & city."
                            } else {
                                validationError = null
                                onPlaceOrder(
                                    fullName,
                                    address,
                                    city,
                                    postalCode,
                                    phone,
                                    "$paymentMethod ($deliveryOption)"
                                )
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_place_order_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(t("تأكيد وإصدار رمز التتبع", "Confirm Order & Generate Tracking"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderConfirmationScreen(
    order: Order?,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onContinueShopping)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("order_confirmation_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = SawaCircuitGreen,
            modifier = Modifier.size(72.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = t("تم تأكيد طلبك بنجاح!", "Order Confirmed!"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        if (order != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t("رقم الطلب", "Order #"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(order.orderNumber, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(t("رمز التتبع المباشر", "Live Tracking Code"), style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                text = order.trackingCode,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t("الإجمالي المدفوع", "Total"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "$${String.format(Locale.US, "%.2f", order.totalAmount)}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onViewOrders,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("confirmation_view_orders_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(t("تتبع طلباتي", "View Order History"))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onContinueShopping,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(t("متابعة التسوق في فضاء سوا", "Continue Shopping"))
        }
    }
}
