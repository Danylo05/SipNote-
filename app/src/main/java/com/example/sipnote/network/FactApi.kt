package com.example.sipnote.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Data class to match the JSON response from the API
data class FactResponse(
    val text: String
)

// The interface for the API endpoints
interface FactApiService {
    @GET("api/v2/facts/random")
    suspend fun getRandomFact(): FactResponse
}

// Object to create the Retrofit instance
object RetrofitClient {
    private const val BASE_URL = "https://uselessfacts.jsph.pl/"

    val apiService: FactApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FactApiService::class.java)
    }
}