package com.amalkphilip.scrollbane

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.amalkphilip.scrollbane.core.designsystem.catalog.DesignSystemCatalogScreen
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import org.junit.Rule
import org.junit.Test

class ScrollbaneUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun designSystemCatalog_rendersAndUpdatesOnBlockNowClick() {
        composeRule.setContent {
            var dark by remember { mutableStateOf(false) }
            ScrollbaneTheme(darkTheme = dark) {
                DesignSystemCatalogScreen(
                    isDarkTheme = dark,
                    onToggleTheme = { dark = !dark },
                )
            }
        }

        composeRule.onNodeWithText("Time Blocked today").assertIsDisplayed()
        composeRule.onNodeWithText("Block Now (+15m Clock)").performClick()
        composeRule.onAllNodesWithText("115 XP").onFirst().assertIsDisplayed()
    }
}
