package com.pixel.callreminderprototype.data.repository

import android.content.Context
import com.pixel.callreminderprototype.core.network.WeatherApiClient
import com.pixel.callreminderprototype.data.local.room.AutomationDao
import com.pixel.callreminderprototype.data.local.room.AutomationEntity
import com.pixel.callreminderprototype.data.local.room.DropbuyDao
import com.pixel.callreminderprototype.data.local.room.DropbuyPriceHistoryEntity
import com.pixel.callreminderprototype.data.local.room.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.room.FeedbackDao
import com.pixel.callreminderprototype.data.local.room.FeedbackReportEntity
import com.pixel.callreminderprototype.data.local.room.ReminderDao
import com.pixel.callreminderprototype.data.local.room.ReminderEntity
import com.pixel.callreminderprototype.data.local.room.TodoDao
import com.pixel.callreminderprototype.data.local.room.TodoEntity
import com.pixel.callreminderprototype.data.remote.DropbuyRemoteExtractor
import com.pixel.callreminderprototype.data.remote.OpenMeteoForecastApi
import com.pixel.callreminderprototype.data.remote.OpenMeteoGeocodingApi
import com.pixel.callreminderprototype.data.remote.RegistrationApi
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import com.pixel.callreminderprototype.domain.model.FeedbackKind
import com.pixel.callreminderprototype.domain.model.FeedbackReport
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.FeedbackRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomReminderRepository @Inject constructor(
    private val dao: ReminderDao,
) : ReminderRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val reminders: StateFlow<List<ReminderItem>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override suspend fun getAllRemindersOnce(): List<ReminderItem> =
        dao.getAllOnce().map { it.toDomain() }

    override suspend fun getReminderByIdOnce(id: String): ReminderItem? =
        dao.getById(id)?.toDomain()

    override suspend fun saveReminder(item: ReminderItem) {
        dao.upsert(ReminderEntity.fromDomain(item))
    }

    override suspend fun setReminderEnabled(id: String, enabled: Boolean) {
        dao.setEnabled(id, if (enabled) 1 else 0)
    }

    override suspend fun deleteReminder(id: String) {
        dao.deleteById(id)
    }

    override suspend fun markReminderCompleted(id: String, occurrenceMillis: Long) {
        val target = dao.getById(id)?.toDomain() ?: return
        val updated = target.copy(
            completedOccurrenceAt = occurrenceMillis,
            hiddenFromHome = if (target.repeat == RepeatMode.NONE) true else target.hiddenFromHome,
        )
        dao.upsert(ReminderEntity.fromDomain(updated))
    }
}

@Singleton
class RoomAutomationRepository @Inject constructor(
    private val dao: AutomationDao,
) : AutomationRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val automations: StateFlow<List<AutomationItem>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override suspend fun getAllAutomationsOnce(): List<AutomationItem> =
        dao.getAllOnce().map { it.toDomain() }

    override suspend fun getAutomationByIdOnce(id: String): AutomationItem? =
        dao.getById(id)?.toDomain()

    override suspend fun saveAutomation(item: AutomationItem) {
        dao.upsert(AutomationEntity.fromDomain(item))
    }

    override suspend fun setAutomationEnabled(id: String, enabled: Boolean) {
        dao.setEnabled(id, if (enabled) 1 else 0)
    }

    override suspend fun deleteAutomation(id: String) {
        dao.deleteById(id)
    }
}

@Singleton
class RoomTodoRepository @Inject constructor(
    private val dao: TodoDao,
) : TodoRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val todos: StateFlow<List<TodoItem>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override suspend fun getAllTodosOnce(): List<TodoItem> =
        dao.getAllOnce().map { it.toDomain() }

    override suspend fun getTodoByIdOnce(id: String): TodoItem? =
        dao.getById(id)?.toDomain()

    override suspend fun addTodo(title: String, dueAt: Long?, hasScheduledTime: Boolean) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        val item = TodoItem(
            id = UUID.randomUUID().toString(),
            title = trimmed,
            completed = false,
            missed = false,
            createdAt = System.currentTimeMillis(),
            dueAt = dueAt,
            hasScheduledTime = hasScheduledTime,
        )
        dao.upsert(TodoEntity.fromDomain(item))
    }

    override suspend fun updateTodo(id: String, title: String, dueAt: Long?, hasScheduledTime: Boolean) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        val target = dao.getById(id)?.toDomain() ?: return
        dao.upsert(
            TodoEntity.fromDomain(
                target.copy(
                    title = trimmed,
                    dueAt = dueAt,
                    hasScheduledTime = hasScheduledTime,
                )
            )
        )
    }

    override suspend fun markTodoCompleted(id: String) {
        val target = dao.getById(id)?.toDomain() ?: return
        dao.upsert(TodoEntity.fromDomain(target.copy(completed = true, missed = false)))
    }

    override suspend fun markTodoMissed(id: String) {
        val target = dao.getById(id)?.toDomain() ?: return
        dao.upsert(
            TodoEntity.fromDomain(
                target.copy(
                    completed = false,
                    missed = true,
                )
            )
        )
    }

    override suspend fun deleteTodo(id: String) {
        dao.deleteById(id)
    }
}

@Singleton
class RoomDropbuyRepository @Inject constructor(
    private val dao: DropbuyDao,
    private val remoteExtractor: DropbuyRemoteExtractor,
) : DropbuyRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val productsWithHistory: StateFlow<List<DropbuyProductWithHistory>> =
        dao.observeProductsWithHistory()
            .map { list -> list.map { it.toDomain() } }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override suspend fun getMonitoredProductsOnce(): List<DropbuyProduct> =
        dao.getMonitoredProducts().map { it.toDomain() }

    override suspend fun extractProductFromUrl(url: String): Result<ExtractedProductInfo> {
        return remoteExtractor.extractFromUrl(url)
    }

    override suspend fun saveProduct(product: DropbuyProduct, initialHistoryNote: String) {
        val existing = dao.getProductById(product.id)
        dao.upsertProduct(DropbuyProductEntity.fromDomain(product))
        if (existing == null || existing.currentPrice != product.currentPrice) {
            dao.insertPriceHistory(
                DropbuyPriceHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    productId = product.id,
                    price = product.currentPrice,
                    recordedAt = System.currentTimeMillis(),
                    note = initialHistoryNote,
                )
            )
        }
    }

    override suspend fun deleteProduct(id: String) {
        dao.deleteProduct(id)
    }

    override suspend fun setMonitoringEnabled(id: String, enabled: Boolean) {
        dao.setMonitoringEnabled(id, if (enabled) 1 else 0)
    }

    override suspend fun updatePriceSnapshot(id: String, newPrice: Double, note: String) {
        val current = dao.getProductById(id)?.toDomain() ?: return
        val now = System.currentTimeMillis()
        val updated = current.copy(
            currentPrice = newPrice,
            lastCheckedAt = now,
            lastError = null,
        )
        dao.upsertProduct(DropbuyProductEntity.fromDomain(updated))
        dao.insertPriceHistory(
            DropbuyPriceHistoryEntity(
                id = UUID.randomUUID().toString(),
                productId = id,
                price = newPrice,
                recordedAt = now,
                note = note,
            )
        )
    }

    override suspend fun checkProductPrice(id: String): Result<DropbuyProduct> {
        val existing = dao.getProductById(id)?.toDomain()
            ?: return Result.failure(IllegalStateException("Product not found."))
        val extracted = remoteExtractor.extractFromUrl(existing.productUrl)
        val now = System.currentTimeMillis()
        return extracted.fold(
            onSuccess = { info ->
                val resolvedPrice = info.price ?: existing.currentPrice
                val updated = existing.copy(
                    title = existing.title.ifBlank { info.title },
                    imageUrl = info.imageUrl.ifBlank { existing.imageUrl },
                    currencySymbol = info.currencySymbol.ifBlank { existing.currencySymbol },
                    currentPrice = resolvedPrice,
                    lastCheckedAt = now,
                    lastError = if (info.price == null) "Price tag unavailable; kept latest tracked price." else null,
                )
                dao.upsertProduct(DropbuyProductEntity.fromDomain(updated))
                if (info.price != null) {
                    dao.insertPriceHistory(
                        DropbuyPriceHistoryEntity(
                            id = UUID.randomUUID().toString(),
                            productId = id,
                            price = resolvedPrice,
                            recordedAt = now,
                            note = "Live price check",
                        )
                    )
                }
                Result.success(updated)
            },
            onFailure = { err ->
                val updated = existing.copy(
                    lastCheckedAt = now,
                    lastError = err.message ?: "Unable to reach store page.",
                )
                dao.upsertProduct(DropbuyProductEntity.fromDomain(updated))
                Result.failure(err)
            },
        )
    }
}

@Singleton
class RoomFeedbackRepository @Inject constructor(
    private val dao: FeedbackDao,
) : FeedbackRepository {
    override val reports: Flow<List<FeedbackReport>> = dao.observeAll()
        .map { list -> list.map { it.toDomain() } }

    override suspend fun submitReport(kind: FeedbackKind, subject: String, description: String) {
        dao.insert(
            FeedbackReportEntity(
                id = UUID.randomUUID().toString(),
                kind = kind.name,
                subject = subject.trim(),
                description = description.trim(),
                createdAt = System.currentTimeMillis(),
            )
        )
    }
}

@Singleton
class RetrofitWeatherRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val geocodingApi: OpenMeteoGeocodingApi,
    private val forecastApi: OpenMeteoForecastApi,
    private val registrationApi: RegistrationApi,
) : WeatherRepository {
    private val prefs = context.applicationContext.getSharedPreferences("remindo_weather_cache", Context.MODE_PRIVATE)

    private val _cachedSnapshot = MutableStateFlow(loadCached())
    override val cachedSnapshot: StateFlow<WeatherSnapshot?> = _cachedSnapshot.asStateFlow()

    override suspend fun fetchSnapshot(city: String): WeatherSnapshot {
        val trimmed = city.trim().ifEmpty { "Bengaluru" }
        val geoJson = JSONObject(geocodingApi.searchCity(name = trimmed))
        val results = geoJson.optJSONArray("results")
        if (results == null || results.length() == 0) {
            throw IllegalStateException("City not found. Check the spelling.")
        }
        val place = results.getJSONObject(0)
        val lat = place.getDouble("latitude")
        val lon = place.getDouble("longitude")
        val resolvedCity = place.optString("name").ifBlank { trimmed }

        val forecastJson = JSONObject(forecastApi.getSnapshot(latitude = lat, longitude = lon))
        val snap = WeatherApiClient.parseSnapshotJson(resolvedCity, forecastJson)
        saveCache(snap)
        return snap
    }

    override suspend fun fetchDetailedWeather(city: String): DetailedWeather {
        val trimmed = city.trim().ifEmpty { "Bengaluru" }
        val geoJson = JSONObject(geocodingApi.searchCity(name = trimmed))
        val results = geoJson.optJSONArray("results")
        if (results == null || results.length() == 0) {
            throw IllegalStateException("City not found. Check the spelling.")
        }
        val place = results.getJSONObject(0)
        val lat = place.getDouble("latitude")
        val lon = place.getDouble("longitude")
        val resolvedCity = place.optString("name").ifBlank { trimmed }
        val country = place.optString("country")

        val forecastJson = JSONObject(forecastApi.getDetailedForecast(latitude = lat, longitude = lon))
        val details = WeatherApiClient.parseDetailedWeatherJson(resolvedCity, country, forecastJson)
        saveCache(WeatherSnapshot(details.city, details.temperatureC, details.condition))
        return details
    }

    override suspend fun submitRegistration(account: UserAccount) {
        val payload = JSONObject().apply {
            put("name", account.firstName)
            put("email", account.email)
            put("phone", account.phoneNumber)
            put("city", account.city)
        }.toString()
        val body = payload.toRequestBody("text/plain;charset=UTF-8".toMediaType())
        val response = registrationApi.registerAccount(body)
        if (!response.isSuccessful) {
            val errorDetail = response.errorBody()?.string()?.trim()?.take(160).orEmpty()
            throw IllegalStateException(
                "Registration failed with HTTP ${response.code()}" +
                    if (errorDetail.isNotEmpty()) ": $errorDetail" else ""
            )
        }
    }

    private fun saveCache(snap: WeatherSnapshot) {
        prefs.edit()
            .putString(KEY_CITY, snap.city)
            .putInt(KEY_TEMP, snap.temperatureC)
            .putString(KEY_COND, snap.condition)
            .apply()
        _cachedSnapshot.value = snap
    }

    private fun loadCached(): WeatherSnapshot? {
        val city = prefs.getString(KEY_CITY, null)?.takeIf { it.isNotBlank() } ?: return null
        val cond = prefs.getString(KEY_COND, null) ?: return null
        val temp = prefs.getInt(KEY_TEMP, 28)
        return WeatherSnapshot(city = city, temperatureC = temp, condition = cond)
    }

    companion object {
        private const val KEY_CITY = "cached_city"
        private const val KEY_TEMP = "cached_temp"
        private const val KEY_COND = "cached_cond"
    }
}
