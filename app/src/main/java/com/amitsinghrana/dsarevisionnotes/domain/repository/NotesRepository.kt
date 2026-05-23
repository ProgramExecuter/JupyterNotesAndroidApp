package com.amitsinghrana.dsarevisionnotes.domain.repository

import com.amitsinghrana.dsarevisionnotes.domain.model.Note
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemSearchIndex
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemStats
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult

interface NotesRepository {
    suspend fun getRandomNotes(tag: String?, count: Int): AppResult<List<Note>>
    suspend fun getSpecificNotes(fileName: String, count: Int, pattern: String, startIdx: Int?): AppResult<List<Note>>
    suspend fun getFiles(tag: String): AppResult<List<String>>
    suspend fun getTags(): AppResult<List<String>>
    suspend fun getStats(): AppResult<ProblemStats>
    suspend fun getProblemSearchIndex(forceRefresh: Boolean = false): AppResult<ProblemSearchIndex>
    suspend fun getCachedNotes(): List<Note>
}
