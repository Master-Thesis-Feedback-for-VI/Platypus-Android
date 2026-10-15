package com.github.dayvil.platypus_android

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.dayvil.platypus_android.ui.theme.HighContrastButton
import com.github.dayvil.platypus_android.ui.theme.PlatypusTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HighContrastThemeTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun themeUsesReferenceColorsAndLargerText() {
        composeRule.setContent {
            PlatypusTheme {
                assertEquals(Color.Black, MaterialTheme.colorScheme.background)
                assertEquals(Color.Black, MaterialTheme.colorScheme.surface)
                assertEquals(Color.Yellow, MaterialTheme.colorScheme.primary)
                assertEquals(Color.Yellow, MaterialTheme.colorScheme.onSurface)
                assertEquals(Color.White, MaterialTheme.colorScheme.onSurfaceVariant)
                assertEquals(21.sp, MaterialTheme.typography.bodyLarge.fontSize)
            }
        }
    }

    @Test fun disabledButtonsRetainAccessibleSizeAndDisabledSemantics() {
        composeRule.setContent {
            PlatypusTheme {
                HighContrastButton(onClick = {}, enabled = false, toolbar = true) {
                    Text("Undo")
                }
            }
        }
        composeRule.onNodeWithText("Undo")
            .assertIsNotEnabled()
            .assertWidthIsAtLeast(52.dp)
            .assertHeightIsAtLeast(52.dp)
    }
}
