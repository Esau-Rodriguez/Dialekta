package com.dialekta.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dialekta.app.databinding.ActivityMainBinding
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.dialekta.app.R

/** Aloja las pantallas de la ruta y el perfil. */
class MainActivity : AppCompatActivity() {
    /** Infla el contenedor y prepara la navegación de esta pantalla. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val host = supportFragmentManager.findFragmentById(R.id.nav_main) as NavHostFragment
        val nav = host.navController
        binding.navInferior.setupWithNavController(nav)
        nav.addOnDestinationChangedListener { _, destino, _ ->
            binding.navInferior.isVisible = destino.id != R.id.editar_perfil
        }
    }

}
