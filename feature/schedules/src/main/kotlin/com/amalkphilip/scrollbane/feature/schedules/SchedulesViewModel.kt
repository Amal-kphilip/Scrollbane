package com.amalkphilip.scrollbane.feature.schedules

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.blocker.engine.ScheduleAlarmManager
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.model.ScheduleTemplate
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import com.amalkphilip.scrollbane.core.domain.repository.ScheduleRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

@Immutable
data class SchedulesUiState(
    val activeSchedules: List<BlockSchedule> = emptyList(),
    val ideas: List<ScheduleTemplate> = defaultScheduleIdeas,
    val installedApps: List<InstalledApp> = emptyList(),
    val globalBlockedPackages: Set<String> = emptySet(),
)

val defaultScheduleIdeas =
    listOf(
        ScheduleTemplate("Morning Ninja", "🌞", 6 * 60, 8 * 60 + 30, ScheduleCalculator.EVERY_DAY_MASK, 50),
        ScheduleTemplate("Night Mode", "🌙", 22 * 60, 5 * 60, ScheduleCalculator.EVERY_DAY_MASK, 100),
        ScheduleTemplate("Turbo Focus", "🧑‍💻", 9 * 60 + 30, 17 * 60, ScheduleCalculator.WEEKDAYS_MASK, 100),
        ScheduleTemplate("Dinner Time", "🍴", 18 * 60 + 30, 19 * 60 + 30, ScheduleCalculator.EVERY_DAY_MASK, 20),
        ScheduleTemplate("Weekend Warrior", "⛳", 12 * 60 + 30, 18 * 60, ScheduleCalculator.WEEKENDS_MASK, 100),
        ScheduleTemplate("Workout Sesh", "💪", 7 * 60 + 30, 8 * 60 + 30, ScheduleCalculator.EVERY_DAY_MASK, 20),
        ScheduleTemplate("Daily Meditation", "🧘", 9 * 60, 9 * 60 + 20, ScheduleCalculator.EVERY_DAY_MASK, 6),
    )

@HiltViewModel
class SchedulesViewModel
    @Inject
    constructor(
        private val scheduleRepository: ScheduleRepository,
        private val scheduleAlarmManager: ScheduleAlarmManager,
        private val installedAppRepository: InstalledAppRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
        private var lastDeleted: BlockSchedule? = null
        private val installedAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())

        val uiState: StateFlow<SchedulesUiState> =
            combine(
                scheduleRepository.schedules,
                installedAppsFlow,
                userPreferencesRepository.preferences,
            ) { schedules, apps, prefs ->
                SchedulesUiState(
                    activeSchedules = schedules,
                    installedApps = apps,
                    globalBlockedPackages = prefs.blockedPackages,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = SchedulesUiState(),
            )

        init {
            viewModelScope.launch {
                installedAppsFlow.value = installedAppRepository.getLaunchableApps(includeSystemApps = false)
            }
        }

        fun setGlobalBlockedPackages(packages: Set<String>) {
            viewModelScope.launch {
                userPreferencesRepository.setBlockedPackages(packages)
            }
        }

        @Suppress("LongParameterList")
        fun saveSchedule(
            existingId: String?,
            name: String,
            emoji: String,
            startMin: Int,
            endMin: Int,
            daysMask: Int,
            strict: Boolean,
            blockedPackages: Set<String>,
        ) {
            viewModelScope.launch {
                val durationMin = if (endMin > startMin) endMin - startMin else (1440 - startMin) + endMin
                val schedule =
                    BlockSchedule(
                        id = existingId ?: UUID.randomUUID().toString(),
                        name = name.trim().ifEmpty { "Focus Session" },
                        emoji = emoji.ifBlank { "🧘" },
                        startMin = startMin,
                        endMin = endMin,
                        daysMask = daysMask,
                        strict = strict,
                        enabled = true,
                        xpReward = XpCalculator.calculateScheduleXp(durationMin),
                        blockedPackages = blockedPackages,
                    )
                scheduleRepository.upsertSchedule(schedule)
                scheduleAlarmManager.evaluateAndReschedule()
            }
        }

        fun addFromTemplate(template: ScheduleTemplate) {
            viewModelScope.launch {
                val schedule =
                    BlockSchedule(
                        id = UUID.randomUUID().toString(),
                        name = template.name,
                        emoji = template.emoji,
                        startMin = template.startMin,
                        endMin = template.endMin,
                        daysMask = template.daysMask,
                        strict = false,
                        enabled = true,
                        xpReward = template.xpReward,
                        blockedPackages = uiState.value.globalBlockedPackages,
                    )
                scheduleRepository.upsertSchedule(schedule)
                scheduleAlarmManager.evaluateAndReschedule()
            }
        }

        fun pauseToday(id: String) {
            viewModelScope.launch {
                scheduleRepository.pauseForDate(id, LocalDate.now().toString())
                scheduleAlarmManager.evaluateAndReschedule()
            }
        }

        fun deleteSchedule(schedule: BlockSchedule) {
            lastDeleted = schedule
            viewModelScope.launch {
                scheduleRepository.deleteSchedule(schedule.id)
                scheduleAlarmManager.evaluateAndReschedule()
            }
        }

        fun undoDelete() {
            val prev = lastDeleted ?: return
            lastDeleted = null
            viewModelScope.launch {
                scheduleRepository.upsertSchedule(prev)
                scheduleAlarmManager.evaluateAndReschedule()
            }
        }
    }
