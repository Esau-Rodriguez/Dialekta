package com.dialekta.app.utils

import com.dialekta.app.model.*

/** Datos locales de la demostración y estado temporal del perfil. */
object DatosEjemplo {
    var usuario = Usuario(1, "Tajín Morales", "tajin_tutunaku", "tajin.morales@example.com",
        "Comunidad de ejemplo", 850, 14, "estudiante")
    const val nivel = "A1 · Aprendiz de la palabra"
    var fotoPerfil: android.net.Uri? = null
    var miniaturaPerfil: android.graphics.Bitmap? = null
    var usarGlifo = false

    val lecciones = listOf(
        // --- UNIDAD 1: Saludos y Presentación (temas/nodos 1-5) ---
        Leccion(1, 1, "Saludos", content = "Saludos básicos matutinos y vespertinos en totonaco.", minutes = 5, orden = 1),
        Leccion(2, 1, "Respuestas", content = "Cómo responder formalmente a un saludo.", minutes = 5, orden = 2),
        Leccion(3, 1, "Mi nombre", content = "Cómo presentarse ante las mayores y autoridades.", minutes = 5, orden = 3),
        Leccion(4, 1, "Cortesía", content = "Expresiones de gratitud, disculpas y amabilidad.", minutes = 5, orden = 4),
        Leccion(5, 1, "Evaluación final", content = "Repaso general de la Unidad 1: saludos y presentación.", minutes = 10, orden = 5),
        // --- UNIDAD 2: Familia y Comunidad (temas/nodos 6-9) ---
        Leccion(6, 2, "Mi familia", content = "Nombres de los miembros de la familia en totonaco.", minutes = 5, orden = 1),
        Leccion(7, 2, "Edades", content = "Cómo preguntar y decir la edad de las personas.", minutes = 5, orden = 2),
        Leccion(8, 2, "Mi comunidad", content = "Lugares y personas importantes de la comunidad.", minutes = 5, orden = 3),
        Leccion(9, 2, "Evaluación familia", content = "Repaso de la Unidad 2: familia y comunidad.", minutes = 10, orden = 4),
        // --- UNIDAD 3: Naturaleza y Entorno (temas/nodos 10-13) ---
        Leccion(10, 3, "Los animales", content = "Nombres de animales del bosque y el patio en totonaco.", minutes = 5, orden = 1),
        Leccion(11, 3, "Plantas y árboles", content = "Plantas medicinales y árboles del entorno.", minutes = 5, orden = 2),
        Leccion(12, 3, "El agua y el fuego", content = "Elementos naturales y su cuidado en la lengua.", minutes = 5, orden = 3),
        Leccion(13, 3, "Evaluación naturaleza", content = "Repaso de la Unidad 3: naturaleza y entorno.", minutes = 10, orden = 4),
        // --- UNIDAD 4: Alimentos y Tradición (temas/nodos 14-17) ---
        Leccion(14, 4, "El maíz y la tortilla", content = "El maíz como alimento base y su preparación.", minutes = 5, orden = 1),
        Leccion(15, 4, "Frutas de la región", content = "Nombres de frutas cultivadas y silvestres.", minutes = 5, orden = 2),
        Leccion(16, 4, "Bebidas tradicionales", content = "Bebidas tradicionales de la comunidad.", minutes = 5, orden = 3),
        Leccion(17, 4, "Evaluación alimentos", content = "Repaso de la Unidad 4: alimentos y tradición.", minutes = 10, orden = 4)
    )

    val modulos = listOf(
        Modulo(
            id = 1,
            titulo = "Saludos y Presentación",
            descripcion = "Primeras palabras y expresiones para iniciar en la lengua.",
            level = "A1",
            passScore = 70,
            reward = 50,
            categoria = "UNIDAD 1",
            orden = 1,
            estado = "published",
            lecciones = lecciones.filter { it.modulo_id == 1 }
        ),
        Modulo(
            id = 2,
            titulo = "Familia y Comunidad",
            descripcion = "Miembros de la familia, edades y vida comunitaria en totonaco.",
            level = "A1",
            passScore = 70,
            reward = 60,
            categoria = "UNIDAD 2",
            orden = 2,
            estado = "published",
            lecciones = lecciones.filter { it.modulo_id == 2 }
        ),
        Modulo(
            id = 3,
            titulo = "Naturaleza y Entorno",
            descripcion = "Animales, plantas y elementos de la tierra y el agua.",
            level = "A2",
            passScore = 70,
            reward = 70,
            categoria = "UNIDAD 3",
            orden = 3,
            estado = "published",
            lecciones = lecciones.filter { it.modulo_id == 3 }
        ),
        Modulo(
            id = 4,
            titulo = "Alimentos y Tradición",
            descripcion = "Comidas típicas, frutas de la región y celebraciones comunitarias.",
            level = "A2",
            passScore = 75,
            reward = 80,
            categoria = "UNIDAD 4",
            orden = 4,
            estado = "published",
            lecciones = lecciones.filter { it.modulo_id == 4 }
        )
    )
    val leccionesDisponibles = listOf(1, 2, 3, 6, 7, 8, 10, 11, 12, 14, 15, 16)
    val leccionesCompletadas = listOf(1, 2)
    val palabras = lecciones.flatMap { leccion ->
        (1..4).map { numero ->
            Palabra(leccion.id * 10 + numero, leccion.id, "PALABRA_PRUEBA_$numero",
                "Significado de prueba $numero", "Clasificador de prueba", null, null)
        }
    }
    val ejercicios = lecciones.flatMap { leccion ->
        listOf(
            Ejercicio(leccion.id * 10 + 1, leccion.id, "memory", "Empareja las cartas", "PALABRA_PRUEBA_1", "Significado de prueba 1",
                listOf("PALABRA_PRUEBA_1", "Significado de prueba 2", "PALABRA_PRUEBA_3",
                    "Significado de prueba 1", "PALABRA_PRUEBA_2", "Significado de prueba 3",
                    "PALABRA_PRUEBA_4", "Significado de prueba 4"), 1),
            Ejercicio(leccion.id * 10 + 2, leccion.id, "order", "Ordena la oración", "PALABRA_PRUEBA_3 PALABRA_PRUEBA_1", "PALABRA_PRUEBA_3 PALABRA_PRUEBA_1 PALABRA_PRUEBA_2",
                listOf("PALABRA_PRUEBA_3", "PALABRA_PRUEBA_1", "PALABRA_PRUEBA_2"), 2),
            Ejercicio(leccion.id * 10 + 3, leccion.id, "choice", "Escucha el audio", "PALABRA_PRUEBA_1", "Significado de prueba 1",
                listOf("Significado de prueba 2", "Significado de prueba 1", "Significado de prueba 3"), 3),
            Ejercicio(leccion.id * 10 + 4, leccion.id, "choice", "¿Qué significa?", "PALABRA_PRUEBA_1", "Significado de prueba 1",
                listOf("Significado de prueba 1", "Significado de prueba 3", "Significado de prueba 2"), 4)
        )
    }
    val paresMemoria = listOf(1, 2, 3, 1, 2, 3, 4, 4)
    val ordenOracion = listOf(1, 2, 0)
    const val opcionAudio = 1
    const val opcionSignificado = 0

    fun ejercicio(tipo: String, leccionId: Int = 1) =
        ejercicios.firstOrNull { it.tipo.equals(tipo, ignoreCase = true) && it.leccion_id == leccionId }
            ?: ejercicios.first { it.leccion_id == leccionId }
}
// Archivo actualizado por Adiel en rama adiel 

// Refactorizacion de constantes
