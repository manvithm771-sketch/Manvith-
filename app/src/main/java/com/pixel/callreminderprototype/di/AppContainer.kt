package com.pixel.callreminderprototype.di

import android.content.Context
import androidx.room.Room
import com.pixel.callreminderprototype.core.network.ConnectivityObserver
import com.pixel.callreminderprototype.data.local.ProfilePhotoStorage
import com.pixel.callreminderprototype.data.local.datastore.DataStorePreferencesRepository
import com.pixel.callreminderprototype.data.local.room.AutomationDao
import com.pixel.callreminderprototype.data.local.room.DropbuyDao
import com.pixel.callreminderprototype.data.local.room.FeedbackDao
import com.pixel.callreminderprototype.data.local.room.ReminderDao
import com.pixel.callreminderprototype.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.data.local.room.TodoDao
import com.pixel.callreminderprototype.data.remote.OpenMeteoForecastApi
import com.pixel.callreminderprototype.data.remote.OpenMeteoGeocodingApi
import com.pixel.callreminderprototype.data.remote.RegistrationApi
import com.pixel.callreminderprototype.data.repository.RetrofitWeatherRepository
import com.pixel.callreminderprototype.data.repository.RoomAutomationRepository
import com.pixel.callreminderprototype.data.repository.RoomDropbuyRepository
import com.pixel.callreminderprototype.data.repository.RoomFeedbackRepository
import com.pixel.callreminderprototype.data.repository.RoomReminderRepository
import com.pixel.callreminderprototype.data.repository.RoomTodoRepository
import com.pixel.callreminderprototype.domain.repository.AppNotifier
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.FeedbackRepository
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.system.alarm.CallScheduler
import com.pixel.callreminderprototype.system.location.LocationCityDetector
import com.pixel.callreminderprototype.system.notification.NotificationHelper
import com.pixel.callreminderprototype.system.permission.AppPermissionManager
import com.pixel.callreminderprototype.system.speech.TtsSpeechEngine
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface RemindoHiltEntryPoint {
    fun reminderRepository(): ReminderRepository
    fun preferencesRepository(): PreferencesRepository
    fun notificationHelper(): NotificationHelper
    fun callScheduler(): CallScheduler
    fun speechEngine(): TtsSpeechEngine
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RemindoDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            RemindoDatabase::class.java,
            RemindoDatabase.DATABASE_NAME,
        )
            .addMigrations(RemindoDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideReminderDao(db: RemindoDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideAutomationDao(db: RemindoDatabase): AutomationDao = db.automationDao()

    @Provides
    fun provideTodoDao(db: RemindoDatabase): TodoDao = db.todoDao()

    @Provides
    fun provideDropbuyDao(db: RemindoDatabase): DropbuyDao = db.dropbuyDao()

    @Provides
    fun provideFeedbackDao(db: RemindoDatabase): FeedbackDao = db.feedbackDao()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenMeteoGeocodingApi(client: OkHttpClient): OpenMeteoGeocodingApi {
        return Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(OpenMeteoGeocodingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOpenMeteoForecastApi(client: OkHttpClient): OpenMeteoForecastApi {
        return Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(OpenMeteoForecastApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRegistrationApi(client: OkHttpClient): RegistrationApi {
        return Retrofit.Builder()
            .baseUrl("https://script.google.com/")
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(RegistrationApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object SystemModule {
    @Provides
    @Singleton
    fun provideProfilePhotoStorage(@ApplicationContext context: Context): ProfilePhotoStorage =
        ProfilePhotoStorage(context)

    @Provides
    @Singleton
    fun provideDataStorePreferencesRepository(
        @ApplicationContext context: Context,
        photoStorage: ProfilePhotoStorage,
    ): DataStorePreferencesRepository = DataStorePreferencesRepository(context, photoStorage)

    @Provides
    @Singleton
    fun provideConnectivityObserver(@ApplicationContext context: Context): ConnectivityObserver =
        ConnectivityObserver(context)

    @Provides
    @Singleton
    fun provideSpeechEngine(@ApplicationContext context: Context): TtsSpeechEngine =
        TtsSpeechEngine(context)

    @Provides
    @Singleton
    fun provideNotificationHelper(@ApplicationContext context: Context): NotificationHelper =
        NotificationHelper(context)

    @Provides
    @Singleton
    fun providePermissionManager(@ApplicationContext context: Context): AppPermissionManager =
        AppPermissionManager(context)

    @Provides
    @Singleton
    fun provideLocationCityDetector(@ApplicationContext context: Context): LocationCityDetector =
        LocationCityDetector(context)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: RoomReminderRepository): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindAutomationRepository(impl: RoomAutomationRepository): AutomationRepository

    @Binds
    @Singleton
    abstract fun bindTodoRepository(impl: RoomTodoRepository): TodoRepository

    @Binds
    @Singleton
    abstract fun bindDropbuyRepository(impl: RoomDropbuyRepository): DropbuyRepository

    @Binds
    @Singleton
    abstract fun bindFeedbackRepository(impl: RoomFeedbackRepository): FeedbackRepository

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(impl: RetrofitWeatherRepository): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: DataStorePreferencesRepository): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: CallScheduler): ReminderScheduler

    @Binds
    @Singleton
    abstract fun bindAppNotifier(impl: NotificationHelper): AppNotifier

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: ConnectivityObserver): NetworkMonitor
}
