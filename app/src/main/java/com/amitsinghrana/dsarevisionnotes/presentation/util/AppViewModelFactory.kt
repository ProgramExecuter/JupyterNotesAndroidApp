package com.amitsinghrana.dsarevisionnotes.presentation.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.amitsinghrana.dsarevisionnotes.di.AppContainer
import com.amitsinghrana.dsarevisionnotes.presentation.home.HomeViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.problems.ProblemSearchViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.settings.SettingsViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.specific.SpecificFileViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.stats.StatsViewModel

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(
            repository = container.notesRepository,
            settingsDataStore = container.settingsDataStore
        ) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(
            settingsDataStore = container.settingsDataStore
        ) as T

        modelClass.isAssignableFrom(SpecificFileViewModel::class.java) -> SpecificFileViewModel(
            repository = container.notesRepository
        ) as T

        modelClass.isAssignableFrom(ProblemSearchViewModel::class.java) -> ProblemSearchViewModel(
            repository = container.notesRepository
        ) as T

        modelClass.isAssignableFrom(StatsViewModel::class.java) -> StatsViewModel(
            repository = container.notesRepository
        ) as T

        else -> error("Unknown ViewModel: ${modelClass.name}")
    }
}
