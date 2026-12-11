package com.dialekta.app.ui.leccion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentInformacionBinding
import com.dialekta.app.databinding.ItemPalabraBinding
import com.dialekta.app.ui.main.adapter.PalabraAdapter
import com.dialekta.app.utils.AudioPlayerHelper

/** Muestra la teoría y vocabulario de la lección seleccionada. */
class InformacionFragment : Fragment(R.layout.fragment_informacion) {

    private var audioHelper: AudioPlayerHelper? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentInformacionBinding.bind(view)

        audioHelper = AudioPlayerHelper(requireContext())

        val activityLeccion = (requireActivity() as? LeccionActivity)
        val leccion = activityLeccion?.leccion

        val palabras = leccion?.words ?: emptyList()

        binding.tvUnidad.text = "UNIDAD ${leccion?.modulo_id ?: ""} · CUADERNO DIDÁCTICO"
        binding.tvLeccion.text = leccion?.titulo ?: getString(R.string.btn_leccion)
        binding.tvDescripcionIntro.text = leccion?.content.orEmpty()
        binding.tvContadorPalabras.text = getString(R.string.formato_palabras_count, palabras.size)

        // Sección "Escucha y Repite"
        binding.listaEscuchaRepite.removeAllViews()
        palabras.take(3).forEach { palabra ->
            val itemBinding = ItemPalabraBinding.inflate(LayoutInflater.from(requireContext()), binding.listaEscuchaRepite, false)
            itemBinding.tvTotonaco.text = palabra.totonaco
            itemBinding.tvEspanol.text = getString(R.string.formato_comillas, palabra.espanol)
            itemBinding.tvClasificador.text = palabra.clasificador ?: getString(R.string.etiqueta_puntuacion)
            itemBinding.btnEscuchar.setOnClickListener {
                audioHelper?.playAudio(palabra.audio_url)
            }
            binding.listaEscuchaRepite.addView(itemBinding.root)
        }

        // RecyclerView con el vocabulario completo
        binding.rvPalabras.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPalabras.adapter = PalabraAdapter(palabras, audioHelper)
    }

    override fun onStop() {
        audioHelper?.stop()
        super.onStop()
    }

    override fun onDestroyView() {
        audioHelper?.release()
        audioHelper = null
        super.onDestroyView()
    }
}
