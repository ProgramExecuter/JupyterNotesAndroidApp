package com.amitsinghrana.dsarevisionnotes.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatsViewModel(
    private val repository: NotesRepository
) : ViewModel() {
    private val internalState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = internalState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getStats()) {
                is AppResult.Success -> internalState.update {
                    it.copy(isLoading = false, stats = result.data)
                }

                is AppResult.Error -> internalState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }
}
