package com.amitsinghrana.dsarevisionnotes.data.repository

import com.amitsinghrana.dsarevisionnotes.data.local.NoteDao
import com.amitsinghrana.dsarevisionnotes.data.local.ProblemListCacheEntity
import com.amitsinghrana.dsarevisionnotes.data.local.ProblemSearchDao
import com.amitsinghrana.dsarevisionnotes.data.local.ProblemSearchEntity
import com.amitsinghrana.dsarevisionnotes.data.mapper.toDomain
import com.amitsinghrana.dsarevisionnotes.data.mapper.toEntity
import com.amitsinghrana.dsarevisionnotes.data.remote.api.JupyterNotesApi
import com.amitsinghrana.dsarevisionnotes.data.remote.dto.NoteDto
import com.amitsinghrana.dsarevisionnotes.domain.model.Note
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemSearchIndex
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemStats
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository
import com.amitsinghrana.dsarevisionnotes.domain.util.AppResult
import com.google.gson.Gson
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class NotesRepositoryImpl(
    private val api: JupyterNotesApi,
    private val noteDao: NoteDao,
    private val problemSearchDao: ProblemSearchDao
) : NotesRepository {
    private val gson = Gson()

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

    override suspend fun getSpecificNotes(
        fileName: String,
        count: Int,
        pattern: String,
        startIdx: Int?
    ): AppResult<List<Note>> = withContext(Dispatchers.IO) {
        try {
            val noteDtos = api.specificNotes(
                file = fileName,
                count = count,
                pattern = pattern,
                startIdx = startIdx.takeIf { pattern == SPECIFIC_PATTERN }
            ).parseNotes()

            if (noteDtos.isEmpty()) {
                AppResult.Error("No note found for $fileName.")
            } else {
                val now = System.currentTimeMillis()
                val entities = noteDtos.map { it.toEntity(now) }
                noteDao.upsertAll(entities)
                noteDao.trim()
                AppResult.Success(entities.map { it.toDomain() })
            }
        } catch (error: Exception) {
            AppResult.Error(error.toUserMessage())
        }
    }

    override suspend fun getFiles(tag: String): AppResult<List<String>> = withContext(Dispatchers.IO) {
        try {
            val files = api.files(tag = tag)
                .parseFiles(tag)
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
            AppResult.Success(files.ifEmpty { noteDao.fileNamesByTag(tag) })
        } catch (error: Exception) {
            val cached = noteDao.fileNamesByTag(tag)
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

    override suspend fun getProblemSearchIndex(forceRefresh: Boolean): AppResult<ProblemSearchIndex> =
        withContext(Dispatchers.IO) {
            val cached = problemSearchDao.cacheInfo(PROBLEM_LIST_TAG)
            val cachedQuestions = problemSearchDao.questions(PROBLEM_LIST_TAG)
            val now = System.currentTimeMillis()

            if (!forceRefresh && cached != null && cachedQuestions.isNotEmpty() && now - cached.fetchedAt < ONE_DAY_MS) {
                return@withContext AppResult.Success(cached.toDomain(cachedQuestions.map { it.question }))
            }

            try {
                val response = api.problemList()
                val tag = response.tag.orEmpty().ifBlank { PROBLEM_LIST_TAG }
                val questions = response.questions.orEmpty()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                val cacheInfo = ProblemListCacheEntity(
                    tag = tag,
                    total = response.total ?: questions.size,
                    updatedAt = response.updatedAt.orEmpty(),
                    fetchedAt = now
                )
                val questionEntities = questions.map { question ->
                    ProblemSearchEntity(
                        question = question,
                        tag = tag,
                        cachedAt = now
                    )
                }
                problemSearchDao.replace(tag, cacheInfo, questionEntities)
                AppResult.Success(cacheInfo.toDomain(questions))
            } catch (error: Exception) {
                if (cached != null && cachedQuestions.isNotEmpty()) {
                    AppResult.Success(cached.toDomain(cachedQuestions.map { it.question }), fromCache = true)
                } else {
                    AppResult.Error(error.toUserMessage())
                }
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

    private fun JsonElement.parseFiles(tag: String): List<String> {
        val array = when {
            isJsonArray -> asJsonArray
            isJsonObject && asJsonObject.has("files") -> asJsonObject.getAsJsonArray("files")
            isJsonObject && asJsonObject.has("file_names") -> asJsonObject.getAsJsonArray("file_names")
            isJsonObject && asJsonObject.has("notebooks") -> asJsonObject.getAsJsonArray("notebooks")
            isJsonObject && asJsonObject.has("data") -> asJsonObject.getAsJsonArray("data")
            isJsonObject && asJsonObject.has("value") -> asJsonObject.getAsJsonArray("value")
            isJsonObject && asJsonObject.has(tag) -> asJsonObject.getAsJsonArray(tag)
            else -> return emptyList()
        }
        return array.mapNotNull { element ->
            when {
                element.isJsonPrimitive -> element.asString
                element.isJsonObject && element.asJsonObject.has("file_name") ->
                    element.asJsonObject.get("file_name").asString
                element.isJsonObject && element.asJsonObject.has("name") ->
                    element.asJsonObject.get("name").asString
                else -> null
            }
        }
    }

    private fun JsonElement.parseNotes(): List<NoteDto> {
        return when {
            isJsonArray -> asJsonArray.map { gson.fromJson(it, NoteDto::class.java) }
            isJsonObject && asJsonObject.has("notes") ->
                asJsonObject.getAsJsonArray("notes").map {
                    gson.fromJson(it, NoteDto::class.java)
                }
            isJsonObject && asJsonObject.has("cells") ->
                asJsonObject.getAsJsonArray("cells").map {
                    gson.fromJson(it, NoteDto::class.java)
                }
            isJsonObject && asJsonObject.has("results") ->
                asJsonObject.getAsJsonArray("results").map {
                    gson.fromJson(it, NoteDto::class.java)
                }
            isJsonObject && asJsonObject.has("note") ->
                listOf(gson.fromJson(asJsonObject.get("note"), NoteDto::class.java))
            isJsonObject && asJsonObject.has("cell") ->
                listOf(gson.fromJson(asJsonObject.get("cell"), NoteDto::class.java))
            isJsonObject && asJsonObject.has("current") ->
                listOf(gson.fromJson(asJsonObject.get("current"), NoteDto::class.java))
            isJsonObject && asJsonObject.has("data") ->
                listOf(gson.fromJson(asJsonObject.get("data"), NoteDto::class.java))
            isJsonObject -> listOf(gson.fromJson(this, NoteDto::class.java))
            else -> emptyList()
        }
    }

    private fun ProblemListCacheEntity.toDomain(questions: List<String>): ProblemSearchIndex =
        ProblemSearchIndex(
            tag = tag,
            total = total,
            updatedAt = updatedAt,
            fetchedAt = fetchedAt,
            questions = questions
        )

    private companion object {
        const val ALL_TAGS = "All Tags"
        const val SPECIFIC_PATTERN = "specific"
        const val PROBLEM_LIST_TAG = "DSA"
        const val ONE_DAY_MS = 24 * 60 * 60 * 1000L
    }
}
