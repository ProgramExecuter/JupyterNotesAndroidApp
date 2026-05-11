package com.amitsinghrana.dsarevisionnotes.data.mapper

import com.amitsinghrana.dsarevisionnotes.data.local.NoteEntity
import com.amitsinghrana.dsarevisionnotes.data.remote.dto.NoteDto
import com.amitsinghrana.dsarevisionnotes.domain.model.Note

fun NoteDto.toEntity(now: Long): NoteEntity {
    val safeTag = tag.orEmpty().ifBlank { "Untagged" }
    val safeFileName = fileName.orEmpty().ifBlank { "Notebook" }
    val safeCellIndex = cellIndex ?: 0
    val safeUpdatedAt = updatedAt.orEmpty()
    val noteId = listOf(safeTag, safeFileName, filePath.orEmpty(), safeCellIndex, content.orEmpty())
        .joinToString("|")
        .hashCode()
        .toString()

    return NoteEntity(
        id = noteId,
        tag = safeTag,
        fileName = safeFileName,
        filePath = filePath.orEmpty(),
        cellIndex = safeCellIndex,
        content = content.orEmpty(),
        html = html,
        updatedAt = safeUpdatedAt,
        cachedAt = now
    )
}

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    tag = tag,
    fileName = fileName,
    filePath = filePath,
    cellIndex = cellIndex,
    content = content,
    html = html,
    updatedAt = updatedAt
)
