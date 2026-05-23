package com.amitsinghrana.dsarevisionnotes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class ProblemSearchDao {
    @Query("SELECT * FROM problem_list_cache WHERE tag = :tag LIMIT 1")
    abstract suspend fun cacheInfo(tag: String): ProblemListCacheEntity?

    @Query("SELECT * FROM problem_questions WHERE tag = :tag ORDER BY question")
    abstract suspend fun questions(tag: String): List<ProblemSearchEntity>

    @Query("DELETE FROM problem_questions WHERE tag = :tag")
    abstract suspend fun clearQuestions(tag: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertCacheInfo(cache: ProblemListCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertQuestions(questions: List<ProblemSearchEntity>)

    @Transaction
    open suspend fun replace(tag: String, cache: ProblemListCacheEntity, questions: List<ProblemSearchEntity>) {
        clearQuestions(tag)
        insertCacheInfo(cache)
        insertQuestions(questions)
    }
}
