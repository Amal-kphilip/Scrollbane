package com.amalkphilip.scrollbane.feature.home

import android.os.SystemClock
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.blocker.engine.SessionController
import com.amalkphilip.scrollbane.core.designsystem.component.WeekDayItem
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.AppIntention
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@Immutable
data class HomeUiState(
    val preferences: UserPreferences = UserPreferences(),
    val activeSession: ActiveSession? = null,
    val sessionRemainingSeconds: Long = 0L,
    val stats: HomeStatsSummary = HomeStatsSummary(),
    val intentions: List<AppIntention> = emptyList(),
    val installedApps: List<InstalledApp> = emptyList(),
    val weekDays: List<WeekDayItem> = emptyList(),
    val username: String = "amal",
    val isSignedIn: Boolean = false,
) {
    val displayClockSeconds: Long
        get() = if (activeSession != null) sessionRemainingSeconds else stats.todayBlockedMs / 1000L

    val previewXp: Int
        get() =
            XpCalculator.calculateSessionXp(
                durationMinutes = preferences.defaultDurationMinutes,
                completed = true,
                beastMode = preferences.beastModeEnabled,
            )
}

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val userPreferencesRepository: UserPreferencesRepository,
        private val activeSessionRepository: ActiveSessionRepository,
        private val intentionRepository: IntentionRepository,
        private val statsRepository: StatsRepository,
        private val installedAppRepository: InstalledAppRepository,
        private val sessionController: SessionController,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val todayKey = LocalDate.now().toString()
        private val installedAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())

        private val tickerFlow =
            flow {
                while (true) {
                    emit(SystemClock.elapsedRealtime())
                    delay(1_000L)
                }
            }

        val uiState: StateFlow<HomeUiState> =
            combine(
                userPreferencesRepository.preferences,
                activeSessionRepository.activeSession,
                statsRepository.observeHomeStats(todayKey),
                intentionRepository.observeIntentionsForDate(todayKey),
                installedAppsFlow,
                authRepository.authState,
                tickerFlow,
            ) { values ->
                val prefs = values[0] as UserPreferences
                val session = values[1] as ActiveSession?
                val stats = values[2] as HomeStatsSummary

                @Suppress("UNCHECKED_CAST")
                val intentions = values[3] as List<AppIntention>

                @Suppress("UNCHECKED_CAST")
                val apps = values[4] as List<InstalledApp>
                val auth = values[5] as AuthState
                val nowElapsed = values[6] as Long

                val remainingSec = session?.let { (it.remainingMs(nowElapsed) / 1000L).coerceAtLeast(0L) } ?: 0L
                val user = (auth as? AuthState.SignedIn)?.user
                HomeUiState(
                    preferences = prefs,
                    activeSession = session,
                    sessionRemainingSeconds = remainingSec,
                    stats = stats,
                    intentions = intentions,
                    installedApps = apps,
                    weekDays = buildWeekCarousel(stats),
                    username = user?.username ?: "amal",
                    isSignedIn = user != null,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = HomeUiState(weekDays = buildWeekCarousel(HomeStatsSummary())),
            )

        init {
            viewModelScope.launch {
                installedAppsFlow.value = installedAppRepository.getLaunchableApps(includeSystemApps = false)
            }
        }

        fun setBlockMode(mode: BlockMode) {
            viewModelScope.launch { userPreferencesRepository.setBlockMode(mode) }
        }

        fun setBlockedPackages(packages: Set<String>) {
            viewModelScope.launch { userPreferencesRepository.setBlockedPackages(packages) }
        }

        fun setAllowedPackages(packages: Set<String>) {
            viewModelScope.launch { userPreferencesRepository.setAllowedPackages(packages) }
        }

        fun refreshInstalledApps() {
            viewModelScope.launch {
                installedAppsFlow.value = installedAppRepository.getLaunchableApps(includeSystemApps = false)
            }
        }

        fun setDurationAndBeast(
            durationMinutes: Int,
            beastMode: Boolean,
        ) {
            viewModelScope.launch {
                userPreferencesRepository.setDefaultDurationMinutes(durationMinutes)
                userPreferencesRepository.setBeastModeEnabled(beastMode)
            }
        }

        fun startFocusSession() {
            viewModelScope.launch {
                val prefs = uiState.value.preferences
                sessionController.startSession(
                    durationMinutes = prefs.defaultDurationMinutes,
                    mode = prefs.blockMode,
                    blockedPackages = prefs.blockedPackages,
                    strict = prefs.beastModeEnabled,
                )
            }
        }

        fun confirmEndSessionEarly() {
            val id = uiState.value.activeSession?.id ?: return
            viewModelScope.launch { sessionController.endSessionEarly(id) }
        }

        fun saveIntention(
            packageName: String,
            appLabel: String,
            maxOpens: Int,
            minutesPerOpen: Int,
        ) {
            viewModelScope.launch {
                intentionRepository.upsertIntention(packageName, appLabel, maxOpens, minutesPerOpen)
            }
        }

        fun deleteIntention(packageName: String) {
            viewModelScope.launch { intentionRepository.deleteIntention(packageName) }
        }

        fun updateUsername(username: String) {
            viewModelScope.launch { authRepository.updateUsername(username) }
        }

        fun signOut() {
            viewModelScope.launch { authRepository.signOut() }
        }

        fun deleteAccount() {
            viewModelScope.launch { authRepository.deleteAccount() }
        }

        private fun buildWeekCarousel(stats: HomeStatsSummary): List<WeekDayItem> {
            val today = LocalDate.now()
            val statsMap = stats.recentDays.associateBy { it.date }
            return (-2..2).map { offset ->
                val date = today.plusDays(offset.toLong())
                val key = date.toString()
                WeekDayItem(
                    dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    dayOfMonth = date.dayOfMonth.toString().padStart(2, '0'),
                    isToday = offset == 0,
                    isFuture = offset > 0,
                    goalMet = statsMap[key]?.goalMet == true,
                )
            }
        }
    }
