package com.example.weatherforecast.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.weatherforecast.domain.model.City
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.citiesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "saved_cities",
)

class CitiesPreferencesDataSource(
    private val context: Context,
) {
    private val gson = Gson()
    private val citiesKey = stringPreferencesKey("cities_json")

    fun observeCities(): Flow<List<City>> = context.citiesDataStore.data.map { preferences ->
        val json = preferences[citiesKey].orEmpty()
        if (json.isBlank()) {
            defaultCities()
        } else {
            val type = object : TypeToken<List<City>>() {}.type
            gson.fromJson<List<City>>(json, type) ?: defaultCities()
        }
    }

    suspend fun saveCities(cities: List<City>) {
        context.citiesDataStore.edit { preferences ->
            preferences[citiesKey] = gson.toJson(cities)
        }
    }

    private fun defaultCities(): List<City> = listOf(
        City(name = "Moscow", latitude = 55.7558, longitude = 37.6173, country = "RU"),
        City(name = "Saint Petersburg", latitude = 59.9343, longitude = 30.3351, country = "RU"),
        City(name = "Kazan", latitude = 55.7887, longitude = 49.1221, country = "RU"),
    )
}
