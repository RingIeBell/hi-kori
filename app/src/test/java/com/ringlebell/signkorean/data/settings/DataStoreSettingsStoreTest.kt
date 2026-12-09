package com.ringlebell.signkorean.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ringlebell.signkorean.domain.AppSettings
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.TextSizeOption
import com.ringlebell.signkorean.domain.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.io.path.createTempDirectory

class DataStoreSettingsStoreTest {
    @Test
    fun defaultsMatchPrototypeAndSettingsSurviveStoreRecreation(): Unit = runBlocking {
        val directory = createTempDirectory("sign-korean-settings-").toFile()
        val file = File(directory, "settings.preferences_pb")
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val firstDataStore = createDataStore(file, firstScope)
        val firstStore = DataStoreSettingsStore(firstDataStore)

        assertEquals(AppSettings(), firstStore.settings.first())
        val chosen = AppSettings(
            language = LocaleTag.from("ja"),
            autoPlayPronunciation = true,
            soundEffects = false,
            reduceMotion = true,
            textSize = TextSizeOption.LARGE,
            hasCompletedOnboarding = true,
            themeMode = ThemeMode.DARK,
            collectionGridColumns = 2,
        )
        firstStore.update(chosen)
        assertEquals(chosen, firstStore.settings.first())

        firstScope.cancel()
        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val secondStore = DataStoreSettingsStore(createDataStore(file, secondScope))
        assertEquals(chosen, secondStore.settings.first())
        secondScope.cancel()
        directory.deleteRecursively()
        Unit
    }

    @Test
    fun invalidStoredLocaleAndTextSizeFallBackToSafeDefaults(): Unit = runBlocking {
        val directory = createTempDirectory("sign-korean-settings-invalid-").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dataStore = createDataStore(File(directory, "settings.preferences_pb"), scope)
        dataStore.edit {
            it[stringPreferencesKey("language")] = "en--US"
            it[stringPreferencesKey("text_size")] = "HUGE"
            it[stringPreferencesKey("theme_mode")] = "NEON"
            it[androidx.datastore.preferences.core.intPreferencesKey("collection_grid_columns")] = 7
        }
        val settings = DataStoreSettingsStore(dataStore).settings.first()
        assertEquals(LocaleTag.from("en"), settings.language)
        assertEquals(TextSizeOption.NORMAL, settings.textSize)
        assertEquals(ThemeMode.LIGHT, settings.themeMode)
        assertEquals(3, settings.collectionGridColumns)
        scope.cancel()
        directory.deleteRecursively()
        Unit
    }

    private fun createDataStore(file: File, scope: CoroutineScope): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = scope,
            produceFile = { file },
        )
}
