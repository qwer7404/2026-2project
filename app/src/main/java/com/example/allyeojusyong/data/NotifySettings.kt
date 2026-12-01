package com.example.allyeojusyong.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notifyStore by preferencesDataStore(name = "notify_settings")

data class NotifyPrefs(val enabled: Boolean, val times: Set<String>, val snoozeMin: Int = 5)

/** 설정 화면의 알람 켜기/끄기와 알람 시점을 DataStore에 저장한다. (앱을 껐다 켜도 유지) */
object NotifySettings {
    private val ENABLED = booleanPreferencesKey("enabled")
    private val TIMES = stringSetPreferencesKey("times")
    private val SNOOZE = intPreferencesKey("snooze_min")
    private val DEFAULT_TIMES = setOf("1일 전", "3시간 전")

    fun flow(context: Context): Flow<NotifyPrefs> = context.notifyStore.data.map {
        NotifyPrefs(it[ENABLED] ?: true, it[TIMES] ?: DEFAULT_TIMES, it[SNOOZE] ?: 5)
    }

    suspend fun setEnabled(context: Context, enabled: Boolean) {
        context.notifyStore.edit { it[ENABLED] = enabled }
    }

    suspend fun toggleTime(context: Context, option: String) {
        context.notifyStore.edit {
            val cur = it[TIMES] ?: DEFAULT_TIMES
            it[TIMES] = if (option in cur) cur - option else cur + option
        }
    }

    suspend fun setSnoozeMin(context: Context, minutes: Int) {
        context.notifyStore.edit { it[SNOOZE] = minutes }
    }
}
