package com.dialekta.app.model

/** Datos del perfil de ejemplo. */
data class Usuario(
    val id: Int,
    val nombre: String,
    val usuario: String,
    val correo: String,
    val comunidad: String,
    val xp: Int,
    val racha: Int,
    val rol: String
)

// Definicion del perfil principal
