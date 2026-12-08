package com.dialekta.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dialekta.app.R
import com.dialekta.app.data.local.AppDatabase
import com.dialekta.app.data.repository.ModuloRepositoryImpl
import com.dialekta.app.databinding.FragmentPrincipalBinding
import com.dialekta.app.ui.leccion.LeccionActivity
import com.dialekta.app.ui.main.adapter.ModuloAdapter
import kotlinx.coroutines.launch

/**
 * Pantalla Principal de la Ruta de Aprendizaje.
 * Conectada a la base de datos local (Room) a través del ViewModel y el Repositorio.
 */
class PrincipalFragment : Fragment(R.layout.fragment_principal) {

    // Se conecta la base de datos local Room (AppDatabase) al ViewModel
    private val viewModel: PrincipalViewModel by viewModels {
        val repository = ModuloRepositoryImpl()
        PrincipalViewModel.Factory(repository)
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarModulos()
        view?.let { v ->
            val b = FragmentPrincipalBinding.bind(v)
            val u = com.dialekta.app.data.local.SessionManager(requireContext()).obtenerUsuario()
            b.tvXp.text = getString(R.string.formato_xp, u.xp)
            b.rvModulos.adapter?.notifyDataSetChanged()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPrincipalBinding.bind(view)

        // Cargar datos del usuario desde la sesión actual
        val sessionManager = com.dialekta.app.data.local.SessionManager(requireContext())
        val usuario = sessionManager.obtenerUsuario()
        binding.tvXp.text = getString(R.string.formato_xp, usuario.xp)
        binding.tvRacha.text = resources.getQuantityString(R.plurals.formato_racha, usuario.racha, usuario.racha)
        binding.rvModulos.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    val vidas = sessionManager.vidas()
                    val segundos = sessionManager.segundosRecarga()
                    binding.tvVidas.text = "♡ $vidas"
                    binding.tvEnergia.text = if (vidas == 5) "♥ 5 MAX" else "%02d:%02d".format(segundos / 60, segundos % 60)
                    kotlinx.coroutines.delay(1000L)
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.cargando.collect { cargando ->
                    if (!cargando && viewModel.modulos.value.isEmpty()) {
                        android.widget.Toast.makeText(requireContext(), "Todavía no hay módulos publicados en este dispositivo.", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        // Escuchar los datos cargados desde la base de datos / servidor
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.modulos.collect { modulos ->
                    binding.rvModulos.adapter = ModuloAdapter(
                        modulos = modulos,
                        abrirModulo = { modulo ->
                            val bundle = Bundle().apply { putInt("modulo_id", modulo.id) }
                            findNavController().navigate(R.id.informacion_modulo, bundle)
                        },
                        abrirLeccion = { leccion ->
                            val intent = Intent(requireContext(), LeccionActivity::class.java).apply {
                                putExtra(LeccionActivity.EXTRA_MODULO_ID, leccion.modulo_id)
                                putExtra(LeccionActivity.EXTRA_LECCION_ID, leccion.id)
                                putExtra(LeccionActivity.EXTRA_LECCION, leccion)
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}
