package com.example.weatherforecast.domain.repository

import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityWeather
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeSavedCities(): Flow<List<City>>

    suspend fun addCityByName(name: String): Result<City>

    suspend fun removeCity(city: City)

    suspend fun getWeather(city: City): Result<CityWeather>

    suspend fun refreshAll(cities: List<City>): Map<City, Result<CityWeather>>
}
