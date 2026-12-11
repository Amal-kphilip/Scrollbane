package com.amalkphilip.scrollbane.blocker.engine

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BlockerEngineInstrumentationTest {
    @Test
    fun essentialPackagesResolver_includesLauncherAndExcludesSelfFromBlocking() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val essentials = EssentialPackagesResolver(context).resolveEssentials()
        assertTrue("Expected at least one essential package (launcher/dialer/sms)", essentials.isNotEmpty())

        val session =
            ActiveSession(
                id = "inst-1",
                startedAtWallMs = System.currentTimeMillis(),
                startedAtElapsedMs = 1000L,
                accumulatedMs = 0L,
                plannedMs = 3_600_000L,
                mode = BlockMode.ALL_APPS,
                strict = false,
                blockedPackages = emptySet(),
                status = SessionStatus.ACTIVE,
                idempotencyKey = "inst-k1",
            )

        assertFalse(
            BlockPolicyEvaluator.shouldBlockPackage(
                packageName = context.packageName,
                session = session,
                selfPackage = context.packageName,
                essentialPackages = essentials,
            ),
        )
        assertTrue(
            BlockPolicyEvaluator.shouldBlockPackage(
                packageName = "com.instagram.android",
                session = session,
                selfPackage = context.packageName,
                essentialPackages = essentials,
            ),
        )
    }
}
