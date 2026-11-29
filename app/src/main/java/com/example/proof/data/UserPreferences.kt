package com.example.proof.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {
    companion object {
        val IS_PRO = booleanPreferencesKey("is_pro")
        val LANGUAGE = stringPreferencesKey("language") // "ru", "en", "zh"
        const val FREE_HABIT_LIMIT = 2
    }

    val isPro: Flow<Boolean> = context.dataStore.data.map { it[IS_PRO] ?: false }

    /** null — язык ещё не выбран (первый запуск) */
    val language: Flow<String?> = context.dataStore.data.map { it[LANGUAGE] }

    suspend fun setPro(value: Boolean) {
        context.dataStore.edit { it[IS_PRO] = value }
    }

    suspend fun setLanguage(tag: String) {
        context.dataStore.edit { it[LANGUAGE] = tag }
    }
}