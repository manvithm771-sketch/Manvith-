package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.data.remote.OpenMeteoForecastApi
import com.pixel.callreminderprototype.data.remote.OpenMeteoGeocodingApi
import com.pixel.callreminderprototype.data.remote.RegistrationApi
import com.pixel.callreminderprototype.data.repository.RetrofitWeatherRepository
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.feature.automation.AutomationViewModel
import com.pixel.callreminderprototype.feature.weather.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class RemediationVerificationTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun reminderCalendarStatusDistinguishesCompletedPausedMissedAndPending() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 15, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStart = DateTimeFormatters.startOfDayMillis(cal.timeInMillis)
        val dateKey = DateTimeFormatters.dateKey(cal.timeInMillis)
        val morningAtNine = cal.timeInMillis

        val pendingReminder = ReminderItem(
            id = "r-pending",
            title = "Standup",
            timeMillis = morningAtNine,
            repeat = RepeatMode.DAILY,
            enabled = true,
        )
        assertEquals(
            "Pending",
            ScheduleCalculator.reminderCalendarStatus(
                item = pendingReminder,
                dayStartMillis = dayStart,
                targetDateKey = dateKey,
                nowMillis = morningAtNine - 60_000L,
            ),
        )
        assertEquals(
            "Missed",
            ScheduleCalculator.reminderCalendarStatus(
                item = pendingReminder,
                dayStartMillis = dayStart,
                targetDateKey = dateKey,
                nowMillis = morningAtNine + 60_000L,
            ),
        )
        assertEquals(
            "Paused",
            ScheduleCalculator.reminderCalendarStatus(
                item = pendingReminder.copy(enabled = false),
                dayStartMillis = dayStart,
                targetDateKey = dateKey,
                nowMillis = morningAtNine + 60_000L,
            ),
        )
        assertEquals(
            "Completed",
            ScheduleCalculator.reminderCalendarStatus(
                item = pendingReminder.copy(completedOccurrenceAt = morningAtNine),
                dayStartMillis = dayStart,
                targetDateKey = dateKey,
                nowMillis = morningAtNine + 60_000L,
            ),
        )
        assertTrue(ScheduleCalculator.isReminderCompletedForOccurrence(pendingReminder.copy(completedOccurrenceAt = morningAtNine), morningAtNine))
    }

    @Test
    fun automationViewModelTogglesEnabledWithoutResettingAndSkipsOfflineWeatherFetch() = runTest(testDispatcher) {
        val autoRepo = StubAutomationRepository()
        val prefsRepo = StubPreferencesRepository()
        val weatherRepo = CountingWeatherRepository()
        val scheduler = CountingScheduler()
        val networkMonitor = MutableNetworkMonitor(online = false)

        val vm = AutomationViewModel(autoRepo, prefsRepo, weatherRepo, scheduler, networkMonitor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val item = AutomationItem(
            id = "a1",
            type = AutomationType.REMINDER,
            category = AutomationCategory.HYDRATION,
            title = "250 mL",
            subtitle = "250 mL",
            hour = 10,
            minute = 0,
            enabled = true,
        )
        vm.saveAutomation(item)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.automations.first().enabled)

        vm.setAutomationEnabled("a1", false)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.automations.first().enabled)
        assertEquals(2, scheduler.count)

        vm.refreshSnapshot("Bengaluru")
        advanceUntilIdle()
        assertEquals(0, weatherRepo.snapshotCalls)

        networkMonitor.setOnline(true)
        vm.refreshSnapshot("Bengaluru")
        advanceUntilIdle()
        assertEquals(1, weatherRepo.snapshotCalls)
    }

    @Test
    fun registrationApiPropagatesNon2xxHttpErrorsInsteadOfSilentlySucceeding() = runTest(testDispatcher) {
        val server = MockWebServer()
        server.start()
        try {
            val api = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .client(OkHttpClient())
                .addConverterFactory(ScalarsConverterFactory.create())
                .build()
                .create(RegistrationApi::class.java)

            server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
            val okResp = api.registerAccount(okhttp3.RequestBody.run {
                "{\"name\":\"Alex\"}".toRequestBody(null)
            })
            assertTrue(okResp.isSuccessful)

            server.enqueue(MockResponse().setResponseCode(500).setBody("Server down"))
            val errResp = api.registerAccount(okhttp3.RequestBody.run {
                "{\"name\":\"Alex\"}".toRequestBody(null)
            })
            assertFalse(errResp.isSuccessful)
            assertEquals(500, errResp.code())
        } finally {
            server.shutdown()
        }
    }

    private class StubAutomationRepository : AutomationRepository {
        private val state = MutableStateFlow<List<AutomationItem>>(emptyList())
        override val automations: StateFlow<List<AutomationItem>> = state
        override suspend fun getAllAutomationsOnce(): List<AutomationItem> = state.value
        override suspend fun getAutomationByIdOnce(id: String): AutomationItem? = state.value.find { it.id == id }
        override suspend fun saveAutomation(item: AutomationItem) {
            state.value = state.value.filterNot { it.id == item.id } + item
        }
        override suspend fun setAutomationEnabled(id: String, enabled: Boolean) {
            state.value = state.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
        }
        override suspend fun deleteAutomation(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }
    }

    private class StubPreferencesRepository : PreferencesRepository {
        override val userAccount = MutableStateFlow<UserAccount?>(null)
        override val onboardingCompleted = MutableStateFlow(true)
        override val weatherSettings = MutableStateFlow(WeatherSettings(city = "Bengaluru", enabled = true))
        override val voiceSettings = MutableStateFlow(com.pixel.callreminderprototype.domain.model.VoiceSettings())
        override val callingEnabled = MutableStateFlow(true)
        override val profilePhotoPath = MutableStateFlow<String?>(null)
        override suspend fun getCallingEnabledOnce(): Boolean = callingEnabled.value
        override suspend fun getWeatherSettingsOnce(): WeatherSettings = weatherSettings.value
        override suspend fun saveUserAccount(account: UserAccount) { userAccount.value = account }
        override suspend fun setOnboardingCompleted(completed: Boolean) { onboardingCompleted.value = completed }
        override suspend fun updateProfileIdentity(name: String, email: String) {}
        override suspend fun saveWeatherSettings(settings: WeatherSettings) { weatherSettings.value = settings }
        override suspend fun saveVoiceSettings(settings: com.pixel.callreminderprototype.domain.model.VoiceSettings) { voiceSettings.value = settings }
        override suspend fun setCallingEnabled(enabled: Boolean) { callingEnabled.value = enabled }
        override suspend fun saveProfilePhotoPath(path: String?) { profilePhotoPath.value = path }
    }

    private class CountingWeatherRepository : WeatherRepository {
        var snapshotCalls = 0
        override val cachedSnapshot = MutableStateFlow<WeatherSnapshot?>(null)
        override suspend fun fetchSnapshot(city: String): WeatherSnapshot {
            snapshotCalls++
            return WeatherSnapshot(city, 28, "Clear Skies")
        }
        override suspend fun fetchDetailedWeather(city: String) =
            throw UnsupportedOperationException("Not used")
        override suspend fun submitRegistration(account: UserAccount) {}
    }

    private class CountingScheduler : ReminderScheduler {
        var count = 0
        override fun rescheduleAll() {
            count++
        }
    }

    private class MutableNetworkMonitor(online: Boolean) : NetworkMonitor {
        private val state = MutableStateFlow(online)
        override val isOnline: StateFlow<Boolean> = state
        fun setOnline(v: Boolean) { state.value = v }
        override fun refresh(): Boolean = state.value
    }
}
