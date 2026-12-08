package com.dialekta.app.ui.main.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dialekta.app.databinding.ItemPalabraBinding
import com.dialekta.app.model.Palabra
import com.dialekta.app.utils.AudioPlayerHelper

/** Presenta las entradas de vocabulario. */
class PalabraAdapter(
    private val palabras: List<Palabra>,
    private val audioPlayerHelper: AudioPlayerHelper? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = ItemPalabraBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return object : RecyclerView.ViewHolder(binding.root) {}
    }

    override fun getItemCount() = palabras.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val binding = ItemPalabraBinding.bind(holder.itemView)
        val palabra = palabras[position]
        binding.tvTotonaco.text = palabra.totonaco
        binding.tvEspanol.text = palabra.espanol
        binding.tvClasificador.text = palabra.clasificador

        binding.btnEscuchar.setOnClickListener {
            val contexto = it.context
            val helper = audioPlayerHelper ?: AudioPlayerHelper(contexto)
            helper.playAudio(palabra.audio_url)
        }
    }
}
