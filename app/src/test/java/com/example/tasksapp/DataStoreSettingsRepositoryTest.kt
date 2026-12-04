package com.example.tasksapp

import com.example.tasksapp.data.repository.DataStoreSettingsRepository
import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.fake.FakePreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DataStoreSettingsRepositoryTest {

    @Test
    fun selectedDate_isSavedAndRestored() = runTest {
        val repository = DataStoreSettingsRepository(FakePreferencesDataStore())
        val date = LocalDate.of(2026, 12, 31)

        repository.setSelectedDate(date)

        assertEquals(date, repository.selectedDate.first())
    }

    @Test
    fun sortOrder_isSavedAndRestored() = runTest {
        val repository = DataStoreSettingsRepository(FakePreferencesDataStore())

        assertEquals(SortOrder.DATE_ASC, repository.sortOrder.first())

        repository.setSortOrder(SortOrder.ALPHABETICAL)

        assertEquals(SortOrder.ALPHABETICAL, repository.sortOrder.first())
    }
}
