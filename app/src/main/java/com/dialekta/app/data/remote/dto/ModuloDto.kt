package com.dialekta.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO para registros de la tabla MySQL `modules`.
 */
data class ModuloDto(
    val id: Int,
    @SerializedName("seed_key") val seedKey: String?,
    val title: String,
    val description: String?,
    val level: String?,
    val status: String, // 'draft' | 'review' | 'published'
    val data: ModuleDataDto, // Objeto JSON parseado del campo `modules.data`
    val version: Int,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
)
