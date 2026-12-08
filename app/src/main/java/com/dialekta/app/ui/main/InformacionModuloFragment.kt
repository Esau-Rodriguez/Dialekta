package com.dialekta.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.dialekta.app.R
import com.dialekta.app.data.local.AppDatabase
import com.dialekta.app.data.local.ModuloDao
import com.dialekta.app.data.repository.ModuloRepositoryImpl
import com.dialekta.app.databinding.FragmentInformacionModuloBinding
import com.dialekta.app.databinding.VistaPasoLeccionBinding
import com.dialekta.app.ui.leccion.LeccionActivity
import kotlinx.coroutines.launch

/** Presenta la información detallada de una Unidad (Módulo) y sus temas (nodos/lecciones). */
class InformacionModuloFragment : Fragment(R.layout.fragment_informacion_modulo) {

    // Se conecta la base de datos local Room al ViewModel
    private val viewModel: InformacionModuloViewModel by viewModels {
        val moduloId = arguments?.getInt("modulo_id", 1) ?: 1
        InformacionModuloViewModel.Factory(moduloId, ModuloRepositoryImpl())
    }

    /** Vincula las vistas y configura los datos del módulo y sus temas/nodos. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentInformacionModuloBinding.bind(view)

        binding.btnAtras.setOnClickListener { findNavController().popBackStack() }

        // Escuchar el módulo cargado desde la base de datos
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.modulo.collect { modulo ->
                    val m = modulo ?: return@collect
                    binding.tvCategoria.text = m.categoria
                    binding.tvTitulo.text = m.titulo
                    binding.tvDescripcion.text = m.descripcion
                    binding.tvEstado.text = "${m.categoria} · Nivel ${m.level} · Recompensa: ${m.reward} XP (${m.lecciones.size} lecciones)"

                    binding.listaLeccionesModulo.removeAllViews()
                    // Los nodos de la unidad son los temas (lecciones) del módulo, ordenados
                    m.lecciones.filter { it.status.equals("published", true) }.sortedBy { it.orden }.forEach { leccion ->
                        val paso = VistaPasoLeccionBinding.inflate(
                            LayoutInflater.from(requireContext()),
                            binding.listaLeccionesModulo,
                            false
                        )
                        paso.tvLeccion.text = getString(R.string.leccion_disponible, leccion.orden, leccion.titulo)
                        paso.btnLeccion.setOnClickListener {
                            val intent = Intent(requireContext(), LeccionActivity::class.java).apply {
                                putExtra(LeccionActivity.EXTRA_LECCION_ID, leccion.id)
                                putExtra(LeccionActivity.EXTRA_MODULO_ID, m.id)
                                putExtra(LeccionActivity.EXTRA_LECCION, leccion)
                            }
                            startActivity(intent)
                        }
                        binding.listaLeccionesModulo.addView(paso.root)
                    }
                }
            }
        }
    }
}
