package com.dialekta.app.data.repository

import com.dialekta.app.data.local.DialektaApp
import com.dialekta.app.model.Modulo
import com.dialekta.app.data.mapper.ModuloMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface ModuloRepository {
    suspend fun getModulos(): List<Modulo>
    suspend fun getModuloPorId(id: Int): Modulo?
}

class ModuloRepositoryImpl : ModuloRepository {
    override suspend fun getModulos() = withContext(Dispatchers.IO) {
        DialektaApp.store.publicados().map(ModuloMapper::toDomain)
    }
    override suspend fun getModuloPorId(id:Int) = withContext(Dispatchers.IO) {
        DialektaApp.store.publicados(id).firstOrNull()?.let(ModuloMapper::toDomain)
    }
}
