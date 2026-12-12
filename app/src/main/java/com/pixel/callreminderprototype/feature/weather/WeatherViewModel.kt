package com.pixel.callreminderprototype.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.system.location.LocationCityDetector
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeatherUiState(
    val automations: List<AutomationItem> = emptyList(),
    val weatherSettings: WeatherSettings = WeatherSettings(),
    val detailedWeather: DetailedWeather? = null,
    val isWeatherLoading: Boolean = false,
    val weatherError: String? = null,
    val isOnline: Boolean = true,
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val automationRepository: AutomationRepository,
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
    private val locationCityDetector: LocationCityDetector,
    private val callScheduler: ReminderScheduler,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _detailedWeather = MutableStateFlow<DetailedWeather?>(null)
    private val _isWeatherLoading = MutableStateFlow(false)
    private val _weatherError = MutableStateFlow<String?>(null)

    private val baseFlow = combine(
        automationRepository.automations,
        preferencesRepository.weatherSettings,
        _detailedWeather,
        _isWeatherLoading,
        _weatherError,
    ) { automations, weatherSettings, detailed, loading, err ->
        WeatherUiState(
            automations = automations,
            weatherSettings = weatherSettings,
            detailedWeather = detailed,
            isWeatherLoading = loading,
            weatherError = err,
        )
    }

    val uiState: StateFlow<WeatherUiState> = combine(
        baseFlow,
        networkMonitor.isOnline,
    ) { state, online ->
        state.copy(isOnline = online)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeatherUiState(
            automations = automationRepository.automations.value,
            weatherSettings = preferencesRepository.weatherSettings.value,
            isOnline = networkMonitor.isOnline.value,
        ),
    )

    fun loadDetailedWeather(city: String) {
        val target = city.trim().ifEmpty { "Bengaluru" }
        if (!networkMonitor.isOnline.value) {
            _isWeatherLoading.value = false
            _weatherError.value = "You're offline. Connect to the internet to refresh live weather for $target."
            return
        }
        viewModelScope.launch {
            _isWeatherLoading.value = true
            _weatherError.value = null
            runCatching { weatherRepository.fetchDetailedWeather(target) }
                .onSuccess { _detailedWeather.value = it }
                .onFailure { _weatherError.value = it.message ?: "Unable to load weather report." }
            _isWeatherLoading.value = false
        }
    }

    fun saveWeatherSettings(settings: WeatherSettings) {
        viewModelScope.launch {
            preferencesRepository.saveWeatherSettings(settings)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun saveWeatherAutomation(item: AutomationItem, resolvedCity: String) {
        viewModelScope.launch {
            automationRepository.saveAutomation(item)
            val currentSettings = preferencesRepository.getWeatherSettingsOnce()
            preferencesRepository.saveWeatherSettings(
                currentSettings.copy(city = resolvedCity, enabled = true)
            )
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun setWeatherAutomationEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch {
            automationRepository.setAutomationEnabled(id, enabled)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun deleteWeatherAutomation(id: String) {
        viewModelScope.launch {
            automationRepository.deleteAutomation(id)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun hasLocationPermission(): Boolean = locationCityDetector.hasLocationPermission()

    suspend fun detectCity(): Result<String> = locationCityDetector.detectCityOrDistrict()
}
