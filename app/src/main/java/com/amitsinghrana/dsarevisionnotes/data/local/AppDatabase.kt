package com.amitsinghrana.dsarevisionnotes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        NoteEntity::class,
        ProblemSearchEntity::class,
        ProblemListCacheEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun problemSearchDao(): ProblemSearchDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `problem_questions` (
                        `question` TEXT NOT NULL,
                        `tag` TEXT NOT NULL,
                        `cached_at` INTEGER NOT NULL,
                        PRIMARY KEY(`question`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `problem_list_cache` (
                        `tag` TEXT NOT NULL,
                        `total` INTEGER NOT NULL,
                        `updated_at` TEXT NOT NULL,
                        `fetched_at` INTEGER NOT NULL,
                        PRIMARY KEY(`tag`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "dsa_revision_notes.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
