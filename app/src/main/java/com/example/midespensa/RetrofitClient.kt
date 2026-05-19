package com.example.midespensa

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // CAMBIA "192.168.1.X" POR LA IP DE TU ORDENADOR.
    // ¡No borres el http:// ni el :8080/ del final!
    private const val BASE_URL = "http://192.168.1.20:8080/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Esto traduce de Kotlin a JSON automáticamente
            .build()

        retrofit.create(ApiService::class.java)
    }
}