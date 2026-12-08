package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.MainCalculatorScreen
import com.example.ui.screens.NoteCalculatorScreen
import com.example.ui.theme.ZyndxCalculatorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name matches Zyndx Calculator`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Zyndx Calculator", appName)
    }

    @Test
    fun `note calculator updates grand total and note count interactively`() {
        composeTestRule.setContent {
            ZyndxCalculatorTheme {
                NoteCalculatorScreen(
                    hapticsEnabled = false,
                    onSaveHistory = { _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("note_input_500").performTextInput("10")
        composeTestRule.onNodeWithTag("note_input_100").performTextInput("5")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("₹5,500").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total Notes: 15").assertIsDisplayed()
    }

    @Test
    fun `main calculator computes expression and handles division by zero safely`() {
        composeTestRule.setContent {
            ZyndxCalculatorTheme {
                MainCalculatorScreen(
                    precision = 4,
                    hapticsEnabled = false,
                    recentHistory = emptyList(),
                    onSaveHistory = { _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calc_key_8").performClick()
        composeTestRule.onNodeWithTag("calc_key_÷").performClick()
        composeTestRule.onNodeWithTag("calc_key_0").performClick()
        composeTestRule.onNodeWithTag("calc_key_=").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("calc_error_display").assertIsDisplayed()
    }

    @Test
    fun `about screen displays Pravin P credit and contact channels`() {
        composeTestRule.setContent {
            ZyndxCalculatorTheme {
                AboutScreen(
                    hapticsEnabled = false,
                    onOpenSettings = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("developer_credit_badge").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_development_telegram_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("contact_email_button").performScrollTo().assertIsDisplayed()
    }
}
