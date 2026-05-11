package com.amitsinghrana.dsarevisionnotes.data.remote.api

import com.amitsinghrana.dsarevisionnotes.data.remote.dto.RandomNotesResponseDto
import com.amitsinghrana.dsarevisionnotes.data.remote.dto.ProblemStatsDto
import com.google.gson.JsonElement
import retrofit2.http.GET
import retrofit2.http.Query

interface JupyterNotesApi {
    @GET("random")
    suspend fun randomNotes(
        @Query("tag") tag: String? = null,
        @Query("count") count: Int = 10
    ): RandomNotesResponseDto

    @GET("tags")
    suspend fun tags(): JsonElement

    @GET("stats")
    suspend fun stats(): ProblemStatsDto
}
