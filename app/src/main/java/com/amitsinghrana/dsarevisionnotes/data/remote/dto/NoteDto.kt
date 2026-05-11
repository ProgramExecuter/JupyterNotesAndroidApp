package com.amitsinghrana.dsarevisionnotes.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NoteDto(
    @SerializedName("tag") val tag: String?,
    @SerializedName("file_name") val fileName: String?,
    @SerializedName("file_path") val filePath: String?,
    @SerializedName("cell_index") val cellIndex: Int?,
    @SerializedName("content") val content: String?,
    @SerializedName("html") val html: String?,
    @SerializedName("updated_at") val updatedAt: String?
)
