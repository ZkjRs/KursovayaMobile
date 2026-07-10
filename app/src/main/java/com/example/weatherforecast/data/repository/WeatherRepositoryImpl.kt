package com.example.weatherforecast.data.repository

import com.example.weatherforecast.data.preferences.CitiesPreferencesDataSource
import com.example.weatherforecast.data.remote.WeatherRemoteDataSource
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class WeatherRepositoryImpl(
    private val remoteDataSource: WeatherRemoteDataSource,
    private val preferencesDataSource: CitiesPreferencesDataSource,
) : WeatherRepository {

    override fun observeSavedCities(): Flow<List<City>> =
        preferencesDataSource.observeCities()

    override suspend fun addCityByName(name: String): Result<City> = runCatching {
        val city = remoteDataSource.findCity(name)
        val current = preferencesDataSource.observeCities().first()
        if (current.none { it.name.equals(city.name, ignoreCase = true) && it.country == city.country }) {
            preferencesDataSource.saveCities(current + city)
        }
        city
    }

    override suspend fun removeCity(city: City) {
        val current = preferencesDataSource.observeCities().first()
        preferencesDataSource.saveCities(
            current.filterNot {
                it.name == city.name &&
                    it.latitude == city.latitude &&
                    it.longitude == city.longitude
            },
        )
    }

    override suspend fun getWeather(city: City): Result<CityWeather> = runCatching {
        remoteDataSource.fetchWeather(city)
    }

    override suspend fun refreshAll(cities: List<City>): Map<City, Result<CityWeather>> =
        cities.associateWith { city ->
            getWeather(city)
        }
}
