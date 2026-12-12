package com.pixel.callreminderprototype.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pixel.callreminderprototype.data.local.ProfilePhotoStorage
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.VoiceSettings
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private val Context.remindoPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "remindo_datastore",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "remindo_prefs"))
    },
)

class DataStorePreferencesRepository(
    context: Context,
    private val photoStorage: ProfilePhotoStorage,
) : PreferencesRepository {

    private val dataStore = context.applicationContext.remindoPrefsDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val userAccount: StateFlow<UserAccount?> = dataStore.data
        .map { prefs ->
            val name = prefs[KEY_FIRST_NAME]?.trim().orEmpty()
            val phone = prefs[KEY_PHONE]?.trim().orEmpty()
            val email = prefs[KEY_EMAIL]?.trim().orEmpty()
            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                null
            } else {
                UserAccount(
                    firstName = name,
                    phoneNumber = phone,
                    email = email,
                    city = prefs[KEY_USER_CITY]?.trim().orEmpty(),
                    createdAt = prefs[KEY_ACCOUNT_CREATED] ?: System.currentTimeMillis(),
                )
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override val onboardingCompleted: StateFlow<Boolean> = dataStore.data
        .map { prefs ->
            val explicitFlag = prefs[KEY_ONBOARDING_COMPLETED]
            if (explicitFlag != null) {
                explicitFlag
            } else {
                // Preserve seamless access for migrated legacy accounts that had already onboarded
                val hasLegacyAccount = !prefs[KEY_FIRST_NAME].isNullOrBlank() &&
                    !prefs[KEY_PHONE].isNullOrBlank() &&
                    !prefs[KEY_EMAIL].isNullOrBlank()
                hasLegacyAccount
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, false)

    override val weatherSettings: StateFlow<WeatherSettings> = dataStore.data
        .map { prefs ->
            WeatherSettings(
                city = prefs[KEY_WEATHER_CITY]?.trim().orEmpty(),
                language = prefs[KEY_WEATHER_LANG] ?: "en",
                enabled = prefs[KEY_WEATHER_ENABLED] ?: false,
            )
        }
        .stateIn(scope, SharingStarted.Eagerly, WeatherSettings())

    override val voiceSettings: StateFlow<VoiceSettings> = dataStore.data
        .map { prefs ->
            VoiceSettings(
                voiceName = prefs[KEY_VOICE_NAME],
                voiceLabel = prefs[KEY_VOICE_LABEL] ?: "Automatic device voice",
            )
        }
        .stateIn(scope, SharingStarted.Eagerly, VoiceSettings())

    override val callingEnabled: StateFlow<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_CALLING_ENABLED] ?: true }
        .stateIn(scope, SharingStarted.Eagerly, true)

    override val profilePhotoPath: StateFlow<String?> = dataStore.data
        .map { prefs -> prefs[KEY_PROFILE_PHOTO_PATH] ?: photoStorage.existingPhotoPath() }
        .stateIn(scope, SharingStarted.Eagerly, photoStorage.existingPhotoPath())

    override suspend fun getCallingEnabledOnce(): Boolean =
        dataStore.data.first()[KEY_CALLING_ENABLED] ?: true

    override suspend fun getWeatherSettingsOnce(): WeatherSettings {
        val prefs = dataStore.data.first()
        return WeatherSettings(
            city = prefs[KEY_WEATHER_CITY]?.trim().orEmpty(),
            language = prefs[KEY_WEATHER_LANG] ?: "en",
            enabled = prefs[KEY_WEATHER_ENABLED] ?: false,
        )
    }

    override suspend fun saveUserAccount(account: UserAccount) {
        dataStore.edit { prefs ->
            prefs[KEY_FIRST_NAME] = account.firstName
            prefs[KEY_PHONE] = account.phoneNumber
            prefs[KEY_EMAIL] = account.email
            prefs[KEY_USER_CITY] = account.city
            prefs[KEY_ACCOUNT_CREATED] = account.createdAt
            prefs[KEY_WEATHER_CITY] = account.city
            // Explicitly ensure newly created accounts continue to Onboarding/Permissions
            if (prefs[KEY_ONBOARDING_COMPLETED] == null) {
                prefs[KEY_ONBOARDING_COMPLETED] = false
            }
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun updateProfileIdentity(name: String, email: String) {
        dataStore.edit { prefs ->
            prefs[KEY_FIRST_NAME] = name.trim()
            prefs[KEY_EMAIL] = email.trim()
        }
    }

    override suspend fun saveWeatherSettings(settings: WeatherSettings) {
        dataStore.edit { prefs ->
            prefs[KEY_WEATHER_CITY] = settings.city
            prefs[KEY_WEATHER_LANG] = settings.language
            prefs[KEY_WEATHER_ENABLED] = settings.enabled
        }
    }

    override suspend fun saveVoiceSettings(settings: VoiceSettings) {
        dataStore.edit { prefs ->
            if (settings.voiceName != null) {
                prefs[KEY_VOICE_NAME] = settings.voiceName
            } else {
                prefs.remove(KEY_VOICE_NAME)
            }
            prefs[KEY_VOICE_LABEL] = settings.voiceLabel
        }
    }

    override suspend fun setCallingEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_CALLING_ENABLED] = enabled
        }
    }

    override suspend fun saveProfilePhotoPath(path: String?) {
        dataStore.edit { prefs ->
            if (path != null) {
                prefs[KEY_PROFILE_PHOTO_PATH] = path
            } else {
                prefs.remove(KEY_PROFILE_PHOTO_PATH)
            }
        }
    }

    companion object {
        private val KEY_FIRST_NAME = stringPreferencesKey("user_first_name")
        private val KEY_PHONE = stringPreferencesKey("user_phone")
        private val KEY_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_CITY = stringPreferencesKey("user_city")
        private val KEY_ACCOUNT_CREATED = longPreferencesKey("user_created_at")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_WEATHER_CITY = stringPreferencesKey("weather_city")
        private val KEY_WEATHER_LANG = stringPreferencesKey("weather_lang")
        private val KEY_WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        private val KEY_VOICE_NAME = stringPreferencesKey("voice_name")
        private val KEY_VOICE_LABEL = stringPreferencesKey("voice_label")
        private val KEY_CALLING_ENABLED = booleanPreferencesKey("calling_enabled")
        private val KEY_PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
    }
}
