package com.example.miagenda

import java.util.Date

data class Contacto(
    val id: String = "", // vacío = contacto nuevo (aún no guardado)
    val nombre: String,
    val telefono: String,
    val email: String? = null,
    val categoria: String = "Otros",
    val favorito: Boolean = false,
    val notas: String? = null,
    val cumpleanos: Date? = null,
    var origen: String = "Local",
    var creadoEn: Long = System.currentTimeMillis()
)