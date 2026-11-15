package com.dialekta.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad que mapea la tabla MySQL `modules` para Room (SQLite local):
 * (id INT PK, seed_key VARCHAR UNIQUE, title VARCHAR(180), description TEXT, level VARCHAR(60), status ENUM('draft','review','published'), data MEDIUMTEXT, version INT, created_at DATETIME, updated_at DATETIME)
 */
@Entity(tableName = "modules")
data class ModuloEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int = 0,
    @ColumnInfo(name = "seed_key")
    val seedKey: String = "",
    val title: String = "",
    val description: String? = null,
    val level: String? = null,
    val status: String = "published",
    val data: String = "",
    val version: Int = 1,
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String? = null
)
