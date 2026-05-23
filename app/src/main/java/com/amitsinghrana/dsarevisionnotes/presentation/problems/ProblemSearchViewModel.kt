package com.amitsinghrana.dsarevisionnotes.presentation.problems

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProblemSearchViewModel(
    private val repository: NotesRepository
) : ViewModel() {
    private val internalState = MutableStateFlow(ProblemSearchUiState())
    val uiState: StateFlow<ProblemSearchUiState> = internalState.asStateFlow()

    init {
        loadProblemList(forceRefresh = false)
    }

    fun updateQuery(query: String) {
        internalState.update {
            it.copy(
                query = query,
                matches = rankMatches(query, it.questions)
            )
        }
    }

    fun refresh() = loadProblemList(forceRefresh = true)

    private fun loadProblemList(forceRefresh: Boolean) {
        viewModelScope.launch {
            internalState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getProblemSearchIndex(forceRefresh)) {
                is AppResult.Success -> {
                    val query = internalState.value.query
                    internalState.update {
                        it.copy(
                            isLoading = false,
                            isFromCache = result.fromCache,
                            tag = result.data.tag,
                            total = result.data.total,
                            updatedAt = result.data.updatedAt,
                            fetchedAt = result.data.fetchedAt,
                            questions = result.data.questions,
                            matches = rankMatches(query, result.data.questions),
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

    private fun rankMatches(query: String, questions: List<String>): List<String> {
        val normalizedQuery = query.normalizeSearch()
        if (normalizedQuery.isBlank()) {
            return questions.take(MAX_RESULTS)
        }

        val queryParts = normalizedQuery.split(" ").filter { it.isNotBlank() }
        return questions
            .mapNotNull { question ->
                val normalizedQuestion = question.normalizeSearch()
                val score = scoreMatch(normalizedQuery, queryParts, normalizedQuestion)
                if (score > 0) question to score else null
            }
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }
                    .thenBy { it.first.length }
                    .thenBy { it.first }
            )
            .map { it.first }
            .take(MAX_RESULTS)
    }

    private fun scoreMatch(query: String, queryParts: List<String>, question: String): Int {
        val numberPrefix = question.substringBefore(" ")
        return when {
            question == query -> 1000
            numberPrefix == query -> 950
            question.startsWith(query) -> 900
            question.contains(query) -> 750
            queryParts.all { question.contains(it) } -> 600 + queryParts.sumOf { it.length }
            queryParts.any { part -> question.split(" ").any { it.startsWith(part) } } -> 350
            isSubsequence(query, question) -> 150
            else -> 0
        }
    }

    private fun String.normalizeSearch(): String =
        lowercase()
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    private fun isSubsequence(query: String, value: String): Boolean {
        if (query.length < 3) return false
        var queryIndex = 0
        for (char in value) {
            if (queryIndex < query.length && char == query[queryIndex]) {
                queryIndex++
            }
        }
        return queryIndex == query.length
    }

    private companion object {
        const val MAX_RESULTS = 50
    }
}
