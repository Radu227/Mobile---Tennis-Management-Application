package com.example.aplicatie_tenis.model

//se genereaza automat getter/setter
data class Utilizator(
    val id: Long? = null,
    val nume: String,
    val prenume: String,
    val username: String,
    val parola: String,
    val rol: String? = null,
    val puncteAtp: Int? = null,
    val pozaProfil: String? = null
)