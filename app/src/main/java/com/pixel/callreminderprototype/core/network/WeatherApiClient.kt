package com.pixel.callreminderprototype.core.network

import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import org.json.JSONObject
import kotlin.math.roundToInt

object WeatherApiClient {

    internal fun conditionText(code: Int): String = when {
        code == 0 -> "clear skies"
        code == 1 -> "mainly clear"
        code == 2 -> "partly cloudy"
        code == 3 -> "overcast"
        code == 45 || code == 48 -> "foggy"
        code in 51..67 -> "drizzle or rain"
        code in 71..77 -> "snowfall"
        code in 80..82 -> "rain showers"
        code in 95..99 -> "thunderstorms"
        else -> "variable conditions"
    }

    internal fun titleCaseCondition(code: Int): String {
        return conditionText(code)
            .split(" ")
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> ch.uppercaseChar() }
            }
    }

    internal fun format12Hour(isoLocal: String): String {
        val timePart = isoLocal.substringAfter("T", "")
        val parts = timePart.split(":")
        val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return timePart
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return timePart
        val period = if (h24 >= 12) "PM" else "AM"
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        return "$h12:${m.toString().padStart(2, '0')} $period"
    }

    internal fun parseSnapshotJson(resolvedCity: String, forecastJson: JSONObject): WeatherSnapshot {
        val current = forecastJson.getJSONObject("current")
        return WeatherSnapshot(
            city = resolvedCity,
            temperatureC = current.getDouble("temperature_2m").roundToInt(),
            condition = titleCaseCondition(current.getInt("weather_code")),
        )
    }

    internal fun parseDetailedWeatherJson(
        resolvedCity: String,
        country: String,
        forecastJson: JSONObject,
    ): DetailedWeather {
        val current = forecastJson.getJSONObject("current")
        val daily = forecastJson.getJSONObject("daily")

        val tempC = current.getDouble("temperature_2m").roundToInt()
        val feelsLikeC = current.getDouble("apparent_temperature").roundToInt()
        val humidity = current.getDouble("relative_humidity_2m").roundToInt()
        val windKmh = current.getDouble("wind_speed_10m").roundToInt()
        val weatherCode = current.getInt("weather_code")
        val highC = daily.getJSONArray("temperature_2m_max").optDouble(0, tempC.toDouble()).roundToInt()
        val lowC = daily.getJSONArray("temperature_2m_min").optDouble(0, tempC.toDouble()).roundToInt()
        val rainPct = daily.getJSONArray("precipitation_probability_max").optDouble(0, 0.0).roundToInt()
        val sunrise = format12Hour(daily.getJSONArray("sunrise").optString(0, ""))
        val sunset = format12Hour(daily.getJSONArray("sunset").optString(0, ""))

        val rainAdvice = if (rainPct >= 60) {
            "Rain is likely today. Carry an umbrella if you're going outside."
        } else {
            "No significant rain is expected today. You can go outside freely without an umbrella."
        }

        val tempAdvice = when {
            highC >= 32 -> " It's going to be a hot day. Apply sunscreen before heading outside and drink at least 2 litres of water."
            highC <= 24 -> " It's going to be a cool day. Consider wearing a light jacket when you go outside."
            else -> ""
        }

        val spokenReport = "Here's your weather update for today. Today in $resolvedCity, " +
            "the current temperature is $tempC degrees Celsius. The highest temperature today will be around $highC degrees, " +
            "and the lowest will be $lowC degrees. $rainAdvice$tempAdvice " +
            "The sun will rise at $sunrise and set at $sunset. That's your weather update. Have a wonderful day!"

        return DetailedWeather(
            city = resolvedCity,
            country = country,
            temperatureC = tempC,
            feelsLikeC = feelsLikeC,
            condition = titleCaseCondition(weatherCode),
            highC = highC,
            lowC = lowC,
            humidityPercent = humidity,
            windKmh = windKmh,
            rainChancePercent = rainPct,
            sunrise = sunrise,
            sunset = sunset,
            spokenReport = spokenReport,
        )
    }
}
