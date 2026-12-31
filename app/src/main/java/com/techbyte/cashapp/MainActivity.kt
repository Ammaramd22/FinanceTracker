package com.techbyte.cashapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techbyte.cashapp.ui.CashAppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CashApplication
        setContent {
            val darkTheme by app.settingsStore.darkTheme.collectAsStateWithLifecycle(initialValue = false)
            CashAppRoot(app = app, darkTheme = darkTheme)
        }
    }
}
