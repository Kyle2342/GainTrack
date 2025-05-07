/*
 * WeatherApi.kt
 *
 * Purpose: Provides the data models, API interface, and Retrofit client for fetching current weather
 * data from the Open-Meteo API in the GainTrack app. It enables the display of temperature for
 * Towson, MD, in the top bars of the authentication and main screens, enhancing the user interface
 * with real-time environmental information.
 *
 * Key Components:
 * - Data Models: Defines WeatherResponse and CurrentWeather to parse API responses.
 * - API Interface: Specifies the WeatherApi interface for querying current temperature data.
 * - Retrofit Client: Configures a singleton Retrofit instance for making API calls.
 *
 * Notes: This file is critical for integrating external weather data into the app’s UI, used by
 * MainScreen and AuthNavGraph. The Open-Meteo API has a daily request limit, so calls are optimized
 * to run once per screen composition, and errors are handled gracefully to maintain UI stability.
 */

package com.example.gaintrack.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Defines the response structure for weather API calls
data class WeatherResponse(
    val current: CurrentWeather // Contains current weather data
)

// Defines the structure for current weather data
data class CurrentWeather(
    @SerializedName("temperature_2m")   // Maps JSON field to Kotlin property
    val temperature: Double             // Temperature in Celsius
)

// Defines the interface for weather API requests
// Specifies the endpoint and parameters for fetching temperature data
interface WeatherApi {
    // GET request to fetch current weather data
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") lat: Double,                             // Latitude for location e.g. Towson, MD
        @Query("longitude") lon: Double,                            // Longitude for location e.g. Towson, MD
        @Query("current") current: String = "temperature_2m",       // Request temperature data
        @Query("timezone") timezone: String = "America/New_York"    // Set timezone for response
    ): WeatherResponse  // Returns parsed weather data
}

// Singleton object for managing the Retrofit client
// Provides a single instance of the WeatherApi for efficient API calls
object WeatherApiClient {
    // Lazily initialize the WeatherApi interface
    // Ensures the Retrofit client is created only when needed
    val api: WeatherApi by lazy {
        // Build Retrofit client with Open-Meteo API configuration
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")                 // Set base URL for API
            .addConverterFactory(GsonConverterFactory.create())     // Use Gson for JSON parsing
            .build()                                                // Create Retrofit instance
            .create(WeatherApi::class.java)                         // Generate WeatherApi implementation
    }
}