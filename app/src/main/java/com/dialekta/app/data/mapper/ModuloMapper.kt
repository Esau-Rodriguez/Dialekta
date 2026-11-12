package com.dialekta.app.data.mapper

import com.dialekta.app.data.local.ModuloEntity
import com.dialekta.app.data.remote.dto.ModuloDto
import com.dialekta.app.data.remote.dto.ModuleDataDto
import com.dialekta.app.data.remote.dto.LessonDto
import com.dialekta.app.model.Modulo
import com.dialekta.app.model.Leccion
import com.dialekta.app.model.Palabra
import com.dialekta.app.model.Ejercicio
import com.google.gson.Gson

/** Convierte DTOs y Entities a modelos de dominio garantizando Null-Safety. */
object ModuloMapper {
    private val gson = Gson()

    fun toDomain(dto: ModuloDto): Modulo {
        val data = dto.data
        val rewardVal = data?.reward ?: 50
        val passScoreVal = data?.passScore ?: 70

        val leccionesDomain = data?.lessons?.mapIndexed { index, lessonDto ->
            toLessonDomain(
                moduloId = dto.id,
                orden = index + 1,
                lessonDto = lessonDto,
                reward = rewardVal,
                passScore = passScoreVal
            )
        } ?: emptyList()

        return Modulo(
            id = dto.id,
            titulo = dto.title,
            descripcion = dto.description ?: data?.context ?: "",
            level = dto.level ?: extractFirstLevel(data?.lessons) ?: "A1",
            passScore = passScoreVal,
            reward = rewardVal,
            categoria = data?.category ?: "UNIDAD ${dto.id}",
            orden = dto.id,
            estado = dto.status ?: "published",
            lecciones = leccionesDomain
        )
    }

    fun toDomain(entity: ModuloEntity): Modulo {
        val dataDto = runCatching {
            gson.fromJson(entity.data, ModuleDataDto::class.java)
        }.getOrNull()

        val rewardVal = dataDto?.reward ?: 50
        val passScoreVal = dataDto?.passScore ?: 70

        val leccionesDomain = dataDto?.lessons?.mapIndexed { index, lessonDto ->
            toLessonDomain(
                moduloId = entity.id,
                orden = index + 1,
                lessonDto = lessonDto,
                reward = rewardVal,
                passScore = passScoreVal
            )
        } ?: emptyList()

        return Modulo(
            id = entity.id,
            titulo = entity.title,
            descripcion = entity.description ?: dataDto?.context ?: "",
            level = entity.level ?: extractFirstLevel(dataDto?.lessons) ?: "A1",
            passScore = passScoreVal,
            reward = rewardVal,
            categoria = dataDto?.category ?: "UNIDAD ${entity.id}",
            orden = entity.id,
            estado = entity.status,
            lecciones = leccionesDomain
        )
    }

    private fun toLessonDomain(
        moduloId: Int,
        orden: Int,
        lessonDto: LessonDto,
        reward: Int,
        passScore: Int
    ): Leccion {
        val palabrasBase = if (!lessonDto.words.isNullOrEmpty()) {
            lessonDto.words.mapIndexed { idx, w ->
                val span = when {
                    !w.spanish.isNullOrBlank() -> w.spanish
                    !w.espanol.isNullOrBlank() -> w.espanol
                    else -> ""
                }
                Palabra(
                    id = idx + 1,
                    leccion_id = orden,
                    totonaco = w.totonaco ?: "",
                    espanol = span,
                    clasificador = null,
                    audio_url = w.audio,
                    imagen_url = null
                )
            }
        } else {
            // Extraer vocabulario desde los ejercicios si la lista de palabras viene vacía en la BD
            lessonDto.exercises?.mapIndexedNotNull { idx, ex ->
                if (ex.type.orEmpty().lowercase() in setOf("choice", "memory", "audio") && !ex.word.isNullOrBlank() && !ex.answer.isNullOrBlank()) {
                    Palabra(
                        id = idx + 1,
                        leccion_id = orden,
                        totonaco = ex.word,
                        espanol = ex.answer,
                        clasificador = null,
                        audio_url = null,
                        imagen_url = null
                    )
                } else null
            } ?: emptyList()
        }

        val palabrasDomain = palabrasBase.filter { it.totonaco.isNotBlank() && it.espanol.isNotBlank() }

        val ejerciciosDomain = lessonDto.exercises?.mapIndexed { idx, ex ->
            Ejercicio(
                id = idx + 1,
                leccion_id = orden,
                tipo = ex.type ?: "",
                prompt = ex.prompt ?: "",
                word = ex.word ?: "",
                answer = ex.answer ?: "",
                choices = ex.choices ?: emptyList(),
                orden = idx + 1
            )
        } ?: emptyList()

        return Leccion(
            id = (moduloId * 100) + orden,
            modulo_id = moduloId,
            titulo = lessonDto.title ?: "Lección $orden",
            content = lessonDto.content ?: "",
            minutes = lessonDto.minutes ?: 0,
            orden = orden,
            status = lessonDto.status ?: "published",
            level = lessonDto.level ?: "A1",
            reward = reward,
            passScore = passScore,
            words = palabrasDomain,
            exercises = ejerciciosDomain
        )
    }

    private fun extractFirstLevel(lessons: List<LessonDto>?): String? {
        return lessons?.firstOrNull { !it.level.isNullOrBlank() }?.level
    }

    fun toEntity(dto: ModuloDto): ModuloEntity {
        return ModuloEntity(
            id = dto.id,
            seedKey = dto.seedKey ?: "module_${dto.id}",
            title = dto.title,
            description = dto.description,
            level = dto.level,
            status = dto.status.lowercase(),
            data = gson.toJson(dto.data),
            version = dto.version,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}
