package com.dialekta.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dialekta.app.R
import com.dialekta.app.data.local.SessionManager
import com.dialekta.app.data.repository.AuthRepository
import com.dialekta.app.data.repository.AuthRepositoryImpl
import com.dialekta.app.databinding.FragmentLoginBinding
import com.dialekta.app.model.Usuario
import com.dialekta.app.ui.admin.AdminActivity
import com.dialekta.app.ui.main.MainActivity
import com.dialekta.app.utils.DatosEjemplo
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Presenta el acceso con correo y el acceso como invitado conectado al backend MySQL. */
class LoginFragment(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : Fragment(R.layout.fragment_login) {

    /** Vincula las vistas y configura las acciones de la pantalla. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentLoginBinding.bind(view)
        binding.btnAtras.setOnClickListener { findNavController().popBackStack() }
        binding.btnRegistro.setOnClickListener { findNavController().navigate(R.id.registro) }
        binding.btnGoogle.setOnClickListener { mostrarAviso() }
        binding.btnRecuperar.setOnClickListener { findNavController().navigate(R.id.recuperar_password) }
        binding.btnLogin.setOnClickListener { realizarLogin(binding) }
        binding.btnInvitado.setOnClickListener { abrirRutaInvitado() }
    }

    private fun realizarLogin(binding: FragmentLoginBinding) {
        val correo = binding.etCorreo.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (correo.isEmpty() || password.isEmpty()) {
            binding.tvError.text = getString(R.string.tv_error)
            binding.tvError.visibility = View.VISIBLE
            return
        }

        binding.tvError.visibility = View.GONE
        binding.btnLogin.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val result = authRepository.login(correo, password)
            if (requireActivity().isFinishing) return@launch
            val auth = result.getOrNull()
            val cuenta = auth?.user
            if (cuenta != null) {
                val esAdmin = cuenta.role == "admin"
                val usuario = cuenta.perfil(xp = 120, racha = 3)
                SessionManager(requireContext()).guardarUsuario(usuario)
                DatosEjemplo.usuario = usuario
                abrirRuta(esAdmin)
            } else {
                binding.btnLogin.isEnabled = true
                binding.tvError.text = result.exceptionOrNull()?.localizedMessage ?: getString(R.string.tv_error)
                binding.tvError.visibility = View.VISIBLE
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

    /** Muestra el punto de conexión pendiente para los accesos auxiliares. */
    private fun mostrarAviso() {
        MaterialAlertDialogBuilder(requireContext()).setMessage(R.string.acceso_demo)
            .setPositiveButton(android.R.string.ok, null).show()
    }

    /** Abre la ruta de aprendizaje de la demostración. */
    private fun abrirRuta(esAdmin: Boolean = false) {
        val destino = if (esAdmin) AdminActivity::class.java else MainActivity::class.java
        startActivity(Intent(requireContext(), destino))
        requireActivity().finish()
    }
}
