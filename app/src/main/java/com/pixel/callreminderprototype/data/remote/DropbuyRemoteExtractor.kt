package com.pixel.callreminderprototype.data.remote

import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import com.pixel.callreminderprototype.domain.policy.DropbuyAlertPolicy
import com.pixel.callreminderprototype.domain.policy.DropbuyHtmlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DropbuyRemoteExtractor @Inject constructor(
    private val okHttpClient: OkHttpClient,
) {
    suspend fun extractFromUrl(url: String): Result<ExtractedProductInfo> = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        if (!DropbuyAlertPolicy.isValidHttpUrl(cleanUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid http:// or https:// product URL."))
        }
        runCatching {
            val request = Request.Builder()
                .url(cleanUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36",
                )
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "en-US,en;q=0.9")
                .get()
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Store returned HTTP ${response.code}")
                }
                val html = response.body?.string().orEmpty()
                if (html.isBlank()) {
                    throw IllegalStateException("Empty product page received.")
                }
                DropbuyHtmlParser.parseHtml(cleanUrl, html)
            }
        }
    }
}
