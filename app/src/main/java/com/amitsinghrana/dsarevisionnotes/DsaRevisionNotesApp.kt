package com.amitsinghrana.dsarevisionnotes

import android.app.Application
import com.amitsinghrana.dsarevisionnotes.di.AppContainer

class DsaRevisionNotesApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
