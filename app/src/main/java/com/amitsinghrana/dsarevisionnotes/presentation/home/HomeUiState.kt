package com.amitsinghrana.dsarevisionnotes.presentation.home

import com.amitsinghrana.dsarevisionnotes.domain.model.Note

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val notes: List<Note> = emptyList(),
    val tags: List<String> = listOf(ALL_TAGS),
    val selectedTag: String = ALL_TAGS,
    val errorMessage: String? = null,
    val tagErrorMessage: String? = null,
    val isShowingCache: Boolean = false
) {
    companion object {
        const val ALL_TAGS = "All Tags"
    }
}
