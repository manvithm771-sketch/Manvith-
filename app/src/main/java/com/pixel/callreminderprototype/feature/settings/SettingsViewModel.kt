package com.pixel.callreminderprototype.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.data.local.ProfilePhotoStorage
import com.pixel.callreminderprototype.domain.model.AppPermissionStatus
import com.pixel.callreminderprototype.domain.model.IncomingCallPayload
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.VoiceSettings
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.system.location.LocationCityDetector
import com.pixel.callreminderprototype.system.permission.AppPermissionManager
import com.pixel.callreminderprototype.system.speech.TtsInitState
import com.pixel.callreminderprototype.system.speech.TtsSpeechEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val userAccount: UserAccount? = null,
    val weatherSettings: WeatherSettings = WeatherSettings(),
    val voiceSettings: VoiceSettings = VoiceSettings(),
    val callingEnabled: Boolean = true,
    val profilePhotoPath: String? = null,
    val permissionStatus: AppPermissionStatus = AppPermissionStatus(
        notificationsGranted = true,
        exactAlarmsGranted = true,
        fullScreenIntentGranted = true,
        locationGranted = false,
    ),
    val availableVoices: List<Pair<String, String>> = emptyList(),
    val ttsState: TtsInitState = TtsInitState.INITIALIZING,
    val isOnline: Boolean = true,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
    private val profilePhotoStorage: ProfilePhotoStorage,
    private val permissionManager: AppPermissionManager,
    private val speechEngine: TtsSpeechEngine,
    private val locationCityDetector: LocationCityDetector,
    private val callScheduler: ReminderScheduler,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _permissionStatus = MutableStateFlow(permissionManager.currentStatus())

    private fun mapVoices(voices: List<android.speech.tts.Voice>): List<Pair<String, String>> {
        return voices.map { voice ->
            voice.name to "${voice.locale.displayName} (${voice.name.takeLast(10)})"
        }
    }

    private val prefsFlow = combine(
        preferencesRepository.userAccount,
        preferencesRepository.weatherSettings,
        preferencesRepository.voiceSettings,
        preferencesRepository.callingEnabled,
        preferencesRepository.profilePhotoPath,
    ) { account, weather, voice, calling, photoPath ->
        SettingsUiState(
            userAccount = account,
            weatherSettings = weather,
            voiceSettings = voice,
            callingEnabled = calling,
            profilePhotoPath = photoPath,
        )
    }

    private val speechFlow = combine(
        speechEngine.availableVoices,
        speechEngine.initState,
    ) { voices, initState ->
        mapVoices(voices) to initState
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        prefsFlow,
        _permissionStatus,
        speechFlow,
        networkMonitor.isOnline,
    ) { base, perms, (voices, ttsState), online ->
        base.copy(
            permissionStatus = perms,
            availableVoices = voices,
            ttsState = ttsState,
            isOnline = online,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(
            userAccount = preferencesRepository.userAccount.value,
            weatherSettings = preferencesRepository.weatherSettings.value,
            voiceSettings = preferencesRepository.voiceSettings.value,
            callingEnabled = preferencesRepository.callingEnabled.value,
            profilePhotoPath = preferencesRepository.profilePhotoPath.value,
            permissionStatus = permissionManager.currentStatus(),
            availableVoices = mapVoices(speechEngine.availableEnglishVoices()),
            ttsState = speechEngine.initState.value,
            isOnline = networkMonitor.isOnline.value,
        ),
    )

    fun refreshPermissions() {
        _permissionStatus.value = permissionManager.currentStatus()
    }

    fun updateProfileIdentity(name: String, email: String) {
        viewModelScope.launch {
            preferencesRepository.updateProfileIdentity(name, email)
        }
    }

    fun saveProfilePhoto(
        uri: Uri,
        onComplete: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            val result = runCatching {
                val savedPath = profilePhotoStorage.saveFromUri(uri)
                preferencesRepository.saveProfilePhotoPath(savedPath)
                true
            }.getOrDefault(false)
            onComplete(result)
        }
    }

    fun clearProfilePhoto() {
        viewModelScope.launch {
            profilePhotoStorage.clear()
            preferencesRepository.saveProfilePhotoPath(null)
        }
    }

    fun saveWeatherSettings(settings: WeatherSettings) {
        viewModelScope.launch {
            preferencesRepository.saveWeatherSettings(settings)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun selectVoice(voiceSettings: VoiceSettings) {
        viewModelScope.launch {
            preferencesRepository.saveVoiceSettings(voiceSettings)
        }
    }

    fun previewVoice(
        sampleText: String,
        voiceName: String?,
        onError: (String) -> Unit = {},
    ) {
        speechEngine.speak(
            text = sampleText,
            preferredVoiceName = voiceName,
            onError = onError,
        )
    }

    fun setCallingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCallingEnabled(enabled)
            callScheduler.rescheduleAllSuspending()
        }
    }

    suspend fun detectCity(): Result<String> = locationCityDetector.detectCityOrDistrict()

    fun exactAlarmSettingsIntent(): Intent = permissionManager.exactAlarmSettingsIntent()
    fun fullScreenSettingsIntent(): Intent = permissionManager.fullScreenIntentSettingsIntent()
    fun appDetailsSettingsIntent(): Intent = permissionManager.appDetailsSettingsIntent()

    fun triggerLiveWeatherTestCall(
        city: String,
        onError: (String) -> Unit,
        onLaunchCall: (IncomingCallPayload) -> Unit,
    ) {
        val targetCity = city.trim().ifEmpty { "Bengaluru" }
        if (!networkMonitor.isOnline.value) {
            onError("You're offline. Connect to the internet to fetch live weather for $targetCity.")
            return
        }
        viewModelScope.launch {
            runCatching { weatherRepository.fetchDetailedWeather(targetCity) }
                .onSuccess { weather ->
                    onLaunchCall(
                        IncomingCallPayload(
                            id = "test-weather-${System.currentTimeMillis()}",
                            title = "Weather - ${weather.city}",
                            spokenMessage = weather.spokenReport,
                            isReminder = false,
                        )
                    )
                }
                .onFailure { err ->
                    onError(err.message ?: "Unable to fetch weather report right now.")
                }
        }
    }
}
