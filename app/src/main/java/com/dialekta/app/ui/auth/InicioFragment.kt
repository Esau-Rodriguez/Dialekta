package com.dialekta.app.ui.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentInicioBinding
import androidx.navigation.fragment.findNavController

/** Muestra la bienvenida y las dos formas de acceso. */
class InicioFragment : Fragment(R.layout.fragment_inicio) {
    /** Vincula las vistas y configura las acciones de la pantalla. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentInicioBinding.bind(view)
        binding.btnLogin.setOnClickListener { findNavController().navigate(R.id.login) }
        binding.btnRegistro.setOnClickListener { findNavController().navigate(R.id.registro) }
    }

}
