package com.amitsinghrana.dsarevisionnotes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY cached_at DESC LIMIT :limit")
    suspend fun latest(limit: Int = 50): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE tag = :tag ORDER BY cached_at DESC LIMIT :limit")
    suspend fun latestByTag(tag: String, limit: Int = 50): List<NoteEntity>

    @Query("SELECT DISTINCT file_name FROM notes WHERE tag = :tag ORDER BY file_name")
    suspend fun fileNamesByTag(tag: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id NOT IN (SELECT id FROM notes ORDER BY cached_at DESC LIMIT :keep)")
    suspend fun trim(keep: Int = 100)
}
