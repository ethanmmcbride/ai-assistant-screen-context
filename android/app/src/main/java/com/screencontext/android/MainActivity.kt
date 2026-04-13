package com.screencontext.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.screencontext.android.ui.SuggestionsScreen
import com.screencontext.android.ui.theme.ScreenContextTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScreenContextTheme {
                SuggestionsScreen()
            }
        }
    }
}
