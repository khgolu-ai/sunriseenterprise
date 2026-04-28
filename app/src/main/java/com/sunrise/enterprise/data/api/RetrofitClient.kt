package com.sunrise.enterprise.data.api

import okhttp3.OkHttpClient
import okhttp3.Interceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 10.0.2.2 = your PC when using Android Emulator
    // If using real phone, change to your PC's WiFi IP
    private const val BASE_URL = "http://10.42.0.219:8000/"

    private var token: String = ""

    fun setToken(newToken: String) {
        token = newToken
    }

    fun getToken(): String = token

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder().apply {
            if (token.isNotEmpty()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()
        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}