package com.ilsecondodasinistra.lancette.ui

import android.app.Application
import com.ilsecondodasinistra.lancette.TimeChangeCalculator
import com.ilsecondodasinistra.lancette.repository.InMemorySettingsRepository
import com.ilsecondodasinistra.lancette.usecase.GetSettingsUseCase
import com.ilsecondodasinistra.lancette.usecase.GetTimeChangesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repo = InMemorySettingsRepository()

    /** Le notifiche globali come erano salvate a ogni riprogrammazione degli allarmi. */
    private val rescheduledWith = mutableListOf<Boolean>()
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        viewModel = MainViewModel(
            Application(),
            GetTimeChangesUseCase(TimeChangeCalculator()),
            GetSettingsUseCase(repo),
            rescheduleAlarms = { rescheduledWith += repo.isGlobalNotificationsEnabled() }
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `load exposes the time changes and whether notifications are on`() = runTest(dispatcher) {
        viewModel.load()
        advanceUntilIdle()
        assertEquals(5, viewModel.timeChanges.value?.next?.size)
        assertEquals(5, viewModel.timeChanges.value?.previous?.size)
        assertTrue(viewModel.isGlobalNotificationsEnabled.value)
        assertTrue(rescheduledWith.isEmpty())
    }

    @Test
    fun `the notifications switch is saved before the alarms are set again`() = runTest(dispatcher) {
        viewModel.load()
        advanceUntilIdle()
        viewModel.toggleGlobalNotifications()
        advanceUntilIdle()
        assertFalse(viewModel.isGlobalNotificationsEnabled.value)
        viewModel.toggleGlobalNotifications()
        advanceUntilIdle()
        assertTrue(viewModel.isGlobalNotificationsEnabled.value)
        assertEquals(listOf(false, true), rescheduledWith)
    }
}
