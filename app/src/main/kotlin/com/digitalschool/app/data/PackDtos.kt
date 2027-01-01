package com.digitalschool.app.data

import kotlinx.serialization.Serializable

/** Wire DTOs for schema-versioned curriculum packs. Same shapes validate at build and runtime. */
@Serializable
data class PackDto(
    val schemaVersion: Int,
    val packId: String,
    val subjects: List<PackSubjectDto>,
)

@Serializable
data class PackSubjectDto(
    val id: String,
    val chapters: List<PackChapterDto>,
)

@Serializable
data class PackChapterDto(
    val id: String,
    val title: PackTextDto,
    val lessons: List<PackLessonDto>,
)

@Serializable
data class PackLessonDto(
    val id: String,
    val title: PackTextDto,
    val classes: List<String>,
    val steps: List<PackStepDto>,
)

@Serializable
data class PackStepDto(
    val type: String,
    val id: String,
    val caption: PackTextDto? = null,
    val prompt: PackTextDto? = null,
    val instruction: PackTextDto? = null,
    val message: PackTextDto? = null,
    val line: PackTextDto? = null,
    val options: List<PackOptionDto> = emptyList(),
    val correctIndex: Int = -1,
    val hint: PackTextDto? = null,
    val pairs: List<PackPairDto> = emptyList(),
)

@Serializable
data class PackOptionDto(val id: String, val label: PackTextDto)

@Serializable
data class PackPairDto(val left: PackTextDto, val right: PackTextDto)

@Serializable
data class PackTextDto(val en: String, val ur: String)
