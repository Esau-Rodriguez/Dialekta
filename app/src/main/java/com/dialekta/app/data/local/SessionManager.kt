package com.dialekta.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.dialekta.app.model.Usuario

/**
 * Gestor de sesión persistente del usuario.
 * Guarda y recupera los datos del usuario que inició sesión.
 */
class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun guardarUsuario(usuario: Usuario) {
        prefs.edit().apply {
            putInt(KEY_ID, usuario.id)
            putString(KEY_NOMBRE, usuario.nombre)
            putString(KEY_USUARIO, usuario.usuario)
            putString(KEY_CORREO, usuario.correo)
            putString(KEY_COMUNIDAD, usuario.comunidad)
            val key = "cuenta_local_${usuario.rol}_${usuario.id}"
            val cuenta = juego.getString(key, null) ?: usuario.correo.lowercase()
            juego.edit().putString(key, cuenta).apply()
            putString("cuenta_juego", cuenta)
            putInt(KEY_XP, juego.getInt("${cuenta}_xp_total", usuario.xp))
            putInt(KEY_RACHA, usuario.racha)
            putString(KEY_ROL, usuario.rol)
            putBoolean(KEY_LOGGED_IN, true)
            apply()
        }
    }

    fun obtenerUsuario(): Usuario {
        if (!isLoggedIn()) {
            return Usuario(
                id = 0,
                nombre = "Usuario Invitado",
                usuario = "invitado",
                correo = "invitado@dialekta.app",
                comunidad = "Comunidad Dialekta",
                xp = 0,
                racha = 1,
                rol = "invitado"
            )
        }
        return Usuario(
            id = prefs.getInt(KEY_ID, 1),
            nombre = prefs.getString(KEY_NOMBRE, "Usuario Dialekta") ?: "Usuario Dialekta",
            usuario = prefs.getString(KEY_USUARIO, "usuario") ?: "usuario",
            correo = prefs.getString(KEY_CORREO, "") ?: "",
            comunidad = prefs.getString(KEY_COMUNIDAD, "Comunidad Dialekta") ?: "Comunidad Dialekta",
            xp = prefs.getInt(KEY_XP, 0),
            racha = prefs.getInt(KEY_RACHA, 1),
            rol = prefs.getString(KEY_ROL, "estudiante") ?: "estudiante"
        )
    }

    private val juego = context.getSharedPreferences("dialekta_juego", Context.MODE_PRIVATE)
    private fun clave(sufijo: String) = "${prefs.getString("cuenta_juego", null) ?: obtenerUsuario().correo.lowercase()}_$sufijo"

    fun vidas(): Int {
        val key = clave("vidas")
        val reloj = clave("recarga")
        val ahora = System.currentTimeMillis()
        var cantidad = juego.getInt(key, 5).coerceIn(0, 5)
        var desde = juego.getLong(reloj, ahora).coerceAtMost(ahora)
        if (cantidad < 5) {
            val recuperadas = ((ahora - desde) / 1200000L).coerceAtMost(5).toInt()
            cantidad = (cantidad + recuperadas).coerceAtMost(5)
            desde += recuperadas * 1200000L
        }
        if (cantidad == 5) desde = ahora
        juego.edit().putInt(key, cantidad).putLong(reloj, desde).apply()
        return cantidad
    }

    fun consumirVida(): Boolean {
        val cantidad = vidas()
        if (cantidad == 0) return false
        juego.edit().putInt(clave("vidas"), cantidad - 1).apply()
        return true
    }

    fun segundosRecarga(): Long {
        if (vidas() == 5) return 0
        return ((1200000L - (System.currentTimeMillis() - juego.getLong(clave("recarga"), System.currentTimeMillis())) + 999L) / 1000L).coerceIn(0, 1200)
    }

    fun guardarResultado(modulo: Int, leccion: Int, porcentaje: Int, xp: Int): Int {
        val key = clave("resultado_${modulo}_$leccion")
        val anterior = juego.getInt(key, -1)
        val xpKey = clave("xp_${modulo}_$leccion")
        val xpAnterior = juego.getInt(xpKey, 0)
        juego.edit().putInt(key, maxOf(anterior, porcentaje)).putInt(xpKey, maxOf(xp, xpAnterior)).apply()
        val incremento = (xp - xpAnterior).coerceAtLeast(0)
        if (incremento > 0) {
            val total = obtenerUsuario().xp + incremento
            juego.edit().putInt(clave("xp_total"), total).apply()
            prefs.edit().putInt(KEY_XP, total).apply()
        }
        return incremento
    }

    fun resultado(modulo: Int, leccion: Int): Int = juego.getInt(clave("resultado_${modulo}_$leccion"), -1)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "dialekta_user_session"
        private const val KEY_LOGGED_IN = "key_logged_in"
        private const val KEY_ID = "key_id"
        private const val KEY_NOMBRE = "key_nombre"
        private const val KEY_USUARIO = "key_usuario"
        private const val KEY_CORREO = "key_correo"
        private const val KEY_COMUNIDAD = "key_comunidad"
        private const val KEY_XP = "key_xp"
        private const val KEY_RACHA = "key_racha"
        private const val KEY_ROL = "key_rol"
    }
}

// Cifrado adicional de sesion
