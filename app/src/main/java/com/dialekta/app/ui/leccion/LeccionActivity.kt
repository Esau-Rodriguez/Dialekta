package com.dialekta.app.ui.leccion

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.dialekta.app.R
import com.dialekta.app.data.local.AppDatabase
import com.dialekta.app.data.repository.ModuloRepository
import com.dialekta.app.data.repository.ModuloRepositoryImpl
import com.dialekta.app.databinding.ActivityLeccionBinding
import com.dialekta.app.databinding.VistaRetroalimentacionBinding
import com.dialekta.app.model.Ejercicio
import com.dialekta.app.model.Leccion
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

/** Controla el flujo secuencial, la barra de progreso y las acciones de la lección. */
class LeccionActivity : AppCompatActivity() {

    private lateinit var host: NavHostFragment
    private lateinit var binding: ActivityLeccionBinding
    private var hoja: BottomSheetDialog? = null

    lateinit var leccion: Leccion
        private set

    private var pasoIndex = 0
    private lateinit var session: com.dialekta.app.data.local.SessionManager
    private var vidaConsumida = false
    private var finalGuardado = false
    private var errorEnPaso = false
    var errores = 0
        private set
    var xpGanado = 0
        private set
    private val fallosPorActividad = IntArray(4)
    fun detalleActividades(): String = listOf("Significado", "Pares", "Orden", "Audio / lectura")
        .mapIndexed { i, nombre -> "$nombre: ${if (fallosPorActividad[i] == 0) "correcta" else "corregida (${fallosPorActividad[i]} errores)"}" }.joinToString("\n")
    private val reloj = android.os.Handler(android.os.Looper.getMainLooper())
    private val actualizarVidas = object : Runnable {
        override fun run() {
            val vidas = session.vidas()
            val segundos = session.segundosRecarga()
            binding.tvVidas.text = if (vidas == 5) "♡ 5" else "♡ $vidas\n%02d:%02d".format(segundos / 60, segundos % 60)
            reloj.postDelayed(this, 1000L)
        }
    }
    fun registrarErrorMemoria() { registrarError() }
    private fun registrarError() {
        errores++
        errorEnPaso = true
        if (pasoIndex - 1 in fallosPorActividad.indices) fallosPorActividad[pasoIndex - 1]++
    }
    fun aviso(texto: String) { android.widget.Toast.makeText(this, texto, android.widget.Toast.LENGTH_SHORT).show() }

    var aciertos = 0
        private set

    private var pasos: List<Int> = emptyList()
    private lateinit var repository: ModuloRepository

    val ejercicioActual: Ejercicio?
        get() {
            val ejercicioIndex = pasoIndex - 1
            return if (::leccion.isInitialized && ejercicioIndex in leccion.exercises.indices) {
                leccion.exercises[ejercicioIndex]
            } else null
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = com.dialekta.app.data.local.SessionManager(this)
        vidaConsumida = savedInstanceState?.getBoolean("vidaConsumida") ?: false
        finalGuardado = savedInstanceState?.getBoolean("finalGuardado") ?: false
        errorEnPaso = savedInstanceState?.getBoolean("errorEnPaso") ?: false
        errores = savedInstanceState?.getInt("errores") ?: 0
        xpGanado = savedInstanceState?.getInt("xpGanado") ?: 0
        savedInstanceState?.getIntArray("fallos")?.let { it.copyInto(fallosPorActividad, endIndex = minOf(it.size, fallosPorActividad.size)) }
        aciertos = savedInstanceState?.getInt("aciertos") ?: 0
        pasoIndex = savedInstanceState?.getInt("pasoIndex") ?: 0

        repository = ModuloRepositoryImpl()

        // Carga de lección desde Intent o desde Room
        val leccionIdExtra = intent.getIntExtra(EXTRA_LECCION_ID, 1)
        val moduloIdExtra = intent.getIntExtra(EXTRA_MODULO_ID, 1)
        val leccionExtra = @Suppress("DEPRECATION") (savedInstanceState?.getSerializable("leccionPreparada") as? Leccion
            ?: intent.getSerializableExtra(EXTRA_LECCION) as? Leccion)

        if (leccionExtra != null) {
            inicializarLeccion(leccionExtra, savedInstanceState)
        } else {
            lifecycleScope.launch {
                val modulo = repository.getModuloPorId(moduloIdExtra)
                val leccionEncontrada = modulo?.lecciones?.firstOrNull { it.id == leccionIdExtra || it.orden == leccionIdExtra }
                if (leccionEncontrada == null) { aviso("Lección no disponible sin sincronizar."); finish() }
                else inicializarLeccion(leccionEncontrada, savedInstanceState)
            }
        }

    }

    private fun configurarPantalla(savedInstanceState: Bundle?) {
        binding = ActivityLeccionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        host = supportFragmentManager.findFragmentById(R.id.nav_leccion) as NavHostFragment
        binding.barraProgreso.max = (pasos.size - 1).coerceAtLeast(1)
        binding.btnCerrar.setOnClickListener { finish() }
        binding.btnPerfil.setOnClickListener { finish() }

        host.navController.addOnDestinationChangedListener { _, destino, _ ->
            actualizarControles(destino.id)
        }

        binding.btnAccion.setOnClickListener { ejecutarAccion() }
        reloj.post(actualizarVidas)

        if (savedInstanceState?.containsKey("retroalimentacion") == true) {
            mostrarRetroalimentacion(savedInstanceState.getBoolean("retroalimentacion"))
        }
    }

    private fun inicializarLeccion(leccionCargada: Leccion, savedInstanceState: Bundle?) {
        leccion = if (savedInstanceState?.containsKey("leccionPreparada") == true) leccionCargada else prepararActividades(leccionCargada)
        if (leccion.exercises.size != 4) {
            aviso("Este nodo no tiene suficiente contenido real para generar las cuatro actividades.")
            finish()
            return
        }
        pasos = construirPasos(leccion)
        configurarPantalla(savedInstanceState)
    }

    private fun prepararActividades(base: Leccion): Leccion {
        val originales = base.exercises
        val paresDeEjercicios = originales.filter { it.tipo.lowercase() in setOf("choice", "memory", "audio") && it.word.isNotBlank() && it.answer.isNotBlank() }
            .map { com.dialekta.app.model.Palabra(totonaco = it.word, espanol = it.answer) }
        val palabras = (base.words + paresDeEjercicios).filter { it.totonaco.isNotBlank() && it.espanol.isNotBlank() }
            .map { it.copy(totonaco = it.totonaco.trim(), espanol = it.espanol.trim()) }
            .distinctBy { it.totonaco.lowercase() }.distinctBy { it.espanol.lowercase() }
        fun seleccion(tipo: String, indice: Int): Ejercicio? {
            val ex = originales.filter { it.tipo.equals(tipo, true) && it.word.isNotBlank() && it.answer.isNotBlank() && it.choices.any { o -> !o.equals(it.answer, true) && o.isNotBlank() } }.randomOrNull()
            val palabra = palabras.getOrNull(indice % palabras.size.coerceAtLeast(1))
            if (ex == null && (palabra == null || palabras.size < 2)) return null
            val respuesta = ex?.answer ?: palabra!!.espanol
            val opciones = ((ex?.choices ?: palabras.map { it.espanol }).filter { it.isNotBlank() && !it.trim().equals(respuesta.trim(), true) }.distinct().shuffled().take(2) + respuesta).shuffled()
            return Ejercicio(tipo = tipo, word = ex?.word ?: palabra!!.totonaco, answer = respuesta, choices = opciones)
        }
        val choice = seleccion("choice", 0)
        val audio = seleccion("audio", 1)
        val memory = if (palabras.size >= 2) Ejercicio(tipo = "memory", choices = palabras.shuffled().take(4).flatMap { listOf(it.totonaco, it.espanol) }) else null
        val originalOrden = originales.firstOrNull { it.tipo.equals("order", true) && it.answer.trim().split(Regex("\\s+")).size > 1 }
        val frase = palabras.firstOrNull { it.totonaco.trim().contains(' ') } ?: palabras.firstOrNull { it.totonaco.length > 1 }
        val order = originalOrden?.copy(answer = originalOrden.answer.trim().split(Regex("\\s+")).joinToString(" "), choices = originalOrden.answer.trim().split(Regex("\\s+")).shuffled()) ?: frase?.let {
            val partes = it.totonaco.trim().split(Regex("\\s+"))
            val fichas = if (partes.size > 1) partes else partes.single().map { c -> c.toString() }
            Ejercicio(tipo = "order", word = it.espanol, answer = partes.joinToString(" "), choices = fichas.shuffled(), prompt = if (partes.size > 1) "Ordena la frase" else "Ordena las letras")
        }
        return base.copy(exercises = listOfNotNull(choice, memory, order, audio).mapIndexed { i, ex -> ex.copy(id = i + 1, leccion_id = base.id, orden = i + 1) })
    }

    private fun construirPasos(leccion: Leccion): List<Int> {
        val lista = mutableListOf<Int>()
        lista.add(R.id.informacion) // Vocabulario / Teoría inicial

        leccion.exercises.forEach { ex ->
            val destId = when (ex.tipo.lowercase()) {
                "choice" -> R.id.significado
                "memory" -> R.id.memoria
                "order" -> R.id.oracion
                "audio" -> R.id.audio
                else -> R.id.significado
            }
            lista.add(destId)
        }

        lista.add(R.id.resultado) // Resultado final
        return lista
    }

    private var retroalimentacion: Boolean? = null

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("vidaConsumida", vidaConsumida)
        outState.putBoolean("finalGuardado", finalGuardado)
        outState.putBoolean("errorEnPaso", errorEnPaso)
        outState.putInt("errores", errores)
        outState.putInt("xpGanado", xpGanado)
        outState.putIntArray("fallos", fallosPorActividad)
        if (::leccion.isInitialized) outState.putSerializable("leccionPreparada", leccion)
        outState.putInt("aciertos", aciertos)
        outState.putInt("pasoIndex", pasoIndex)
        retroalimentacion?.let { outState.putBoolean("retroalimentacion", it) }
    }

    override fun onDestroy() {
        reloj.removeCallbacks(actualizarVidas)
        hoja?.dismiss()
        super.onDestroy()
    }

    private fun actualizarControles(destino: Int) {
        binding.barraProgreso.progress = pasoIndex.coerceAtLeast(0)
        binding.btnCerrar.isVisible = destino != R.id.resultado

        binding.btnAccion.setText(when (destino) {
            R.id.informacion -> R.string.btn_continuar
            R.id.resultado -> R.string.accion_volver
            else -> R.string.accion_comprobar
        })
    }

    private fun ejecutarAccion() {
        when (host.navController.currentDestination?.id) {
            R.id.informacion -> {
                if (!::leccion.isInitialized || pasos.isEmpty()) return
                if (!vidaConsumida && !session.consumirVida()) { aviso("Sin vidas. Recuperas una cada 20 minutos."); return }
                vidaConsumida = true
                avanzar()
            }
            R.id.resultado -> finish()
            else -> {
                val pantalla = host.childFragmentManager.primaryNavigationFragment
                if (pantalla is MemoriaFragment && !pantalla.comprobar()) { aviso("Completa todos los pares antes de continuar."); return }
                if (pantalla is SignificadoFragment && !pantalla.tieneRespuesta()) { aviso("Selecciona una respuesta."); return }
                if (pantalla is AudioFragment && !pantalla.tieneRespuesta()) { aviso("Selecciona una respuesta."); return }
                if (pantalla is OracionFragment && !pantalla.tieneRespuesta()) { aviso("Completa la respuesta."); return }
                val correcto = when (pantalla) {
                    is MemoriaFragment -> pantalla.comprobar()
                    is OracionFragment -> pantalla.comprobar()
                    is SignificadoFragment -> pantalla.comprobar()
                    is AudioFragment -> pantalla.comprobar()
                    else -> return
                }
                if (!correcto) registrarError()
                mostrarRetroalimentacion(correcto)
            }
        }
    }

    private fun mostrarRetroalimentacion(correcto: Boolean) {
        if (hoja?.isShowing == true) return
        retroalimentacion = correcto
        val vista = VistaRetroalimentacionBinding.inflate(layoutInflater)
        vista.tvRetroalimentacion.setText(if (correcto) R.string.correcto else R.string.incorrecto)
        vista.tvDetalle.text = if (correcto) "Actividad completada. Pulsa Continuar." else "Vuelve a intentar esta misma actividad."
        val dialogo = BottomSheetDialog(this)
        hoja = dialogo
        dialogo.setContentView(vista.root)
        dialogo.setCancelable(false)
        dialogo.setOnDismissListener {
            hoja = null
            retroalimentacion = null
        }
        vista.btnContinuar.setOnClickListener {
            if (correcto && !errorEnPaso) aciertos++
            dialogo.dismiss()
            if (correcto) { errorEnPaso = false; avanzar() }
            else binding.btnAccion.setText(R.string.accion_comprobar)
        }
        dialogo.show()
    }

    private fun avanzar() {
        val nav = host.navController
        val actual = nav.currentDestination?.id ?: return
        pasoIndex++
        val siguiente = pasos.getOrNull(pasoIndex) ?: return

        if (siguiente == R.id.resultado && !finalGuardado) {
            val porcentaje = aciertos * 100 / leccion.exercises.size.coerceAtLeast(1)
            val xp = if (porcentaje >= leccion.passScore) leccion.reward else aciertos * leccion.reward / leccion.exercises.size.coerceAtLeast(1)
            xpGanado = session.guardarResultado(leccion.modulo_id, leccion.id, porcentaje, xp)
            finalGuardado = true
        }
        nav.navigate(siguiente, null, navOptions { popUpTo(actual) { inclusive = true } })
    }

    companion object {
        const val EXTRA_LECCION_ID = "leccion_id"
        const val EXTRA_MODULO_ID = "modulo_id"
        const val EXTRA_LECCION = "extra_leccion"
    }
}

// Gestor de navegaci�n entre ejercicios
