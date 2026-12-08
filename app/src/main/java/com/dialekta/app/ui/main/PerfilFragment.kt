package com.dialekta.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.dialekta.app.R
import com.dialekta.app.data.local.SessionManager
import com.dialekta.app.databinding.FragmentPerfilBinding
import com.dialekta.app.ui.auth.AuthActivity
import com.dialekta.app.utils.DatosEjemplo
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Muestra los datos y estadísticas del perfil del usuario en sesión. */
class PerfilFragment : Fragment(R.layout.fragment_perfil) {
    /** Vincula las vistas y configura las acciones de la pantalla. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPerfilBinding.bind(view)

        // Cargar el usuario de la sesión actual
        val sessionManager = SessionManager(requireContext())
        val usuario = sessionManager.obtenerUsuario()

        binding.tvNombre.text = usuario.nombre
        binding.tvUsuario.text = getString(R.string.formato_usuario, usuario.usuario)
        binding.tvComunidad.text = usuario.comunidad
        binding.tvNivel.text = getString(R.string.formato_nivel, DatosEjemplo.nivel)
        binding.tvXp.text = getString(R.string.formato_xp, usuario.xp)
        binding.tvRacha.text = resources.getQuantityString(R.plurals.formato_racha, usuario.racha, usuario.racha)
        binding.btnBitacora.text = getString(R.string.btn_cerrar_sesion)

        when {
            DatosEjemplo.usarGlifo -> binding.imgPerfil.setImageResource(R.drawable.ic_glifo)
            DatosEjemplo.miniaturaPerfil != null -> binding.imgPerfil.setImageBitmap(DatosEjemplo.miniaturaPerfil)
            DatosEjemplo.fotoPerfil != null -> binding.imgPerfil.setImageURI(DatosEjemplo.fotoPerfil)
            else -> binding.imgPerfil.setImageResource(R.drawable.ic_perfil)
        }

        binding.btnBitacora.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.btn_cerrar_sesion)
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton(R.string.btn_cerrar_sesion) { _, _ ->
                    sessionManager.cerrarSesion()
                    val intent = Intent(requireContext(), AuthActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        binding.btnEliminarCuenta.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Eliminar cuenta")
                .setMessage("¿Estás seguro de que deseas eliminar tu cuenta? Perderás todo tu progreso y esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar") { _, _ ->
                    try {
                        com.dialekta.app.data.local.DialektaApp.store.eliminarCuenta(usuario.id)
                        sessionManager.cerrarSesion()
                        android.widget.Toast.makeText(requireContext(), "Cuenta eliminada", android.widget.Toast.LENGTH_SHORT).show()
                        val intent = Intent(requireContext(), AuthActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        requireActivity().finish()
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(requireContext(), e.message ?: "Error al eliminar", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        binding.btnEditar.setOnClickListener { findNavController().navigate(R.id.editar_perfil) }
    }
}
