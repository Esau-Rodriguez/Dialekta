package com.dialekta.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/** DTO que representa la estructura JSON interna del campo `modules.data`. */
data class ModuleDataDto(
    val category: String? = "General",
    val context: String? = "",
    val cover: String? = "",
    @SerializedName("passScore") val passScore: Int? = 70,
    val reward: Int? = 50,
    val attempts: Int? = 3,
    val time: Int? = 10,
    val lessons: List<LessonDto>? = emptyList()
)

data class LessonDto(
    val title: String? = "",
    val content: String? = "",
    val minutes: Int? = 0,
    val status: String? = "published",
    val level: String? = "A1",
    val exercises: List<ExerciseDto>? = emptyList(),
    val words: List<WordDto>? = emptyList()
)

data class ExerciseDto(
    val type: String? = "", // "choice" | "memory" | "order"
    val prompt: String? = "",
    val word: String? = "",
    val answer: String? = "",
    val choices: List<String>? = emptyList()
)

data class WordDto(
    @SerializedName("totonaco") val totonaco: String? = "",
    @SerializedName("spanish") val spanish: String? = "",
    @SerializedName("espanol") val espanol: String? = "",
    @SerializedName("audio") val audio: String? = ""
)
