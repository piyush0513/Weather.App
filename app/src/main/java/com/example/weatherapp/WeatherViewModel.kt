package com.example.weatherapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeatherViewModel : ViewModel() {

    private val apiKey = "a8d48be3335d3f7a998371885f26c555"

    var weatherData by mutableStateOf<WeatherResponse?>(null)
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf("")
    var cityInput by mutableStateOf("")
    var lastUpdated by mutableStateOf("")

    fun getWeather(city: String) {

        if (city.isBlank()) {
            errorMessage = "Please enter city name"
            return
        }

        viewModelScope.launch {

            isLoading = true
            errorMessage = ""

            try {

                val response =
                    RetrofitInstance.api.getWeatherByCity(
                        city = city.trim(),
                        apiKey = apiKey
                    )

                weatherData = response
                lastUpdated = getCurrentTime()

            } catch (e: Exception) {

                weatherData = null
                errorMessage = "City not found"

            }

            isLoading = false
        }
    }

    private fun getCurrentTime(): String {

        val sdf = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        )

        return sdf.format(Date())
    }

    fun formatTime(unixTime: Long): String {

        val sdf = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        )

        return sdf.format(
            Date(unixTime * 1000)
        )
    }

    fun getWeatherEmoji(weather: String): String {

        return when (weather.lowercase()) {

            "clear" -> "☀️"
            "clouds" -> "☁️"
            "rain" -> "🌧️"
            "drizzle" -> "🌦️"
            "thunderstorm" -> "⛈️"
            "snow" -> "❄️"
            "mist" -> "🌫️"
            "fog" -> "🌫️"
            "haze" -> "😶‍🌫️"

            else -> "🌤️"
        }
    }

    fun getWeatherTip(
        weather: String,
        temp: Double
    ): String {

        return when {

            weather.lowercase() == "rain" ->
                "Carry an umbrella today."

            weather.lowercase() == "thunderstorm" ->
                "Avoid outdoor activities."

            weather.lowercase() == "snow" ->
                "Wear warm clothes."

            weather.lowercase() == "clouds" ->
                "Perfect weather for a walk."

            weather.lowercase() == "mist" ->
                "Drive carefully."

            weather.lowercase() == "fog" ->
                "Visibility may be low."

            temp >= 40 ->
                "Stay hydrated and avoid direct sunlight."

            temp >= 35 ->
                "Drink more water today."

            temp <= 10 ->
                "Wear a jacket."

            else ->
                "Have a great day."
        }
    }

    fun getTempColor(temp: Double): Color {

        return when {

            temp >= 40 ->
                Color(0xFFFF3D00)

            temp >= 30 ->
                Color(0xFFFF9800)

            temp >= 20 ->
                Color(0xFF4CAF50)

            temp >= 10 ->
                Color(0xFF03A9F4)

            else ->
                Color(0xFF2196F3)
        }
    }

    fun getBackgroundColors(weather: String): List<Color> {

        return when (weather.lowercase()) {

            "clear" -> listOf(
                Color(0xFF1565C0),
                Color(0xFF42A5F5),
                Color(0xFF90CAF9)
            )

            "clouds" -> listOf(
                Color(0xFF455A64),
                Color(0xFF607D8B),
                Color(0xFF90A4AE)
            )

            "rain" -> listOf(
                Color(0xFF1A237E),
                Color(0xFF283593),
                Color(0xFF3949AB)
            )

            "drizzle" -> listOf(
                Color(0xFF1565C0),
                Color(0xFF1976D2),
                Color(0xFF42A5F5)
            )

            "thunderstorm" -> listOf(
                Color(0xFF311B92),
                Color(0xFF512DA8),
                Color(0xFF673AB7)
            )

            "snow" -> listOf(
                Color(0xFFE1F5FE),
                Color(0xFFB3E5FC),
                Color(0xFF81D4FA)
            )

            "mist", "fog", "haze" -> listOf(
                Color(0xFF546E7A),
                Color(0xFF78909C),
                Color(0xFFB0BEC5)
            )

            else -> listOf(
                Color(0xFF0D47A1),
                Color(0xFF1976D2),
                Color(0xFF42A5F5)
            )
        }
    }

    fun loadDefaultCity() {

        if (weatherData == null) {
            cityInput = "Bhubaneswar"
            getWeather("Bhubaneswar")
        }
    }

    fun refreshWeather() {

        if (cityInput.isNotBlank()) {
            getWeather(cityInput)
        }
    }

    fun getHumidityStatus(humidity: Int): String {

        return when {

            humidity >= 80 ->
                "Very Humid"

            humidity >= 60 ->
                "Humid"

            humidity >= 40 ->
                "Comfortable"

            else ->
                "Dry"
        }
    }

    fun getWindStatus(speed: Double): String {

        return when {

            speed >= 15 ->
                "Strong Wind"

            speed >= 8 ->
                "Moderate Wind"

            else ->
                "Light Wind"
        }
    }
}