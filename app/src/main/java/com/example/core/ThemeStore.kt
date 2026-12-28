package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.eduSpherePrefs: DataStore<Preferences> by preferencesDataStore(name = "edusphere_prefs")

class ThemeStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")

    val themePreference: Flow<ThemePreference> = context.eduSpherePrefs.data.map { prefs ->
        ThemePreference.fromStored(prefs[themeKey])
    }

    suspend fun setTheme(preference: ThemePreference) {
        context.eduSpherePrefs.edit { prefs ->
            prefs[themeKey] = preference.name
        }
    }
}
