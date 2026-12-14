package com.dialekta.app.data.mapper

import com.dialekta.app.data.local.ModuloEntity
import com.dialekta.app.data.remote.dto.ModuleDataDto
import com.dialekta.app.data.remote.dto.ModuloDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class ModuloMapperTest {

    private val gson = Gson()

    @Test
    fun `toDomain desde ModuloDto convierte correctamente`() {
        val dataDto = ModuleDataDto(
            category = "Vocabulario",
            context = "Contexto de prueba",
            cover = "cover.png",
            passScore = 80,
            reward = 100,
            attempts = 3,
            time = 15,
            lessons = emptyList()
        )
        val dto = ModuloDto(
            id = 1,
            seedKey = "seed_1",
            title = "Módulo 1",
            description = "Descripción 1",
            level = "Básico",
            status = "published",
            data = dataDto,
            version = 1,
            createdAt = "2026-01-01",
            updatedAt = "2026-01-01"
        )

        val modulo = ModuloMapper.toDomain(dto)

        assertEquals(1, modulo.id)
        assertEquals("Módulo 1", modulo.titulo)
        assertEquals("Descripción 1", modulo.descripcion)
        assertEquals("Vocabulario", modulo.categoria)
        assertEquals("published", modulo.estado)
    }

    @Test
    fun `toDomain desde ModuloEntity convierte correctamente`() {
        val dataDto = ModuleDataDto(
            category = "Gramática",
            context = "Contexto gramatical",
            cover = "cover.png",
            passScore = 70,
            reward = 50,
            attempts = 2,
            time = 10,
            lessons = emptyList()
        )
        val entity = ModuloEntity(
            id = 2,
            seedKey = "seed_2",
            title = "Módulo 2",
            description = "Descripción 2",
            level = "Intermedio",
            status = "published",
            data = gson.toJson(dataDto),
            version = 1,
            createdAt = "2026-01-01",
            updatedAt = "2026-01-01"
        )

        val modulo = ModuloMapper.toDomain(entity)

        assertEquals(2, modulo.id)
        assertEquals("Módulo 2", modulo.titulo)
        assertEquals("Descripción 2", modulo.descripcion)
        assertEquals("Gramática", modulo.categoria)
    }

    @Test
    fun `toEntity desde ModuloDto convierte correctamente`() {
        val dataDto = ModuleDataDto(
            category = "General",
            context = "Prueba",
            cover = "cover.png",
            passScore = 60,
            reward = 30,
            attempts = 1,
            time = 5,
            lessons = emptyList()
        )
        val dto = ModuloDto(
            id = 3,
            seedKey = "seed_3",
            title = "Módulo 3",
            description = "Descripción 3",
            level = "Avanzado",
            status = "published",
            data = dataDto,
            version = 1,
            createdAt = "2026-01-01",
            updatedAt = "2026-01-01"
        )

        val entity = ModuloMapper.toEntity(dto)

        assertEquals(3, entity.id)
        assertEquals("Módulo 3", entity.title)
        assertEquals("published", entity.status)
    }
}
