package com.pixel.callreminderprototype.domain.repository

import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import com.pixel.callreminderprototype.domain.model.FeedbackKind
import com.pixel.callreminderprototype.domain.model.FeedbackReport
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.VoiceSettings
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ReminderRepository {
    val reminders: StateFlow<List<ReminderItem>>
    suspend fun getAllRemindersOnce(): List<ReminderItem>
    suspend fun getReminderByIdOnce(id: String): ReminderItem?
    suspend fun saveReminder(item: ReminderItem)
    suspend fun setReminderEnabled(id: String, enabled: Boolean)
    suspend fun deleteReminder(id: String)
    suspend fun markReminderCompleted(id: String, occurrenceMillis: Long)
}

interface AutomationRepository {
    val automations: StateFlow<List<AutomationItem>>
    suspend fun getAllAutomationsOnce(): List<AutomationItem>
    suspend fun getAutomationByIdOnce(id: String): AutomationItem?
    suspend fun saveAutomation(item: AutomationItem)
    suspend fun setAutomationEnabled(id: String, enabled: Boolean)
    suspend fun deleteAutomation(id: String)
}

interface TodoRepository {
    val todos: StateFlow<List<TodoItem>>
    suspend fun getAllTodosOnce(): List<TodoItem>
    suspend fun getTodoByIdOnce(id: String): TodoItem?
    suspend fun addTodo(title: String, dueAt: Long?, hasScheduledTime: Boolean = false)
    suspend fun updateTodo(id: String, title: String, dueAt: Long?, hasScheduledTime: Boolean)
    suspend fun markTodoCompleted(id: String)
    suspend fun markTodoMissed(id: String)
    suspend fun deleteTodo(id: String)
}

interface DropbuyRepository {
    val productsWithHistory: StateFlow<List<DropbuyProductWithHistory>>
    suspend fun getMonitoredProductsOnce(): List<DropbuyProduct>
    suspend fun extractProductFromUrl(url: String): Result<ExtractedProductInfo>
    suspend fun saveProduct(product: DropbuyProduct, initialHistoryNote: String = "Initial tracked price")
    suspend fun deleteProduct(id: String)
    suspend fun setMonitoringEnabled(id: String, enabled: Boolean)
    suspend fun updatePriceSnapshot(id: String, newPrice: Double, note: String = "Price check")
    suspend fun checkProductPrice(id: String): Result<DropbuyProduct>
}

interface FeedbackRepository {
    val reports: Flow<List<FeedbackReport>>
    suspend fun submitReport(kind: FeedbackKind, subject: String, description: String)
}

interface PreferencesRepository {
    val userAccount: StateFlow<UserAccount?>
    val onboardingCompleted: StateFlow<Boolean>
    val weatherSettings: StateFlow<WeatherSettings>
    val voiceSettings: StateFlow<VoiceSettings>
    val callingEnabled: StateFlow<Boolean>
    val profilePhotoPath: StateFlow<String?>

    suspend fun getCallingEnabledOnce(): Boolean
    suspend fun getWeatherSettingsOnce(): WeatherSettings
    suspend fun saveUserAccount(account: UserAccount)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun updateProfileIdentity(name: String, email: String)
    suspend fun saveWeatherSettings(settings: WeatherSettings)
    suspend fun saveVoiceSettings(settings: VoiceSettings)
    suspend fun setCallingEnabled(enabled: Boolean)
    suspend fun saveProfilePhotoPath(path: String?)
}

interface WeatherRepository {
    val cachedSnapshot: StateFlow<WeatherSnapshot?>
    suspend fun fetchSnapshot(city: String): WeatherSnapshot
    suspend fun fetchDetailedWeather(city: String): DetailedWeather
    suspend fun submitRegistration(account: UserAccount)
}

interface ReminderScheduler {
    fun rescheduleAll()
    suspend fun rescheduleAllSuspending() = rescheduleAll()
}

interface AppNotifier {
    fun showDropbuyPriceAlertNotification(
        productId: String,
        productTitle: String,
        formattedCurrentPrice: String,
        formattedTargetPrice: String,
    )

    fun cancelNotification(id: String)
}

interface NetworkMonitor {
    val isOnline: StateFlow<Boolean>
    fun refresh(): Boolean
}
