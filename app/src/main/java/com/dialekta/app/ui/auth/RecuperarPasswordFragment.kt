package com.dialekta.app.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentRecuperarPasswordBinding
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Presenta el formulario para recuperar la contraseña mediante correo electrónico. */
class RecuperarPasswordFragment : Fragment(R.layout.fragment_recuperar_password) {
    /** Vincula las vistas y configura las acciones de la pantalla. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecuperarPasswordBinding.bind(view)

        binding.btnAtras.setOnClickListener { findNavController().popBackStack() }
        binding.btnVolverLogin.setOnClickListener { findNavController().popBackStack() }

        binding.btnEnviar.setOnClickListener {
            val correo = binding.etCorreo.text.toString().trim()
            if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                binding.etCorreo.error = getString(R.string.tv_error)
                return@setOnClickListener
            }
            // TODO BACK: enviar correo de recuperación con Firebase / API.
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.tv_recuperar_titulo)
                .setMessage(R.string.mensaje_recuperar_enviado)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    findNavController().popBackStack()
                }
                .show()
        }
    }
}
