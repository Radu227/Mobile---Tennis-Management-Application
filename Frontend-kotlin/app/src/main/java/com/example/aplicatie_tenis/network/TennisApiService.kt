package com.example.aplicatie_tenis.network

import com.example.aplicatie_tenis.model.Arbitru
import com.example.aplicatie_tenis.model.Inscriere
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

    //Ruta pentru a prelua lista cu toti arbitrii din baza de date
    @GET("api/arbitri")
    suspend fun getTotiArbitrii(): Response<List<Arbitru>>

    //Ruta pentru a asocia arbitrii selectati de manager la un anumit meci
    @PUT("api/meciuri/{id}/asociaza-arbitri")
    suspend fun asociazaArbitriLaMeci(
        @Path("id") idMeci: Long,
        @Body idUriArbitri: List<Long>
    ): Response<ResponseBody>

    //Jucatorul apasa pe butonul de solicitare inscriere
    @POST("api/inscrieri/solicita")
    suspend fun solicitaInscriere(
        @Query("jucatorId") jucatorId: Long,
        @Query("meciId") meciId: Long
    ): Response<Inscriere>

    //Jucatorul cere sa-si vada doar cererile lui
    @GET("api/inscrieri/jucator/{id}")
    suspend fun getInscrieriJucator(@Path("id") id: Long): Response<List<Inscriere>>

    //Managerul cere sa vada toate cererile de la toti jucatorii
    @GET("api/inscrieri/toate")
    suspend fun getToateInscrierile(): Response<List<Inscriere>>

    //Managerul aproba sau respinge o cerere
    @PUT("api/inscrieri/{id}/status")
    suspend fun schimbaStatusInscriere(
        @Path("id") id: Long,
        @Query("status") status: String
    ): Response<Inscriere>
}