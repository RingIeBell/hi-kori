package com.ringlebell.signkorean.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ringlebell.signkorean.domain.AppSettings
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.TextSizeOption
import com.ringlebell.signkorean.domain.ThemeMode
import com.ringlebell.signkorean.domain.port.SettingsStore
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreSettingsStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsStore {
    override val settings: Flow<AppSettings> = dataStore.data.map(::decode)

    override suspend fun update(settings: AppSettings) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE] = settings.language.value
            preferences[AUTO_PLAY] = settings.autoPlayPronunciation
            preferences[SOUND_EFFECTS] = settings.soundEffects
            preferences[REDUCE_MOTION] = settings.reduceMotion
            preferences[TEXT_SIZE] = settings.textSize.name
            preferences[THEME_MODE] = settings.themeMode.name
            preferences[COLLECTION_GRID_COLUMNS] = settings.collectionGridColumns.coerceIn(2, 3)
            preferences[ONBOARDING_COMPLETE] = settings.hasCompletedOnboarding
        }
    }

    private fun decode(preferences: Preferences): AppSettings {
        val locale = preferences[LANGUAGE]
            ?.let { runCatching { LocaleTag.from(it) }.getOrNull() }
            ?: LocaleTag.from("en")
        val textSize = preferences[TEXT_SIZE]
            ?.let { value -> TextSizeOption.entries.firstOrNull { it.name == value } }
            ?: TextSizeOption.NORMAL
        val themeMode = preferences[THEME_MODE]
            ?.let { value -> ThemeMode.entries.firstOrNull { it.name == value } }
            ?: ThemeMode.LIGHT
        return AppSettings(
            language = locale,
            autoPlayPronunciation = preferences[AUTO_PLAY] ?: false,
            soundEffects = preferences[SOUND_EFFECTS] ?: true,
            reduceMotion = preferences[REDUCE_MOTION] ?: false,
            textSize = textSize,
            themeMode = themeMode,
            collectionGridColumns = preferences[COLLECTION_GRID_COLUMNS]
                ?.takeIf { it in 2..3 }
                ?: 3,
            hasCompletedOnboarding = preferences[ONBOARDING_COMPLETE] ?: false,
        )
    }

    private companion object {
        val LANGUAGE = stringPreferencesKey("language")
        val AUTO_PLAY = booleanPreferencesKey("auto_play_pronunciation")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLLECTION_GRID_COLUMNS = intPreferencesKey("collection_grid_columns")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("has_completed_onboarding")
    }
}
