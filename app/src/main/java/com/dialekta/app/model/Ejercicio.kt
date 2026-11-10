package com.dialekta.app.model

import java.io.Serializable

/** Consigna y opciones para una actividad. */
data class Ejercicio(
    val id: Int = 0,
    val leccion_id: Int = 0,
    val tipo: String = "",
    val prompt: String = "",
    val word: String = "",
    val answer: String = "",
    val choices: List<String> = emptyList(),
    val orden: Int = 0
) : Serializable {
    val contenido: List<String>
        get() = choices.ifEmpty { listOf(word, answer) }
}
