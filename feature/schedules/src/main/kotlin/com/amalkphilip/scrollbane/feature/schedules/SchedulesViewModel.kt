package com.amalkphilip.scrollbane.feature.schedules

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amalkphilip.scrollbane.blocker.engine.ScheduleAlarmManager
import com.amalkphilip.scrollbane.core.domain.gamification.XpCalculator
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.ScheduleTemplate
import com.amalkphilip.scrollbane.core.domain.repository.ScheduleRepository
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

@Immutable
data class SchedulesUiState(
    val activeSchedules: List<BlockSchedule> = emptyList(),
    val ideas: List<ScheduleTemplate> = defaultScheduleIdeas,
)

val defaultScheduleIdeas =
    listOf(
        ScheduleTemplate("Turbo Focus", "🧑‍💻", 9 * 60 + 30, 17 * 60, ScheduleCalculator.WEEKDAYS_MASK, 100),
        ScheduleTemplate("Dinner Time", "🍴", 18 * 60 + 30, 19 * 60 + 30, ScheduleCalculator.EVERY_DAY_MASK, 20),
        ScheduleTemplate("Weekend Warrior", "⛳", 12 * 60 + 30, 18 * 60, ScheduleCalculator.WEEKENDS_MASK, 100),
        ScheduleTemplate("Workout Sesh", "💪", 7 * 60 + 30, 8 * 60 + 30, ScheduleCalculator.EVERY_DAY_MASK, 20),
        ScheduleTemplate("Daily Meditation", "🧘", 9 * 60, 9 * 60 + 20, ScheduleCalculator.EVERY_DAY_MASK, 6),
        ScheduleTemplate("Night Mode", "🌙", 22 * 60, 5 * 60, ScheduleCalculator.EVERY_DAY_MASK, 100),
        ScheduleTemplate("Morning Ninja", "☀️", 5 * 60, 7 * 60 + 30, ScheduleCalculator.EVERY_DAY_MASK, 50),
    )

@HiltViewModel
class SchedulesViewModel
    @Inject
    constructor(
        private val scheduleRepository: ScheduleRepository,
        private val scheduleAlarmManager: ScheduleAlarmManager,
    ) : ViewModel() {
        private var lastDeleted: BlockSchedule? = null

        val uiState: StateFlow<SchedulesUiState> =
            scheduleRepository.schedules
                .map { SchedulesUiState(activeSchedules = it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000L),
                    initialValue = SchedulesUiState(),
                )

        fun saveSchedule(
            existingId: String?,
            name: String,
            emoji: String,
            startMin: Int,
            endMin: Int,
            daysMask: Int,
            strict: Boolean,
        ) {
            viewModelScope.launch {
                val durationMin = if (endMin > startMin) endMin - startMin else (1440 - startMin) + endMin
                val schedule =
                    BlockSchedule(
                        id = existingId ?: UUID.randomUUID().toString(),
                        name = name.trim().ifEmpty { "Focus Block" },
                        emoji = emoji,
                        startMin = startMin,
                        endMin = endMin,
                        daysMask = daysMask,
                        strict = strict,
                        enabled = true,
                        xpReward = XpCalculator.calculateScheduleXp(durationMin),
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
