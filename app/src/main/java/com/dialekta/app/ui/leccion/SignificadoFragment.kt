package com.dialekta.app.ui.leccion

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentSignificadoBinding
import com.dialekta.app.utils.AudioPlayerHelper

/** Pregunta de tipo selección ("choice") para encontrar el significado de una palabra. */
class SignificadoFragment : Fragment(R.layout.fragment_significado) {

    private var seleccion = -1
    private var respuestaCorrecta: String = ""
    private var opciones: List<String> = emptyList()
    private var audioHelper: AudioPlayerHelper? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSignificadoBinding.bind(view)

        audioHelper = AudioPlayerHelper(requireContext())

        val activityLeccion = (requireActivity() as? LeccionActivity)
        val ejercicio = activityLeccion?.ejercicioActual

        val totonacoText = when {
            !ejercicio?.word.isNullOrBlank() -> ejercicio?.word ?: ""
            !ejercicio?.prompt.isNullOrBlank() -> ejercicio?.prompt ?: ""
            else -> ""
        }

        opciones = ejercicio?.choices?.filter { it.isNotBlank() } ?: emptyList()
        respuestaCorrecta = ejercicio?.answer?.trim() ?: ""

        binding.tvTotonaco.text = totonacoText

        // Buscar el audio de la palabra en las palabras de la lección
        val palabraAsociada = activityLeccion?.leccion?.words?.firstOrNull {
            it.totonaco.equals(totonacoText, ignoreCase = true)
        }
        val audioUrl = palabraAsociada?.audio_url

        binding.btnEscuchar.setOnClickListener {
            audioHelper?.playAudio(audioUrl)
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
    }

    /** Comprueba si la opción seleccionada coincide con la respuesta correcta. */
    fun tieneRespuesta(): Boolean = seleccion in opciones.indices

    fun comprobar(): Boolean {
        val textoSeleccionado = opciones.getOrNull(seleccion) ?: ""
        return if (respuestaCorrecta.isNotBlank()) {
            textoSeleccionado.trim().equals(respuestaCorrecta, ignoreCase = true)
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
