package com.dialekta.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dialekta.app.R
import com.dialekta.app.data.local.SessionManager
import com.dialekta.app.data.repository.AuthRepository
import com.dialekta.app.data.repository.AuthRepositoryImpl
import com.dialekta.app.databinding.FragmentRegistroBinding
import com.dialekta.app.model.Usuario
import com.dialekta.app.ui.main.MainActivity
import com.dialekta.app.utils.DatosEjemplo
import kotlinx.coroutines.launch

/** Presenta el formulario de registro conectado al backend MySQL. */
class RegistroFragment(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : Fragment(R.layout.fragment_registro) {

    /** Vincula las vistas y configura las acciones de la pantalla. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRegistroBinding.bind(view)
        binding.btnAtras.setOnClickListener { findNavController().popBackStack() }
        binding.btnLogin.setOnClickListener { findNavController().navigate(R.id.login) }
        binding.btnInvitado.setOnClickListener { abrirRutaInvitado() }
        binding.btnGoogle.setOnClickListener {
            Toast.makeText(requireContext(), R.string.acceso_demo, Toast.LENGTH_SHORT).show()
        }
        binding.btnCrear.setOnClickListener { realizarRegistro(binding) }
    }

    private fun realizarRegistro(binding: FragmentRegistroBinding) {
        val nombre = binding.etNombre.text.toString().trim()
        val correo = binding.etCorreo.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnCrear.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val result = authRepository.register(nombre, correo, password)
            binding.btnCrear.isEnabled = true
            val cuenta = result.getOrNull()?.user
            if (cuenta?.role == "estudiante") {
                val sessionManager = SessionManager(requireContext())
                val usuarioNuevo = cuenta.perfil(xp = 0, racha = 1)
                sessionManager.guardarUsuario(usuarioNuevo)
                DatosEjemplo.usuario = usuarioNuevo
                abrirRuta()
            } else {
                Toast.makeText(requireContext(), result.exceptionOrNull()?.localizedMessage ?: "Error al registrar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun abrirRutaInvitado() {
        val sessionManager = SessionManager(requireContext())
        val usuarioInvitado = Usuario(
            id = 0,
            nombre = "Usuario Invitado",
            usuario = "invitado",
            correo = "invitado@dialekta.app",
            comunidad = "Comunidad Dialekta",
            xp = 0,
            racha = 1,
            rol = "invitado"
        )
        sessionManager.guardarUsuario(usuarioInvitado)
        DatosEjemplo.usuario = usuarioInvitado
        abrirRuta()
    }

    /** Abre la ruta de aprendizaje de la demostración. */
    private fun abrirRuta() {
        startActivity(Intent(requireContext(), MainActivity::class.java))
        requireActivity().finish()
    }
}
