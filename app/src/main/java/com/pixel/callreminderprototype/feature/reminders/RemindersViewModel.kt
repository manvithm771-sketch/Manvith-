package com.pixel.callreminderprototype.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import com.pixel.callreminderprototype.domain.repository.AppNotifier
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RemindersUiState(
    val allReminders: List<ReminderItem> = emptyList(),
    val visibleReminders: List<ReminderItem> = emptyList(),
    val automations: List<AutomationItem> = emptyList(),
)

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val automationRepository: AutomationRepository,
    private val callScheduler: ReminderScheduler,
    private val notificationHelper: AppNotifier,
) : ViewModel() {

    val uiState: StateFlow<RemindersUiState> = combine(
        reminderRepository.reminders,
        automationRepository.automations,
    ) { reminders, automations ->
        val sortedAll = reminders.sortedBy { it.timeMillis }
        RemindersUiState(
            allReminders = sortedAll,
            visibleReminders = sortedAll.filter { !it.hiddenFromHome },
            automations = automations,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RemindersUiState(
            allReminders = reminderRepository.reminders.value.sortedBy { it.timeMillis },
            visibleReminders = reminderRepository.reminders.value
                .filter { !it.hiddenFromHome }
                .sortedBy { it.timeMillis },
            automations = automationRepository.automations.value,
        ),
    )

    fun saveReminder(item: ReminderItem) {
        viewModelScope.launch {
            reminderRepository.saveReminder(item)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun setReminderEnabled(id: String, enabled: Boolean) {
        viewModelScope.launch {
            reminderRepository.setReminderEnabled(id, enabled)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            reminderRepository.deleteReminder(id)
            notificationHelper.cancelNotification(id)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun validateReminder(
        title: String,
        description: String,
        selectedDateMillis: Long?,
        hasSelectedTime: Boolean,
        selectedHour: Int,
        selectedMinute: Int,
    ): ValidationResult {
        return ScheduleCalculator.validateReminderInput(
            title = title,
            description = description,
            selectedDateMillis = selectedDateMillis,
            hasSelectedTime = hasSelectedTime,
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
        )
    }
}
