package com.amalkphilip.scrollbane.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrollbaneBenchmarks {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun startupColdNoCompilation() = startup(StartupMode.COLD, CompilationMode.None())

    @Test
    fun startupColdBaselineProfile() = startup(StartupMode.COLD, CompilationMode.Partial())

    @Test
    fun startupWarmBaselineProfile() = startup(StartupMode.WARM, CompilationMode.Partial())

    @Test
    fun scrollTabsAndListsFrameTiming() {
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(FrameTimingMetric()),
            compilationMode = CompilationMode.Partial(),
            iterations = 5,
            setupBlock = {
                pressHome()
                startActivityAndWait()
            },
        ) {
            device.waitForIdle()
            device.findObject(By.text("Schedules"))?.let {
                it.click()
                device.waitForIdle()
                device.findObject(By.scrollable(true))?.fling(Direction.DOWN)
            }
            device.findObject(By.text("Leaderboard"))?.let {
                it.click()
                device.waitForIdle()
                device.findObject(By.scrollable(true))?.fling(Direction.DOWN)
            }
            device.findObject(By.text("Home"))?.let {
                it.click()
                device.waitForIdle()
            }
        }
    }

    private fun startup(
        startupMode: StartupMode,
        compilationMode: CompilationMode,
    ) {
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = compilationMode,
            iterations = 5,
            startupMode = startupMode,
        ) {
            pressHome()
            startActivityAndWait()
        }
    }

    companion object {
        private const val PACKAGE_NAME = "com.amalkphilip.scrollbane"
    }
}
