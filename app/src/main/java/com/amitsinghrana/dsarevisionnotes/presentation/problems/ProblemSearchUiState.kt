package com.amitsinghrana.dsarevisionnotes.presentation.problems

data class ProblemSearchUiState(
    val isLoading: Boolean = true,
    val isFromCache: Boolean = false,
    val query: String = "",
    val tag: String = "",
    val total: Int = 0,
    val updatedAt: String = "",
    val fetchedAt: Long = 0L,
    val questions: List<String> = emptyList(),
    val matches: List<String> = emptyList(),
    val errorMessage: String? = null
)
