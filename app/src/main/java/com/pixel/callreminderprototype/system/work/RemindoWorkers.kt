package com.pixel.callreminderprototype.system.work

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.policy.DropbuyAlertPolicy
import com.pixel.callreminderprototype.domain.policy.TodoDomainPolicy
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.system.notification.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

@HiltWorker
class WeatherRefreshWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val city = preferencesRepository.getWeatherSettingsOnce().city.trim()
        if (city.isEmpty()) return Result.success()
        return try {
            weatherRepository.fetchSnapshot(city)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            Result.retry()
        }
    }
}

@HiltWorker
class WeatherAlarmWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
    private val notificationHelper: NotificationHelper,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun getForegroundInfo(): ForegroundInfo {
        notificationHelper.ensureChannels()
        val notification = NotificationCompat.Builder(
            applicationContext,
            NotificationHelper.CHANNEL_WEATHER_ALERTS,
        )
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Preparing Weather Briefing")
            .setContentText("Fetching latest weather forecast...")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
        return ForegroundInfo(FOREGROUND_NOTIFICATION_ID, notification)
    }

    override suspend fun doWork(): Result {
        val id = inputData.getString(KEY_ID) ?: return Result.failure()
        val title = inputData.getString(KEY_TITLE) ?: "Weather Report"
        val occurrence = inputData.getLong(KEY_OCCURRENCE, System.currentTimeMillis())
        val city = inputData.getString(KEY_CITY).orEmpty().trim()
        val fallback = inputData.getString(KEY_FALLBACK_MESSAGE)
            ?: if (city.isNotBlank()) "Daily weather update for $city." else "Scheduled weather briefing."

        if (!preferencesRepository.getCallingEnabledOnce()) return Result.success()

        val message = if (city.isNotBlank()) {
            try {
                withTimeoutOrNull(12_000L) {
                    weatherRepository.fetchDetailedWeather(city).spokenReport
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                null
            } ?: weatherRepository.cachedSnapshot.value?.let { snap ->
                "Weather briefing for ${snap.city}: ${snap.temperatureC} degrees Celsius and ${snap.condition}."
            } ?: fallback
        } else {
            fallback
        }

        notificationHelper.showIncomingCallNotification(
            id = id,
            title = title,
            spokenMessage = message,
            occurrenceMillis = occurrence,
            isReminder = false,
            isWeather = true,
        )
        return Result.success()
    }

    companion object {
        private const val FOREGROUND_NOTIFICATION_ID = 908001
        const val KEY_ID = "weather_alarm_id"
        const val KEY_TITLE = "weather_alarm_title"
        const val KEY_OCCURRENCE = "weather_alarm_occurrence"
        const val KEY_CITY = "weather_alarm_city"
        const val KEY_FALLBACK_MESSAGE = "weather_alarm_fallback"
    }
}

@HiltWorker
class TodoDigestWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val todoRepository: TodoRepository,
    private val notificationHelper: NotificationHelper,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val todos = todoRepository.getAllTodosOnce()
            val summary = TodoDomainPolicy.classifyProgress(todos)
            val todayKey = DateTimeFormatters.dateKey(System.currentTimeMillis())
            val dueToday = summary.pending.filter { item ->
                val target = item.dueAt ?: item.createdAt
                DateTimeFormatters.dateKey(target) == todayKey
            }
            if (dueToday.isNotEmpty()) {
                val title = if (dueToday.size == 1) dueToday.first().title else "${dueToday.size} tasks scheduled today"
                notificationHelper.showTodoNotification(
                    todoId = "daily-todo-digest",
                    title = title,
                    subtitle = "Open To Do List to mark them completed",
                )
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            Result.retry()
        }
    }
}

@HiltWorker
class DropbuyPriceMonitorWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val dropbuyRepository: DropbuyRepository,
    private val notificationHelper: NotificationHelper,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val products = dropbuyRepository.getMonitoredProductsOnce()
                .filter { it.monitoringEnabled && it.productUrl.isNotBlank() }

            for (product in products) {
                try {
                    dropbuyRepository.checkProductPrice(product.id).onSuccess { updated ->
                        if (DropbuyAlertPolicy.shouldNotifyPriceDrop(updated, updated.currentPrice)) {
                            notificationHelper.showDropbuyPriceAlertNotification(
                                productId = updated.id,
                                productTitle = updated.title,
                                formattedCurrentPrice = DateTimeFormatters.formatPrice(
                                    updated.currentPrice,
                                    updated.currencySymbol,
                                ),
                                formattedTargetPrice = DateTimeFormatters.formatPrice(
                                    updated.targetPrice,
                                    updated.currencySymbol,
                                ),
                            )
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    // Continue checking remaining products if one lookup fails.
                }
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            Result.retry()
        }
    }
}

object RemindoWorkScheduler {
    private const val WEATHER_WORK_NAME = "remindo_weather_refresh"
    private const val TODO_WORK_NAME = "remindo_todo_digest"
    private const val DROPBUY_WORK_NAME = "remindo_dropbuy_price_monitor"

    fun enqueueBackgroundWork(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)

        val networkConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val weatherRequest = PeriodicWorkRequestBuilder<WeatherRefreshWorker>(6, TimeUnit.HOURS)
            .setConstraints(networkConstraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            WEATHER_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            weatherRequest,
        )

        val todoRequest = PeriodicWorkRequestBuilder<TodoDigestWorker>(12, TimeUnit.HOURS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            TODO_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            todoRequest,
        )

        val dropbuyRequest = PeriodicWorkRequestBuilder<DropbuyPriceMonitorWorker>(6, TimeUnit.HOURS)
            .setConstraints(networkConstraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            DROPBUY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            dropbuyRequest,
        )
    }
}
