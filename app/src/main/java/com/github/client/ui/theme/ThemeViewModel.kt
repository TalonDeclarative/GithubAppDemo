package com.github.client.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.client.data.local.MMKVManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

class ThemeViewModel(private val context: Context) : ViewModel() {
    private val DARK_THEME_KEY = "dark_theme"
    private val MMKV_ID = "theme_preferences"

    var isDarkTheme by mutableStateOf(false)
        private set

    val darkThemeFlow: Flow<Boolean> = flow {
        val isDark = MMKVManager.getMMKV(MMKV_ID).getBoolean(DARK_THEME_KEY, false)
        emit(isDark)
    }

    init {
        loadThemePreference()
    }

    private fun loadThemePreference() {
        viewModelScope.launch {
            darkThemeFlow.collect {
                isDarkTheme = it
            }
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val newThemeValue = !isDarkTheme
            MMKVManager.getMMKV(MMKV_ID).putBoolean(DARK_THEME_KEY, newThemeValue)
            isDarkTheme = newThemeValue
        }
    }
}