package com.amalkphilip.scrollbane.feature.leaderboard

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardSnapshot
import com.amalkphilip.scrollbane.core.domain.repository.LeaderboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class LeaderboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val snapshot: LeaderboardSnapshot = LeaderboardSnapshot(),
)

@HiltViewModel
class LeaderboardViewModel
    @Inject
    constructor(
        private val leaderboardRepository: LeaderboardRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LeaderboardUiState())
        val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

        init {
            load(isPullRefresh = false)
        }

        fun refresh() {
            load(isPullRefresh = true)
        }

        private fun load(isPullRefresh: Boolean) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isLoading = !isPullRefresh && it.snapshot.entries.isEmpty(),
                        isRefreshing = isPullRefresh,
                    )
                }
                val result = leaderboardRepository.fetchLeaderboard()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        snapshot = result,
                    )
                }
            }
        }
    }
