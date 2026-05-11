package com.amitsinghrana.dsarevisionnotes.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amitsinghrana.dsarevisionnotes.data.local.SettingsDataStore
import com.amitsinghrana.dsarevisionnotes.domain.model.Note
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: NotesRepository,
    settingsDataStore: SettingsDataStore
) : ViewModel() {
    private val internalState = MutableStateFlow(HomeUiState())
    private val settings = settingsDataStore.settings

    val uiState: StateFlow<HomeUiState> = internalState.asStateFlow()

    private var defaultCount = 10
    private var hasHandledStartup = false

    init {
        viewModelScope.launch {
            settings.collect { appSettings ->
                defaultCount = appSettings.defaultRandomCount
                if (!hasHandledStartup) {
                    hasHandledStartup = true
                    if (appSettings.autoRefreshOnStartup) {
                        loadNotes(isInitial = true)
                    } else {
                        loadCachedNotes()
                    }
                }
            }
        }
        loadTags()
    }

    fun refresh() = loadNotes(isInitial = false)

    fun selectTag(tag: String) {
        internalState.update { it.copy(selectedTag = tag) }
        loadNotes(isInitial = false)
    }

    private fun loadTags() {
        viewModelScope.launch {
            when (val result = repository.getTags()) {
                is AppResult.Success -> internalState.update {
                    it.copy(
                        tags = mergeTags(apiTags = result.data, notes = it.notes),
                        tagErrorMessage = null
                    )
                }

                is AppResult.Error -> internalState.update {
                    it.copy(
                        tags = mergeTags(apiTags = emptyList(), notes = it.notes),
                        tagErrorMessage = result.message
                    )
                }
            }
        }
    }

    private fun loadCachedNotes() {
        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, errorMessage = null) }
            val cached = repository.getCachedNotes()
            if (cached.isEmpty()) {
                loadNotes(isInitial = true)
            } else {
                internalState.update {
                    it.copy(
                        isLoading = false,
                        notes = cached,
                        tags = mergeTags(apiTags = it.tags.drop(1), notes = cached),
                        isShowingCache = true,
                        errorMessage = null
                    )
                }
            }
        }
    }

    private fun loadNotes(isInitial: Boolean) {
        viewModelScope.launch {
            internalState.update {
                it.copy(
                    isLoading = isInitial && it.notes.isEmpty(),
                    isRefreshing = !isInitial,
                    errorMessage = null
                )
            }

            val tag = internalState.value.selectedTag.takeUnless { it == HomeUiState.ALL_TAGS }
            when (val result = repository.getRandomNotes(tag = tag, count = defaultCount)) {
                is AppResult.Success -> internalState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        notes = result.data,
                        tags = mergeTags(apiTags = it.tags.drop(1), notes = result.data),
                        isShowingCache = result.fromCache,
                        errorMessage = if (result.fromCache) {
                            "Showing cached notes because the API is unavailable."
                        } else {
                            null
                        }
                    )
                }

                is AppResult.Error -> internalState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    private fun mergeTags(apiTags: List<String>, notes: List<Note>): List<String> {
        val mergedTags = (apiTags + notes.map { it.tag })
            .map { it.trim() }
            .filter { it.isNotBlank() && it != HomeUiState.ALL_TAGS }
            .distinct()
            .sorted()
        return listOf(HomeUiState.ALL_TAGS) + mergedTags
    }
}
