package com.example.weatherforecast.data.remote

import com.example.weatherforecast.BuildConfig
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.model.DailyForecast
import com.example.weatherforecast.domain.model.HourlyForecast
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class WeatherRemoteDataSource(
    private val apiNinjasService: ApiNinjasService,
    private val openMeteoService: OpenMeteoService,
) {

    suspend fun findCity(name: String): City {
        val apiKey = BuildConfig.API_NINJAS_KEY
        if (apiKey.isBlank()) {
            throw IllegalStateException("Укажите API_NINJAS_KEY в local.properties")
        }

        val cities = apiNinjasService.getCity(name = name.trim(), apiKey = apiKey)
        val city = cities.firstOrNull()
            ?: throw NoSuchElementException("Город «$name» не найден")

        return City(
            name = city.name,
            latitude = city.latitude,
            longitude = city.longitude,
            country = city.country,
        )
    }

    suspend fun fetchWeather(city: City): CityWeather {
        val response = openMeteoService.getForecast(
            latitude = city.latitude,
            longitude = city.longitude,
        )

        val hourly = response.hourly
        val hourlyForecasts = hourly.time.indices.map { index ->
            HourlyForecast(
                time = hourly.time[index],
                temperature = hourly.temperature2m[index],
                weatherCode = hourly.weatherCode[index],
                humidity = hourly.relativeHumidity2m[index],
                windSpeed = hourly.windSpeed10m[index],
            )
        }

        val dailyForecasts = hourlyForecasts
            .groupBy { it.time.substringBefore("T") }
            .toSortedMap()
            .map { (date, hours) ->
                DailyForecast(
                    date = date,
                    minTemp = hours.minOf { it.temperature },
                    maxTemp = hours.maxOf { it.temperature },
                    dominantWeatherCode = hours
                        .groupingBy { it.weatherCode }
                        .eachCount()
                        .maxByOrNull { it.value }
                        ?.key
                        ?: hours.first().weatherCode,
                    hourly = hours,
                )
            }

        val now = LocalDateTime.now()
        val currentHour = hourlyForecasts.lastOrNull { forecast ->
            val forecastTime = LocalDateTime.parse(forecast.time, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            !forecastTime.isAfter(now)
        } ?: hourlyForecasts.firstOrNull()

        return CityWeather(
            city = city,
            timezone = response.timezone,
            dailyForecasts = dailyForecasts,
            currentTemperature = currentHour?.temperature,
            currentWeatherCode = currentHour?.weatherCode,
        )
    }

    companion object {
        fun create(): WeatherRemoteDataSource {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val apiNinjasRetrofit = Retrofit.Builder()
                .baseUrl("https://api.api-ninjas.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val openMeteoRetrofit = Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return WeatherRemoteDataSource(
                apiNinjasService = apiNinjasRetrofit.create(ApiNinjasService::class.java),
                openMeteoService = openMeteoRetrofit.create(OpenMeteoService::class.java),
            )
        }
    }
}
