package com.dialekta.app.ui.main.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dialekta.app.R
import com.dialekta.app.databinding.ItemModuloBinding
import com.dialekta.app.databinding.VistaPasoLeccionBinding
import com.dialekta.app.model.Leccion
import com.dialekta.app.model.Modulo

/** Presenta las Unidades (Módulos) con sus nodos de lecciones ordenados. */
class ModuloAdapter(
    private val modulos: List<Modulo>,
    private val abrirModulo: (Modulo) -> Unit,
    private val abrirLeccion: (Leccion) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = ItemModuloBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return object : RecyclerView.ViewHolder(binding.root) {}
    }

    override fun getItemCount() = modulos.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val binding = ItemModuloBinding.bind(holder.itemView)
        val modulo = modulos[position]

        // Encabezado de la Unidad (Duolingo Style) - el módulo es la unidad
        binding.tvCategoria.text = modulo.categoria
        binding.tvTitulo.text = modulo.titulo
        binding.tvDescripcion.text = modulo.descripcion

        val infoEstado = "Recompensa: ${modulo.reward} XP | Aprobación: ${modulo.passScore}%"
        binding.tvEstado.text = infoEstado

        holder.itemView.setOnClickListener { abrirModulo(modulo) }

        // Renderizado de los temas/nodos de la unidad (lecciones del módulo desde la BD)
        binding.listaLecciones.removeAllViews()
        val lecciones = modulo.lecciones.sortedBy { it.orden }

        lecciones.forEach { leccion ->
            binding.listaLecciones.addView(crearPaso(binding.root.context, leccion, binding.listaLecciones))
        }
    }

    private fun crearPaso(contexto: Context, leccion: Leccion, parent: ViewGroup): View {
        val paso = VistaPasoLeccionBinding.inflate(LayoutInflater.from(contexto), parent, false)
        val disponible = leccion.status.equals("published", ignoreCase = true)
        val completada = com.dialekta.app.data.local.SessionManager(contexto).resultado(leccion.modulo_id, leccion.id) >= leccion.passScore
        val desplazamiento = contexto.resources.getDimension(R.dimen.ruta_desplazamiento)

        paso.btnLeccion.translationX = when (leccion.orden % 3) {
            1 -> 0f
            2 -> -desplazamiento
            else -> desplazamiento
        }
        paso.tvLeccion.translationX = paso.btnLeccion.translationX

        val textoMinutos = if (leccion.minutes > 0) " (${leccion.minutes} min)" else ""
        paso.tvLeccion.text = "${leccion.titulo}$textoMinutos"
        paso.btnLeccion.contentDescription = paso.tvLeccion.text
        paso.btnLeccion.isEnabled = disponible

        paso.btnLeccion.setIconResource(when {
            !disponible -> R.drawable.ic_candado
            completada -> R.drawable.ic_estrella
            else -> R.drawable.ic_mensaje
        })

        val color = if (disponible) R.color.rojo_boton else R.color.gris_fondo
        paso.btnLeccion.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(contexto, color))

        val icono = if (disponible) R.color.blanco else R.color.gris
        paso.btnLeccion.iconTint = ColorStateList.valueOf(ContextCompat.getColor(contexto, icono))

        paso.btnLeccion.setOnClickListener { abrirLeccion(leccion) }
        return paso.root
    }
}
