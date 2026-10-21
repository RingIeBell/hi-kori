package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsStore {
    val settings: Flow<AppSettings>
    suspend fun update(settings: AppSettings)
}
