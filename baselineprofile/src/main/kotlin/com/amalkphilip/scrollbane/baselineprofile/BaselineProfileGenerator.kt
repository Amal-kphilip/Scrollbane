package com.amalkphilip.scrollbane.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        rule.collect(
            packageName = "com.amalkphilip.scrollbane",
            includeInStartupProfile = true,
        ) {
            pressHome()
            startActivityAndWait()

            // Exercise Home screen, bottom sheets, and tab navigation if past onboarding
            device.waitForIdle()
            device.findObject(By.text("Schedules"))?.let { tab ->
                tab.click()
                device.waitForIdle()
                device.findObject(By.scrollable(true))?.fling(Direction.DOWN)
            }
            device.findObject(By.text("Leaderboard"))?.let { tab ->
                tab.click()
                device.waitForIdle()
                device.findObject(By.scrollable(true))?.fling(Direction.DOWN)
            }
            device.findObject(By.text("Home"))?.let { tab ->
                tab.click()
                device.wait(Until.hasObject(By.text("Time Blocked today")), 2_000)
            }
        }
    }
}
