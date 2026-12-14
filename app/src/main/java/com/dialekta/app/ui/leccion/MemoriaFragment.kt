package com.dialekta.app.ui.leccion

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentMemoriaBinding
import com.dialekta.app.ui.main.adapter.CartaMemoriaAdapter

/** Ejercicio de emparejamiento de cartas de memoria ("memory"). */
class MemoriaFragment : Fragment(R.layout.fragment_memoria) {

    private val elegidas = linkedSetOf<Int>()
    private val parejas = mutableSetOf<Int>()
    private val incorrectas = mutableSetOf<Int>()
    private var totalParesEsperados = 0
    private var mapaPares = mutableMapOf<Int, Int>() // IndiceCarta -> IDPareja
    private var cartas: List<String> = emptyList()
    private var procesandoBloqueo = false
    private var ordenCartas = arrayListOf<Int>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMemoriaBinding.bind(view)

        val activityLeccion = (requireActivity() as? LeccionActivity)
        val leccion = activityLeccion?.leccion
        val ejercicio = activityLeccion?.ejercicioActual

        elegidas.clear()
        incorrectas.clear()
        parejas.clear()
        procesandoBloqueo = false
        if (savedInstanceState != null) {
            parejas.addAll(savedInstanceState.getIntegerArrayList("parejas").orEmpty())
        }

        // Obtener los pares de memoria desde el ejercicio o la lista de ejercicios de la lección
        val paresMemoria = mutableListOf<Pair<String, String>>()
        if (ejercicio != null && ejercicio.choices.size >= 4 && ejercicio.choices.size % 2 == 0) {
            for (i in 0 until ejercicio.choices.size step 2) {
                paresMemoria.add(Pair(ejercicio.choices[i], ejercicio.choices[i + 1]))
            }
        } else {
            val ejerciciosMemoria = leccion?.exercises?.filter { it.tipo.equals("memory", ignoreCase = true) }
            if (!ejerciciosMemoria.isNullOrEmpty()) {
                ejerciciosMemoria.forEach { ex ->
                    if (ex.word.isNotBlank() && ex.answer.isNotBlank()) {
                        paresMemoria.add(Pair(ex.word, ex.answer))
                    }
                }
            }
        }

        // Si no hay suficientes ejercicios de memoria, usar las palabras de la lección como fallback
        if (paresMemoria.isEmpty() && leccion != null && leccion.words.isNotEmpty()) {
            leccion.words.take(4).forEach { w ->
                if (w.totonaco.isNotBlank() && w.espanol.isNotBlank()) {
                    paresMemoria.add(Pair(w.totonaco, w.espanol))
                }
            }
        }

        // Crear lista de fichas con su identificador de pareja
        val fichas = mutableListOf<Pair<String, Int>>()
        paresMemoria.take(4).forEachIndexed { parejaId, pair ->
            fichas.add(Pair(pair.first, parejaId))
            fichas.add(Pair(pair.second, parejaId))
        }

        // Mezclar aleatoriamente las cartas para que cada memorama sea dinámico y distinto
        val ordenGuardado = savedInstanceState?.getIntegerArrayList("ordenCartas")
        val orden = if (ordenGuardado != null && ordenGuardado.size == fichas.size && ordenGuardado.toSet() == fichas.indices.toSet()) ordenGuardado else ArrayList(fichas.indices.shuffled())
        ordenCartas = ArrayList(orden)
        val fichasMezcladas = orden.map { fichas[it] }

        val listaCartas = mutableListOf<String>()
        mapaPares.clear()

        fichasMezcladas.forEachIndexed { index, ficha ->
            listaCartas.add(ficha.first)
            mapaPares[index] = ficha.second
        }

        cartas = listaCartas
        totalParesEsperados = paresMemoria.take(4).size

        binding.tvPares.text = getString(R.string.pares_completados, parejas.size / 2, totalParesEsperados)
        binding.rvCartas.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvCartas.adapter = CartaMemoriaAdapter(cartas, elegidas, parejas, incorrectas) { indice ->
            elegirCarta(binding, indice)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntegerArrayList("ordenCartas", ordenCartas)
        outState.putIntegerArrayList("parejas", ArrayList(parejas))
    }

    /** Comprueba si el usuario completó todos los pares de memoria requeridos. */
    fun comprobar(): Boolean {
        val paresCompletados = parejas.size / 2
        return (totalParesEsperados > 0 && paresCompletados >= totalParesEsperados)
    }

    private fun elegirCarta(binding: FragmentMemoriaBinding, indice: Int) {
        val adapter = binding.rvCartas.adapter ?: return
        if (procesandoBloqueo || indice in elegidas || indice in parejas) return

        if (incorrectas.isNotEmpty()) {
            val anterIncorrectas = incorrectas.toList()
            incorrectas.clear()
            anterIncorrectas.forEach { adapter.notifyItemChanged(it) }
        }

        elegidas.add(indice)
        adapter.notifyItemChanged(indice)

        if (elegidas.size < 2) return

        val listaElegidas = elegidas.toList()
        val primera = listaElegidas[0]
        val segunda = listaElegidas[1]

        val esPareja = (primera != segunda) && (mapaPares[primera] == mapaPares[segunda])

        if (esPareja) {
            parejas.addAll(elegidas)
            elegidas.clear()
            binding.tvPares.text = getString(R.string.pares_completados, parejas.size / 2, totalParesEsperados)
            adapter.notifyItemChanged(primera)
            adapter.notifyItemChanged(segunda)
        } else {
            // Marcamos temporalmente las cartas elegidas como incorrectas
            (activity as? LeccionActivity)?.registrarErrorMemoria()
            procesandoBloqueo = true
            incorrectas.addAll(elegidas)
            adapter.notifyItemChanged(primera)
            adapter.notifyItemChanged(segunda)

            // Tras un breve retardo, volteamos las cartas incorrectas hacia abajo
            binding.rvCartas.postDelayed({
                if (view === binding.root) {
                    incorrectas.clear()
                    elegidas.clear()
                    procesandoBloqueo = false
                    adapter.notifyItemChanged(primera)
                    adapter.notifyItemChanged(segunda)
                }
            }, 850L)
        }
    }
}

// Animaciones de volteo de cartas
