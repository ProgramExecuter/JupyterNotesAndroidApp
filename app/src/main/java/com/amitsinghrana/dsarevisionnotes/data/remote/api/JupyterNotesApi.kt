package com.amitsinghrana.dsarevisionnotes.data.remote.api

import com.amitsinghrana.dsarevisionnotes.data.remote.dto.RandomNotesResponseDto
import com.amitsinghrana.dsarevisionnotes.data.remote.dto.ProblemStatsDto
import com.amitsinghrana.dsarevisionnotes.data.remote.dto.ProblemListResponseDto
import com.google.gson.JsonElement
import retrofit2.http.GET
import retrofit2.http.Query

interface JupyterNotesApi {
    @GET("random")
    suspend fun randomNotes(
        @Query("tag") tag: String? = null,
        @Query("count") count: Int = 10
    ): RandomNotesResponseDto

    @GET("specific")
    suspend fun specificNotes(
        @Query("file") file: String,
        @Query("count") count: Int,
        @Query("pattern") pattern: String,
        @Query("startIdx") startIdx: Int? = null
    ): JsonElement

    @GET("files")
    suspend fun files(
        @Query("tag") tag: String
    ): JsonElement

    @GET("tags")
    suspend fun tags(): JsonElement

    @GET("stats")
    suspend fun stats(): ProblemStatsDto

    @GET("problemList")
    suspend fun problemList(): ProblemListResponseDto
}
