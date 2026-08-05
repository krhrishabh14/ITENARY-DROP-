package com.example.util

data class WeatherDay(
    val dayLabel: String,
    val tempC: Int,
    val condition: String,
    val icon: String, // Sun, Rain, Cloud, Thunder
    val humidityPercent: Int,
    val windKmH: Int
)

data class CityWeather(
    val cityName: String,
    val currentTempC: Int,
    val conditionText: String,
    val highC: Int,
    val lowC: Int,
    val forecast: List<WeatherDay>
)

object WeatherService {
    fun getWeatherForCity(destination: String): CityWeather {
        val cityLower = destination.lowercase()
        return when {
            cityLower.contains("paris") || cityLower.contains("france") -> CityWeather(
                cityName = "Paris, France",
                currentTempC = 22,
                conditionText = "Mostly Sunny",
                highC = 24,
                lowC = 15,
                forecast = listOf(
                    WeatherDay("Mon", 22, "Sunny", "☀️", 52, 12),
                    WeatherDay("Tue", 24, "Partly Cloudy", "⛅", 48, 14),
                    WeatherDay("Wed", 21, "Light Rain", "🌧️", 75, 18),
                    WeatherDay("Thu", 23, "Sunny", "☀️", 50, 10),
                    WeatherDay("Fri", 25, "Clear Sky", "☀️", 44, 9)
                )
            )
            cityLower.contains("kyoto") || cityLower.contains("japan") || cityLower.contains("tokyo") -> CityWeather(
                cityName = "Kyoto, Japan",
                currentTempC = 19,
                conditionText = "Crisp Autumn Breeze",
                highC = 21,
                lowC = 12,
                forecast = listOf(
                    WeatherDay("Mon", 19, "Clear", "☀️", 45, 8),
                    WeatherDay("Tue", 20, "Sunny", "☀️", 40, 10),
                    WeatherDay("Wed", 18, "Overcast", "☁️", 60, 15),
                    WeatherDay("Thu", 21, "Sunny", "☀️", 42, 7),
                    WeatherDay("Fri", 22, "Clear", "☀️", 38, 6)
                )
            )
            cityLower.contains("bali") || cityLower.contains("indonesia") -> CityWeather(
                cityName = "Ubud, Bali",
                currentTempC = 29,
                conditionText = "Tropical Sunshine",
                highC = 31,
                lowC = 24,
                forecast = listOf(
                    WeatherDay("Mon", 29, "Sunny", "☀️", 78, 15),
                    WeatherDay("Tue", 30, "Tropical Rain", "🌦️", 82, 16),
                    WeatherDay("Wed", 28, "Partly Cloudy", "⛅", 75, 14),
                    WeatherDay("Thu", 31, "Sunny", "☀️", 70, 12),
                    WeatherDay("Fri", 30, "Sunny", "☀️", 72, 11)
                )
            )
            else -> CityWeather(
                cityName = destination,
                currentTempC = 24,
                conditionText = "Pleasant & Clear",
                highC = 26,
                lowC = 17,
                forecast = listOf(
                    WeatherDay("Day 1", 24, "Sunny", "☀️", 50, 12),
                    WeatherDay("Day 2", 25, "Partly Cloudy", "⛅", 55, 10),
                    WeatherDay("Day 3", 23, "Light Shower", "🌧️", 68, 16),
                    WeatherDay("Day 4", 26, "Clear Sky", "☀️", 48, 9),
                    WeatherDay("Day 5", 27, "Sunny", "☀️", 45, 11)
                )
            )
        }
    }
}
