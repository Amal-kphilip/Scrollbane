package com.amalkphilip.scrollbane.blocker.engine

import android.app.AlarmManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.telecom.TelecomManager
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import com.amalkphilip.scrollbane.core.domain.model.UserPreferences
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import com.amalkphilip.scrollbane.core.domain.repository.ScheduleRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.ZonedDateTime

class SessionAndAlarmTest {
    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `intention gatekeeper tracks pass expiry`() {
        val gk = IntentionGatekeeper()
        assertFalse(gk.hasActivePass("com.instagram.android", nowElapsedMs = 1_000L))
    }

    @Test
    fun `block policy handles all apps strict mode and installer tamper`() {
        val strictSession =
            ActiveSession(
                id = "s",
                startedAtWallMs = 1L,
                startedAtElapsedMs = 1L,
                accumulatedMs = 0L,
                plannedMs = 10_000L,
                mode = BlockMode.ALL_APPS,
                strict = true,
                blockedPackages = emptySet(),
                status = SessionStatus.ACTIVE,
                idempotencyKey = "k",
            )
        assertTrue(
            BlockPolicyEvaluator.shouldBlockPackage(
                "com.android.settings",
                strictSession,
                "com.amalkphilip.scrollbane",
                emptySet(),
            ),
        )
        assertTrue(
            BlockPolicyEvaluator.isBeastModeTamperTarget(
                "com.google.android.packageinstaller",
                "uninstall scrollbane?",
                strict = true,
            ),
        )
        assertFalse(
            BlockPolicyEvaluator.shouldBlockPackage(
                "com.android.systemui",
                strictSession,
                "com.amalkphilip.scrollbane",
                emptySet(),
            ),
        )
    }

    @Test
    fun `website blocker strips www, ports, and paths`() {
        assertEquals("youtube.com", WebsiteBlocker.extractHost("https://www.youtube.com:443/watch?v=1"))
        assertTrue(WebsiteBlocker.browserUrlBarIds.containsKey("com.android.chrome"))
    }

    @Test
    fun `session controller ends and unlocks sessions via repository`() =
        runTest {
            val context: Context = mockk(relaxed = true)
            val alarmManager: AlarmManager = mockk(relaxed = true)
            val pm: PackageManager = mockk(relaxed = true)
            every { context.getSystemService(Context.ALARM_SERVICE) } returns alarmManager
            every { context.packageManager } returns pm

            val sessionRepo: ActiveSessionRepository = mockk(relaxed = true)
            val controller = SessionController(context, sessionRepo)

            controller.endSessionEarly("s1")
            controller.emergencyUnlock("s1", "phrase")
            controller.completeSession("s1")

            coVerify { sessionRepo.finishSession("s1", SessionStatus.CANCELLED, any(), any(), null) }
            coVerify { sessionRepo.finishSession("s1", SessionStatus.EMERGENCY_UNLOCKED, any(), any(), "phrase") }
            coVerify { sessionRepo.finishSession("s1", SessionStatus.COMPLETED, any(), any(), null) }
        }

    @Test
    fun `schedule alarm manager evaluates empty schedules without crash`() =
        runTest {
            val context: Context = mockk(relaxed = true)
            val alarmManager: AlarmManager = mockk(relaxed = true)
            every { context.getSystemService(Context.ALARM_SERVICE) } returns alarmManager

            val scheduleRepo: ScheduleRepository = mockk()
            coEvery { scheduleRepo.getAllSnapshot() } returns
                listOf(
                    BlockSchedule(
                        id = "off",
                        name = "Off",
                        emoji = "🌙",
                        startMin = 60,
                        endMin = 120,
                        daysMask = ScheduleCalculator.EVERY_DAY_MASK,
                        strict = false,
                        enabled = false,
                        xpReward = 10,
                    ),
                )
            val sessionRepo: ActiveSessionRepository = mockk(relaxed = true)
            coEvery { sessionRepo.getActiveSessionSnapshot() } returns null
            val prefsRepo: UserPreferencesRepository = mockk()
            every { prefsRepo.preferences } returns flowOf(UserPreferences())
            val controller: SessionController = mockk(relaxed = true)

            val manager = ScheduleAlarmManager(context, scheduleRepo, sessionRepo, prefsRepo, controller)
            manager.evaluateAndReschedule()
        }

    @Test
    fun `session controller startSession creates new session or returns existing`() =
        runTest {
            val context: Context = mockk(relaxed = true)
            val alarmManager: AlarmManager = mockk(relaxed = true)
            every { context.getSystemService(Context.ALARM_SERVICE) } returns alarmManager

            val created =
                ActiveSession(
                    id = "new-1",
                    startedAtWallMs = 1_000L,
                    startedAtElapsedMs = 1_000L,
                    accumulatedMs = 0L,
                    plannedMs = 30 * 60_000L,
                    mode = BlockMode.SPECIFIC_APPS,
                    strict = true,
                    blockedPackages = setOf("com.instagram.android"),
                    status = SessionStatus.ACTIVE,
                    idempotencyKey = "idem-1",
                )
            val sessionRepo: ActiveSessionRepository = mockk(relaxed = true)
            coEvery { sessionRepo.getActiveSessionSnapshot() } returnsMany listOf(null, created)
            coEvery {
                sessionRepo.startSession(any(), any(), any(), any(), any())
            } returns created

            val controller = SessionController(context, sessionRepo)
            val first =
                controller.startSession(
                    durationMinutes = 30,
                    mode = BlockMode.SPECIFIC_APPS,
                    blockedPackages = setOf("com.instagram.android"),
                    strict = true,
                )
            assertEquals("new-1", first.id)

            val second =
                controller.startSession(
                    durationMinutes = 15,
                    mode = BlockMode.ALL_APPS,
                    blockedPackages = emptySet(),
                    strict = false,
                )
            assertEquals("new-1", second.id)
            coVerify(exactly = 1) { sessionRepo.startSession(any(), any(), any(), any(), any()) }
        }

    @Test
    fun `schedule alarm manager starts active schedule and completes expired scheduled session`() =
        runTest {
            val context: Context = mockk(relaxed = true)
            val alarmManager: AlarmManager = mockk(relaxed = true)
            every { context.getSystemService(Context.ALARM_SERVICE) } returns alarmManager

            val now = ZonedDateTime.now()
            val nowMin = now.hour * 60 + now.minute
            val startMin = (nowMin - 5).coerceAtLeast(0)
            val endMin = (nowMin + 30).coerceAtMost(1439)
            val activeSchedule =
                BlockSchedule(
                    id = "sched-active",
                    name = "Focus",
                    emoji = "🎯",
                    startMin = startMin,
                    endMin = endMin,
                    daysMask = ScheduleCalculator.EVERY_DAY_MASK,
                    strict = true,
                    enabled = true,
                    xpReward = 20,
                    blockedPackages = setOf("com.zhiliaoapp.musically"),
                )

            val scheduleRepo: ScheduleRepository = mockk()
            coEvery { scheduleRepo.getAllSnapshot() } returns listOf(activeSchedule)

            val sessionRepo: ActiveSessionRepository = mockk(relaxed = true)
            coEvery { sessionRepo.getActiveSessionSnapshot() } returns null

            val prefsRepo: UserPreferencesRepository = mockk()
            every { prefsRepo.preferences } returns
                flowOf(UserPreferences(blockedPackages = setOf("com.instagram.android")))
            val controller: SessionController = mockk(relaxed = true)

            val manager = ScheduleAlarmManager(context, scheduleRepo, sessionRepo, prefsRepo, controller)
            manager.evaluateAndReschedule()

            coVerify {
                controller.startSession(
                    durationMinutes = any(),
                    mode = BlockMode.SPECIFIC_APPS,
                    blockedPackages = match { it.contains("com.zhiliaoapp.musically") },
                    strict = true,
                    scheduleId = "sched-active",
                )
            }

            // Now test when no schedules are active, an existing scheduled session is completed
            coEvery { scheduleRepo.getAllSnapshot() } returns emptyList()
            val runningScheduled =
                ActiveSession(
                    id = "sched-sess",
                    startedAtWallMs = 1L,
                    startedAtElapsedMs = 1L,
                    accumulatedMs = 0L,
                    plannedMs = 60_000L,
                    mode = BlockMode.SPECIFIC_APPS,
                    strict = false,
                    blockedPackages = emptySet(),
                    status = SessionStatus.ACTIVE,
                    scheduleId = "sched-active",
                    idempotencyKey = "k",
                )
            coEvery { sessionRepo.getActiveSessionSnapshot() } returns runningScheduled

            manager.evaluateAndReschedule()
            coVerify { controller.completeSession("sched-sess") }
        }

    @Test
    fun `intention gatekeeper grants pass and launches interstitial`() {
        val context: Context = mockk(relaxed = true)
        val gk = IntentionGatekeeper()
        gk.grantPassAndScheduleExpiry(context, "com.instagram.android", "Instagram", minutes = 5)
        assertTrue(gk.hasActivePass("com.instagram.android", nowElapsedMs = 0L))
        assertFalse(gk.hasActivePass("com.instagram.android", nowElapsedMs = Long.MAX_VALUE))

        gk.launchInterstitial(context, "com.instagram.android")
        verify { context.startActivity(any()) }
    }

    @Test
    fun `essential packages resolver collects dialer and launcher`() {
        val context: Context = mockk(relaxed = true)
        val telecom: TelecomManager = mockk()
        every { telecom.defaultDialerPackage } returns "com.samsung.android.dialer"
        every { context.getSystemService(Context.TELECOM_SERVICE) } returns telecom

        val pm: PackageManager = mockk()
        val resolveInfo =
            ResolveInfo().apply {
                activityInfo = ActivityInfo().apply { packageName = "com.sec.android.app.launcher" }
            }
        every { pm.resolveActivity(any(), PackageManager.MATCH_DEFAULT_ONLY) } returns resolveInfo
        every { context.packageManager } returns pm

        val resolver = EssentialPackagesResolver(context)
        val essentials = resolver.resolveEssentials()
        assertTrue(essentials.contains("com.samsung.android.dialer"))
        assertTrue(essentials.contains("com.sec.android.app.launcher"))
    }

    @Test
    fun `blocker launcher starts block screen and home intent`() {
        val context: Context = mockk(relaxed = true)
        val pm: PackageManager = mockk()
        val appInfo = ApplicationInfo()
        every { pm.getApplicationInfo("com.instagram.android", 0) } returns appInfo
        every { pm.getApplicationLabel(appInfo) } returns "Instagram"
        every { context.packageManager } returns pm

        BlockerLauncher.launchBlockScreen(context, "com.instagram.android", blockedLabel = null, beastMode = true)
        BlockerLauncher.goHome(context)
        verify(exactly = 2) { context.startActivity(any()) }
    }
}
