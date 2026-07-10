package com.example.weatherforecast.data.remote

import com.example.weatherforecast.data.remote.dto.ApiNinjasCityDto
import com.example.weatherforecast.data.remote.dto.OpenMeteoResponseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiNinjasService {
    @GET("v1/city")
    suspend fun getCity(
        @Query("name") name: String,
        @Header("X-Api-Key") apiKey: String,
    ): List<ApiNinjasCityDto>
}

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String = "temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m",
        @Query("forecast_days") forecastDays: Int = 16,
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponseDto
}
