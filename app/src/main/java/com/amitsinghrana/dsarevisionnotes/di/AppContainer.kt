package com.amitsinghrana.dsarevisionnotes.di

import android.content.Context
import com.amitsinghrana.dsarevisionnotes.data.local.AppDatabase
import com.amitsinghrana.dsarevisionnotes.data.local.SettingsDataStore
import com.amitsinghrana.dsarevisionnotes.data.remote.network.NetworkModule
import com.amitsinghrana.dsarevisionnotes.data.repository.NotesRepositoryImpl
import com.amitsinghrana.dsarevisionnotes.domain.repository.NotesRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)
    private val api = NetworkModule.createApi()

    val settingsDataStore = SettingsDataStore(context)

    val notesRepository: NotesRepository = NotesRepositoryImpl(
        api = api,
        noteDao = database.noteDao(),
        problemSearchDao = database.problemSearchDao()
    )
}
