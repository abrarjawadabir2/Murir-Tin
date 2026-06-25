package com.example.data

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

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
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: OpenWeatherService
        get() = Retrofit.Builder()
            .baseUrl(DynamicApiConfig.baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenWeatherService::class.java)
}
