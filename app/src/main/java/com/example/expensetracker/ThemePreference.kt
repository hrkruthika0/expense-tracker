package com.example.expensetracker

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "theme_prefs")

class ThemePreference(private val context: Context) {

    private val DARK = booleanPreferencesKey("dark_theme")

    val themeFlow: Flow<Boolean> = context.dataStore.data.map {
        it[DARK] ?: false
    }

    suspend fun saveTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK] = isDark
        }
    }
}
