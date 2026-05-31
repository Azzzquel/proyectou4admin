package com.example.proyectou4admin // <-- Asegúrate de que diga esto tal cual

data class Computadora(
    val id: String = "",
    val estado: String = "disponible",
    val numControl: String = "",
    val horaReserva: String = "",
    val fechaReserva: String = ""
)