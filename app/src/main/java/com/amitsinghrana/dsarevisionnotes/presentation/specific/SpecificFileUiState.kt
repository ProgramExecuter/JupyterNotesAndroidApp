package com.amitsinghrana.dsarevisionnotes.presentation.specific

import com.amitsinghrana.dsarevisionnotes.domain.model.Note

data class SpecificFileUiState(
    val isLoading: Boolean = false,
    val tags: List<String> = emptyList(),
    val files: List<String> = emptyList(),
    val selectedTag: String = "",
    val selectedFile: String = "",
    val mode: SpecificFileMode = SpecificFileMode.Series,
    val notes: List<Note> = emptyList(),
    val currentIndex: Int = 0,
    val startIdx: Int = 0,
    val note: Note? = null,
    val errorMessage: String? = null
)

enum class SpecificFileMode(
    val label: String,
    val pattern: String
) {
    Series("Series", "specific"),
    Random("Random", "random")
}
