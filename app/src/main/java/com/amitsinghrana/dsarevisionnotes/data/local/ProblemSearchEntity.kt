package com.amitsinghrana.dsarevisionnotes.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "problem_questions")
data class ProblemSearchEntity(
    @PrimaryKey val question: String,
    val tag: String,
    @ColumnInfo(name = "cached_at") val cachedAt: Long
)

@Entity(tableName = "problem_list_cache")
data class ProblemListCacheEntity(
    @PrimaryKey val tag: String,
    val total: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: String,
    @ColumnInfo(name = "fetched_at") val fetchedAt: Long
)
