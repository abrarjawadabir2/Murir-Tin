package com.example.data

import retrofit2.http.GET
import retrofit2.http.Query

data class OpenWeatherResponse(
    val main: WeatherMain?,
    val weather: List<WeatherDescription>?,
    val name: String?
)

data class WeatherMain(
    val temp: Double,
    val feels_like: Double?,
    val humidity: Int?
)

data class WeatherDescription(
    val main: String?,
    val description: String?,
    val icon: String?
)

interface OpenWeatherService {
    @GET("api/weather")
    suspend fun getWeatherByCoordinates(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double
    ): OpenWeatherResponse
}

object WeatherRetrofitClient {
    val service by lazy { TransitApi.service(OpenWeatherService::class.java) }
}
