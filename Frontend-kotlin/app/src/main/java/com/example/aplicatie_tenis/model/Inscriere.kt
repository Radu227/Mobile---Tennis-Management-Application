package com.example.aplicatie_tenis.model

data class Inscriere(
    val id: Long,
    val jucator: Utilizator,
    val meci: Meci,
    val status: String,
    val dataCrearii: String,
    val secundeTrecute: Long = 0L
)