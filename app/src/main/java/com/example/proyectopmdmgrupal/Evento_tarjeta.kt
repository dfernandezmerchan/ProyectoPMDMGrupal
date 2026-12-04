package com.example.proyectopmdmgrupal

data class Evento_tarjeta(
    val titulo: String,
    val fecha: String,
    val hora: String,
    val emoji: String,
    val interesados: Int,
    val asistentes: Int,
    val destacado: Boolean = false,
    val lugar: String = "Salon de Actos",
    val categoria: String = "General",
    val descripcion: String = "Sin descripción.",
    val requisitos: String = "No hay requisitos."
)