package com.amalkphilip.scrollbane.feature.onboarding

import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.model.PermissionsState
import com.amalkphilip.scrollbane.core.domain.model.UserPreferences
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import com.amalkphilip.scrollbane.core.domain.repository.PermissionRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val permissionRepo: PermissionRepository = mockk(relaxed = true)
    private val appRepo: InstalledAppRepository = mockk()
    private val prefsRepo: UserPreferencesRepository = mockk(relaxed = true)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { permissionRepo.checkAll() } returns PermissionsState(usageAccess = true, accessibility = false)
        every { prefsRepo.preferences } returns flowOf(UserPreferences())
        coEvery { appRepo.getLaunchableApps(false) } returns
            listOf(
                InstalledApp("com.instagram.android", "Instagram", false),
                InstalledApp("com.google.android.youtube", "YouTube", false),
            )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `clicking accessibility when disabled shows prominent disclosure first`() =
        runTest {
            val vm = OnboardingViewModel(permissionRepo, appRepo, prefsRepo)
            advanceUntilIdle()

            vm.onPermissionClick(AppPermission.ACCESSIBILITY)
            assertTrue(vm.uiState.value.showAccessibilityDisclosure)
            verify(exactly = 0) { permissionRepo.openPermissionSettings(AppPermission.ACCESSIBILITY) }

            vm.confirmAccessibilityDisclosure()
            assertFalse(vm.uiState.value.showAccessibilityDisclosure)
            verify(exactly = 1) { permissionRepo.openPermissionSettings(AppPermission.ACCESSIBILITY) }
        }

    @Test
    fun `app picker filters, selects, and persists on finish`() =
        runTest {
            val vm = OnboardingViewModel(permissionRepo, appRepo, prefsRepo)
            vm.goToStep(OnboardingStep.APP_PICKER)
            advanceUntilIdle()

            assertEquals(2, vm.uiState.value.filteredApps.size)
            vm.updateSearchQuery("insta")
            assertEquals(1, vm.uiState.value.filteredApps.size)

            vm.selectAllFiltered()
            assertEquals(setOf("com.instagram.android"), vm.uiState.value.selectedPackages)

            var completedCalled = false
            vm.finishOnboarding { completedCalled = true }
            advanceUntilIdle()

            assertTrue(completedCalled)
            coVerify { prefsRepo.setBlockedPackages(setOf("com.instagram.android")) }
            coVerify { prefsRepo.setOnboardingCompleted(true) }
        }
}
