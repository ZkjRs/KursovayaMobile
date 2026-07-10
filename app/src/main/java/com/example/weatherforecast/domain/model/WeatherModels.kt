package com.example.weatherforecast.domain.model

data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
)

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val humidity: Int,
    val windSpeed: Double,
)

data class DailyForecast(
    val date: String,
    val minTemp: Double,
    val maxTemp: Double,
    val dominantWeatherCode: Int,
    val hourly: List<HourlyForecast>,
)

data class CityWeather(
    val city: City,
    val timezone: String,
    val dailyForecasts: List<DailyForecast>,
    val currentTemperature: Double?,
    val currentWeatherCode: Int?,
)
