package com.dialekta.app.ui.main.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dialekta.app.R
import com.dialekta.app.databinding.ItemCartaMemoriaBinding
import com.google.android.material.button.MaterialButton

/** Presenta las cartas y anima el volteo. */
class CartaMemoriaAdapter(
    private val cartas: List<String>,
    private val elegidas: Set<Int>,
    private val parejas: Set<Int>,
    private val incorrectas: Set<Int> = emptySet(),
    private val voltear: (Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private class CartaHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        var indice = -1
        var visible = false
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = ItemCartaMemoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartaHolder(binding.root)
    }

    override fun getItemCount() = cartas.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val binding = ItemCartaMemoriaBinding.bind(holder.itemView)
        val boton = binding.btnCarta
        boton.animate().cancel()
        boton.rotationY = 0f
        val carta = holder as CartaHolder
        val visible = position in elegidas || position in parejas || position in incorrectas
        val animar = carta.indice == position && carta.visible != visible
        carta.indice = position
        carta.visible = visible
        dibujar(boton, position)
        if (animar) {
            boton.rotationY = -90f
            boton.animate().rotationY(0f).setDuration(180L).start()
        }
        boton.setOnClickListener {
            val indice = holder.bindingAdapterPosition
            if (indice != RecyclerView.NO_POSITION && indice !in elegidas && indice !in parejas) {
                voltear(indice)
            }
        }
    }

    /** Dibuja el reverso, el texto visible o el estado de pareja e incorrecta. */
    private fun dibujar(boton: MaterialButton, indice: Int) {
        val contexto = boton.context
        val emparejada = indice in parejas
        val esIncorrecta = indice in incorrectas
        val visible = emparejada || esIncorrecta || indice in elegidas

        boton.text = if (visible) cartas[indice] else contexto.getString(R.string.btn_carta)
        boton.contentDescription = when {
            emparejada -> contexto.getString(R.string.desc_carta_emparejada, cartas[indice])
            visible -> contexto.getString(R.string.desc_carta_visible, indice + 1, cartas[indice])
            else -> contexto.getString(R.string.desc_carta_oculta, indice + 1)
        }

        val color = when {
            emparejada -> R.color.verde_claro
            esIncorrecta -> R.color.dorado
            visible -> R.color.superficie
            else -> R.color.superficie
        }

        boton.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(contexto, color))
        boton.setTextColor(ContextCompat.getColor(contexto, R.color.tinta))
        boton.isEnabled = !emparejada
    }
}
