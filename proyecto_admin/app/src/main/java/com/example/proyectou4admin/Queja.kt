package com.example.proyectou4admin

data class Queja(var id: String? = null,
                 var descripcion: String? = null,
                 var estatus: String? = null, // "pendiente" o "atendida"
                 var fecha: String? = null,
                 var remitente: String? = null // "Anónimo" o "Nombre (NumControl)"
)
