package com.example.aplicatie_tenis.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    //pentru telefon fizic
    private const val BASE_URL = "http://192.168.1.130:8080/"
    //pentru emulator
    //private const val BASE_URL = "http://10.0.2.2:8080/"

    val instance: TennisApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            //Gson e traducatorul: ia JSON-ul de la Java si il baga în clasa Utilizator
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(TennisApiService::class.java)
    }
}