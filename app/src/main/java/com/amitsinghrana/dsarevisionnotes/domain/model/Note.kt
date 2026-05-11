package com.amitsinghrana.dsarevisionnotes.domain.model

data class Note(
    val id: String,
    val tag: String,
    val fileName: String,
    val filePath: String,
    val cellIndex: Int,
    val content: String,
    val html: String?,
    val updatedAt: String
)
