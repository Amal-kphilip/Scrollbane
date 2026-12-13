package com.amalkphilip.scrollbane

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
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

        composeRule.onNodeWithText("Time Blocked today").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Block Now (+15m Clock)").performScrollTo().performClick()
        composeRule.onAllNodesWithText("115 XP").onFirst().assertIsDisplayed()
    }

    @Test
    fun designSystemCatalog_exposesAccessibilitySemanticsAndTouchTargets() {
        composeRule.setContent {
            ScrollbaneTheme(darkTheme = false) {
                DesignSystemCatalogScreen(
                    isDarkTheme = false,
                    onToggleTheme = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Toggle theme").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule
            .onNode(hasText("Block Now (+15m Clock)") and hasClickAction())
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
    }
}
