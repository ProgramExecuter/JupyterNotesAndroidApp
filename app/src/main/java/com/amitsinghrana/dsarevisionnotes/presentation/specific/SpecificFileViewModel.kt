package com.amitsinghrana.dsarevisionnotes.presentation.specific

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SpecificFileViewModel(
    private val repository: NotesRepository
) : ViewModel() {
    private val internalState = MutableStateFlow(SpecificFileUiState())
    val uiState: StateFlow<SpecificFileUiState> = internalState.asStateFlow()

    init {
        loadTags()
    }

    fun selectTag(tag: String) {
        internalState.update {
            it.copy(
                selectedTag = tag,
                selectedFile = "",
                files = emptyList(),
                notes = emptyList(),
                currentIndex = 0,
                startIdx = 0,
                note = null,
                errorMessage = null
            )
        }
        loadFiles(tag)
    }

    fun selectFile(fileName: String) {
        internalState.update {
            it.copy(
                selectedFile = fileName,
                notes = emptyList(),
                currentIndex = 0,
                startIdx = 0,
                note = null,
                errorMessage = null
            )
        }
        loadNotes(startIdx = 0, targetIndex = 0)
    }

    fun selectMode(mode: SpecificFileMode) {
        internalState.update {
            it.copy(
                mode = mode,
                notes = emptyList(),
                currentIndex = 0,
                startIdx = 0,
                note = null,
                errorMessage = null
            )
        }
        loadNotes(startIdx = 0, targetIndex = 0)
    }

    fun next() {
        val state = internalState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex < state.notes.size) {
            selectCurrentIndex(nextIndex)
        } else if (state.mode == SpecificFileMode.Series && state.notes.size < BATCH_COUNT) {
            return
        } else {
            val nextStartIdx = if (state.mode == SpecificFileMode.Series) {
                state.startIdx + BATCH_COUNT
            } else {
                0
            }
            loadNotes(startIdx = nextStartIdx, targetIndex = 0)
        }
    }

    fun previous() {
        val state = internalState.value
        val previousIndex = state.currentIndex - 1
        if (previousIndex >= 0) {
            selectCurrentIndex(previousIndex)
        } else if (state.mode == SpecificFileMode.Series && state.startIdx > 0) {
            val previousStartIdx = (state.startIdx - BATCH_COUNT).coerceAtLeast(0)
            loadNotes(startIdx = previousStartIdx, targetIndex = BATCH_COUNT - 1)
        } else if (state.mode == SpecificFileMode.Random) {
            loadNotes(startIdx = 0, targetIndex = 0)
        }
    }

    fun retry() {
        val state = internalState.value
        if (state.selectedFile.isBlank()) {
            loadFiles(state.selectedTag)
        } else {
            loadNotes(startIdx = state.startIdx, targetIndex = state.currentIndex)
        }
    }

    private fun loadTags() {
        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getTags()) {
                is AppResult.Success -> {
                    val tags = result.data.filter { it.isNotBlank() }
                    val selectedTag = tags.firstOrNull().orEmpty()
                    internalState.update {
                        it.copy(
                            isLoading = false,
                            tags = tags,
                            selectedTag = selectedTag,
                            errorMessage = null
                        )
                    }
                    if (selectedTag.isNotBlank()) {
                        loadFiles(selectedTag)
                    }
                }

                is AppResult.Error -> internalState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun loadFiles(tag: String) {
        if (tag.isBlank()) return

        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getFiles(tag)) {
                is AppResult.Success -> {
                    val files = result.data.filter { it.isNotBlank() }
                    val selectedFile = files.firstOrNull().orEmpty()
                    internalState.update {
                        it.copy(
                            isLoading = false,
                            files = files,
                            selectedFile = selectedFile,
                            notes = emptyList(),
                            currentIndex = 0,
                            startIdx = 0,
                            note = null,
                            errorMessage = null
                        )
                    }
                    if (selectedFile.isNotBlank()) {
                        loadNotes(startIdx = 0, targetIndex = 0)
                    }
                }

                is AppResult.Error -> internalState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun loadNotes(startIdx: Int, targetIndex: Int) {
        val state = internalState.value
        if (state.selectedTag.isBlank() || state.selectedFile.isBlank()) return

        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getSpecificNotes(
                fileName = state.selectedFile,
                count = BATCH_COUNT,
                pattern = state.mode.pattern,
                startIdx = startIdx
            )
            when (result) {
                is AppResult.Success -> {
                    val notes = result.data
                    val safeIndex = targetIndex.coerceIn(0, notes.lastIndex.coerceAtLeast(0))
                    internalState.update {
                        it.copy(
                            isLoading = false,
                            notes = notes,
                            currentIndex = safeIndex,
                            startIdx = startIdx,
                            note = notes.getOrNull(safeIndex),
                            errorMessage = null
                        )
                    }
                }

                is AppResult.Error -> internalState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun selectCurrentIndex(index: Int) {
        internalState.update {
            it.copy(
                currentIndex = index,
                note = it.notes.getOrNull(index),
                errorMessage = null
            )
        }
    }

private companion object {
        const val BATCH_COUNT = 10
    }
}
