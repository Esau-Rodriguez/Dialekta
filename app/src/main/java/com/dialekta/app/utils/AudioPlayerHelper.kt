package com.dialekta.app.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import android.widget.Toast
import com.dialekta.app.data.local.DialektaApp
import android.media.MediaDataSource

/**
 * Helper para la reproducción segura de audios mediante MediaPlayer.
 * Maneja avisos cuando el audio no está disponible y la liberación de recursos en el ciclo de vida.
 */
class AudioPlayerHelper(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    /**
     * Reproduce un audio desde URL o ruta relativa.
     * Si audioUrl está vacío o es nulo, muestra un mensaje informativo al usuario.
     */
    fun playAudio(audioUrl: String?, onComplete: () -> Unit = {}) {
        if (audioUrl.isNullOrBlank()) {
            Toast.makeText(context, "El audio de esta palabra aún no está disponible, se agregará después.", Toast.LENGTH_SHORT).show()
            onComplete()
            return
        }

        stop()

        try {
            val id = android.net.Uri.parse(audioUrl).getQueryParameter("id").orEmpty()
            val bytes = requireNotNull(DialektaApp.store.medios.leer(id)) { "Audio no disponible en el dispositivo." }.second
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(object : MediaDataSource() {
                    override fun getSize() = bytes.size.toLong()
                    override fun close() {}
                    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
                        if (position < 0 || position >= bytes.size) return -1
                        val count = minOf(size, bytes.size - position.toInt())
                        bytes.copyInto(buffer, offset, position.toInt(), position.toInt()+count)
                        return count
                    }
                })
                setOnPreparedListener {
                    it.start()
                }
                setOnCompletionListener {
                    onComplete()
                }
                setOnErrorListener { mp, _, _ ->
                    mp.reset()
                    Toast.makeText(context, "No se pudo reproducir el audio en este momento.", Toast.LENGTH_SHORT).show()
                    onComplete()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e("AUDIO_PLAYER", "Error al preparar reproductor", e)
            Toast.makeText(context, "No se pudo reproducir el audio en este momento.", Toast.LENGTH_SHORT).show()
            onComplete()
        }
    }

    /** Detiene la reproducción actual de forma segura. */
    fun stop() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Exception) {
            Log.e("AUDIO_PLAYER", "Error al detener audio", e)
        } finally {
            mediaPlayer = null
        }
    }

    /** Libera completamente los recursos de MediaPlayer. */
    fun release() {
        stop()
    }
}

// Sincronizacion de hilos para reproduccion multimedia
