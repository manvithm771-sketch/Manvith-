package com.pixel.callreminderprototype.system.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import com.pixel.callreminderprototype.di.RemindoHiltEntryPoint
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.policy.SpeechScriptBuilder
import com.pixel.callreminderprototype.domain.policy.TodoDomainPolicy
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.system.notification.NotificationHelper
import com.pixel.callreminderprototype.system.work.WeatherAlarmWorker
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderRepo: ReminderRepository,
    private val automationRepo: AutomationRepository,
    private val todoRepo: TodoRepository,
    private val prefsRepo: PreferencesRepository,
    private val notificationHelper: NotificationHelper,
) : ReminderScheduler {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val scheduleMutex = Mutex()
    private val registryPrefs by lazy {
        context.getSharedPreferences(PREFS_ALARM_REGISTRY, Context.MODE_PRIVATE)
    }

    override fun rescheduleAll() {
        scope.launch {
            rescheduleAllSuspending()
        }
    }

    override suspend fun rescheduleAllSuspending() {
        scheduleMutex.withLock {
            val now = System.currentTimeMillis()
            val callingEnabled = prefsRepo.getCallingEnabledOnce()
            val reminders = reminderRepo.getAllRemindersOnce()
            val automations = automationRepo.getAllAutomationsOnce()
            val weatherSettings = prefsRepo.getWeatherSettingsOnce()
            val todos = todoRepo.getAllTodosOnce()

            val desiredRequestCodes = mutableSetOf<Int>()

            reminders.forEach { item ->
                val reqCode = reminderRequestCode(item.id)
                val triggerAt = ScheduleCalculator.nextReminderTrigger(item, now)
                if (callingEnabled && triggerAt != null && triggerAt > now) {
                    desiredRequestCodes += reqCode
                    scheduleExact(
                        requestCode = reqCode,
                        triggerAtMillis = triggerAt,
                        intent = alarmIntent(reqCode).apply {
                            putExtra(EXTRA_KIND, KIND_CALL)
                            putExtra(EXTRA_ID, item.id)
                            putExtra(EXTRA_TITLE, item.title)
                            putExtra(EXTRA_MESSAGE, SpeechScriptBuilder.buildReminderAnnouncement(item))
                            putExtra(EXTRA_OCCURRENCE, triggerAt)
                            putExtra(EXTRA_IS_REMINDER, true)
                        },
                    )
                } else {
                    cancel(reqCode)
                }
            }

            automations.forEach { auto ->
                val reqCode = automationRequestCode(auto.id)
                val triggerAt = ScheduleCalculator.nextAutomationTrigger(auto, now)
                if (callingEnabled && triggerAt != null && triggerAt > now) {
                    desiredRequestCodes += reqCode
                    scheduleExact(
                        requestCode = reqCode,
                        triggerAtMillis = triggerAt,
                        intent = alarmIntent(reqCode).apply {
                            putExtra(EXTRA_KIND, KIND_CALL)
                            putExtra(EXTRA_ID, auto.id)
                            putExtra(EXTRA_TITLE, auto.title)
                            putExtra(EXTRA_OCCURRENCE, triggerAt)
                            putExtra(EXTRA_IS_REMINDER, false)
                            if (auto.type == AutomationType.WEATHER) {
                                putExtra(EXTRA_WEATHER_CITY, auto.city)
                                putExtra(EXTRA_MESSAGE, "Here's your daily weather report for ${auto.city}.")
                            } else {
                                putExtra(EXTRA_MESSAGE, SpeechScriptBuilder.buildAutomationAnnouncement(auto))
                            }
                        },
                    )
                } else {
                    cancel(reqCode)
                }
            }

            val hasExplicit8AmWeather = automations.any {
                it.enabled && it.type == AutomationType.WEATHER && it.hour == 8 && it.minute == 0
            }
            if (callingEnabled && weatherSettings.enabled && weatherSettings.city.isNotBlank() && !hasExplicit8AmWeather) {
                val triggerAt = ScheduleCalculator.nextDailyTimeTrigger(8, 0, now)
                desiredRequestCodes += WEATHER_SETTINGS_REQUEST_CODE
                scheduleExact(
                    requestCode = WEATHER_SETTINGS_REQUEST_CODE,
                    triggerAtMillis = triggerAt,
                    intent = alarmIntent(WEATHER_SETTINGS_REQUEST_CODE).apply {
                        putExtra(EXTRA_KIND, KIND_CALL)
                        putExtra(EXTRA_ID, WEATHER_DAILY_ID)
                        putExtra(EXTRA_TITLE, "Weather - ${weatherSettings.city}")
                        putExtra(EXTRA_WEATHER_CITY, weatherSettings.city)
                        putExtra(EXTRA_MESSAGE, "Here's your daily weather report for ${weatherSettings.city}.")
                        putExtra(EXTRA_OCCURRENCE, triggerAt)
                        putExtra(EXTRA_IS_REMINDER, false)
                    },
                )
            } else {
                cancel(WEATHER_SETTINGS_REQUEST_CODE)
            }

            todos.forEach { todo ->
                val due = todo.dueAt
                val triggerAt = if (!todo.completed && !todo.missed && due != null) {
                    TodoDomainPolicy.computeTodoNotificationTrigger(
                        dueAtMillis = due,
                        nowMillis = now,
                        hasScheduledTime = todo.hasScheduledTime,
                    )
                } else {
                    null
                }
                val reqCode = todoRequestCode(todo.id)
                if (triggerAt != null && triggerAt > now) {
                    desiredRequestCodes += reqCode
                    scheduleExact(
                        requestCode = reqCode,
                        triggerAtMillis = triggerAt,
                        intent = alarmIntent(reqCode).apply {
                            putExtra(EXTRA_KIND, KIND_TODO)
                            putExtra(EXTRA_ID, todo.id)
                            putExtra(EXTRA_TITLE, todo.title)
                        },
                    )
                } else {
                    cancel(reqCode)
                }
            }

            // Cancel any previously scheduled alarms whose entities were deleted or deactivated.
            val previousCodes = registryPrefs.getStringSet(KEY_ACTIVE_CODES, emptySet()).orEmpty()
                .mapNotNull { it.toIntOrNull() }
                .toSet()
            (previousCodes - desiredRequestCodes).forEach { staleCode ->
                cancel(staleCode)
            }
            registryPrefs.edit()
                .putStringSet(KEY_ACTIVE_CODES, desiredRequestCodes.map { it.toString() }.toSet())
                .apply()
        }
    }

    fun canScheduleExactAlarms(): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
    }

    private fun alarmIntent(requestCode: Int): Intent {
        return Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_ALARM_TRIGGER
            data = Uri.parse("remindo://alarm/$requestCode")
        }
    }

    private fun scheduleExact(
        requestCode: Int,
        triggerAtMillis: Long,
        intent: Intent,
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancel(requestCode: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            alarmIntent(requestCode),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            am.cancel(pi)
            pi.cancel()
        }
    }

    internal suspend fun handleAlarmIntent(intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND) ?: KIND_CALL
        val id = intent.getStringExtra(EXTRA_ID) ?: return
        val fallbackTitle = intent.getStringExtra(EXTRA_TITLE) ?: "ReminDO"

        if (kind == KIND_TODO) {
            val todo = todoRepo.getTodoByIdOnce(id) ?: return
            if (todo.completed || todo.missed) return
            notificationHelper.showTodoNotification(
                todoId = todo.id,
                title = todo.title,
                subtitle = if (todo.hasScheduledTime) "Scheduled task due now" else "Scheduled for today",
            )
            return
        }

        if (!prefsRepo.getCallingEnabledOnce()) return

        val occurrence = intent.getLongExtra(EXTRA_OCCURRENCE, System.currentTimeMillis())
        val isReminder = intent.getBooleanExtra(EXTRA_IS_REMINDER, true)
        var resolvedTitle = fallbackTitle
        var defaultMsg = intent.getStringExtra(EXTRA_MESSAGE) ?: "Reminder alert."
        var weatherCity = intent.getStringExtra(EXTRA_WEATHER_CITY)

        if (isReminder) {
            val reminder = reminderRepo.getReminderByIdOnce(id) ?: return
            if (!reminder.enabled || ScheduleCalculator.isReminderCompletedForOccurrence(reminder, occurrence)) return
            resolvedTitle = reminder.title
            defaultMsg = SpeechScriptBuilder.buildReminderAnnouncement(reminder)
        } else if (id == WEATHER_DAILY_ID) {
            val weatherSettings = prefsRepo.getWeatherSettingsOnce()
            if (!weatherSettings.enabled || weatherSettings.city.isBlank()) return
            weatherCity = weatherSettings.city
            resolvedTitle = "Weather - ${weatherSettings.city}"
            defaultMsg = "Here's your daily weather report for ${weatherSettings.city}."
        } else {
            val automation = automationRepo.getAutomationByIdOnce(id) ?: return
            if (!automation.enabled) return
            resolvedTitle = automation.title
            if (automation.type == AutomationType.WEATHER) {
                weatherCity = automation.city
                defaultMsg = "Here's your daily weather report for ${automation.city}."
            } else {
                defaultMsg = SpeechScriptBuilder.buildAutomationAnnouncement(automation)
            }
        }

        if (!weatherCity.isNullOrBlank()) {
            val input = Data.Builder()
                .putString(WeatherAlarmWorker.KEY_ID, id)
                .putString(WeatherAlarmWorker.KEY_TITLE, resolvedTitle)
                .putLong(WeatherAlarmWorker.KEY_OCCURRENCE, occurrence)
                .putString(WeatherAlarmWorker.KEY_CITY, weatherCity)
                .putString(WeatherAlarmWorker.KEY_FALLBACK_MESSAGE, defaultMsg)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<WeatherAlarmWorker>()
                .setInputData(input)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                "weather_alarm_$id",
                ExistingWorkPolicy.REPLACE,
                workRequest,
            )
        } else {
            notificationHelper.showIncomingCallNotification(
                id = id,
                title = resolvedTitle,
                spokenMessage = defaultMsg,
                occurrenceMillis = occurrence,
                isReminder = isReminder,
                isWeather = false,
            )
        }
    }

    companion object {
        private const val ACTION_ALARM_TRIGGER = "com.pixel.callreminderprototype.action.ALARM_TRIGGER"
        private const val PREFS_ALARM_REGISTRY = "remindo_alarm_registry"
        private const val KEY_ACTIVE_CODES = "active_request_codes"
        private const val WEATHER_DAILY_ID = "weather-daily-8am"

        private const val EXTRA_KIND = "extra_kind"
        private const val KIND_CALL = "call"
        private const val KIND_TODO = "todo"
        private const val EXTRA_ID = "extra_id"
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_MESSAGE = "extra_message"
        private const val EXTRA_OCCURRENCE = "extra_occurrence"
        private const val EXTRA_IS_REMINDER = "extra_is_reminder"
        private const val EXTRA_WEATHER_CITY = "extra_weather_city"
        private const val WEATHER_SETTINGS_REQUEST_CODE = 808008

        internal fun reminderRequestCode(id: String): Int = ("rem_$id").hashCode()
        internal fun automationRequestCode(id: String): Int = ("auto_$id").hashCode()
        internal fun todoRequestCode(id: String): Int = ("todo_$id").hashCode()
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            RemindoHiltEntryPoint::class.java,
        )
        val scheduler = entryPoint.callScheduler()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                withTimeout(8_500L) {
                    scheduler.handleAlarmIntent(intent)
                    scheduler.rescheduleAllSuspending()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val shouldReschedule = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
        if (!shouldReschedule) return

        val pendingResult = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            RemindoHiltEntryPoint::class.java,
        )
        val scheduler = entryPoint.callScheduler()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                withTimeout(8_500L) {
                    scheduler.rescheduleAllSuspending()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_ID) ?: return
        val action = intent.action ?: return
        val occurrence = intent.getLongExtra(EXTRA_OCCURRENCE, System.currentTimeMillis())
        val isReminder = intent.getBooleanExtra(EXTRA_IS_REMINDER, true)

        val pendingResult = goAsync()
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            RemindoHiltEntryPoint::class.java,
        )
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                withTimeout(8_500L) {
                    if (action == ACTION_MARK_DONE && isReminder) {
                        entryPoint.reminderRepository().markReminderCompleted(id, occurrence)
                    }
                    entryPoint.notificationHelper().cancelNotification(id)
                    entryPoint.callScheduler().rescheduleAllSuspending()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_DONE = "com.pixel.callreminderprototype.action.NOTIFICATION_MARK_DONE"
        const val ACTION_DISMISS = "com.pixel.callreminderprototype.action.NOTIFICATION_DISMISS"
        const val EXTRA_ID = "extra_notification_id"
        const val EXTRA_OCCURRENCE = "extra_notification_occurrence"
        const val EXTRA_IS_REMINDER = "extra_notification_is_reminder"
    }
}
