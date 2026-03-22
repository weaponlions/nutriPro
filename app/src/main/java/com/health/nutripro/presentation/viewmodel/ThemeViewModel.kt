package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.SettingsRepository
import com.health.nutripro.ui.theme.ThemeMode
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NutriProDatabase.getInstance(application)
    private val repo = SettingsRepository(db.settingsDao())

    val themeMode: StateFlow<ThemeMode> = repo.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.NEON_NIGHT)

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            repo.setTheme(mode)
        }
    }
}
