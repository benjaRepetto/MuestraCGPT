package com.example.nutriapp.viewmodel

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "settings")

class ThemeViewModel(private val context: Context) : ViewModel() {
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    init {
        viewModelScope.launch {
            context.dataStore.data.map { preferences ->
                preferences[darkModeKey] ?: false
            }.collect { darkMode ->
                _isDarkMode.value = darkMode
            }
        }
    }

    fun toggleTheme() = viewModelScope.launch {
        context.dataStore.edit { preferences ->
            val current = preferences[darkModeKey] ?: false
            preferences[darkModeKey] = !current
        }
    }
}
