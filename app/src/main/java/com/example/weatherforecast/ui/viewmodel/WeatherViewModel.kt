package com.example.weatherforecast.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cities: List<City> = emptyList(),
    val selectedCity: City? = null,
    val weatherByCity: Map<String, CityWeather> = emptyMap(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isAddingCity: Boolean = false,
    val newCityName: String = "",
    val showAddDialog: Boolean = false,
    val errorMessage: String? = null,
)

class WeatherViewModel(
    private val repository: WeatherRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeSavedCities().collect { cityList ->
                _uiState.update { state ->
                    val selected = state.selectedCity?.takeIf { selected ->
                        cityList.any { it.name == selected.name && it.latitude == selected.latitude }
                    } ?: cityList.firstOrNull()

                    state.copy(cities = cityList, selectedCity = selected)
                }

                if (cityList.isNotEmpty() && _uiState.value.weatherByCity.isEmpty()) {
                    loadWeatherForCities(cityList, initial = true)
                }
            }
        }
    }

    fun selectCity(city: City) {
        _uiState.update { it.copy(selectedCity = city) }
        if (!_uiState.value.weatherByCity.containsKey(cityKey(city))) {
            viewModelScope.launch { loadWeather(city) }
        }
    }

    fun refresh() {
        val cityList = _uiState.value.cities
        if (cityList.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            loadWeatherForCities(cityList, initial = false)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun showAddCityDialog() {
        _uiState.update { it.copy(showAddDialog = true, newCityName = "") }
    }

    fun dismissAddCityDialog() {
        _uiState.update { it.copy(showAddDialog = false, newCityName = "") }
    }

    fun onNewCityNameChange(value: String) {
        _uiState.update { it.copy(newCityName = value) }
    }

    fun addCity() {
        val name = _uiState.value.newCityName.trim()
        if (name.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingCity = true) }
            repository.addCityByName(name)
                .onSuccess { city ->
                    _uiState.update {
                        it.copy(
                            showAddDialog = false,
                            newCityName = "",
                            selectedCity = city,
                        )
                    }
                    loadWeather(city)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Не удалось добавить город")
                    }
                }
            _uiState.update { it.copy(isAddingCity = false) }
        }
    }

    fun removeCity(city: City) {
        viewModelScope.launch {
            repository.removeCity(city)
            _uiState.update { state ->
                val updatedWeather = state.weatherByCity - cityKey(city)
                val newSelected = if (state.selectedCity == city) {
                    state.cities.firstOrNull { it != city }
                } else {
                    state.selectedCity
                }
                state.copy(weatherByCity = updatedWeather, selectedCity = newSelected)
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private suspend fun loadWeatherForCities(cityList: List<City>, initial: Boolean) {
        if (initial) {
            _uiState.update { it.copy(isLoading = true) }
        }

        val results = repository.refreshAll(cityList)
        val updated = _uiState.value.weatherByCity.toMutableMap()

        results.forEach { (city, result) ->
            result.onSuccess { weather ->
                updated[cityKey(city)] = weather
            }.onFailure { error ->
                if (_uiState.value.errorMessage == null) {
                    _uiState.update {
                        it.copy(errorMessage = "Ошибка для ${city.name}: ${error.message}")
                    }
                }
            }
        }

        _uiState.update { state ->
            state.copy(
                weatherByCity = updated,
                isLoading = if (initial) false else state.isLoading,
            )
        }
    }

    private suspend fun loadWeather(city: City) {
        repository.getWeather(city)
            .onSuccess { weather ->
                _uiState.update {
                    it.copy(weatherByCity = it.weatherByCity + (cityKey(city) to weather))
                }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Не удалось загрузить прогноз")
                }
            }
    }

    private fun cityKey(city: City): String =
        "${city.name}_${city.latitude}_${city.longitude}"

    class Factory(
        private val repository: WeatherRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
                return WeatherViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
