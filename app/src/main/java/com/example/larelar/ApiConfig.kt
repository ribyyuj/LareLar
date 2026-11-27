package com.example.larelar

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiConfig {

    // Endereço do servidor
    private const val BASE_URL =
        "http://10.0.2.2/larelar/api/"

    // Configuração do Retrofit
    val api: ApiService by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

    }
}