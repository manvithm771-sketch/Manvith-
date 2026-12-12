package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.core.network.WeatherApiClient
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherApiClientTest {

    @Test
    fun conditionTextAnd12HourFormattingWorkCorrectly() {
        assertEquals("clear skies", WeatherApiClient.conditionText(0))
        assertEquals("Partly Cloudy", WeatherApiClient.titleCaseCondition(2))
        assertEquals("rain showers", WeatherApiClient.conditionText(81))

        assertEquals("6:05 AM", WeatherApiClient.format12Hour("2025-05-01T06:05"))
        assertEquals("12:30 PM", WeatherApiClient.format12Hour("2025-05-01T12:30"))
        assertEquals("6:45 PM", WeatherApiClient.format12Hour("2025-05-01T18:45"))
    }

    @Test
    fun parseSnapshotAndDetailedWeatherJsonIncludeExpectedMetricsAndAdvice() {
        val snapshotJson = JSONObject(
            """
            {
              "current": {
                "temperature_2m": 33.6,
                "weather_code": 0
              }
            }
            """.trimIndent()
        )
        val snap = WeatherApiClient.parseSnapshotJson("Bengaluru", snapshotJson)
        assertEquals("Bengaluru", snap.city)
        assertEquals(34, snap.temperatureC)
        assertEquals("Clear Skies", snap.condition)

        val detailedJson = JSONObject(
            """
            {
              "current": {
                "temperature_2m": 31.2,
                "apparent_temperature": 33.4,
                "relative_humidity_2m": 62.0,
                "wind_speed_10m": 14.3,
                "weather_code": 63
              },
              "daily": {
                "temperature_2m_max": [34.1],
                "temperature_2m_min": [22.4],
                "precipitation_probability_max": [75.0],
                "sunrise": ["2025-05-01T06:01"],
                "sunset": ["2025-05-01T18:34"]
              }
            }
            """.trimIndent()
        )
        val detailed = WeatherApiClient.parseDetailedWeatherJson("Bengaluru", "India", detailedJson)
        assertEquals(31, detailed.temperatureC)
        assertEquals(33, detailed.feelsLikeC)
        assertEquals(34, detailed.highC)
        assertEquals(22, detailed.lowC)
        assertEquals(75, detailed.rainChancePercent)
        assertEquals("6:01 AM", detailed.sunrise)
        assertEquals("6:34 PM", detailed.sunset)
        assertTrue(detailed.spokenReport.contains("Carry an umbrella"))
        assertTrue(detailed.spokenReport.contains("hot day"))
    }
}
