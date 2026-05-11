package com.amitsinghrana.dsarevisionnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.amitsinghrana.dsarevisionnotes.presentation.DsaRevisionNotesRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as DsaRevisionNotesApp).container
        setContent {
            DsaRevisionNotesRoot(container = container)
        }
    }
}
