package com.amalkphilip.scrollbane.blocker.engine

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

class ScrollbaneAccessibilityService : AccessibilityService() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface EngineEntryPoint {
        fun activeSessionRepository(): ActiveSessionRepository

        fun essentialPackagesResolver(): EssentialPackagesResolver
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val cachedSession = AtomicReference<ActiveSession?>(null)
    private var essentials: Set<String> = emptySet()
    private var lastBlockedAtElapsedMs: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        val entryPoint =
            EntryPointAccessors.fromApplication(
                applicationContext,
                EngineEntryPoint::class.java,
            )
        essentials = entryPoint.essentialPackagesResolver().resolveEssentials()
        serviceScope.launch {
            entryPoint.activeSessionRepository().activeSession.collect { session ->
                cachedSession.set(session)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val evt = event ?: return
        val session = cachedSession.get() ?: return
        val nowElapsed = SystemClock.elapsedRealtime()
        if (session.remainingMs(nowElapsed) <= 0L) return

        val pkg = evt.packageName?.toString() ?: return
        if (pkg == applicationContext.packageName) return

        if (session.strict) {
            val windowText = collectVisibleTextLower(rootInActiveWindow)
            if (BlockPolicyEvaluator.isBeastModeTamperTarget(pkg, windowText, strict = true)) {
                triggerBlock(pkg, beastMode = true, nowElapsed = nowElapsed)
                return
            }
        }

        if (evt.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val shouldBlock =
                BlockPolicyEvaluator.shouldBlockPackage(
                    packageName = pkg,
                    session = session,
                    selfPackage = applicationContext.packageName,
                    essentialPackages = essentials,
                )
            if (shouldBlock) {
                triggerBlock(pkg, beastMode = session.strict, nowElapsed = nowElapsed)
            }
        }
    }

    private fun triggerBlock(
        pkg: String,
        beastMode: Boolean,
        nowElapsed: Long,
    ) {
        if (nowElapsed - lastBlockedAtElapsedMs < 600L) return
        lastBlockedAtElapsedMs = nowElapsed
        performGlobalAction(GLOBAL_ACTION_HOME)
        BlockerLauncher.launchBlockScreen(
            context = applicationContext,
            blockedPackage = pkg,
            beastMode = beastMode,
        )
    }

    private fun collectVisibleTextLower(
        root: AccessibilityNodeInfo?,
        depth: Int = 0,
    ): String {
        if (root == null || depth > 4) return ""
        val sb = StringBuilder()
        root.text?.let { sb.append(it).append(' ') }
        root.contentDescription?.let { sb.append(it).append(' ') }
        for (i in 0 until root.childCount.coerceAtMost(12)) {
            sb.append(collectVisibleTextLower(root.getChild(i), depth + 1))
        }
        return sb.toString().lowercase()
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
