package com.amalkphilip.scrollbane.feature.screentime

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTime
import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTimeSummary
import com.amalkphilip.scrollbane.core.domain.repository.PermissionRepository
import com.amalkphilip.scrollbane.core.domain.repository.ScreenTimeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@Immutable
data class ScreenTimeUiState(
    val hasUsageAccess: Boolean = false,
    val isLoading: Boolean = true,
    val selectedDate: LocalDate = LocalDate.now(),
    val daily: DailyScreenTime = DailyScreenTime(LocalDate.now(), 0L, emptyList()),
    val weekly: List<DailyScreenTimeSummary> = emptyList(),
)

@HiltViewModel
class ScreenTimeViewModel
    @Inject
    constructor(
        private val screenTimeRepository: ScreenTimeRepository,
        private val permissionRepository: PermissionRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(ScreenTimeUiState())
        val uiState: StateFlow<ScreenTimeUiState> = _uiState.asStateFlow()

        init {
            refresh()
        }

        fun refresh() {
            val granted = permissionRepository.checkAll().usageAccess
            _uiState.update { it.copy(hasUsageAccess = granted) }
            if (!granted) {
                _uiState.update { it.copy(isLoading = false) }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                val selected = _uiState.value.selectedDate
                val daily = screenTimeRepository.getDailyScreenTime(selected)
                val weekly = screenTimeRepository.getWeeklySummaries(LocalDate.now())
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        daily = daily,
                        weekly = weekly,
                    )
                }
            }
        }

        fun selectDate(date: LocalDate) {
            if (date == _uiState.value.selectedDate) return
            _uiState.update { it.copy(selectedDate = date) }
            refresh()
        }

        fun requestUsageAccess() {
            permissionRepository.openPermissionSettings(AppPermission.USAGE_ACCESS)
        }
    }
