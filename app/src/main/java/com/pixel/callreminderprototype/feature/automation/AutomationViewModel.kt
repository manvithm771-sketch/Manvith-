package com.pixel.callreminderprototype.feature.automation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AutomationUiState(
    val automations: List<AutomationItem> = emptyList(),
    val weatherSettings: WeatherSettings = WeatherSettings(),
    val weatherSnapshot: WeatherSnapshot? = null,
    val isOnline: Boolean = true,
)

@HiltViewModel
class AutomationViewModel @Inject constructor(
    private val automationRepository: AutomationRepository,
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
    private val callScheduler: ReminderScheduler,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    val uiState: StateFlow<AutomationUiState> = combine(
        automationRepository.automations,
        preferencesRepository.weatherSettings,
        weatherRepository.cachedSnapshot,
        networkMonitor.isOnline,
    ) { automations, weatherSettings, snapshot, online ->
        AutomationUiState(
            automations = automations,
            weatherSettings = weatherSettings,
            weatherSnapshot = snapshot,
            isOnline = online,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AutomationUiState(
            automations = automationRepository.automations.value,
            weatherSettings = preferencesRepository.weatherSettings.value,
            weatherSnapshot = weatherRepository.cachedSnapshot.value,
            isOnline = networkMonitor.isOnline.value,
        ),
    )

    fun refreshSnapshot(city: String) {
        if (!networkMonitor.isOnline.value) return
        val target = city.trim().ifEmpty { "Bengaluru" }
        viewModelScope.launch {
            runCatching { weatherRepository.fetchSnapshot(target) }
        }
    }

    fun saveAutomation(item: AutomationItem) {
        viewModelScope.launch {
            automationRepository.saveAutomation(item)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun setAutomationEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch {
            automationRepository.setAutomationEnabled(id, enabled)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun deleteAutomation(id: String) {
        viewModelScope.launch {
            automationRepository.deleteAutomation(id)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun validateAutomation(
        category: AutomationCategory,
        title: String,
        note: String,
        hasSelectedTime: Boolean,
        mealTiming: String,
        selectedHour: Int,
        selectedMinute: Int,
    ): ValidationResult {
        return ScheduleCalculator.validateAutomationInput(
            category = category,
            title = title,
            note = note,
            hasSelectedTime = hasSelectedTime,
            mealTiming = mealTiming,
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
        )
    }
}
