package com.ourapp.unievents

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ourapp.unievents.ui.navigation.NavGraph
import com.ourapp.unievents.ui.theme.AppTheme
import com.ourapp.unievents.ui.theme.GetEventMaterialTheme
import com.ourapp.unievents.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()

            GetEventMaterialTheme(darkTheme = isDarkMode) {
                Surface(color = AppTheme.background) {
                    NavGraph(themeViewModel = themeViewModel)
                }
            }
        }
    }
}
