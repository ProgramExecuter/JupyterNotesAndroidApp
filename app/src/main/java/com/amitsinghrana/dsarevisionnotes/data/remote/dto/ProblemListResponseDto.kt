package com.amitsinghrana.dsarevisionnotes.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProblemListResponseDto(
    @SerializedName("tag") val tag: String?,
    @SerializedName("total") val total: Int?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("questions") val questions: List<String>?
)
