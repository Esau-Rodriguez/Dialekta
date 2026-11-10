package com.dialekta.app.model

import java.io.Serializable

/** Entrada de la ruta asociada a un módulo (Tema / Nodo de lección Duolingo). */
data class Leccion(
    val id: Int,
    val modulo_id: Int,
    val titulo: String,
    val content: String = "",
    val minutes: Int = 0,
    val orden: Int = 1,
    val status: String = "published",
    val level: String = "A1",
    val reward: Int = 50,
    val passScore: Int = 70,
    val words: List<Palabra> = emptyList(),
    val exercises: List<Ejercicio> = emptyList()
) : Serializable
