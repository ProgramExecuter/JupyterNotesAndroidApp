package com.amitsinghrana.dsarevisionnotes.data.repository

import com.amitsinghrana.dsarevisionnotes.data.local.NoteDao
import com.amitsinghrana.dsarevisionnotes.data.mapper.toDomain
import com.amitsinghrana.dsarevisionnotes.data.mapper.toEntity
import com.amitsinghrana.dsarevisionnotes.data.remote.api.JupyterNotesApi
import com.amitsinghrana.dsarevisionnotes.domain.model.Note
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemStats
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class NotesRepositoryImpl(
    private val api: JupyterNotesApi,
    private val noteDao: NoteDao
) : NotesRepository {
    override suspend fun getRandomNotes(tag: String?, count: Int): AppResult<List<Note>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.randomNotes(tag = tag?.takeUnless { it == ALL_TAGS }, count = count)
                val entities = response.notes.map { it.toEntity(System.currentTimeMillis()) }
                noteDao.upsertAll(entities)
                noteDao.trim()
                AppResult.Success(entities.map { it.toDomain() })
            } catch (error: Exception) {
                val cached = if (tag.isNullOrBlank()) {
                    noteDao.latest(count)
                } else {
                    noteDao.latestByTag(tag, count)
                }.map { it.toDomain() }
                if (cached.isNotEmpty()) {
                    AppResult.Success(cached, fromCache = true)
                } else {
                    AppResult.Error(error.toUserMessage())
                }
            }
        }

    override suspend fun getTags(): AppResult<List<String>> = withContext(Dispatchers.IO) {
        try {
            AppResult.Success(api.tags().parseTags().filter { it.isNotBlank() }.distinct().sorted())
        } catch (error: Exception) {
            AppResult.Error(error.toUserMessage())
        }
    }

    override suspend fun getStats(): AppResult<ProblemStats> = withContext(Dispatchers.IO) {
        try {
            AppResult.Success(api.stats().toDomain())
        } catch (error: Exception) {
            AppResult.Error(error.toUserMessage())
        }
    }

    override suspend fun getCachedNotes(): List<Note> = withContext(Dispatchers.IO) {
        noteDao.latest().map { it.toDomain() }
    }

    private fun Exception.toUserMessage(): String = when (this) {
        is IOException -> "Could not reach the notes API. Check your connection and try again."
        is HttpException -> "The notes API returned ${code()}. Please try again in a moment."
        else -> message ?: "Something went wrong while loading notes."
    }

    private fun JsonElement.parseTags(): List<String> {
        val array = when {
            isJsonArray -> asJsonArray
            isJsonObject && asJsonObject.has("tags") -> asJsonObject.getAsJsonArray("tags")
            isJsonObject && asJsonObject.has("value") -> asJsonObject.getAsJsonArray("value")
            else -> return emptyList()
        }
        return array.mapNotNull { element ->
            element.takeIf { it.isJsonPrimitive }?.asString
        }
    }

    private companion object {
        const val ALL_TAGS = "All Tags"
    }
}
