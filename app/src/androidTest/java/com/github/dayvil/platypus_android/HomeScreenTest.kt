package com.github.dayvil.platypus_android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.dayvil.platypus_android.ui.HomeScreen
import com.github.dayvil.platypus_android.ui.HomeUiState
import com.github.dayvil.platypus_android.ui.theme.PlatypusTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenDisplaysSampleAndHandlesReload() {
        var reloaded = false
        composeRule.setContent {
            PlatypusTheme(dynamicColor = false) {
                HomeScreen(
                    uiState = HomeUiState(name = "Platypus", json = """{"name":"Platypus"}"""),
                    onReload = { reloaded = true },
                )
            }
        }

        composeRule.onNodeWithText("Your Compose app is ready.").assertIsDisplayed()
        composeRule.onNodeWithText("""{"name":"Platypus"}""").assertIsDisplayed()
        composeRule.onNodeWithText("Reload JSON sample").performClick()
        assertTrue(reloaded)
    }
}
