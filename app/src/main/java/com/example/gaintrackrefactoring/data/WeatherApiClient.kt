package com.example.gaintrackrefactoring.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// --- Data Models ---
data class WeatherResponse(val current: CurrentWeather)

data class CurrentWeather(
    @SerializedName("temperature_2m")
    val temperature: Double
)

// --- Retrofit API Interface ---
interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m",
        @Query("timezone") timezone: String = "America/New_York"
    ): WeatherResponse
}

// --- Retrofit Client Singleton ---
object WeatherApiClient {
    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}