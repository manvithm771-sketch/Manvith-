package com.pixel.callreminderprototype.feature.session

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.domain.model.AppPermissionStatus
import com.pixel.callreminderprototype.domain.model.IncomingCallPayload
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.system.call.IncomingCallActivity
import com.pixel.callreminderprototype.system.location.LocationCityDetector
import com.pixel.callreminderprototype.system.permission.AppPermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppSessionUiState(
    val isOnline: Boolean = true,
    val userAccount: UserAccount? = null,
    val onboardingCompleted: Boolean = false,
    val toastMessage: String? = null,
)

@HiltViewModel
class AppSessionViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val networkMonitor: NetworkMonitor,
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
    private val callScheduler: ReminderScheduler,
    private val locationCityDetector: LocationCityDetector,
    private val permissionManager: AppPermissionManager,
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _isSubmittingAccount = MutableStateFlow(false)
    val isSubmittingAccount: StateFlow<Boolean> = _isSubmittingAccount.asStateFlow()

    private val _permissionStatus = MutableStateFlow(permissionManager.currentStatus())
    val permissionStatus: StateFlow<AppPermissionStatus> = _permissionStatus.asStateFlow()

    val callingEnabled: StateFlow<Boolean> = preferencesRepository.callingEnabled

    val uiState: StateFlow<AppSessionUiState> = combine(
        networkMonitor.isOnline,
        preferencesRepository.userAccount,
        preferencesRepository.onboardingCompleted,
        _toastMessage,
    ) { online, account, onboarded, toast ->
        AppSessionUiState(
            isOnline = online,
            userAccount = account,
            onboardingCompleted = onboarded,
            toastMessage = toast,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSessionUiState(
            isOnline = networkMonitor.isOnline.value,
            userAccount = preferencesRepository.userAccount.value,
            onboardingCompleted = preferencesRepository.onboardingCompleted.value,
        ),
    )

    fun refreshConnectivity() {
        networkMonitor.refresh()
    }

    fun refreshPermissions() {
        _permissionStatus.value = permissionManager.currentStatus()
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun submitAccount(account: UserAccount, onSaved: (String?) -> Unit = {}) {
        viewModelScope.launch {
            _isSubmittingAccount.value = true
            val registrationNotice: String? = if (!networkMonitor.isOnline.value) {
                "Account saved locally in offline mode."
            } else {
                val result = runCatching { weatherRepository.submitRegistration(account) }
                result.exceptionOrNull()?.let { err ->
                    val detail = err.message?.takeIf { it.isNotBlank() } ?: "Registration sync failed"
                    "Account saved locally; cloud sync error: $detail"
                }
            }
            preferencesRepository.saveUserAccount(account)
            callScheduler.rescheduleAllSuspending()
            _isSubmittingAccount.value = false
            onSaved(registrationNotice)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun setCallingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCallingEnabled(enabled)
            callScheduler.rescheduleAllSuspending()
        }
    }

    suspend fun detectCity(): Result<String> = locationCityDetector.detectCityOrDistrict()

    fun hasLocationPermission(): Boolean = locationCityDetector.hasLocationPermission()

    fun exactAlarmSettingsIntent() = permissionManager.exactAlarmSettingsIntent()
    fun fullScreenSettingsIntent() = permissionManager.fullScreenIntentSettingsIntent()
    fun appDetailsSettingsIntent() = permissionManager.appDetailsSettingsIntent()

    fun triggerIncomingCall(payload: IncomingCallPayload) {
        val intent = IncomingCallActivity.createIntent(
            context = appContext,
            id = payload.id,
            title = payload.title,
            spokenMessage = payload.spokenMessage,
            occurrenceMillis = payload.occurrenceTimeMillis ?: System.currentTimeMillis(),
            isReminder = payload.isReminder,
        )
        appContext.startActivity(intent)
    }
}
