package com.pixel.callreminderprototype.domain.model

enum class RepeatMode(val label: String) {
    NONE("None"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
}

data class ReminderItem(
    val id: String,
    val title: String,
    val timeMillis: Long,
    val startAt: Long = timeMillis,
    val language: String = "en",
    val repeat: RepeatMode = RepeatMode.NONE,
    val enabled: Boolean = true,
    val description: String = "",
    val completedOccurrenceAt: Long? = null,
    val hiddenFromHome: Boolean = false,
)

enum class AutomationType {
    REMINDER,
    WEATHER,
}

enum class AutomationCategory(val key: String) {
    AUTO("auto"),
    TABLETS("tablets"),
    HYDRATION("hydration"),
}

data class AutomationItem(
    val id: String,
    val startAt: Long = System.currentTimeMillis(),
    val type: AutomationType,
    val category: AutomationCategory = AutomationCategory.AUTO,
    val title: String,
    val subtitle: String = "",
    val mealTiming: String = "",
    val city: String = "",
    val hour: Int = 8,
    val minute: Int = 0,
    val days: List<Int> = emptyList(),
    val language: String = "en",
    val enabled: Boolean = true,
)

data class TodoItem(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val missed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val hasScheduledTime: Boolean = false,
)

data class TodoProgressSummary(
    val completed: List<TodoItem>,
    val pending: List<TodoItem>,
    val missed: List<TodoItem>,
) {
    val totalCount: Int get() = completed.size + pending.size + missed.size
    val completionPercent: Int
        get() = if (totalCount == 0) 0 else ((completed.size * 100f) / totalCount).toInt()
}

data class DropbuyProduct(
    val id: String,
    val title: String,
    val productUrl: String,
    val storeName: String,
    val imageUrl: String = "",
    val currencySymbol: String = "₹",
    val currentPrice: Double,
    val targetPrice: Double,
    val initialPrice: Double = currentPrice,
    val monitoringEnabled: Boolean = true,
    val lastCheckedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastError: String? = null,
) {
    val isTargetReached: Boolean get() = currentPrice > 0.0 && currentPrice <= targetPrice
    val priceDeltaFromInitial: Double get() = currentPrice - initialPrice
}

data class DropbuyPricePoint(
    val id: String,
    val productId: String,
    val price: Double,
    val recordedAt: Long,
    val note: String = "",
)

data class DropbuyProductWithHistory(
    val product: DropbuyProduct,
    val history: List<DropbuyPricePoint>,
)

data class ExtractedProductInfo(
    val title: String,
    val price: Double?,
    val currencySymbol: String = "₹",
    val imageUrl: String = "",
    val storeName: String = "",
)

enum class FeedbackKind(val label: String) {
    FEATURE_REQUEST("Feature request & feedback"),
    ISSUE("Issues"),
}

data class FeedbackReport(
    val id: String,
    val kind: FeedbackKind,
    val subject: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class WeatherSettings(
    val city: String = "",
    val language: String = "en",
    val enabled: Boolean = false,
)

data class VoiceSettings(
    val voiceName: String? = null,
    val voiceLabel: String = "Automatic device voice",
)

data class UserAccount(
    val firstName: String,
    val phoneNumber: String,
    val email: String,
    val city: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class WeatherSnapshot(
    val city: String,
    val temperatureC: Int,
    val condition: String,
)

data class DetailedWeather(
    val city: String,
    val country: String,
    val temperatureC: Int,
    val feelsLikeC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val rainChancePercent: Int,
    val sunrise: String,
    val sunset: String,
    val spokenReport: String,
)

data class IncomingCallPayload(
    val id: String,
    val title: String,
    val spokenMessage: String,
    val occurrenceTimeMillis: Long? = null,
    val isReminder: Boolean = true,
)

data class MotivationQuote(
    val text: String,
    val author: String,
)

data class AppPermissionStatus(
    val notificationsGranted: Boolean,
    val exactAlarmsGranted: Boolean,
    val fullScreenIntentGranted: Boolean,
    val locationGranted: Boolean,
)
