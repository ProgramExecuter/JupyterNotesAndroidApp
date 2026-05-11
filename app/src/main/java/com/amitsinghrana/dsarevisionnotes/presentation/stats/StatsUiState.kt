package com.amitsinghrana.dsarevisionnotes.presentation.stats

import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemStats

data class StatsUiState(
    val isLoading: Boolean = true,
    val stats: ProblemStats? = null,
    val errorMessage: String? = null
)
