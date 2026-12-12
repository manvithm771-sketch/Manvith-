package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.data.remote.DropbuyRemoteExtractor
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.policy.DropbuyAlertPolicy
import com.pixel.callreminderprototype.domain.policy.DropbuyHtmlParser
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DropbuyPoliciesTest {

    @Test
    fun alertPolicyValidatesInputsAndComputesDiscount() {
        assertTrue(DropbuyAlertPolicy.isValidHttpUrl("https://www.amazon.in/dp/B09XS7JWHH"))
        assertFalse(DropbuyAlertPolicy.isValidHttpUrl("ftp://invalid.example.com/item"))
        assertEquals("Amazon", DropbuyAlertPolicy.extractStoreName("https://www.amazon.in/dp/B09XS7JWHH"))
        assertEquals("Flipkart", DropbuyAlertPolicy.extractStoreName("https://flipkart.com/item/p/123"))

        val valid = DropbuyAlertPolicy.validateProductInput(
            title = "Sony WH-1000XM5",
            url = "https://www.amazon.in/dp/B09XS7JWHH",
            currentPriceRaw = "29990",
            targetPriceRaw = "24990",
        )
        assertTrue(valid is ValidationResult.Valid)

        val badUrl = DropbuyAlertPolicy.validateProductInput(
            title = "Sony",
            url = "not-a-url",
            currentPriceRaw = "29990",
            targetPriceRaw = "24990",
        )
        assertTrue(badUrl is ValidationResult.Invalid)

        val badTarget = DropbuyAlertPolicy.validateProductInput(
            title = "Sony",
            url = "https://www.amazon.in/dp/B09XS7JWHH",
            currentPriceRaw = "29990",
            targetPriceRaw = "0",
        )
        assertTrue(badTarget is ValidationResult.Invalid)

        assertEquals(20, DropbuyAlertPolicy.discountPercentFromInitial(1000.0, 800.0))
        assertEquals(0, DropbuyAlertPolicy.discountPercentFromInitial(1000.0, 1200.0))

        val tracked = DropbuyProduct(
            id = "p1",
            title = "Headphones",
            productUrl = "https://store.example.com/p1",
            storeName = "Store",
            currentPrice = 2499.0,
            targetPrice = 2500.0,
            monitoringEnabled = true,
        )
        assertTrue(DropbuyAlertPolicy.shouldNotifyPriceDrop(tracked, 2499.0))
        assertFalse(DropbuyAlertPolicy.shouldNotifyPriceDrop(tracked.copy(monitoringEnabled = false), 2499.0))
        assertFalse(DropbuyAlertPolicy.shouldNotifyPriceDrop(tracked, 2600.0))
    }

    @Test
    fun htmlParserExtractsOpenGraphJsonLdAndFallbackPrices() {
        val ogHtml = """
            <html>
              <head>
                <meta property="og:title" content="Noise Cancelling Headphones &amp; Case" />
                <meta property="og:image" content="https://cdn.example.com/img.jpg" />
                <meta property="product:price:amount" content="19,999.00" />
                <meta property="product:price:currency" content="INR" />
              </head>
              <body></body>
            </html>
        """.trimIndent()
        val ogResult = DropbuyHtmlParser.parseHtml("https://www.amazon.in/dp/123", ogHtml)
        assertEquals("Noise Cancelling Headphones & Case", ogResult.title)
        assertEquals(19999.0, ogResult.price!!, 0.01)
        assertEquals("₹", ogResult.currencySymbol)
        assertEquals("https://cdn.example.com/img.jpg", ogResult.imageUrl)
        assertEquals("Amazon", ogResult.storeName)

        val jsonLdHtml = """
            <html>
              <head>
                <title>Fallback Title</title>
                <script type="application/ld+json">
                  {
                    "@type": "Product",
                    "name": "Mechanical Keyboard Pro",
                    "image": ["https://cdn.example.com/kb.png"],
                    "offers": {
                      "@type": "Offer",
                      "price": "129.99",
                      "priceCurrency": "USD"
                    }
                  }
                </script>
              </head>
              <body></body>
            </html>
        """.trimIndent()
        val ldResult = DropbuyHtmlParser.parseHtml("https://shop.bestbuy.com/kb", jsonLdHtml)
        assertEquals("Mechanical Keyboard Pro", ldResult.title)
        assertEquals(129.99, ldResult.price!!, 0.01)
        assertEquals("$", ldResult.currencySymbol)
        assertEquals("https://cdn.example.com/kb.png", ldResult.imageUrl)

        val regexHtml = """
            <html>
              <head><title>Espresso Grinder</title></head>
              <body><span>Today's deal: €249.50</span></body>
            </html>
        """.trimIndent()
        val regexResult = DropbuyHtmlParser.parseHtml("https://coffee.example.de/grinder", regexHtml)
        assertEquals("Espresso Grinder", regexResult.title)
        assertEquals(249.50, regexResult.price!!, 0.01)
        assertEquals("€", regexResult.currencySymbol)
    }

    @Test
    fun remoteExtractorFetchesAndParsesViaMockWebServer() = runTest {
        val server = MockWebServer()
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    <html>
                      <head>
                        <meta property="og:title" content="Standing Desk Frame" />
                        <meta property="og:price:amount" content="14500" />
                        <meta property="og:price:currency" content="INR" />
                      </head>
                    </html>
                    """.trimIndent()
                )
        )
        server.start()
        try {
            val extractor = DropbuyRemoteExtractor(OkHttpClient())
            val url = server.url("/desk").toString()
            val result = extractor.extractFromUrl(url)
            assertTrue(result.isSuccess)
            val info = result.getOrThrow()
            assertEquals("Standing Desk Frame", info.title)
            assertEquals(14500.0, info.price!!, 0.01)
            assertEquals("₹", info.currencySymbol)

            val badUrlResult = extractor.extractFromUrl("not_a_url")
            assertTrue(badUrlResult.isFailure)
        } finally {
            server.shutdown()
        }
    }
}
