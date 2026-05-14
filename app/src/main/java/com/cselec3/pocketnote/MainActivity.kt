package com.cselec3.pocketnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.cselec3.pocketnote.ui.navigation.AppNavigation
import com.cselec3.pocketnote.ui.theme.PocketNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PocketNoteTheme {
                AppNavigation()
            }
        }
    }
}