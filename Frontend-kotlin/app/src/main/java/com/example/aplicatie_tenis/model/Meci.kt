package com.example.aplicatie_tenis.model

data class Meci(
    val id: Long,
    val numeMeci: String,
    val data: String, // Folosim String pentru că de la server vine sub formă de text "2024-05-15"
    val ora: String,  // La fel, vine "14:00:00"
    val locuriDisponibile: Int,
    val puncteATPminime: Int,
    val turneu: Turneu,
    val teren: Teren,
    val arbitri: List<Arbitru> = emptyList()
)