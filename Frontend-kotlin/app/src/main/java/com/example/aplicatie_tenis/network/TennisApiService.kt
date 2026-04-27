package com.example.aplicatie_tenis.network

import com.example.aplicatie_tenis.model.Meci
import com.example.aplicatie_tenis.model.Teren
import com.example.aplicatie_tenis.model.Turneu
import com.example.aplicatie_tenis.model.Utilizator
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface TennisApiService {

    //Linkurile pe care le-am facut in java in UtilizatorController
    @POST("api/utilizatori/login")
    suspend fun login(
        @Query("username") username: String,
        @Query("parola") parola: String
    ): Response<Utilizator>

    @POST("api/utilizatori/register")
    suspend fun register(@Body utilizator: Utilizator): Response<Void>

    @GET("api/utilizatori/jucatori")
    suspend fun getAllUtilizatori(): Response<List<Utilizator>>

    @Multipart
    @POST("api/utilizatori/{id}/upload-poza")
    suspend fun uploadPoza(
        @Path("id") id: Long,
        @Part foto: MultipartBody.Part
    ): Response<ResponseBody>

    @GET("/api/meciuri")
    suspend fun getToateMeciurile(): Response<List<Meci>>

    @POST("/api/meciuri/adauga")
    suspend fun adaugaMeci(
        @Body meci: Meci,
        @Query("idTurneu") idTurneu: Long,
        @Query("idTeren") idTeren: Long
    ): Response<Meci>

    @POST("/api/turnee/adauga")
    suspend fun adaugaTurneu(@Body turneu: Turneu): Response<Turneu>

    @GET("/api/turnee")
    suspend fun getToateTurneele(): Response<List<Turneu>>

    @GET("/api/terenuri")
    suspend fun getToateTerenurile(): Response<List<Teren>>

    @DELETE("/api/meciuri/sterge/{id}")
    suspend fun stergeMeci(@Path("id") id: Long): Response<Unit>

    // Ruta pentru modificarea unui meci
    @PUT("/api/meciuri/modifica/{id}")
    suspend fun modificaMeci(
        @Path("id") id: Long,
        @Body meci: Meci,
        @Query("idTurneu") idTurneu: Long,
        @Query("idTeren") idTeren: Long
    ): Response<Meci>
}