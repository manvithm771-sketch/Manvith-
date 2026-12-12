package com.pixel.callreminderprototype.domain.policy

import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import kotlin.math.roundToInt

object DropbuyAlertPolicy {
    fun shouldNotifyPriceDrop(
        product: DropbuyProduct,
        latestPrice: Double,
    ): Boolean {
        return product.monitoringEnabled && latestPrice > 0.0 && latestPrice <= product.targetPrice
    }

    fun discountPercentFromInitial(initialPrice: Double, currentPrice: Double): Int {
        if (initialPrice <= 0.0 || currentPrice >= initialPrice) return 0
        return (((initialPrice - currentPrice) / initialPrice) * 100.0).roundToInt().coerceIn(0, 99)
    }

    fun validateProductInput(
        title: String,
        url: String,
        currentPriceRaw: String,
        targetPriceRaw: String,
    ): ValidationResult {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        val current = currentPriceRaw.trim().toDoubleOrNull()
        val target = targetPriceRaw.trim().toDoubleOrNull()

        return when {
            cleanUrl.isNotEmpty() && !isValidHttpUrl(cleanUrl) ->
                ValidationResult.Invalid("Enter a valid http:// or https:// product link.")
            cleanTitle.isEmpty() ->
                ValidationResult.Invalid("Enter a product name.")
            current == null || current <= 0.0 ->
                ValidationResult.Invalid("Enter a valid current price.")
            target == null || target <= 0.0 ->
                ValidationResult.Invalid("Enter a valid target alert price.")
            else -> ValidationResult.Valid
        }
    }

    fun isValidHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    fun extractStoreName(url: String): String {
        return runCatching {
            val host = URI(url.trim()).host.orEmpty().lowercase().removePrefix("www.")
            val main = host.substringBefore(".")
            main.replaceFirstChar { it.uppercaseChar() }.ifBlank { "Online Store" }
        }.getOrDefault("Online Store")
    }
}

object DropbuyHtmlParser {

    fun parseHtml(url: String, html: String): ExtractedProductInfo {
        val store = DropbuyAlertPolicy.extractStoreName(url)
        val metaTitle = extractMetaContent(html, "og:title")
            ?: extractMetaContent(html, "twitter:title")
            ?: extractTagText(html, "title")
            ?: "Tracked Product"

        val imageUrl = extractMetaContent(html, "og:image")
            ?: extractMetaContent(html, "twitter:image")
            ?: ""

        var currencySymbol = currencyToSymbol(
            extractMetaContent(html, "product:price:currency")
                ?: extractMetaContent(html, "og:price:currency")
        )

        var parsedPrice = parseNumericPrice(
            extractMetaContent(html, "product:price:amount")
                ?: extractMetaContent(html, "og:price:amount")
        )

        var jsonLdTitle: String? = null
        var jsonLdImage: String? = null

        if (parsedPrice == null || metaTitle == "Tracked Product") {
            val ldMatches = Regex(
                "<script[^>]*type=[\"']application/ld\\+json[\"'][^>]*>(.*?)</script>",
                setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
            ).findAll(html)
            for (match in ldMatches) {
                val rawJson = match.groupValues.getOrNull(1)?.trim().orEmpty()
                if (rawJson.isEmpty()) continue
                val parsed = parseJsonLdProduct(rawJson)
                if (parsed.title != null && jsonLdTitle == null) jsonLdTitle = parsed.title
                if (parsed.image != null && jsonLdImage == null) jsonLdImage = parsed.image
                if (parsed.currency != null && currencySymbol == "₹") {
                    currencySymbol = currencyToSymbol(parsed.currency)
                }
                if (parsed.price != null) {
                    parsedPrice = parsed.price
                    break
                }
            }
        }

        if (parsedPrice == null) {
            val pricePattern = Regex("""([₹$€£])\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)""")
            val fallbackMatch = pricePattern.find(html)
            if (fallbackMatch != null) {
                currencySymbol = fallbackMatch.groupValues[1]
                parsedPrice = parseNumericPrice(fallbackMatch.groupValues[2])
            }
        }

        val finalTitle = (jsonLdTitle ?: metaTitle)
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(140)
            .ifEmpty { "Tracked Product" }

        return ExtractedProductInfo(
            title = finalTitle,
            price = parsedPrice,
            currencySymbol = currencySymbol,
            imageUrl = jsonLdImage?.ifBlank { imageUrl } ?: imageUrl,
            storeName = store,
        )
    }

    private data class JsonLdExtract(
        val title: String? = null,
        val price: Double? = null,
        val currency: String? = null,
        val image: String? = null,
    )

    private fun parseJsonLdProduct(rawJson: String): JsonLdExtract {
        return runCatching {
            val trimmed = rawJson.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val found = extractFromJsonObject(obj)
                    if (found.price != null || found.title != null) return@runCatching found
                }
                JsonLdExtract()
            } else {
                extractFromJsonObject(JSONObject(trimmed))
            }
        }.getOrDefault(JsonLdExtract())
    }

    private fun extractFromJsonObject(obj: JSONObject): JsonLdExtract {
        val name = obj.optString("name").takeIf { it.isNotBlank() }
        val img = when (val rawImg = obj.opt("image")) {
            is String -> rawImg.takeIf { it.isNotBlank() }
            is JSONArray -> rawImg.optString(0).takeIf { it.isNotBlank() }
            else -> null
        }

        val offersObj = when (val rawOffers = obj.opt("offers")) {
            is JSONObject -> rawOffers
            is JSONArray -> rawOffers.optJSONObject(0)
            else -> null
        }
        val price = parseNumericPrice(offersObj?.optString("price"))
            ?: parseNumericPrice(offersObj?.optString("lowPrice"))
            ?: parseNumericPrice(obj.optString("price"))
        val currency = offersObj?.optString("priceCurrency")?.takeIf { it.isNotBlank() }

        if (price != null) {
            return JsonLdExtract(title = name, price = price, currency = currency, image = img)
        }
        val graph = obj.optJSONArray("@graph")
        if (graph != null) {
            for (i in 0 until graph.length()) {
                val node = graph.optJSONObject(i) ?: continue
                val res = extractFromJsonObject(node)
                if (res.price != null) return res
            }
        }
        return JsonLdExtract(title = name, price = null, currency = currency, image = img)
    }

    private fun extractMetaContent(html: String, key: String): String? {
        val escaped = Regex.escape(key)
        val patterns = listOf(
            Regex("""<meta[^>]+(?:property|name)=["']$escaped["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE),
            Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["']$escaped["']""", RegexOption.IGNORE_CASE),
        )
        for (regex in patterns) {
            val match = regex.find(html)
            if (match != null) {
                return decodeHtmlEntities(match.groupValues[1].trim()).takeIf { it.isNotEmpty() }
            }
        }
        return null
    }

    private fun extractTagText(html: String, tag: String): String? {
        val regex = Regex("""<$tag[^>]*>(.*?)</$tag>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        return regex.find(html)?.groupValues?.getOrNull(1)?.let(::decodeHtmlEntities)?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun decodeHtmlEntities(raw: String): String {
        return raw
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }

    internal fun parseNumericPrice(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.replace(",", "").replace(Regex("[^0-9.]"), "")
        val parsed = cleaned.toDoubleOrNull() ?: return null
        return if (parsed > 0.0) parsed else null
    }

    internal fun currencyToSymbol(currency: String?): String {
        return when (currency?.trim()?.uppercase()) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "INR" -> "₹"
            else -> "₹"
        }
    }
}
