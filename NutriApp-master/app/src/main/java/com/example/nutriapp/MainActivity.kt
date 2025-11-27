package com.example.nutriapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.nutriapp.data.local.AppDatabase
import com.example.nutriapp.data.repository.PatientRepository
import com.example.nutriapp.ui.navigation.NutriAppNav
import com.example.nutriapp.ui.theme.NutriAppTheme
import com.example.nutriapp.viewmodel.AuthViewModel
import com.example.nutriapp.viewmodel.PatientViewModel
import com.example.nutriapp.viewmodel.ThemeViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Base de datos local Room
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "nutriapp.db"
        ).fallbackToDestructiveMigration().build()

        // Repositorio
        val repo = PatientRepository(db.patientDao(), db.weightHistoryDao())

        setContent {
            // ViewModels
            val patientVm: PatientViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PatientViewModel(repo) as T
                }
            })

            val authVm: AuthViewModel = viewModel()

            val themeVm: ThemeViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ThemeViewModel(applicationContext) as T
                }
            })

            val isDarkMode by themeVm.isDarkMode.collectAsState()

            NutriAppTheme(darkTheme = isDarkMode) {
                NutriAppNav(
                    patientVm = patientVm,
                    authVm = authVm,
                    themeVm = themeVm
                )
            }
        }
    }
}
