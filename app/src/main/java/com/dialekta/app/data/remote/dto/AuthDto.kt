package com.dialekta.app.data.remote.dto

data class AuthResponseDto(val user: CuentaDto)

data class CuentaDto(val id: Int, val name: String, val email: String, val role: String) {
    fun perfil(xp: Int, racha: Int) = com.dialekta.app.model.Usuario(
        id = id, nombre = name, usuario = email.substringBefore("@"), correo = email,
        comunidad = "Comunidad Dialekta", xp = xp, racha = racha, rol = role
    )
}
