package com.pixel.callreminderprototype.data.remote

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface OpenMeteoGeocodingApi {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json",
    ): String
}

interface OpenMeteoForecastApi {
    @GET("v1/forecast")
    suspend fun getSnapshot(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 1,
    ): String

    @GET("v1/forecast")
    suspend fun getDetailedForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m",
        @Query("daily") daily: String =
            "temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 1,
    ): String
}

interface RegistrationApi {
    @POST("macros/s/AKfycbxSOQbmxVbQ7jn9YQ4eqiLFXB3bWyGKnA0WJRI_bcpw52sVUTAHqHyHl8BGtBOowgTm/exec")
    suspend fun registerAccount(@Body body: RequestBody): Response<String>
}
