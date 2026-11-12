package com.dialekta.app.data.remote.dto

/** DTOs envoltorios para las respuestas del backend PHP (`api.php`). */
data class ModuleListResponseDto(
    val modules: List<ModuloDto>
)

data class ModuleDetailResponseDto(
    val module: ModuloDto
)
