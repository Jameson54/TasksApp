package com.example.tasksapp.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.tasksapp.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val selectedDate: Flow<LocalDate> = dataStore.data.map { prefs ->
        val epochDay = prefs[LAST_DATE_KEY]
        if (epochDay != null) LocalDate.ofEpochDay(epochDay) else LocalDate.now()
    }

    override val sortOrder: Flow<SortOrder> = dataStore.data.map { prefs ->
        runCatching { SortOrder.valueOf(prefs[SORT_ORDER_KEY] ?: SortOrder.DATE_ASC.name) }
            .getOrDefault(SortOrder.DATE_ASC)
    }

    override suspend fun setSelectedDate(date: LocalDate) {
        dataStore.edit { prefs -> prefs[LAST_DATE_KEY] = date.toEpochDay() }
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { prefs -> prefs[SORT_ORDER_KEY] = sortOrder.name }
    }

    private companion object {
        val LAST_DATE_KEY = longPreferencesKey("last_selected_date")
        val SORT_ORDER_KEY = stringPreferencesKey("sort_order")
    }
}
