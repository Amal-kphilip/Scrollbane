package com.amalkphilip.scrollbane.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
    }

    when (state.step) {
        OnboardingStep.VALUE_PAGER -> {
            OnboardingPagerStep(
                onContinueToPermissions = { viewModel.goToStep(OnboardingStep.PERMISSIONS) },
            )
        }

        OnboardingStep.PERMISSIONS -> {
            PermissionsChecklistStep(
                permissions = state.permissions,
                showAccessibilityDisclosure = state.showAccessibilityDisclosure,
                onPermissionClick = viewModel::onPermissionClick,
                onDismissDisclosure = viewModel::dismissAccessibilityDisclosure,
                onConfirmDisclosure = viewModel::confirmAccessibilityDisclosure,
                onContinueToAppPicker = { viewModel.goToStep(OnboardingStep.APP_PICKER) },
            )
        }

        OnboardingStep.APP_PICKER -> {
            AppPickerScreen(
                state =
                    AppPickerUiState(
                        title = "Choose Apps to Block",
                        apps = state.filteredApps,
                        selectedPackages = state.selectedPackages,
                        searchQuery = state.searchQuery,
                        isLoading = state.isLoadingApps,
                        ctaText = "Finish Setup (${state.selectedPackages.size} apps)",
                    ),
                onSearchQueryChange = viewModel::updateSearchQuery,
                onTogglePackage = viewModel::togglePackage,
                onSelectAll = viewModel::selectAllFiltered,
                onClearAll = viewModel::clearAllSelected,
                onConfirm = { viewModel.finishOnboarding(onFinished) },
            )
        }
    }
}
