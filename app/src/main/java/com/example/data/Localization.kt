package com.example.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String) {
    AR("AR"),
    EN("EN")
}

enum class AppThemeMode(val labelAr: String, val labelEn: String) {
    LIGHT("فاتح", "Light"),
    DARK("داكن", "Dark"),
    SYSTEM("تلقائي", "System");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn
}

enum class AppRole(val labelAr: String, val labelEn: String) {
    CUSTOMER("عميل", "Customer"),
    MERCHANT("تجارة الجملة B2B", "B2B Wholesale"),
    ADMIN("الإدارة", "Management");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.AR) labelAr else labelEn
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.AR }

@Composable
fun t(ar: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.AR) ar else en

fun bi(lang: AppLanguage, ar: String, en: String): String =
    if (lang == AppLanguage.AR) ar else en
