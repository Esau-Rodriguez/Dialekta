package com.dialekta.app.model

import java.io.Serializable

/** Entrada de vocabulario para una lección. */
data class Palabra(
    val id: Int = 0,
    val leccion_id: Int = 0,
    val totonaco: String = "",
    val espanol: String = "",
    val clasificador: String? = null,
    val audio_url: String? = null,
    val imagen_url: String? = null
) : Serializable
