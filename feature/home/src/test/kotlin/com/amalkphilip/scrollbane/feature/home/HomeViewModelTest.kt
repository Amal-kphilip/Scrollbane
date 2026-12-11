package com.amalkphilip.scrollbane.feature.home

import com.amalkphilip.scrollbane.blocker.engine.SessionController
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.HomeStatsSummary
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.model.UserPreferences
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import com.amalkphilip.scrollbane.core.domain.repository.AuthRepository
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import com.amalkphilip.scrollbane.core.domain.repository.IntentionRepository
import com.amalkphilip.scrollbane.core.domain.repository.StatsRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val prefsRepo: UserPreferencesRepository = mockk(relaxed = true)
    private val sessionRepo: ActiveSessionRepository = mockk()
    private val intentionRepo: IntentionRepository = mockk(relaxed = true)
    private val statsRepo: StatsRepository = mockk()
    private val appRepo: InstalledAppRepository = mockk()
    private val controller: SessionController = mockk(relaxed = true)
    private val authRepo: AuthRepository = mockk(relaxed = true)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { prefsRepo.preferences } returns flowOf(UserPreferences(defaultDurationMinutes = 90))
        every { sessionRepo.activeSession } returns flowOf(null)
        every { statsRepo.observeHomeStats(any()) } returns flowOf(HomeStatsSummary(streakDays = 2, totalXp = 105))
        every { intentionRepo.observeIntentionsForDate(any()) } returns flowOf(emptyList())
        every { authRepo.authState } returns flowOf(AuthState.SignedOut)
        coEvery { appRepo.getLaunchableApps(false) } returns
            listOf(
                InstalledApp("com.instagram.android", "Instagram", false),
            )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `setDurationAndBeast and saveIntention delegate to repositories`() =
        runTest {
            val vm = HomeViewModel(prefsRepo, sessionRepo, intentionRepo, statsRepo, appRepo, controller, authRepo)
            vm.setBlockMode(BlockMode.ALL_APPS)
            vm.setDurationAndBeast(120, beastMode = true)
            vm.saveIntention("com.instagram.android", "Instagram", 6, 5)
            advanceUntilIdle()

            coVerify { prefsRepo.setBlockMode(BlockMode.ALL_APPS) }
            coVerify { prefsRepo.setDefaultDurationMinutes(120) }
            coVerify { prefsRepo.setBeastModeEnabled(true) }
            coVerify { intentionRepo.upsertIntention("com.instagram.android", "Instagram", 6, 5) }
            assertEquals(5, vm.uiState.value.weekDays.size)
        }
}
