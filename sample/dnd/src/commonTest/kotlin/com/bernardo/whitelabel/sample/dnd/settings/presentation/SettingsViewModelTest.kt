package com.bernardo.whitelabel.sample.dnd.settings.presentation

import com.bernardo.whitelabel.sample.dnd.common.FakeSettingsRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheStoredThemeMode() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(FakeSettingsRepository(ThemeMode.Dark))
        advanceUntilIdle()

        assertEquals(ThemeMode.Dark, viewModel.state.value.themeMode)
    }

    @Test
    fun selectingAThemeModeStoresItAndUpdatesTheState() = runTest(dispatcher) {
        val settings = FakeSettingsRepository()
        val viewModel = SettingsViewModel(settings)
        advanceUntilIdle()

        viewModel.onAction(SettingsAction.ThemeModeSelected(ThemeMode.Light))
        advanceUntilIdle()

        assertEquals(ThemeMode.Light, settings.current)
        assertEquals(ThemeMode.Light, viewModel.state.value.themeMode)
    }
}
