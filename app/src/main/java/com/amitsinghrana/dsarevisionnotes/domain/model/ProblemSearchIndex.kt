package com.amitsinghrana.dsarevisionnotes.domain.model

data class ProblemSearchIndex(
    val tag: String,
    val total: Int,
    val updatedAt: String,
    val fetchedAt: Long,
    val questions: List<String>
)
