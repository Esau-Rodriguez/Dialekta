package com.dialekta.app.ui.leccion

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentOracionBinding
import com.google.android.material.chip.Chip

/** Ejercicio de ordenar palabras en una oración ("order"). */
class OracionFragment : Fragment(R.layout.fragment_oracion) {

    private val elegidas = mutableListOf<Int>()
    private var respuestaCorrecta: String = ""
    private var palabras: List<String> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentOracionBinding.bind(view)

        val activityLeccion = (requireActivity() as? LeccionActivity)
        val ejercicio = activityLeccion?.ejercicioActual

        palabras = ejercicio?.choices?.filter { it.isNotBlank() } ?: emptyList()
        respuestaCorrecta = ejercicio?.answer?.trim() ?: ""
        binding.tvFrase.text = ejercicio?.word?.takeIf { it.isNotBlank() } ?: ejercicio?.prompt.orEmpty()
        binding.tvOracion.text = ejercicio?.prompt?.takeIf { it.isNotBlank() } ?: "Ordena las palabras"
        binding.tvBanco.text = if (respuestaCorrecta.contains(' ')) "Banco de palabras" else "Banco de letras"
        binding.tvPista.text = "Selecciona las fichas en el orden correcto."

        if (savedInstanceState != null) {
            elegidas.clear()
            elegidas.addAll(savedInstanceState.getIntegerArrayList("elegidas").orEmpty())
        }

        binding.btnReiniciar.setOnClickListener {
            elegidas.clear()
            mostrarPalabras(binding)
        }
        mostrarPalabras(binding)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntegerArrayList("elegidas", ArrayList(elegidas))
    }

    fun tieneRespuesta(): Boolean = palabras.isNotEmpty() && elegidas.size == palabras.size

    fun comprobar(): Boolean {
        val fraseFormada = elegidas.mapNotNull { palabras.getOrNull(it) }.joinToString(if (respuestaCorrecta.contains(' ')) " " else "")
        return if (respuestaCorrecta.isNotBlank()) {
            fraseFormada.trim().equals(respuestaCorrecta, ignoreCase = true)
        } else {
            false
        }
    }

    private fun mostrarPalabras(binding: FragmentOracionBinding) {
        binding.cgRespuesta.removeAllViews()
        binding.cgBanco.removeAllViews()

        elegidas.forEach { indice ->
            if (indice in palabras.indices) {
                binding.cgRespuesta.addView(crearFicha(palabras[indice]) {
                    elegidas.remove(indice)
                    mostrarPalabras(binding)
                })
            }
        }

        palabras.indices.filterNot { it in elegidas }.forEach { indice ->
            binding.cgBanco.addView(crearFicha(palabras[indice]) {
                elegidas.add(indice)
                mostrarPalabras(binding)
            })
        }
    }

    private fun crearFicha(palabra: String, accion: () -> Unit) = Chip(requireContext()).apply {
        text = palabra
        setEnsureMinTouchTargetSize(true)
        isCheckable = false
        setOnClickListener { accion() }
    }
}
