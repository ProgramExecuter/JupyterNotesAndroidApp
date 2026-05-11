package com.amitsinghrana.dsarevisionnotes.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProblemStatsDto(
    @SerializedName("easy") val easy: Int?,
    @SerializedName("medium") val medium: Int?,
    @SerializedName("hard") val hard: Int?,
    @SerializedName("total") val total: Int?
)
