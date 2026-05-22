package com.example.aplicatie_tenis.model

//Clasa care reprezinta entitatea Arbitru venita de la Spring Boot
data class Arbitru(
    val id: Long,
    val nume: String,
    val aniExperienta: Int
)