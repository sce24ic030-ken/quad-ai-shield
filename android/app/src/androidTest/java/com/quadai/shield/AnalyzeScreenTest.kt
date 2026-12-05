package com.quadai.shield

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

    @Test
    fun analyzeButtonIsDisabledUntilTextExists() {
        composeRule.onNodeWithTag(TestTags.ANALYZE).assertIsNotEnabled()
    }

    @Test
    fun scamMessageShowsHighRiskResult() {
        composeRule.onNodeWithTag(TestTags.INPUT).performTextInput(
            "CBI digital arrest. Transfer Rs 50000 immediately or a warrant will be issued.",
        )
        composeRule.onNodeWithTag(TestTags.ANALYZE).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(TestTags.RESULT).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("High risk").assertIsDisplayed()
        composeRule.onNodeWithText("What we spotted").assertIsDisplayed()
    }

    @Test
    fun legitimateOtpShowsSafeResult() {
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
