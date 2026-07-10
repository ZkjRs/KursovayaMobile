package com.example.weatherforecast.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiNinjasCityDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
)

data class OpenMeteoResponseDto(
    val timezone: String,
    val hourly: HourlyDto,
)

data class HourlyDto(
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperature2m: List<Double>,
    @SerializedName("weather_code")
    val weatherCode: List<Int>,
    @SerializedName("relative_humidity_2m")
    val relativeHumidity2m: List<Int>,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: List<Double>,
)
