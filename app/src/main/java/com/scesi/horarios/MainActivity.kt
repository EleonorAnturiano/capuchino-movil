package com.scesi.horarios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.scesi.horarios.core.database.HorariosDatabase
import com.scesi.horarios.core.datastore.PreferencesManager
import com.scesi.horarios.ui.navigation.AppNavigation
import com.scesi.horarios.ui.theme.HorariosTheme

class MainActivity : ComponentActivity() {
    private lateinit var database: HorariosDatabase
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = HorariosDatabase.getDatabase(applicationContext)
        preferencesManager = PreferencesManager(applicationContext)

        setContent {
            val theme by preferencesManager.themeFlow.collectAsState(initial = "system")
            val darkTheme = when (theme) {
                "light" -> false
                "dark" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            HorariosTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        database = database,
                        preferencesManager = preferencesManager
                    )
                }
            }
        }
    }
}
