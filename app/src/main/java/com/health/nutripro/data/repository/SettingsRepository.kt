package com.health.nutripro.data.repository

import com.health.nutripro.data.local.dao.SettingsDao
import com.health.nutripro.data.local.entity.SettingsEntity
import com.health.nutripro.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dao: SettingsDao) {
    val themeMode: Flow<ThemeMode> = dao.getSettings()
        .map { it?.themeMode?.let { modeStr -> 
            try { ThemeMode.valueOf(modeStr) } catch(e: Exception) { ThemeMode.NEON_NIGHT }
        } ?: ThemeMode.NEON_NIGHT }

    suspend fun setTheme(mode: ThemeMode) {
        dao.upsertSettings(SettingsEntity(themeMode = mode.name))
    }
}
