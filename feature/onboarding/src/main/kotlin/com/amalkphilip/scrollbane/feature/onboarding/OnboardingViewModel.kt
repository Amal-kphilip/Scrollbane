package com.amalkphilip.scrollbane.feature.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.model.PermissionsState
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import com.amalkphilip.scrollbane.core.domain.repository.PermissionRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OnboardingStep {
    VALUE_PAGER,
    PERMISSIONS,
    APP_PICKER,
}

@Immutable
data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.VALUE_PAGER,
    val permissions: PermissionsState = PermissionsState(),
    val showAccessibilityDisclosure: Boolean = false,
    val apps: List<InstalledApp> = emptyList(),
    val searchQuery: String = "",
    val selectedPackages: Set<String> = emptySet(),
    val isLoadingApps: Boolean = false,
) {
    val filteredApps: List<InstalledApp>
        get() =
            if (searchQuery.isBlank()) {
                apps
            } else {
                val q = searchQuery.trim().lowercase()
                apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
            }
}

@HiltViewModel
class OnboardingViewModel
    @Inject
    constructor(
        private val permissionRepository: PermissionRepository,
        private val installedAppRepository: InstalledAppRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(OnboardingUiState())
        val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

        init {
            refreshPermissions()
            viewModelScope.launch {
                val prefs = userPreferencesRepository.preferences.first()
                _uiState.update { it.copy(selectedPackages = prefs.blockedPackages) }
            }
        }

        fun refreshPermissions() {
            val current = permissionRepository.checkAll()
            _uiState.update { it.copy(permissions = current) }
        }

        fun goToStep(step: OnboardingStep) {
            _uiState.update { it.copy(step = step) }
            if (step == OnboardingStep.APP_PICKER && _uiState.value.apps.isEmpty()) {
                loadApps()
            }
        }

        fun onPermissionClick(permission: AppPermission) {
            if (permission == AppPermission.ACCESSIBILITY && !_uiState.value.permissions.accessibility) {
                _uiState.update { it.copy(showAccessibilityDisclosure = true) }
            } else {
                permissionRepository.openPermissionSettings(permission)
            }
        }

        fun dismissAccessibilityDisclosure() {
            _uiState.update { it.copy(showAccessibilityDisclosure = false) }
        }

        fun confirmAccessibilityDisclosure() {
            _uiState.update { it.copy(showAccessibilityDisclosure = false) }
            permissionRepository.openPermissionSettings(AppPermission.ACCESSIBILITY)
        }

        fun updateSearchQuery(query: String) {
            _uiState.update { it.copy(searchQuery = query) }
        }

        fun togglePackage(packageName: String) {
            _uiState.update { state ->
                val updated =
                    if (packageName in state.selectedPackages) {
                        state.selectedPackages - packageName
                    } else {
                        state.selectedPackages + packageName
                    }
                state.copy(selectedPackages = updated)
            }
        }

        fun selectAllFiltered() {
            _uiState.update { state ->
                val toAdd = state.filteredApps.map { it.packageName }.toSet()
                state.copy(selectedPackages = state.selectedPackages + toAdd)
            }
        }

        fun clearAllSelected() {
            _uiState.update { it.copy(selectedPackages = emptySet()) }
        }

        fun finishOnboarding(onCompleted: () -> Unit) {
            viewModelScope.launch {
                userPreferencesRepository.setBlockedPackages(_uiState.value.selectedPackages)
                userPreferencesRepository.setOnboardingCompleted(true)
                onCompleted()
            }
        }

        private fun loadApps() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoadingApps = true) }
                val apps = installedAppRepository.getLaunchableApps(includeSystemApps = false)
                _uiState.update { it.copy(apps = apps, isLoadingApps = false) }
            }
        }
    }
