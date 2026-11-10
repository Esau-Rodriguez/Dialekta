package com.dialekta.app.model

import java.io.Serializable

/** Bloque ordenado de la ruta de aprendizaje (Unidad Duolingo). */
data class Modulo(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val level: String = "A1",
    val passScore: Int = 70,
    val reward: Int = 50,
    val categoria: String = "General",
    val orden: Int = 1,
    val estado: String = "published",
    val lecciones: List<Leccion> = emptyList()
) : Serializable
