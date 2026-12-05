package com.quadai.shield

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.quadai.shield.ui.analyze.TestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnalyzeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    /** The event title card shows once, then the checker appears. */
    private fun awaitAppReady() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag(TestTags.INPUT).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun analyzeButtonIsDisabledUntilTextExists() {
        awaitAppReady()
        composeRule.onNodeWithTag(TestTags.ANALYZE).assertIsNotEnabled()
    }

    @Test
    fun scamMessageShowsHighRiskResult() {
        awaitAppReady()
        composeRule.onNodeWithTag(TestTags.INPUT).performTextInput(
            "CBI digital arrest. Transfer Rs 50000 immediately or a warrant will be issued.",
        )
        composeRule.onNodeWithTag(TestTags.ANALYZE).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(TestTags.RESULT).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("High risk").assertIsDisplayed()
        composeRule.onNodeWithText("What we spotted").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Call 1930 now").assertIsDisplayed()
    }

    @Test
    fun tabsSwitchBetweenCheckScamTypesAndHelplines() {
        awaitAppReady()

        composeRule.onNodeWithTag(TestTags.TAB_TYPES).performClick()
        composeRule.onNodeWithText("Know the message before it finds you.").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.TAB_TYPES).assertIsSelected()

        composeRule.onNodeWithTag(TestTags.TAB_HELP).performClick()
        composeRule.onNodeWithText("Act in the first hour.").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.TAB_HELP).assertIsSelected()

        composeRule.onNodeWithTag(TestTags.TAB_CHECK).performClick()
        composeRule.onNodeWithTag(TestTags.TAB_CHECK).assertIsSelected()
    }

    @Test
    fun legitimateOtpShowsSafeResult() {
        awaitAppReady()
        composeRule.onNodeWithTag(TestTags.INPUT).performTextInput(
            "Your OTP is 482913. Do not share it with anyone.",
        )
        composeRule.onNodeWithTag(TestTags.ANALYZE).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(TestTags.RESULT).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Looks safe").assertIsDisplayed()
    }
}
