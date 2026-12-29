package com.ilsecondodasinistra.lancette.ui

import android.app.Application
import com.ilsecondodasinistra.lancette.TimeChangeCalculator
import com.ilsecondodasinistra.lancette.repository.InMemorySettingsRepository
import com.ilsecondodasinistra.lancette.usecase.GetSettingsUseCase
import com.ilsecondodasinistra.lancette.usecase.GetTimeChangesUseCase
import com.ilsecondodasinistra.lancette.usecase.SetSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repo = InMemorySettingsRepository()

    /** I giorni X e Y come erano salvati a ogni riprogrammazione degli allarmi. */
    private val rescheduledWith = mutableListOf<Pair<Int, Int>>()
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        viewModel = SettingsViewModel(
            Application(),
            GetSettingsUseCase(repo),
            SetSettingsUseCase(repo),
            GetTimeChangesUseCase(TimeChangeCalculator()),
            rescheduleAlarms = { rescheduledWith += repo.getX() to repo.getY() }
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `load exposes default X and Y`() = runTest(dispatcher) {
        viewModel.load()
        advanceUntilIdle()
        assertEquals(5, viewModel.x.value)
        assertEquals(10, viewModel.y.value)
        assertNotNull(viewModel.nextScheduledX.value)
    }

    @Test
    fun `setX and setY are saved before the alarms are set again`() = runTest(dispatcher) {
        viewModel.load()
        advanceUntilIdle()
        viewModel.setX(7)
        advanceUntilIdle()
        assertEquals(7, viewModel.x.value)
        viewModel.setY(12)
        advanceUntilIdle()
        assertEquals(12, viewModel.y.value)
        assertEquals(listOf(7 to 10, 7 to 12), rescheduledWith)
    }

    @Test
    fun `a notification turned off has no next time`() = runTest(dispatcher) {
        viewModel.load()
        advanceUntilIdle()
        viewModel.setNotifyXEnabled(false)
        advanceUntilIdle()
        assertNull(viewModel.nextScheduledX.value)
        assertNotNull(viewModel.nextScheduledY.value)
    }
}
