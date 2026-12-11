package com.dialekta.app.ui.leccion

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.dialekta.app.R
import com.dialekta.app.databinding.FragmentResultadoBinding

/** Resume los aciertos y muestra la recompensa de XP. */
class ResultadoFragment : Fragment(R.layout.fragment_resultado) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentResultadoBinding.bind(view)

        val activityLeccion = (requireActivity() as? LeccionActivity)
        val leccion = activityLeccion?.leccion

        val aciertos = activityLeccion?.aciertos ?: 0
        val totalEjercicios = leccion?.exercises?.size ?: 0

        val porcentaje = if (totalEjercicios > 0) {
            (aciertos * 100) / totalEjercicios
        } else {
            0
        }

        val passScore = leccion?.passScore ?: 70

        val xpGanado = activityLeccion?.xpGanado ?: 0

        binding.tvAciertos.text = getString(R.string.formato_aciertos, aciertos, totalEjercicios)
        binding.tvXpGanado.text = getString(R.string.formato_xp_ganado, xpGanado)
        binding.tvPrecision.text = getString(R.string.formato_porcentaje, porcentaje)

        val resumen = when {
            porcentaje >= 100 -> getString(R.string.titulo_feedback_excelente)
            porcentaje >= passScore -> getString(R.string.titulo_feedback_bueno)
            else -> getString(R.string.titulo_feedback_regular)
        }
        binding.tvRetroalimentacionDetalle.text = "$resumen\nCorrectas al primer intento: $aciertos/$totalEjercicios\nErrores totales: ${activityLeccion?.errores ?: 0}\nCalificación: $porcentaje/100\n${activityLeccion?.detalleActividades().orEmpty()}"
    }
}
