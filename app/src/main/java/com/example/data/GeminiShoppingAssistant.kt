package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "SawaGeminiAI"

data class AiStreamUpdate(
    val accumulatedText: String,
    val recommendedIds: List<String>
)

class GeminiShoppingAssistant {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are SAWA Space AI (مساعد فضاء سوا الذكي), the bilingual technical sales engineer and shopping advisor for SAWA Computers & Telecom (شركة سوا للكمبيوتر والاتصالات).
                    You help retail shoppers, B2B merchants, and IT managers choose laptops, custom PCs, smartphones, printers, POS & biometric terminals, monitors, solar energy systems, CCTV kits, networking gear, and Al-Mizan Accounting Software.

                    Rules:
                    - Respond in the same language as the user's message (Arabic by default if Arabic UI is active, or English if asked in English).
                    - Ground recommendations strictly in the live SAWA Space Catalog provided in the prompt.
                    - Whenever recommending a specific catalog item, include its exact tag [ID:<product_id>] so the app displays a tappable product card.
                    - Highlight key specs, warranty, and B2B wholesale pricing if the shopper is in Merchant mode.
                    - When photos are attached, identify the hardware or setup and suggest the closest compatible products from SAWA Space.
                    """.trimIndent()
                )
            }
        )
    }

    fun streamAdvice(
        userPrompt: String,
        language: AppLanguage,
        role: AppRole,
        catalog: List<Product>,
        cartItems: List<CartItem>,
        conversationHistory: List<AiChatMessage>,
        attachedImages: List<Bitmap>
    ): Flow<AiStreamUpdate> = flow {
        val catalogDigest = buildString {
            appendLine("=== LIVE SAWA SPACE (فضاء سوا) CATALOG ===")
            appendLine("Active Language: ${language.code} | Active Role: ${role.name}")
            catalog.forEach { p ->
                appendLine(
                    "- [ID:${p.id}] ${p.nameAr} / ${p.nameEn} | SKU:${p.sku} | Brand:${p.brand} | Dept:${p.category} | Retail:$${p.price} | B2B Wholesale:$${p.wholesalePrice} | Stock:${p.stockQuantity} | Warranty:${p.warrantyMonths}m | Specs:${p.specsEn.entries.joinToString(", ") { "${it.key}:${it.value}" }}"
                )
            }
            if (cartItems.isNotEmpty()) {
                appendLine("=== CURRENT CART ===")
                cartItems.forEach { c ->
                    appendLine("- ${c.productNameAr} (${c.productNameEn}) x${c.quantity} @ $${c.activeUnitPrice(role)}")
                }
            }
        }

        val recentContext = conversationHistory
            .filter { !it.error && !it.streaming && it.text.isNotBlank() }
            .takeLast(6)
            .joinToString("\n") { msg ->
                val speaker = if (msg.fromUser) "Customer" else "SAWA AI"
                "$speaker: ${msg.text.take(360)}"
            }

        val fullPrompt = buildString {
            appendLine(catalogDigest)
            if (recentContext.isNotBlank()) {
                appendLine("=== RECENT CONVERSATION ===")
                appendLine(recentContext)
            }
            appendLine("=== CURRENT REQUEST ===")
            appendLine(
                userPrompt.ifBlank {
                    if (language == AppLanguage.AR) {
                        "حلل هذه الصورة واقترح أفضل الأجهزة المتوافقة من كتالوج فضاء سوا."
                    } else {
                        "Analyze this hardware photo and recommend matching products from the SAWA Space catalog."
                    }
                }
            )
        }

        val requestContent = content("user") {
            attachedImages.take(2).forEach { bitmap -> image(bitmap) }
            text(fullPrompt)
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                model.generateContentStream(requestContent).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        val textNow = accumulated.toString()
                        emit(
                            AiStreamUpdate(
                                accumulatedText = cleanDisplayText(textNow),
                                recommendedIds = extractRecommendedIds(textNow, catalog)
                            )
                        )
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini streaming timed out", e)
            throw IllegalStateException("Assistant timed out after 60 seconds. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI request failed", e)
            throw e
        }
    }

    private fun extractRecommendedIds(rawText: String, catalog: List<Product>): List<String> {
        val validIds = catalog.map { it.id }.toSet()
        val idRegex = Regex("""\[ID:([a-zA-Z0-9_\-]+)]""")
        val matched = idRegex.findAll(rawText)
            .map { it.groupValues[1] }
            .filter { it in validIds }
            .distinct()
            .toList()
        if (matched.isNotEmpty()) return matched.take(4)

        return catalog
            .filter { p ->
                rawText.contains(p.nameEn, ignoreCase = true) ||
                    rawText.contains(p.nameAr, ignoreCase = true)
            }
            .map { it.id }
            .take(4)
    }

    private fun cleanDisplayText(rawText: String): String =
        rawText.replace(Regex("""\s*\[ID:[a-zA-Z0-9_\-]+]"""), "").trim()
}
