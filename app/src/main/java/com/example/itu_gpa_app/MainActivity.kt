package com.example.itu_gpa_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.itu_gpa_app.data.AppRepository
import com.example.itu_gpa_app.data.local.SessionStore
import com.example.itu_gpa_app.data.remote.NetworkModule
import com.example.itu_gpa_app.ui.AppRoot
import com.example.itu_gpa_app.ui.AppViewModel
import com.example.itu_gpa_app.ui.AppViewModelFactory
import com.example.itu_gpa_app.ui.theme.ITU_GPA_AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionStore = SessionStore(applicationContext)
        val network = NetworkModule(sessionStore)
        val repository = AppRepository(network.authApi, network.databaseApi, sessionStore)
        val factory = AppViewModelFactory(repository)

        setContent {
            ITU_GPA_AppTheme {
                val appViewModel: AppViewModel = viewModel(factory = factory)
                AppRoot(appViewModel)
            }
        }
    }
}
