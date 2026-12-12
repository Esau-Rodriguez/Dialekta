package com.dialekta.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

/** DAO para operaciones de módulos en base de datos local Room. */
@Dao
interface ModuloDao {

    @Query("SELECT * FROM modules WHERE status = 'published' ORDER BY id ASC")
    suspend fun getPublishedModules(): List<ModuloEntity>

    @Query("SELECT * FROM modules WHERE id = :id")
    suspend fun getModuleById(id: Int): ModuloEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(modules: List<ModuloEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModule(module: ModuloEntity)

    @Query("DELETE FROM modules WHERE id NOT IN (:validIds)")
    suspend fun deleteOldModules(validIds: List<Int>)

    @Transaction
    suspend fun reemplazarModulos(modules: List<ModuloEntity>) {
        if (modules.isEmpty()) {
            clearModules()
            return
        }
        insertModules(modules)
        deleteOldModules(modules.map { it.id })
    }

    @Query("DELETE FROM modules")
    suspend fun clearModules()
}

// Queries adicionales para reportes
