package com.dialekta.app.ui.leccion

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentAudioBinding
import com.dialekta.app.utils.AudioPlayerHelper

/** Presenta el control de audio y tres opciones. */
class AudioFragment : Fragment(R.layout.fragment_audio) {

    private var seleccion = -1
    private var respuestaCorrecta: String = ""
    private var opciones: List<String> = emptyList()
    private var audioHelper: AudioPlayerHelper? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentAudioBinding.bind(view)

        audioHelper = AudioPlayerHelper(requireContext())

        val activityLeccion = (requireActivity() as? LeccionActivity)
        val ejercicio = activityLeccion?.ejercicioActual

        opciones = ejercicio?.choices?.filter { it.isNotBlank() } ?: emptyList()
        respuestaCorrecta = ejercicio?.answer?.trim() ?: ""

        val palabraAsociada = activityLeccion?.leccion?.words?.firstOrNull {
            it.totonaco.equals(ejercicio?.word, ignoreCase = true)
        }
        val audioUrl = palabraAsociada?.audio_url
        // Sin audio, la actividad usa el texto real como alternativa accesible.
        if (audioUrl.isNullOrBlank()) {
            binding.tvAudioVariante.text = "Audio no disponible. Lee: ${ejercicio?.word.orEmpty()}"
            binding.tvAudio.text = "Selecciona el significado"
            binding.tvCuriosidad.text = "Actividad de audio adaptada a lectura."
            android.widget.Toast.makeText(requireContext(), "Audio no disponible", android.widget.Toast.LENGTH_SHORT).show()
        }

        val botones = listOf(binding.rbOpcion1, binding.rbOpcion2, binding.rbOpcion3)
        botones.zip(opciones).forEach { (boton, opcion) ->
            boton.visibility = View.VISIBLE
            boton.text = opcion
        }

        if (opciones.size < botones.size) {
            for (i in opciones.size until botones.size) {
                botones[i].visibility = View.GONE
            }
        }

        binding.rgOpciones.setOnCheckedChangeListener { _, id ->
            seleccion = botones.indexOfFirst { it.id == id }
        }

        binding.btnEscuchar.setOnClickListener {
            audioHelper?.playAudio(audioUrl)
        }
    }

    /** Evalúa la opción marcada. */
    fun tieneRespuesta(): Boolean = seleccion in opciones.indices

    fun comprobar(): Boolean {
        val elegida = opciones.getOrNull(seleccion) ?: ""
        return if (respuestaCorrecta.isNotBlank()) {
            elegida.trim().equals(respuestaCorrecta, ignoreCase = true)
        } else {
            false
        }
    }

    override fun onStop() {
        audioHelper?.stop()
        super.onStop()
    }

    override fun onDestroyView() {
        audioHelper?.release()
        audioHelper = null
        super.onDestroyView()
    }
}

// Manejo de ciclos de vida del MediaPlayer
