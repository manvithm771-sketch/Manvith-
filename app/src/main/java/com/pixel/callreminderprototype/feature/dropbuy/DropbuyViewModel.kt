package com.pixel.callreminderprototype.feature.dropbuy

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import com.pixel.callreminderprototype.domain.policy.DropbuyAlertPolicy
import com.pixel.callreminderprototype.domain.repository.AppNotifier
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

data class DropbuyUiState(
    val items: List<DropbuyProductWithHistory> = emptyList(),
    val isExtracting: Boolean = false,
    val extractedInfo: ExtractedProductInfo? = null,
    val extractError: String? = null,
    val checkingProductId: String? = null,
    val isCheckingAll: Boolean = false,
    val isOnline: Boolean = true,
) {
    val targetReachedCount: Int
        get() = items.count { it.product.isTargetReached }
}

@HiltViewModel
class DropbuyViewModel @Inject constructor(
    private val dropbuyRepository: DropbuyRepository,
    private val notificationHelper: AppNotifier,
    private val okHttpClient: OkHttpClient,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _isExtracting = MutableStateFlow(false)
    private val _extractedInfo = MutableStateFlow<ExtractedProductInfo?>(null)
    private val _extractError = MutableStateFlow<String?>(null)
    private val _checkingProductId = MutableStateFlow<String?>(null)
    private val _isCheckingAll = MutableStateFlow(false)

    private val baseFlow = combine(
        dropbuyRepository.productsWithHistory,
        _isExtracting,
        _extractedInfo,
        _extractError,
        _checkingProductId,
    ) { items, extracting, extracted, error, checkingId ->
        DropbuyUiState(
            items = items,
            isExtracting = extracting,
            extractedInfo = extracted,
            extractError = error,
            checkingProductId = checkingId,
        )
    }

    val uiState: StateFlow<DropbuyUiState> = combine(
        baseFlow,
        _isCheckingAll,
        networkMonitor.isOnline,
    ) { base, checkingAll, online ->
        base.copy(isCheckingAll = checkingAll, isOnline = online)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DropbuyUiState(
            items = dropbuyRepository.productsWithHistory.value,
            isOnline = networkMonitor.isOnline.value,
        ),
    )

    fun clearExtractState() {
        _isExtracting.value = false
        _extractedInfo.value = null
        _extractError.value = null
    }

    fun extractFromUrl(url: String, onExtracted: (ExtractedProductInfo) -> Unit) {
        if (!networkMonitor.isOnline.value) {
            _extractError.value = "You're offline. Connect to the internet to fetch store product details."
            return
        }
        viewModelScope.launch {
            _isExtracting.value = true
            _extractError.value = null
            dropbuyRepository.extractProductFromUrl(url)
                .onSuccess { info ->
                    _extractedInfo.value = info
                    onExtracted(info)
                }
                .onFailure { err ->
                    _extractError.value = err.message ?: "Unable to fetch product metadata."
                }
            _isExtracting.value = false
        }
    }

    fun saveProduct(
        product: DropbuyProduct,
        initialHistoryNote: String = "Initial tracked price",
        onSaved: () -> Unit = {},
    ) {
        viewModelScope.launch {
            dropbuyRepository.saveProduct(product, initialHistoryNote)
            if (DropbuyAlertPolicy.shouldNotifyPriceDrop(product, product.currentPrice)) {
                notificationHelper.showDropbuyPriceAlertNotification(
                    productId = product.id,
                    productTitle = product.title,
                    formattedCurrentPrice = DateTimeFormatters.formatPrice(product.currentPrice, product.currencySymbol),
                    formattedTargetPrice = DateTimeFormatters.formatPrice(product.targetPrice, product.currencySymbol),
                )
            }
            onSaved()
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            dropbuyRepository.deleteProduct(id)
            notificationHelper.cancelNotification("dropbuy_$id")
        }
    }

    fun setMonitoringEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch {
            dropbuyRepository.setMonitoringEnabled(id, enabled)
        }
    }

    fun checkPriceNow(id: String, onMessage: (String) -> Unit) {
        if (!networkMonitor.isOnline.value) {
            onMessage("You're offline. Connect to the internet to check live store prices.")
            return
        }
        viewModelScope.launch {
            _checkingProductId.value = id
            dropbuyRepository.checkProductPrice(id)
                .onSuccess { updated ->
                    if (DropbuyAlertPolicy.shouldNotifyPriceDrop(updated, updated.currentPrice)) {
                        notificationHelper.showDropbuyPriceAlertNotification(
                            productId = updated.id,
                            productTitle = updated.title,
                            formattedCurrentPrice = DateTimeFormatters.formatPrice(updated.currentPrice, updated.currencySymbol),
                            formattedTargetPrice = DateTimeFormatters.formatPrice(updated.targetPrice, updated.currencySymbol),
                        )
                        onMessage("Target price reached! Current: ${DateTimeFormatters.formatPrice(updated.currentPrice, updated.currencySymbol)}")
                    } else if (updated.lastError != null) {
                        onMessage(updated.lastError)
                    } else {
                        onMessage("Price updated: ${DateTimeFormatters.formatPrice(updated.currentPrice, updated.currencySymbol)}")
                    }
                }
                .onFailure { err ->
                    onMessage(err.message ?: "Price check failed.")
                }
            _checkingProductId.value = null
        }
    }

    fun checkAllPrices(onMessage: (String) -> Unit) {
        if (!networkMonitor.isOnline.value) {
            onMessage("You're offline. Connect to the internet to check live prices.")
            return
        }
        viewModelScope.launch {
            val active = dropbuyRepository.getMonitoredProductsOnce()
                .filter { it.monitoringEnabled && it.productUrl.isNotBlank() }
            if (active.isEmpty()) {
                onMessage("No monitored product links to check.")
                return@launch
            }
            _isCheckingAll.value = true
            var alertsTriggered = 0
            active.forEach { product ->
                dropbuyRepository.checkProductPrice(product.id).onSuccess { updated ->
                    if (DropbuyAlertPolicy.shouldNotifyPriceDrop(updated, updated.currentPrice)) {
                        alertsTriggered++
                        notificationHelper.showDropbuyPriceAlertNotification(
                            productId = updated.id,
                            productTitle = updated.title,
                            formattedCurrentPrice = DateTimeFormatters.formatPrice(updated.currentPrice, updated.currencySymbol),
                            formattedTargetPrice = DateTimeFormatters.formatPrice(updated.targetPrice, updated.currencySymbol),
                        )
                    }
                }
            }
            _isCheckingAll.value = false
            onMessage(
                if (alertsTriggered > 0) "$alertsTriggered item(s) hit your target price!"
                else "Checked ${active.size} tracked item(s)."
            )
        }
    }

    fun recordManualPrice(id: String, newPrice: Double, note: String = "Manual price update", onMessage: (String) -> Unit) {
        viewModelScope.launch {
            dropbuyRepository.updatePriceSnapshot(id, newPrice, note)
            val updated = dropbuyRepository.productsWithHistory.value.find { it.product.id == id }?.product
            if (updated != null && DropbuyAlertPolicy.shouldNotifyPriceDrop(updated, newPrice)) {
                notificationHelper.showDropbuyPriceAlertNotification(
                    productId = updated.id,
                    productTitle = updated.title,
                    formattedCurrentPrice = DateTimeFormatters.formatPrice(newPrice, updated.currencySymbol),
                    formattedTargetPrice = DateTimeFormatters.formatPrice(updated.targetPrice, updated.currencySymbol),
                )
                onMessage("Target price alert triggered!")
            } else {
                onMessage("Price snapshot saved.")
            }
        }
    }

    suspend fun loadProductBitmap(imageUrl: String): Bitmap? = withContext(Dispatchers.IO) {
        if (!networkMonitor.isOnline.value || !DropbuyAlertPolicy.isValidHttpUrl(imageUrl)) return@withContext null
        runCatching {
            val request = Request.Builder().url(imageUrl).get().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.byteStream()?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        }.getOrNull()
    }
}
