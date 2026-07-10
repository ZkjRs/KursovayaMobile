package com.example.weatherforecast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.weatherforecast.data.preferences.CitiesPreferencesDataSource
import com.example.weatherforecast.data.remote.WeatherRemoteDataSource
import com.example.weatherforecast.data.repository.WeatherRepositoryImpl
import com.example.weatherforecast.ui.screens.WeatherScreen
import com.example.weatherforecast.ui.theme.WeatherForecastTheme
import com.example.weatherforecast.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by viewModels {
        val repository = WeatherRepositoryImpl(
            remoteDataSource = WeatherRemoteDataSource.create(),
            preferencesDataSource = CitiesPreferencesDataSource(applicationContext),
        )
        WeatherViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherForecastTheme {
                val uiState by viewModel.uiState.collectAsState()

                WeatherScreen(
                    uiState = uiState,
                    onSelectCity = viewModel::selectCity,
                    onRefresh = viewModel::refresh,
                    onAddCityClick = viewModel::showAddCityDialog,
                    onDismissAddDialog = viewModel::dismissAddCityDialog,
                    onNewCityNameChange = viewModel::onNewCityNameChange,
                    onAddCity = viewModel::addCity,
                    onRemoveCity = viewModel::removeCity,
                    onDismissError = viewModel::dismissError,
                )
            }
        }
    }
}
