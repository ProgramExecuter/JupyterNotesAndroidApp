package com.amitsinghrana.dsarevisionnotes.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RandomNotesResponseDto(
    @SerializedName("count") val count: Int,
    @SerializedName("notes") val notes: List<NoteDto>
)
