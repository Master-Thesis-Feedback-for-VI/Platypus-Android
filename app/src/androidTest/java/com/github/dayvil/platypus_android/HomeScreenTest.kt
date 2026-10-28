package com.github.dayvil.platypus_android

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.github.dayvil.platypus_android.ui.PlatypusApp
import com.github.dayvil.platypus_android.ui.SettingsViewModel
import com.github.dayvil.platypus_android.ui.theme.PlatypusTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule val composeRule = createComposeRule()
    private lateinit var model: SettingsViewModel

    private fun launch() {
        composeRule.setContent {
            PlatypusTheme { PlatypusApp(model) }
        }
    }

    @org.junit.Before fun reset() { model = SettingsViewModel() }

    @Test fun profilesCanBeAddedActivatedDeletedAndRestored() {
        launch()
        composeRule.onNodeWithText("Available Profiles").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add profile").performClick()
        composeRule.onNodeWithContentDescription("Profile New Profile - 1").performClick()
        composeRule.onNodeWithContentDescription("Active profile: New Profile - 1").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Delete New Profile - 1").performClick()
        composeRule.onNodeWithText("Delete", useUnmergedTree = true).performClick()
        composeRule.onNodeWithContentDescription("Edit New Profile - 1").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Undo profile deletion").performClick()
        composeRule.onNodeWithContentDescription("Edit New Profile - 1").assertIsDisplayed()
    }

    @Test fun locationOverridesAndSoundOptionsExpand() {
        launch()
        composeRule.onNodeWithContentDescription("Edit Default").performClick()
        composeRule.onNodeWithContentDescription("Enable Forest settings").performClick()
        composeRule.onNodeWithText("Edit Forest settings").performClick()
        composeRule.onNodeWithContentDescription("Person volume").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Person sound").performClick()
        composeRule.onNodeWithText("Text to speech").performClick()
        composeRule.onNodeWithContentDescription("Person direction announcements").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Person sound").performClick()
        composeRule.onNodeWithText("Off").performClick()
        composeRule.onNodeWithContentDescription("Person volume").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Person haptics").performClick()
        composeRule.onNodeWithContentDescription("Person haptic intensity").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Person grouped feedback").assertDoesNotExist()
    }

    @Test fun profileNameIsSelectedOnFocus() {
        launch()
        composeRule.onNodeWithContentDescription("Edit Default").performClick()
        val name = composeRule.onNodeWithContentDescription("Profile name")
        name.performClick()
        name.assert(SemanticsMatcher.expectValue(
            androidx.compose.ui.semantics.SemanticsProperties.TextSelectionRange,
            androidx.compose.ui.text.TextRange(0, "Default".length),
        ))
        name.performTextInput("Outdoors")
        name.assertTextEquals("Outdoors")
        composeRule.onNodeWithText("Done").performClick()
        composeRule.runOnIdle { org.junit.Assert.assertEquals("Outdoors", model.profiles.first().name) }
    }

    @Test fun slidersExposeAdjustableSemantics() {
        launch()
        composeRule.onNodeWithContentDescription("Edit Default").performClick()
        composeRule.onNodeWithText("Default detection settings").performClick()
        composeRule.onNodeWithContentDescription("Person volume")
            .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) { it(.8f) }
        composeRule.onNodeWithContentDescription("Person volume")
            .assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription, "80%"))
    }
}
