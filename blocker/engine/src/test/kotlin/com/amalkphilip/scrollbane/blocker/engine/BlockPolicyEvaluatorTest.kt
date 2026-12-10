package com.amalkphilip.scrollbane.blocker.engine

import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BlockPolicyEvaluatorTest {
    private val selfPkg = "com.amalkphilip.scrollbane"

    private fun session(
        mode: BlockMode = BlockMode.SPECIFIC_APPS,
        strict: Boolean = false,
        blocked: Set<String> = setOf("com.instagram.android"),
    ) = ActiveSession(
        id = "s1",
        startedAtWallMs = 1000L,
        startedAtElapsedMs = 500L,
        accumulatedMs = 0L,
        plannedMs = 3600_000L,
        mode = mode,
        strict = strict,
        blockedPackages = blocked,
        status = SessionStatus.ACTIVE,
        idempotencyKey = "k1",
    )

    @Test
    fun `specific apps blocks only selected apps and never blocks self`() {
        val s = session()
        assertTrue(BlockPolicyEvaluator.shouldBlockPackage("com.instagram.android", s, selfPkg, emptySet()))
        assertFalse(BlockPolicyEvaluator.shouldBlockPackage("com.whatsapp", s, selfPkg, emptySet()))
        assertFalse(BlockPolicyEvaluator.shouldBlockPackage(selfPkg, s, selfPkg, emptySet()))
    }

    @Test
    fun `all apps allows essentials and blocks others`() {
        val s = session(mode = BlockMode.ALL_APPS, strict = false)
        val essentials = setOf("com.google.android.dialer", "com.sec.android.app.launcher")
        assertFalse(BlockPolicyEvaluator.shouldBlockPackage("com.google.android.dialer", s, selfPkg, essentials))
        assertFalse(BlockPolicyEvaluator.shouldBlockPackage("com.android.settings", s, selfPkg, essentials))
        assertTrue(BlockPolicyEvaluator.shouldBlockPackage("com.instagram.android", s, selfPkg, essentials))
    }

    @Test
    fun `beast mode detects settings tamper for scrollbane and accessibility`() {
        assertTrue(
            BlockPolicyEvaluator.isBeastModeTamperTarget("com.android.settings", "scrollbane app info", strict = true),
        )
        assertTrue(
            BlockPolicyEvaluator.isBeastModeTamperTarget(
                "com.android.settings",
                "accessibility services",
                strict = true,
            ),
        )
        assertFalse(
            BlockPolicyEvaluator.isBeastModeTamperTarget("com.android.settings", "wi-fi settings", strict = true),
        )
        assertFalse(
            BlockPolicyEvaluator.isBeastModeTamperTarget("com.android.settings", "scrollbane app info", strict = false),
        )
    }

    @Test
    fun `website blocker matches exact and subdomain`() {
        val blocked = setOf("youtube.com", "reddit.com")
        assertEquals("youtube.com", WebsiteBlocker.findBlockedDomain("https://m.youtube.com/shorts/123", blocked))
        assertEquals("reddit.com", WebsiteBlocker.findBlockedDomain("www.reddit.com/r/android", blocked))
        assertNull(WebsiteBlocker.findBlockedDomain("https://developer.android.com", blocked))
    }

    @Test
    fun `elapsedRealtime remainingMs survives wall clock changes`() {
        val s = session().copy(startedAtElapsedMs = 10_000L, accumulatedMs = 600_000L, plannedMs = 3_600_000L)
        assertEquals(2_940_000L, s.remainingMs(nowElapsedMs = 70_000L))
    }
}
