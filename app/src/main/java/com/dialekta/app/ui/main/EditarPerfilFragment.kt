package com.dialekta.app.ui.main

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentEditarPerfilBinding
import androidx.navigation.fragment.findNavController
import com.dialekta.app.utils.DatosEjemplo
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.dialekta.app.data.local.DialektaApp
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Presenta el formulario y las opciones de avatar. */
class EditarPerfilFragment : Fragment(R.layout.fragment_editar_perfil) {

    private var fotoGaleria: Uri? = DatosEjemplo.fotoPerfil
    private var fotoCamara: Bitmap? = DatosEjemplo.miniaturaPerfil
    private var glifo = DatosEjemplo.usarGlifo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            fotoGaleria = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                savedInstanceState.getParcelable("KEY_FOTO_GALERIA", Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                savedInstanceState.getParcelable("KEY_FOTO_GALERIA")
            }
            fotoCamara = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                savedInstanceState.getParcelable("KEY_FOTO_CAMARA", Bitmap::class.java)
            } else {
                @Suppress("DEPRECATION")
                savedInstanceState.getParcelable("KEY_FOTO_CAMARA")
            }
            glifo = savedInstanceState.getBoolean("KEY_GLIFO", false)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable("KEY_FOTO_GALERIA", fotoGaleria)
        outState.putParcelable("KEY_FOTO_CAMARA", fotoCamara)
        outState.putBoolean("KEY_GLIFO", glifo)
    }

    /** Vincula las vistas y configura las acciones de la pantalla. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentEditarPerfilBinding.bind(view)
        val sessionManager = com.dialekta.app.data.local.SessionManager(requireContext())
        val usuario = sessionManager.obtenerUsuario()
        if (savedInstanceState == null) {
            binding.etNombre.setText(usuario.nombre)
            binding.etUsuario.setText(usuario.usuario)
            binding.etCorreo.setText(usuario.correo)
        }
        binding.tvVerificado.text = "Miembro verificado · ${usuario.comunidad}"
        actualizarFoto(binding)
        binding.btnFoto.setOnClickListener { elegirFoto(binding) }
        binding.btnAtras.setOnClickListener { findNavController().popBackStack() }
        binding.btnDescartar.setOnClickListener { findNavController().popBackStack() }
        binding.btnCamara.setOnClickListener { abrirCamara() }
        binding.btnGaleria.setOnClickListener { galeria.launch("image/*") }
        binding.btnGlifos.setOnClickListener {
            glifo = true
            actualizarFoto(binding)
        }
        binding.btnGuardar.setOnClickListener { guardarPerfil(binding) }
        binding.btnGuardarTop.setOnClickListener { guardarPerfil(binding) }
    }

    // Muestra el archivo seleccionado en el selector del dispositivo.
    private val galeria = registerForActivityResult(ActivityResultContracts.GetContent()) { foto ->
        if (foto != null) {
            fotoGaleria = foto
            fotoCamara = null
            glifo = false
            view?.let { actualizarFoto(FragmentEditarPerfilBinding.bind(it)) }
        }
    }

    // Muestra la miniatura devuelta por la cámara.
    private val camara = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
        if (foto != null) {
            fotoCamara = foto
            fotoGaleria = null
            glifo = false
            view?.let { actualizarFoto(FragmentEditarPerfilBinding.bind(it)) }
        }
    }

    /** Guarda la edición en memoria durante la demostración. */
    private fun guardarPerfil(binding: FragmentEditarPerfilBinding) {
        val nombre = binding.etNombre.text.toString().trim()
        val usuarioStr = binding.etUsuario.text.toString().trim()
        val correo = binding.etCorreo.text.toString().trim()

        if (nombre.isEmpty()) {
            binding.etNombre.error = "El nombre no puede estar vacío"
            return
        }
        if (usuarioStr.isEmpty()) {
            binding.etUsuario.error = "El usuario no puede estar vacío"
            return
        }
        if (correo.isEmpty()) {
            binding.etCorreo.error = "El correo no puede estar vacío"
            return
        }

        val clave = binding.etPassword.text.toString()
        if (clave.isNotEmpty() && clave != binding.etConfirmarPassword.text.toString()) {
            binding.etConfirmarPassword.error = getString(R.string.error_confirmacion)
            return
        }

        val sessionManager = com.dialekta.app.data.local.SessionManager(requireContext())
        val usuarioActual = sessionManager.obtenerUsuario()
        val usuarioActualizado = usuarioActual.copy(
            nombre = nombre,
            usuario = usuarioStr,
            correo = correo
        )
        binding.btnGuardar.isEnabled = false
        binding.btnGuardarTop.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            if (usuarioActual.rol == "estudiante") {
                val result = withContext(Dispatchers.IO) {
                    runCatching { DialektaApp.store.editarPerfil(usuarioActual.id,nombre,correo,clave) }
                }
                if (result.isFailure) {
                    binding.btnGuardar.isEnabled = true
                    binding.btnGuardarTop.isEnabled = true
                    Toast.makeText(requireContext(), result.exceptionOrNull()?.message, Toast.LENGTH_LONG).show()
                    return@launch
                }
            }
            sessionManager.guardarUsuario(usuarioActualizado)
            DatosEjemplo.usuario = usuarioActualizado
            DatosEjemplo.fotoPerfil = fotoGaleria
            DatosEjemplo.miniaturaPerfil = fotoCamara
            DatosEjemplo.usarGlifo = glifo
            Toast.makeText(requireContext(), "Perfil guardado con éxito", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    /** Abre la cámara del sistema y explica si no está disponible. */
    private fun abrirCamara() {
        try {
            camara.launch(null)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.camara_no_disponible, Toast.LENGTH_SHORT).show()
        }
    }

    /** Abre el selector de cámara, galería, glifo o quitar foto. */
    private fun elegirFoto(binding: FragmentEditarPerfilBinding) {
        val opciones = arrayOf("Cámara", "Galería", "Glifo", "Quitar foto")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.btn_foto)
            .setItems(opciones) { _, opcion ->
                when (opcion) {
                    0 -> abrirCamara()
                    1 -> galeria.launch("image/*")
                    2 -> {
                        glifo = true
                        actualizarFoto(binding)
                    }
                    3 -> {
                        fotoGaleria = null
                        fotoCamara = null
                        glifo = false
                        actualizarFoto(binding)
                    }
                }
            }
            .show()
    }

    /** Actualiza la vista previa con la fuente elegida. */
    private fun actualizarFoto(binding: FragmentEditarPerfilBinding) {
        when {
            glifo -> binding.imgPerfil.setImageResource(R.drawable.ic_glifo)
            fotoCamara != null -> binding.imgPerfil.setImageBitmap(fotoCamara)
            fotoGaleria != null -> binding.imgPerfil.setImageURI(fotoGaleria)
            else -> binding.imgPerfil.setImageResource(R.drawable.ic_perfil)
        }
    }
}
